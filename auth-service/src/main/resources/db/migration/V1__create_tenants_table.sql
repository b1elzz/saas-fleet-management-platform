CREATE TABLE tenants (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    company_name VARCHAR(200) NOT NULL,
    contact_email VARCHAR(255) NOT NULL UNIQUE,
    document_number VARCHAR(18) NOT NULL UNIQUE,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_tenant_document ON tenants(document_number);
CREATE INDEX idx_tenant_email ON tenants(contact_email);

