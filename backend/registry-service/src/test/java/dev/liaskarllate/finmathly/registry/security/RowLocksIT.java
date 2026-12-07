package dev.liaskarllate.finmathly.registry.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionOperations;

import dev.liaskarllate.finmathly.registry.EmptyTables;
import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.index.IndexRepository;
import dev.liaskarllate.finmathly.registry.index.IndexService;
import dev.liaskarllate.finmathly.registry.index.IndexValueCondition;
import dev.liaskarllate.finmathly.registry.index.IndexValueService;
import dev.liaskarllate.finmathly.registry.index.IndexValueType;
import dev.liaskarllate.finmathly.registry.modality.Category;
import dev.liaskarllate.finmathly.registry.modality.CutRule;
import dev.liaskarllate.finmathly.registry.modality.DaysOverPeriodBase;
import dev.liaskarllate.finmathly.registry.modality.IndexFactorApplication;
import dev.liaskarllate.finmathly.registry.modality.Modalities;
import dev.liaskarllate.finmathly.registry.modality.Modality;
import dev.liaskarllate.finmathly.registry.modality.ModalityRepository;
import dev.liaskarllate.finmathly.registry.modality.ModalityRules;
import dev.liaskarllate.finmathly.registry.modality.ModalityService;
import dev.liaskarllate.finmathly.registry.rule.BrokenRuleException;
import dev.liaskarllate.finmathly.registry.rule.ConflictException;

/**
 * Two calls at the same time, as in README 4.7.2. The first one is held open
 * by a transaction of the test, which its service joins, while the second
 * one runs in a thread of its own.
 */
@SpringBootTest
@ExtendWith(EmptyTables.class)
class RowLocksIT {

    private static final ModalityRules NTN_B_RULES_WITHOUT_INTEREST_PAYMENT = new ModalityRules(Category.HYBRID,
            IndexFactorApplication.OUTSTANDING_FACE_VALUE, true, DaysOverPeriodBase.BUSINESS_SEMIANNUAL, null,
            8, CutRule.TRUNCATE, 14, CutRule.TRUNCATE, 6, false, false, false);

    @Autowired
    private ModalityService modalityService;

    @Autowired
    private IndexService indexService;

    @Autowired
    private IndexValueService indexValueService;

    @Autowired
    private SecurityService securityService;

    @Autowired
    private ModalityRepository modalities;

    @Autowired
    private IndexRepository indexes;

    @Autowired
    private TransactionOperations transaction;

    private final ExecutorService secondCall = Executors.newSingleThreadExecutor();

    private Modality ntnB;
    private Index ipca;

    @BeforeEach
    void registerAModalityAndAnIndex() {
        ntnB = modalities.save(Modalities.ntnB());
        ipca = indexes.save(new Index("IPCA", "IPCA", IndexValueType.MONTHLY_INDEX_NUMBER));
    }

    @AfterEach
    void endTheSecondCall() {
        secondCall.shutdownNow();
    }

    private Security registerAnNtnB(String code) {
        return securityService.register(code, ntnB.getId(), ipca.getId(),
                (modality, index) -> Securities.ntnB2031(modality, index).with(draft -> draft.code = code).build());
    }

    // The second call starts before the transaction of the first one ends,
    // and half a second with no answer shows that it waits.
    private <T> Future<T> whileTheFirstCallIsOpen(Runnable firstCall, Callable<T> second) {
        AtomicReference<Future<T>> started = new AtomicReference<>();
        transaction.executeWithoutResult(status -> {
            firstCall.run();
            started.set(secondCall.submit(second));
            assertThatThrownBy(() -> started.get().get(500, TimeUnit.MILLISECONDS)).isInstanceOf(TimeoutException.class);
        });
        return started.get();
    }

    private static void assertRefused(Future<?> call, Class<? extends BrokenRuleException> kind, String type) {
        assertThatThrownBy(() -> call.get(10, TimeUnit.SECONDS))
                .isInstanceOf(ExecutionException.class)
                .cause()
                .isInstanceOfSatisfying(kind, refused -> assertThat(refused.getType()).isEqualTo(type));
    }

    @Test
    void aChangeToAModalityWaitsForTheSecurityThatTakesItAndIsThenRefused() {
        Future<?> change = whileTheFirstCallIsOpen(() -> registerAnNtnB("NTN-B-150531"),
                () -> modalityService.replace(ntnB.getId(), BigInteger.ONE, "NTN-B", "NTN-B",
                        () -> NTN_B_RULES_WITHOUT_INTEREST_PAYMENT));

        assertRefused(change, ConflictException.class, "locked");
    }

    @Test
    void aSecurityWaitsForTheChangeToItsModalityAndIsCheckedAgainstTheNewRules() {
        Future<?> security = whileTheFirstCallIsOpen(
                () -> modalityService.replace(ntnB.getId(), BigInteger.ONE, "NTN-B", "NTN-B",
                        () -> NTN_B_RULES_WITHOUT_INTEREST_PAYMENT),
                () -> registerAnNtnB("NTN-B-150531"));

        assertRefused(security, BrokenRuleException.class, "event-type-not-allowed");
    }

    @Test
    void twoSecuritiesTakeTheSameModalityAndTheSameIndexWithoutWaiting() {
        transaction.executeWithoutResult(status -> {
            registerAnNtnB("NTN-B-150531");

            Future<Security> second = secondCall.submit(() -> registerAnNtnB("NTN-B-150535"));

            assertThat(second).succeedsWithin(10, TimeUnit.SECONDS);
        });
    }

    @Test
    void aChangeToAnIndexWaitsForTheValueThatTakesItAndIsThenRefused() {
        Future<?> change = whileTheFirstCallIsOpen(
                () -> indexValueService.put(ipca.getId(), LocalDate.of(2026, 4, 1), new BigDecimal("7596.09"),
                        IndexValueCondition.of(null, "*")),
                () -> indexService.replace(ipca.getId(), BigInteger.ONE, "IPCA", "IPCA", IndexValueType.DAILY_RATE));

        assertRefused(change, ConflictException.class, "locked");
    }
}
