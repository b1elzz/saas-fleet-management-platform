-- Default Roles
INSERT INTO roles (name, description) VALUES
('ADMIN', 'Administrator with full access'),
('FLEET_MANAGER', 'Fleet manager with vehicle and driver management'),
('DRIVER', 'Driver with limited access'),
('VIEWER', 'Read-only access');

-- Assign permissions to ADMIN role
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'ADMIN';

-- Assign permissions to FLEET_MANAGER role
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'FLEET_MANAGER'
AND p.resource IN ('vehicle', 'driver', 'route')
AND p.action IN ('create', 'read', 'update', 'delete');

-- Assign permissions to DRIVER role
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'DRIVER'
AND p.resource IN ('route')
AND p.action = 'read';

-- Assign permissions to VIEWER role
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'VIEWER'
AND p.action = 'read';

