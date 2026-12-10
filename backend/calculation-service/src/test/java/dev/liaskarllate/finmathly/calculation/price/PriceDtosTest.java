package dev.liaskarllate.finmathly.calculation.price;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.api.model.CalculableSecurityDto;
import dev.liaskarllate.finmathly.calculation.api.model.CategoryDto;
import dev.liaskarllate.finmathly.calculation.api.model.ContractualRateDayCountConventionDto;
import dev.liaskarllate.finmathly.calculation.api.model.CutRuleDto;
import dev.liaskarllate.finmathly.calculation.api.model.IndexFactorApplicationDto;
import dev.liaskarllate.finmathly.calculation.api.model.IndexValueTypeDto;
import dev.liaskarllate.finmathly.calculation.api.model.MarketRateDayCountConventionDto;
import dev.liaskarllate.finmathly.calculation.api.model.ParUnitPriceComponentsDto;
import dev.liaskarllate.finmathly.calculation.api.model.PriceResultDto;
import dev.liaskarllate.finmathly.calculation.security.CalculableSecurity;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshots;

class PriceDtosTest {

    private static final LocalDate CALCULATION_DATE = LocalDate.of(2026, 6, 15);
    private static final Instant NOW = Instant.parse("2026-06-15T21:00:00Z");

    private static BigDecimal decimal(String value) {
        return new BigDecimal(value);
    }

    @Test
    void thePriceOfAnIndexedSecurityCarriesItsIndexFactorApplicationAndEveryComponent() {
        SecuritySnapshot ntnB = SecuritySnapshots.ntnB2031().build();
        ParUnitPriceComponents components = new ParUnitPriceComponents(decimal("1000.00"), decimal("1.00"), LocalDate.of(2000, 7, 15),
                decimal("4.5"), decimal("4500.00"), LocalDate.of(2026, 5, 15), 21L, null, 127L, decimal("0.08"), decimal("0.06"),
                decimal("1.004"), null, decimal("1.004"), decimal("0.00"));
        Price price = new Price(null, decimal("4518.000000"), null, List.of(), components);

        PriceResultDto body = PriceDtos.bodyOf(new PriceResult(ntnB, CALCULATION_DATE, null, price, NOW));

        assertThat(body.getSecurityId()).isEqualTo(ntnB.securityId());
        assertThat(body.getSecurityCode()).isEqualTo("NTN-B-150531");
        assertThat(body.getSecurityVersion()).isEqualTo(1);
        assertThat(body.getCalculationDate()).isEqualTo(CALCULATION_DATE);
        assertThat(body.getMarketRate()).isNull();
        assertThat(body.getUnitPrice()).isNull();
        assertThat(body.getParUnitPrice()).isEqualTo(decimal("4518.000000"));
        assertThat(body.getReading()).isNull();
        assertThat(body.getPaymentSchedule()).isEmpty();
        assertThat(body.getIndexFactorApplication()).isEqualTo(IndexFactorApplicationDto.OUTSTANDING_FACE_VALUE);
        assertThat(body.getMarketRateDayCountConvention()).isNull();
        assertThat(body.getCalculatedAt()).isEqualTo(NOW);
        assertThat(body.getParUnitPriceComponents()).isEqualTo(new ParUnitPriceComponentsDto(decimal("1000.00"), decimal("1.00"),
                LocalDate.of(2000, 7, 15), decimal("4.5"), decimal("4500.00"), LocalDate.of(2026, 5, 15), 21, null, 127, decimal("0.08"),
                decimal("0.06"), decimal("1.004"), null, decimal("1.004"), decimal("0.00")));
    }

    @Test
    void thePriceOfASecurityWithoutAParUnitPriceCarriesNoComponents() {
        SecuritySnapshot ltn = SecuritySnapshots.ltn2029().build();
        Price price = new Price(decimal("691.195443"), null, PriceReading.DISCOUNT,
                List.of(new Payment(ltn.maturityDate(), 640, decimal("1000.00000000000000"), decimal("691.19544300000000"))), null);

        PriceResultDto body = PriceDtos.bodyOf(new PriceResult(ltn, CALCULATION_DATE, decimal("0.1565"), price, NOW));

        assertThat(body.getMarketRate()).isEqualTo(decimal("0.1565"));
        assertThat(body.getUnitPrice()).isEqualTo(decimal("691.195443"));
        assertThat(body.getParUnitPrice()).isNull();
        assertThat(body.getReading()).isEqualTo(PriceResultDto.ReadingEnum.DISCOUNT);
        assertThat(body.getParUnitPriceComponents()).isNull();
        assertThat(body.getIndexFactorApplication()).isNull();
        assertThat(body.getMarketRateDayCountConvention()).isEqualTo(MarketRateDayCountConventionDto.BUSINESS_252);
        assertThat(body.getPaymentSchedule()).singleElement().satisfies(payment -> {
            assertThat(payment.getPaymentDate()).isEqualTo(ltn.maturityDate());
            assertThat(payment.getDays()).isEqualTo(640);
            assertThat(payment.getPayment()).isEqualTo(decimal("1000.00000000000000"));
            assertThat(payment.getPresentValue()).isEqualTo(decimal("691.19544300000000"));
        });
    }

    @Test
    void aCalculableSecurityCarriesTheRulesOfItsModalityAndItsIndex() {
        SecuritySnapshot ntnB = SecuritySnapshots.ntnB2031().build();

        CalculableSecurityDto body = PriceDtos.bodyOf(new CalculableSecurity(ntnB, LocalDate.of(2026, 4, 1)));

        assertThat(body.getId()).isEqualTo(ntnB.securityId());
        assertThat(body.getCode()).isEqualTo("NTN-B-150531");
        assertThat(body.getName()).isEqualTo("NTN-B May 2031");
        assertThat(body.getVersion()).isEqualTo(1);
        assertThat(body.getMaturityDate()).isEqualTo(LocalDate.of(2031, 5, 15));
        assertThat(body.getContractualRate()).isEqualTo(decimal("0.06"));
        assertThat(body.getIndexPercentage()).isEqualTo(decimal("1.00"));
        assertThat(body.getModality().getCode()).isEqualTo("NTN-B");
        assertThat(body.getModality().getCategory()).isEqualTo(CategoryDto.HYBRID);
        assertThat(body.getModality().getIndexFactorApplication()).isEqualTo(IndexFactorApplicationDto.OUTSTANDING_FACE_VALUE);
        assertThat(body.getModality().getHasContractualRate()).isTrue();
        assertThat(body.getModality().getContractualRateDayCountConvention()).isEqualTo(ContractualRateDayCountConventionDto.BUSINESS_SEMIANNUAL);
        assertThat(body.getModality().getMarketRateDayCountConvention()).isNull();
        assertThat(body.getModality().getInputDecimalPlaces()).isEqualTo(ntnB.inputDecimalPlaces());
        assertThat(body.getModality().getIntermediateCutRule()).isEqualTo(CutRuleDto.TRUNCATE);
        assertThat(body.getModality().getIntermediateDecimalPlaces()).isEqualTo(ntnB.intermediateDecimalPlaces());
        assertThat(body.getModality().getOutputCutRule().name()).isEqualTo(ntnB.outputCutRule().name());
        assertThat(body.getModality().getOutputDecimalPlaces()).isEqualTo(ntnB.outputDecimalPlaces());
        assertThat(body.getIndex().getId()).isEqualTo(SecuritySnapshots.IPCA);
        assertThat(body.getIndex().getCode()).isEqualTo("IPCA");
        assertThat(body.getIndex().getValueType()).isEqualTo(IndexValueTypeDto.MONTHLY_INDEX_NUMBER);
        assertThat(body.getIndex().getLatestReferenceDate()).isEqualTo(LocalDate.of(2026, 4, 1));
    }

    @Test
    void aCalculableSecurityWithoutAnIndexCarriesNone() {
        CalculableSecurityDto body = PriceDtos.bodyOf(new CalculableSecurity(SecuritySnapshots.ltn2029().build(), null));

        assertThat(body.getIndex()).isNull();
        assertThat(body.getContractualRate()).isNull();
        assertThat(body.getIndexPercentage()).isNull();
        assertThat(body.getModality().getCategory()).isEqualTo(CategoryDto.FIXED_RATE);
        assertThat(body.getModality().getIndexFactorApplication()).isNull();
        assertThat(body.getModality().getContractualRateDayCountConvention()).isNull();
        assertThat(body.getModality().getMarketRateDayCountConvention()).isEqualTo(MarketRateDayCountConventionDto.BUSINESS_252);
    }
}
