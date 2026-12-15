CREATE TABLE patients (
    patient_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    patient_xml_id TEXT NOT NULL UNIQUE,
    patient_name TEXT,
    snils TEXT,
    oms TEXT
);

CREATE TABLE hepatits (
    hepatit_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name TEXT NOT NULL,
    code TEXT UNIQUE
);

CREATE TABLE closure_reasons (
    reason_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    reason TEXT UNIQUE
);

CREATE TABLE ccts (
    cct_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code INTEGER UNIQUE,
    name TEXT
);

CREATE TABLE templates (
    template_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cct_id INTEGER NOT NULL,
    template_xml_id TEXT UNIQUE,
    template_name TEXT,
    template_version TEXT,
    FOREIGN KEY (cct_id) REFERENCES ccts(cct_id)
);

CREATE TABLE elasticsearch_documents (
    elastic_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    elastic_json_id TEXT NOT NULL UNIQUE
);

CREATE TABLE medical_institutions (
    institution_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name TEXT,
    institution_xml_code TEXT UNIQUE,
    is_outpatient BOOLEAN
);

CREATE TABLE documents (
    document_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    document_xml_id TEXT UNIQUE,
    patient_id INTEGER NOT NULL,
    template_id INTEGER NOT NULL,
    elastic_id INTEGER NOT NULL,
    institution_id INTEGER NOT NULL,
    creation_date TIMESTAMP NOT NULL,
    update_date TIMESTAMP DEFAULT NOW() NOT NULL,
    visit_date TIMESTAMP NOT NULL,
    uid_version TEXT,
    is_recovered BOOLEAN,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
    FOREIGN KEY (template_id) REFERENCES templates(template_id),
    FOREIGN KEY (elastic_id) REFERENCES elasticsearch_documents(elastic_id),
    FOREIGN KEY (institution_id) REFERENCES medical_institutions(institution_id)
);

CREATE TABLE cases (
    case_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    patient_id INTEGER NOT NULL,
    hepatit_id INTEGER NOT NULL,
    is_primary BOOLEAN NOT NULL,
    reason_id INTEGER,
    is_open BOOLEAN NOT NULL DEFAULT TRUE,
    is_confirmed BOOLEAN NOT NULL,
    first_visit_date TIMESTAMP NOT NULL,
    detection_date TIMESTAMP,
    closure_date TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
    FOREIGN KEY (hepatit_id) REFERENCES hepatits(hepatit_id),
    FOREIGN KEY (reason_id) REFERENCES closure_reasons(reason_id)
);

CREATE TABLE tests (
    test_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    test_name TEXT UNIQUE NOT NULL
);

CREATE TABLE test_results (
    test_result_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    result TEXT NOT NULL UNIQUE
);

CREATE TABLE test_result_phrases (
    phrase_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    test_result_id INTEGER NOT NULL,
    phrase TEXT NOT NULL UNIQUE,
    FOREIGN KEY (test_result_id) REFERENCES test_results(test_result_id)
);

CREATE TABLE solutions (
    solution_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    document_id INTEGER NOT NULL,
    case_id INTEGER NOT NULL,
    action TEXT,
    explanation TEXT,
    FOREIGN KEY (document_id) REFERENCES documents(document_id),
    FOREIGN KEY (case_id) REFERENCES cases(case_id)
);

CREATE TABLE health_tests (
    health_test INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    document_id INTEGER NOT NULL,
    case_id INTEGER,
    test_id INTEGER NOT NULL,
    test_result_id INTEGER NOT NULL,
    institution_id INTEGER NOT NULL,
    test_date TIMESTAMP NOT NULL,
    FOREIGN KEY (document_id) REFERENCES documents(document_id),
    FOREIGN KEY (case_id) REFERENCES cases(case_id),
    FOREIGN KEY (test_id) REFERENCES tests(test_id),
    FOREIGN KEY (test_result_id) REFERENCES test_results(test_result_id),
    FOREIGN KEY (institution_id) REFERENCES medical_institutions(institution_id)
);
