CREATE TABLE permission_groups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(250),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE group_permissions (
    group_id BIGINT NOT NULL,
    permission_code VARCHAR(80) NOT NULL,
    PRIMARY KEY (group_id, permission_code),
    CONSTRAINT fk_grp_perm_group FOREIGN KEY (group_id) REFERENCES permission_groups (id) ON DELETE CASCADE
);

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    permission_group_id BIGINT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_wsi_users_group FOREIGN KEY (permission_group_id) REFERENCES permission_groups (id)
);

CREATE TABLE companies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    tax_id VARCHAR(30) NOT NULL UNIQUE,
    type VARCHAR(30) NOT NULL,
    contact_email VARCHAR(150) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE technicians (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    registration_code VARCHAR(40) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL,
    role_title VARCHAR(100) NOT NULL,
    employment_type VARCHAR(30) NOT NULL,
    company_id BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tech_company FOREIGN KEY (company_id) REFERENCES companies (id)
);

CREATE TABLE document_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    responsible_sector VARCHAR(40) NOT NULL,
    sector_email VARCHAR(150) NOT NULL,
    validity_days INT NOT NULL,
    alert_days_before_expiry INT NOT NULL DEFAULT 30,
    mandatory BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE compliance_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    technician_id BIGINT NOT NULL,
    document_type_id BIGINT NOT NULL,
    document_number VARCHAR(80) NOT NULL,
    issue_date DATE NOT NULL,
    expiration_date DATE NOT NULL,
    file_name VARCHAR(180) NOT NULL,
    storage_key VARCHAR(300) NOT NULL,
    review_status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_doc_tech FOREIGN KEY (technician_id) REFERENCES technicians (id),
    CONSTRAINT fk_doc_type FOREIGN KEY (document_type_id) REFERENCES document_types (id)
);

CREATE TABLE compliance_alert_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_id BIGINT NOT NULL,
    technician_id BIGINT NOT NULL,
    routed_sector VARCHAR(40) NOT NULL,
    recipient_email VARCHAR(150) NOT NULL,
    alert_type VARCHAR(30) NOT NULL,
    alert_date DATE NOT NULL,
    message VARCHAR(500) NOT NULL,
    dispatched_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_alert_doc FOREIGN KEY (document_id) REFERENCES compliance_documents (id) ON DELETE CASCADE,
    CONSTRAINT fk_alert_tech FOREIGN KEY (technician_id) REFERENCES technicians (id)
);

CREATE TABLE compliance_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    protocol_code VARCHAR(40) NOT NULL UNIQUE,
    client_company_id BIGINT NOT NULL,
    technician_id BIGINT NOT NULL,
    requester_id BIGINT NOT NULL,
    assigned_group_id BIGINT,
    status VARCHAR(30) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    due_date DATE,
    notes VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_req_client FOREIGN KEY (client_company_id) REFERENCES companies (id),
    CONSTRAINT fk_req_tech FOREIGN KEY (technician_id) REFERENCES technicians (id),
    CONSTRAINT fk_req_requester FOREIGN KEY (requester_id) REFERENCES users (id),
    CONSTRAINT fk_req_group FOREIGN KEY (assigned_group_id) REFERENCES permission_groups (id)
);

CREATE TABLE request_comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    message VARCHAR(500) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comment_req FOREIGN KEY (request_id) REFERENCES compliance_requests (id) ON DELETE CASCADE,
    CONSTRAINT fk_comment_author FOREIGN KEY (author_id) REFERENCES users (id)
);

CREATE TABLE document_dossiers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    request_id BIGINT,
    technician_id BIGINT NOT NULL,
    client_company_id BIGINT NOT NULL,
    recipient_email VARCHAR(150) NOT NULL,
    status VARCHAR(30) NOT NULL,
    dispatched_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dossier_req FOREIGN KEY (request_id) REFERENCES compliance_requests (id),
    CONSTRAINT fk_dossier_tech FOREIGN KEY (technician_id) REFERENCES technicians (id),
    CONSTRAINT fk_dossier_client FOREIGN KEY (client_company_id) REFERENCES companies (id)
);

CREATE TABLE dossier_documents (
    dossier_id BIGINT NOT NULL,
    document_id BIGINT NOT NULL,
    PRIMARY KEY (dossier_id, document_id),
    CONSTRAINT fk_dd_dossier FOREIGN KEY (dossier_id) REFERENCES document_dossiers (id) ON DELETE CASCADE,
    CONSTRAINT fk_dd_doc FOREIGN KEY (document_id) REFERENCES compliance_documents (id)
);

CREATE TABLE service_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_code VARCHAR(40) NOT NULL UNIQUE,
    client_company_id BIGINT NOT NULL,
    description VARCHAR(400) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_so_client FOREIGN KEY (client_company_id) REFERENCES companies (id)
);

CREATE TABLE job_schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    service_order_id BIGINT NOT NULL,
    technician_id BIGINT NOT NULL,
    scheduled_start TIMESTAMP NOT NULL,
    scheduled_end TIMESTAMP NOT NULL,
    compliance_verified BOOLEAN NOT NULL,
    notes VARCHAR(400),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sched_so FOREIGN KEY (service_order_id) REFERENCES service_orders (id) ON DELETE CASCADE,
    CONSTRAINT fk_sched_tech FOREIGN KEY (technician_id) REFERENCES technicians (id)
);
