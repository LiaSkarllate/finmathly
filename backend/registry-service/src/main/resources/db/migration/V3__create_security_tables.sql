CREATE TABLE security (
    id uuid NOT NULL,
    code text NOT NULL,
    name text NOT NULL,
    modality_id uuid NOT NULL,
    face_value_at_issue numeric NOT NULL,
    issue_date date NOT NULL,
    compounding_start_date date NOT NULL,
    adjustment_start_date date,
    maturity_date date NOT NULL,
    contractual_rate numeric,
    index_id uuid,
    index_percentage numeric,
    amortization_base text,
    version integer NOT NULL,
    created_at timestamptz NOT NULL,
    created_by text NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by text NOT NULL,

    CONSTRAINT security_pkey PRIMARY KEY (id),
    CONSTRAINT security_code_key UNIQUE (code),
    CONSTRAINT security_code_check CHECK (
        char_length(code) BETWEEN 1 AND 30
        AND code COLLATE "C" ~ '^[A-Z0-9]+(-[A-Z0-9]+)*$'),
    CONSTRAINT security_name_check CHECK (
        char_length(name) BETWEEN 1 AND 200
        AND name COLLATE "C" ~ '^[^\t-\r \u0085   -     　]([^\n\r\u0085  ]*[^\t-\r \u0085   -     　])?$'),
    CONSTRAINT security_modality_id_fkey FOREIGN KEY (modality_id) REFERENCES modality (id) ON DELETE RESTRICT,
    CONSTRAINT security_index_id_fkey FOREIGN KEY (index_id) REFERENCES index (id) ON DELETE RESTRICT,
    CONSTRAINT security_face_value_at_issue_check CHECK (face_value_at_issue > 0),
    CONSTRAINT security_issue_date_check CHECK (issue_date < maturity_date),
    CONSTRAINT security_compounding_start_date_check CHECK (compounding_start_date < maturity_date),
    CONSTRAINT security_adjustment_start_date_check CHECK (adjustment_start_date <= compounding_start_date),
    CONSTRAINT security_adjustment_start_date_requires_index_check CHECK (
        adjustment_start_date IS NULL OR index_id IS NOT NULL),
    CONSTRAINT security_contractual_rate_check CHECK (contractual_rate > -1),
    CONSTRAINT security_index_percentage_check CHECK (index_percentage > 0),
    CONSTRAINT security_index_percentage_presence_check CHECK (
        (index_percentage IS NOT NULL) = (index_id IS NOT NULL)),
    CONSTRAINT security_amortization_base_check CHECK (
        amortization_base IN ('FACE_VALUE_AT_ISSUE', 'OUTSTANDING_FACE_VALUE'))
);

-- Find the securities of a modality or of an index, to check the locks and
-- to filter the list of securities.
CREATE INDEX security_modality_id_idx ON security (modality_id);

CREATE INDEX security_index_id_idx ON security (index_id);

CREATE INDEX security_code_pattern_idx ON security (code text_pattern_ops);

CREATE TABLE event (
    id uuid NOT NULL,
    security_id uuid NOT NULL,
    event_date date NOT NULL,
    event_type text NOT NULL,
    amortization_fraction numeric,
    created_at timestamptz NOT NULL,
    created_by text NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by text NOT NULL,

    CONSTRAINT event_pkey PRIMARY KEY (id),
    CONSTRAINT event_security_id_event_date_event_type_key UNIQUE (security_id, event_date, event_type),
    CONSTRAINT event_security_id_fkey FOREIGN KEY (security_id) REFERENCES security (id) ON DELETE RESTRICT,
    CONSTRAINT event_event_type_check CHECK (
        event_type IN ('INTEREST_PAYMENT', 'AMORTIZATION', 'INTEREST_CAPITALIZATION')),
    CONSTRAINT event_amortization_fraction_presence_check CHECK (
        (amortization_fraction IS NOT NULL) = (event_type = 'AMORTIZATION')),
    CONSTRAINT event_amortization_fraction_check CHECK (
        amortization_fraction > 0 AND amortization_fraction < 1)
);

CREATE TABLE security_history (
    id uuid NOT NULL,
    security_id uuid NOT NULL,
    version integer NOT NULL,
    snapshot jsonb NOT NULL,
    published_at timestamptz,
    created_at timestamptz NOT NULL,
    created_by text NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by text NOT NULL,

    CONSTRAINT security_history_pkey PRIMARY KEY (id),
    CONSTRAINT security_history_security_id_version_key UNIQUE (security_id, version),
    CONSTRAINT security_history_security_id_fkey FOREIGN KEY (security_id) REFERENCES security (id) ON DELETE RESTRICT
);

-- Holds only the rows that the relay still has to publish, oldest first.
CREATE INDEX security_history_pending_publication_idx
    ON security_history (created_at) WHERE published_at IS NULL;
