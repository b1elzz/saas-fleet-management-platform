CREATE TABLE permissions (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    resource VARCHAR(100) NOT NULL,
    action VARCHAR(50) NOT NULL
);

CREATE INDEX idx_permission_name ON permissions(name);
CREATE INDEX idx_permission_resource_action ON permissions(resource, action);

