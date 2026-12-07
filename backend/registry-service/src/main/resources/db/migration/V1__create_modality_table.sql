-- In the rules of a code and of a name, white space is every character that
-- Unicode classes as such, and the collation "C" makes the ranges compare
-- character by character.

CREATE TABLE modality (
    id uuid NOT NULL,
    code text NOT NULL,
    name text NOT NULL,
    category text NOT NULL,
    index_factor_application text,
    has_contractual_rate boolean NOT NULL,
    contractual_rate_day_count_convention text,
    market_rate_day_count_convention text,
    input_decimal_places integer,
    intermediate_cut_rule text NOT NULL,
    intermediate_decimal_places integer,
    output_cut_rule text NOT NULL,
    output_decimal_places integer,
    allows_interest_payment boolean NOT NULL DEFAULT false,
    allows_amortization boolean NOT NULL DEFAULT false,
    allows_interest_capitalization boolean NOT NULL DEFAULT false,
    version integer NOT NULL,
    created_at timestamptz NOT NULL,
    created_by text NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by text NOT NULL,

    CONSTRAINT modality_pkey PRIMARY KEY (id),
    CONSTRAINT modality_code_key UNIQUE (code),
    CONSTRAINT modality_code_check CHECK (
        char_length(code) BETWEEN 1 AND 30
        AND code COLLATE "C" ~ '^[A-Z0-9]+(-[A-Z0-9]+)*$'),
    CONSTRAINT modality_name_check CHECK (
        char_length(name) BETWEEN 1 AND 200
        AND name COLLATE "C" ~ '^[^\t-\r \u0085   -     　]([^\n\r\u0085  ]*[^\t-\r \u0085   -     　])?$'),
    CONSTRAINT modality_category_check CHECK (
        category IN ('FIXED_RATE', 'FLOATING_RATE', 'HYBRID')),
    CONSTRAINT modality_index_factor_application_check CHECK (
        index_factor_application IN ('OUTSTANDING_FACE_VALUE', 'RATE_FACTOR')),
    CONSTRAINT modality_index_factor_application_by_category_check CHECK (
        (index_factor_application IS NOT NULL) = (category IN ('FLOATING_RATE', 'HYBRID'))),
    CONSTRAINT modality_has_contractual_rate_by_category_check CHECK (
        (category <> 'FLOATING_RATE' OR NOT has_contractual_rate)
        AND (category <> 'HYBRID' OR has_contractual_rate)),
    CONSTRAINT modality_source_of_interest_check CHECK (
        has_contractual_rate
        OR index_factor_application IS NOT DISTINCT FROM 'RATE_FACTOR'
        OR (NOT allows_interest_payment AND NOT allows_interest_capitalization)),
    CONSTRAINT modality_contractual_rate_day_count_convention_check CHECK (
        contractual_rate_day_count_convention IN ('BUSINESS_252', 'ACTUAL_365', 'ACTUAL_360', 'BUSINESS_SEMIANNUAL')),
    CONSTRAINT modality_contractual_rate_day_count_convention_presence_check CHECK (
        (contractual_rate_day_count_convention IS NOT NULL) = has_contractual_rate),
    CONSTRAINT modality_market_rate_day_count_convention_check CHECK (
        market_rate_day_count_convention IN ('BUSINESS_252', 'ACTUAL_365', 'ACTUAL_360')),
    CONSTRAINT modality_market_rate_day_count_convention_presence_check CHECK (
        (market_rate_day_count_convention IS NOT NULL) = (category = 'FIXED_RATE')),
    CONSTRAINT modality_input_decimal_places_check CHECK (
        input_decimal_places >= 2),
    CONSTRAINT modality_intermediate_cut_rule_check CHECK (
        intermediate_cut_rule IN ('ROUND', 'TRUNCATE', 'NONE')),
    CONSTRAINT modality_intermediate_decimal_places_check CHECK (
        intermediate_decimal_places >= 0
        AND (intermediate_decimal_places IS NOT NULL) = (intermediate_cut_rule <> 'NONE')),
    CONSTRAINT modality_output_cut_rule_check CHECK (
        output_cut_rule IN ('ROUND', 'TRUNCATE', 'NONE')),
    CONSTRAINT modality_output_decimal_places_check CHECK (
        output_decimal_places >= 0
        AND (output_decimal_places IS NOT NULL) = (output_cut_rule <> 'NONE'))
);

-- Serves the search by the start of a code whatever the collation of the database.
CREATE INDEX modality_code_pattern_idx ON modality (code text_pattern_ops);
