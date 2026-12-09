-- A cut rule cuts at 34 places at most, the working precision of every
-- calculation (README 2.5.3).
ALTER TABLE modality
    DROP CONSTRAINT modality_intermediate_decimal_places_check,
    ADD CONSTRAINT modality_intermediate_decimal_places_check CHECK (
        intermediate_decimal_places BETWEEN 0 AND 34
        AND (intermediate_decimal_places IS NOT NULL) = (intermediate_cut_rule <> 'NONE')),
    DROP CONSTRAINT modality_output_decimal_places_check,
    ADD CONSTRAINT modality_output_decimal_places_check CHECK (
        output_decimal_places BETWEEN 0 AND 34
        AND (output_decimal_places IS NOT NULL) = (output_cut_rule <> 'NONE'));
