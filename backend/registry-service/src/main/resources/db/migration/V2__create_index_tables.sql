CREATE TABLE index (
    id uuid NOT NULL,
    code text NOT NULL,
    name text NOT NULL,
    value_type text NOT NULL,
    version integer NOT NULL,
    created_at timestamptz NOT NULL,
    created_by text NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by text NOT NULL,

    CONSTRAINT index_pkey PRIMARY KEY (id),
    CONSTRAINT index_code_key UNIQUE (code),
    CONSTRAINT index_code_check CHECK (
        char_length(code) BETWEEN 1 AND 30
        AND code COLLATE "C" ~ '^[A-Z0-9]+(-[A-Z0-9]+)*$'),
    CONSTRAINT index_name_check CHECK (
        char_length(name) BETWEEN 1 AND 200
        AND name COLLATE "C" ~ '^[^\t-\r \u0085   -     　]([^\n\r\u0085  ]*[^\t-\r \u0085   -     　])?$'),
    CONSTRAINT index_value_type_check CHECK (
        value_type IN ('MONTHLY_INDEX_NUMBER', 'DAILY_RATE'))
);

CREATE INDEX index_code_pattern_idx ON index (code text_pattern_ops);

CREATE TABLE index_value (
    id uuid NOT NULL,
    index_id uuid NOT NULL,
    reference_date date NOT NULL,
    value numeric NOT NULL,
    version integer NOT NULL,
    created_at timestamptz NOT NULL,
    created_by text NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by text NOT NULL,

    CONSTRAINT index_value_pkey PRIMARY KEY (id),
    CONSTRAINT index_value_index_id_reference_date_key UNIQUE (index_id, reference_date),
    CONSTRAINT index_value_index_id_fkey FOREIGN KEY (index_id) REFERENCES index (id) ON DELETE RESTRICT
);

CREATE TABLE index_value_history (
    id uuid NOT NULL,
    index_value_id uuid NOT NULL,
    version integer NOT NULL,
    snapshot jsonb NOT NULL,
    published_at timestamptz,
    created_at timestamptz NOT NULL,
    created_by text NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by text NOT NULL,

    CONSTRAINT index_value_history_pkey PRIMARY KEY (id),
    CONSTRAINT index_value_history_index_value_id_version_key UNIQUE (index_value_id, version),
    CONSTRAINT index_value_history_index_value_id_fkey FOREIGN KEY (index_value_id) REFERENCES index_value (id) ON DELETE RESTRICT
);

-- Holds only the rows that the relay still has to publish, oldest first.
CREATE INDEX index_value_history_pending_publication_idx
    ON index_value_history (created_at) WHERE published_at IS NULL;
