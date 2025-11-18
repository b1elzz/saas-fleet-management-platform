-- Fleet Management Permissions
INSERT INTO permissions (name, description, resource, action) VALUES
('fleet.vehicle.create', 'Create vehicles', 'vehicle', 'create'),
('fleet.vehicle.read', 'View vehicles', 'vehicle', 'read'),
('fleet.vehicle.update', 'Update vehicles', 'vehicle', 'update'),
('fleet.vehicle.delete', 'Delete vehicles', 'vehicle', 'delete'),
('fleet.driver.create', 'Create drivers', 'driver', 'create'),
('fleet.driver.read', 'View drivers', 'driver', 'read'),
('fleet.driver.update', 'Update drivers', 'driver', 'update'),
('fleet.driver.delete', 'Delete drivers', 'driver', 'delete'),
('route.create', 'Create routes', 'route', 'create'),
('route.read', 'View routes', 'route', 'read'),
('route.update', 'Update routes', 'route', 'update'),
('route.delete', 'Delete routes', 'route', 'delete'),
('billing.read', 'View billing information', 'billing', 'read'),
('billing.manage', 'Manage billing', 'billing', 'manage'),
('admin.full', 'Full administrative access', 'system', 'admin');

