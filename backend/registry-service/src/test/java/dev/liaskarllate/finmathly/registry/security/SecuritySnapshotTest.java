package dev.liaskarllate.finmathly.registry.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import dev.liaskarllate.finmathly.registry.api.DecimalJson;
import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.index.IndexValueType;
import dev.liaskarllate.finmathly.registry.modality.Modalities;
import dev.liaskarllate.finmathly.registry.modality.Modality;
import dev.liaskarllate.finmathly.registry.rule.BrokenRules;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

class SecuritySnapshotTest {

    private final JsonMapper json = JsonMapper.builder()
            .addModule(new SimpleModule().addSerializer(BigDecimal.class, new DecimalJson.Writer()))
            .build();

    private static <T> T withId(T record, String id) {
        ReflectionTestUtils.setField(record, "id", UUID.fromString(id));
        return record;
    }

    private JsonNode snapshotOf(Security security) {
        return json.readTree(json.writeValueAsString(SecuritySnapshot.of(security)));
    }

    /** The example of README 4.5.2, with its ids. */
    @Test
    void theSnapshotOfAnNtnBIsTheExampleOfTheReadme() {
        Modality ntnB = withId(Modalities.ntnB(), "0192f49f-1a2b-7c3d-8e4f-5a6b7c8d9e01");
        Index ipca = withId(new Index("IPCA", "IPCA", IndexValueType.MONTHLY_INDEX_NUMBER), "0192f4a0-3b1d-7e5c-8a27-4d6f9e1c2b84");
        Security ntnB2031 = withId(new Security(Securities.ntnB2031(ntnB, ipca).build()), "0192f4a1-7c3e-7b2a-9d41-5e8f2c6a1b03");

        assertThat(snapshotOf(ntnB2031)).isEqualTo(json.readTree("""
                {
                  "securityId": "0192f4a1-7c3e-7b2a-9d41-5e8f2c6a1b03",
                  "version": 1,
                  "code": "NTN-B-150531",
                  "name": "NTN-B May 2031",
                  "modalityId": "0192f49f-1a2b-7c3d-8e4f-5a6b7c8d9e01",
                  "modalityCode": "NTN-B",
                  "category": "HYBRID",
                  "indexFactorApplication": "OUTSTANDING_FACE_VALUE",
                  "hasContractualRate": true,
                  "contractualRateDayCountConvention": "BUSINESS_SEMIANNUAL",
                  "marketRateDayCountConvention": null,
                  "inputDecimalPlaces": 8,
                  "intermediateCutRule": "TRUNCATE",
                  "intermediateDecimalPlaces": 14,
                  "outputCutRule": "TRUNCATE",
                  "outputDecimalPlaces": 6,
                  "faceValueAtIssue": "1000.00",
                  "issueDate": "2026-01-14",
                  "adjustmentStartDate": "2000-07-15",
                  "compoundingStartDate": "2025-11-15",
                  "maturityDate": "2031-05-15",
                  "contractualRate": "0.06",
                  "indexId": "0192f4a0-3b1d-7e5c-8a27-4d6f9e1c2b84",
                  "indexCode": "IPCA",
                  "indexValueType": "MONTHLY_INDEX_NUMBER",
                  "indexPercentage": "1.00",
                  "amortizationBase": null,
                  "events": [
                    { "eventDate": "2026-05-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
                    { "eventDate": "2026-11-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
                    { "eventDate": "2027-05-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
                    { "eventDate": "2027-11-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
                    { "eventDate": "2028-05-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
                    { "eventDate": "2028-11-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
                    { "eventDate": "2029-05-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
                    { "eventDate": "2029-11-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
                    { "eventDate": "2030-05-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
                    { "eventDate": "2030-11-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null }
                  ]
                }
                """));
    }

    @Test
    void whatAFixedRateSecurityDoesNotHaveTravelsAsNull() {
        JsonNode ltn = snapshotOf(new Security(Securities.ltn2029().build()));

        assertThat(ltn.get("category").asString()).isEqualTo("FIXED_RATE");
        for (String absent : new String[] { "indexId", "indexCode", "indexValueType", "indexPercentage", "contractualRate",
                "adjustmentStartDate", "indexFactorApplication", "contractualRateDayCountConvention" }) {
            assertThat(ltn.has(absent)).as(absent).isTrue();
            assertThat(ltn.get(absent).isNull()).as(absent).isTrue();
        }
        assertThat(ltn.get("events").isEmpty()).isTrue();
    }

    @Test
    void anAmortizationCarriesItsFractionAsADecimalInAString() {
        JsonNode amortization = snapshotOf(new Security(Securities.diDebenture2029().build())).get("events").get(4);

        assertThat(amortization.get("eventType").asString()).isEqualTo("AMORTIZATION");
        assertThat(amortization.get("amortizationFraction").isString()).isTrue();
        assertThat(amortization.get("amortizationFraction").asString()).isEqualTo("0.5");
    }

    @Test
    void aSnapshotOfMoreThan350KilobytesIsRefused() {
        Security ltn = new Security(Securities.ltn2029().build());

        assertThat(new SecurityHistory(ltn, "x".repeat(350_000)).getSnapshot()).hasSize(350_000);
        BrokenRules.assertBroken("snapshot-too-large", Map.of(), () -> new SecurityHistory(ltn, "x".repeat(350_001)));
        BrokenRules.assertBroken("snapshot-too-large", Map.of(), () -> new SecurityHistory(ltn, "ç".repeat(175_001)));
    }
}
