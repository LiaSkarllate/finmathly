package dev.liaskarllate.finmathly.registry;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.function.Supplier;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class CodeAndNameRulesIT {

    private static final String EMOJI = "😀";

    private static final Row MODALITY_OF_THE_SECURITIES = Row.modality().with("code", "MODALITY-OF-THE-SECURITIES");

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void insertTheModalityOfTheSecurities() {
        MODALITY_OF_THE_SECURITIES.insertInto(jdbc);
    }

    static Stream<Arguments> tables() {
        return Stream.of(Arguments.of("modality", (Supplier<Row>) Row::modality),
                Arguments.of("index", (Supplier<Row>) Row::index),
                Arguments.of("security", (Supplier<Row>) () -> Row.security(MODALITY_OF_THE_SECURITIES.id())));
    }

    static Stream<Arguments> tablesWith(String... values) {
        return tables().flatMap(table -> Stream.of(values).map(value -> Arguments.of(table.get()[0], table.get()[1], value)));
    }

    static Stream<Arguments> refusedCodes() {
        return tablesWith("", "ntn-b", "-NTN", "NTN-", "NTN--B", "NTN B", "NTN_B", "ÁBC", "A".repeat(31));
    }

    static Stream<Arguments> acceptedCodes() {
        return tablesWith("A", "7", "NTN-B-150531", "A".repeat(30));
    }

    static Stream<Arguments> refusedNames() {
        return tablesWith("", " NTN-B", "NTN-B ", "\tNTN-B", "NTN-B ", "　NTN-B", "NTN\nB", "NTN\rB",
                "NTN\u0085B", "NTN B", "NTN B", "\n", "A".repeat(201));
    }

    static Stream<Arguments> acceptedNames() {
        return tablesWith("A", "NTN-B May 2031", "NTN\tB", "Tesouro IPCA+ com Juros Semestrais", EMOJI.repeat(200));
    }

    @ParameterizedTest(name = "{0} refuses the code \"{2}\"")
    @MethodSource("refusedCodes")
    void refusesACodeThatIsNotCapitalLettersDigitsAndSingleHyphensUpTo30Characters(String table, Supplier<Row> row, String code) {
        assertThatThrownBy(() -> row.get().with("code", code).insertInto(jdbc))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining(table + "_code_check");
    }

    @ParameterizedTest(name = "{0} accepts the code \"{2}\"")
    @MethodSource("acceptedCodes")
    void acceptsACodeOfCapitalLettersDigitsAndSingleHyphens(String table, Supplier<Row> row, String code) {
        assertThatCode(() -> row.get().with("code", code).insertInto(jdbc)).doesNotThrowAnyException();
    }

    @ParameterizedTest(name = "{0} refuses the name \"{2}\"")
    @MethodSource("refusedNames")
    void refusesANameWithABlankAtAnEndOrALineBreakOrOver200Characters(String table, Supplier<Row> row, String name) {
        assertThatThrownBy(() -> row.get().with("name", name).insertInto(jdbc))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining(table + "_name_check");
    }

    @ParameterizedTest(name = "{0} accepts the name \"{2}\"")
    @MethodSource("acceptedNames")
    void acceptsANameUpTo200UnicodeCharacters(String table, Supplier<Row> row, String name) {
        assertThatCode(() -> row.get().with("name", name).insertInto(jdbc)).doesNotThrowAnyException();
    }

    @ParameterizedTest(name = "{0} refuses a second row with the same code")
    @MethodSource("tables")
    void refusesTwoRowsWithTheSameCode(String table, Supplier<Row> row) {
        row.get().insertInto(jdbc);

        assertThatThrownBy(() -> row.get().insertInto(jdbc))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining(table + "_code_key");
    }
}
