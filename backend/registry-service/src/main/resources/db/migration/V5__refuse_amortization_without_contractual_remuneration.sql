-- A fixed-rate modality without a contractual rate has no contractual
-- remuneration, so its securities repay their face value at issue only at
-- maturity, and the modality allows no amortization (README 2.1.12).
ALTER TABLE modality
    ADD CONSTRAINT modality_contractual_remuneration_check CHECK (
        has_contractual_rate
        OR index_factor_application IS NOT NULL
        OR NOT allows_amortization);
