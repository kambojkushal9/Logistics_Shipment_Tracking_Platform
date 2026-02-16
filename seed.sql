-- =============================================
-- Logistics Platform Seed Data
-- =============================================

-- Note: Tables are auto-created by Hibernate.
-- This seed script runs after the schema is ready.
-- Passwords are BCrypt hashes of "password123"

-- Insert Companies
INSERT INTO companies (id, name, address, contact_email, created_at, updated_at) VALUES
  ('a1b2c3d4-0001-4000-8000-000000000001', 'Acme Logistics', '123 Main St, New York, NY', 'contact@acme-logistics.com', NOW(), NOW()),
  ('a1b2c3d4-0002-4000-8000-000000000002', 'Swift Cargo', '456 Oak Ave, Los Angeles, CA', 'info@swiftcargo.com', NOW(), NOW()),
  ('a1b2c3d4-0003-4000-8000-000000000003', 'Global Freight Co', '789 Elm Rd, Chicago, IL', 'ops@globalfreight.com', NOW(), NOW())
ON CONFLICT DO NOTHING;

-- Insert Users (password: password123)
INSERT INTO users (id, email, password_hash, full_name, role, company_id, created_at, updated_at) VALUES
  ('b1b2c3d4-0001-4000-8000-000000000001', 'admin@logitrack.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System Admin', 'ADMIN', 'a1b2c3d4-0001-4000-8000-000000000001', NOW(), NOW()),
  ('b1b2c3d4-0002-4000-8000-000000000002', 'ops@acme.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'John Operations', 'OPERATIONS', 'a1b2c3d4-0001-4000-8000-000000000001', NOW(), NOW()),
  ('b1b2c3d4-0003-4000-8000-000000000003', 'customer@swift.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Jane Customer', 'CUSTOMER', 'a1b2c3d4-0002-4000-8000-000000000002', NOW(), NOW())
ON CONFLICT DO NOTHING;

-- Insert Shipments
INSERT INTO shipments (id, tracking_number, company_id, created_by, origin, destination, current_status, estimated_delivery, weight, description, created_at, updated_at) VALUES
  ('c1b2c3d4-0001-4000-8000-000000000001', 'LST-20260201-A1B2', 'a1b2c3d4-0001-4000-8000-000000000001', 'b1b2c3d4-0002-4000-8000-000000000002', 'New York, NY', 'Los Angeles, CA', 'IN_TRANSIT', TIMESTAMPADD(DAY, 3, NOW()), 45.5, 'Electronics shipment - fragile', TIMESTAMPADD(DAY, -2, NOW()), NOW()),
  ('c1b2c3d4-0002-4000-8000-000000000002', 'LST-20260201-C3D4', 'a1b2c3d4-0001-4000-8000-000000000001', 'b1b2c3d4-0002-4000-8000-000000000002', 'Chicago, IL', 'Miami, FL', 'DELIVERED', TIMESTAMPADD(DAY, -1, NOW()), 120.0, 'Furniture delivery', TIMESTAMPADD(DAY, -5, NOW()), NOW()),
  ('c1b2c3d4-0003-4000-8000-000000000003', 'LST-20260201-E5F6', 'a1b2c3d4-0002-4000-8000-000000000002', 'b1b2c3d4-0003-4000-8000-000000000003', 'Seattle, WA', 'Denver, CO', 'DELAYED', TIMESTAMPADD(DAY, -1, NOW()), 30.0, 'Perishable goods', TIMESTAMPADD(DAY, -4, NOW()), NOW()),
  ('c1b2c3d4-0004-4000-8000-000000000004', 'LST-20260201-G7H8', 'a1b2c3d4-0001-4000-8000-000000000001', 'b1b2c3d4-0002-4000-8000-000000000002', 'Boston, MA', 'Houston, TX', 'CREATED', TIMESTAMPADD(DAY, 5, NOW()), 75.0, 'Machinery parts', NOW(), NOW()),
  ('c1b2c3d4-0005-4000-8000-000000000005', 'LST-20260201-I9J0', 'a1b2c3d4-0003-4000-8000-000000000003', 'b1b2c3d4-0001-4000-8000-000000000001', 'San Francisco, CA', 'Portland, OR', 'PICKED_UP', TIMESTAMPADD(DAY, 2, NOW()), 15.0, 'Document package', TIMESTAMPADD(DAY, -1, NOW()), NOW())
ON CONFLICT DO NOTHING;

-- Insert Tracking Events
INSERT INTO tracking_events (id, shipment_id, status, location, latitude, longitude, notes, event_time, created_at) VALUES
  -- Shipment 1 events
  ('d1b2c3d4-0001-4000-8000-000000000001', 'c1b2c3d4-0001-4000-8000-000000000001', 'CREATED', 'New York, NY', 40.7128, -74.0060, 'Shipment created', TIMESTAMPADD(DAY, -2, NOW()), TIMESTAMPADD(DAY, -2, NOW())),
  ('d1b2c3d4-0002-4000-8000-000000000002', 'c1b2c3d4-0001-4000-8000-000000000001', 'PICKED_UP', 'New York, NY', 40.7128, -74.0060, 'Picked up from warehouse', TIMESTAMPADD(HOUR, -42, NOW()), TIMESTAMPADD(HOUR, -42, NOW())),
  ('d1b2c3d4-0003-4000-8000-000000000003', 'c1b2c3d4-0001-4000-8000-000000000001', 'IN_TRANSIT', 'Pittsburgh, PA', 40.4406, -79.9959, 'In transit via Pittsburgh hub', TIMESTAMPADD(DAY, -1, NOW()), TIMESTAMPADD(DAY, -1, NOW())),
  -- Shipment 2 events
  ('d1b2c3d4-0004-4000-8000-000000000004', 'c1b2c3d4-0002-4000-8000-000000000002', 'CREATED', 'Chicago, IL', 41.8781, -87.6298, 'Shipment created', TIMESTAMPADD(DAY, -5, NOW()), TIMESTAMPADD(DAY, -5, NOW())),
  ('d1b2c3d4-0005-4000-8000-000000000005', 'c1b2c3d4-0002-4000-8000-000000000002', 'PICKED_UP', 'Chicago, IL', 41.8781, -87.6298, 'Picked up', TIMESTAMPADD(DAY, -4, NOW()), TIMESTAMPADD(DAY, -4, NOW())),
  ('d1b2c3d4-0006-4000-8000-000000000006', 'c1b2c3d4-0002-4000-8000-000000000002', 'IN_TRANSIT', 'Atlanta, GA', 33.7490, -84.3880, 'In transit', TIMESTAMPADD(DAY, -3, NOW()), TIMESTAMPADD(DAY, -3, NOW())),
  ('d1b2c3d4-0007-4000-8000-000000000007', 'c1b2c3d4-0002-4000-8000-000000000002', 'DELIVERED', 'Miami, FL', 25.7617, -80.1918, 'Delivered to recipient', TIMESTAMPADD(DAY, -1, NOW()), TIMESTAMPADD(DAY, -1, NOW())),
  -- Shipment 3 events
  ('d1b2c3d4-0008-4000-8000-000000000008', 'c1b2c3d4-0003-4000-8000-000000000003', 'CREATED', 'Seattle, WA', 47.6062, -122.3321, 'Shipment created', TIMESTAMPADD(DAY, -4, NOW()), TIMESTAMPADD(DAY, -4, NOW())),
  ('d1b2c3d4-0009-4000-8000-000000000009', 'c1b2c3d4-0003-4000-8000-000000000003', 'PICKED_UP', 'Seattle, WA', 47.6062, -122.3321, 'Picked up', TIMESTAMPADD(DAY, -3, NOW()), TIMESTAMPADD(DAY, -3, NOW())),
  ('d1b2c3d4-0010-4000-8000-000000000010', 'c1b2c3d4-0003-4000-8000-000000000003', 'IN_TRANSIT', 'Boise, ID', 43.6150, -116.2023, 'In transit', TIMESTAMPADD(DAY, -2, NOW()), TIMESTAMPADD(DAY, -2, NOW())),
  ('d1b2c3d4-0011-4000-8000-000000000011', 'c1b2c3d4-0003-4000-8000-000000000003', 'DELAYED', 'Boise, ID', 43.6150, -116.2023, 'Weather delay - snowstorm', TIMESTAMPADD(DAY, -1, NOW()), TIMESTAMPADD(DAY, -1, NOW())),
  -- Shipment 4 events
  ('d1b2c3d4-0012-4000-8000-000000000012', 'c1b2c3d4-0004-4000-8000-000000000004', 'CREATED', 'Boston, MA', 42.3601, -71.0589, 'Shipment created', NOW(), NOW()),
  -- Shipment 5 events
  ('d1b2c3d4-0013-4000-8000-000000000013', 'c1b2c3d4-0005-4000-8000-000000000005', 'CREATED', 'San Francisco, CA', 37.7749, -122.4194, 'Shipment created', TIMESTAMPADD(DAY, -1, NOW()), TIMESTAMPADD(DAY, -1, NOW())),
  ('d1b2c3d4-0014-4000-8000-000000000014', 'c1b2c3d4-0005-4000-8000-000000000005', 'PICKED_UP', 'San Francisco, CA', 37.7749, -122.4194, 'Picked up from sender', TIMESTAMPADD(HOUR, -18, NOW()), TIMESTAMPADD(HOUR, -18, NOW()))
ON CONFLICT DO NOTHING;

-- Insert Delay Alerts
INSERT INTO delay_alerts (id, shipment_id, company_id, reason, resolved, detected_at, resolved_at, created_at) VALUES
  ('e1b2c3d4-0001-4000-8000-000000000001', 'c1b2c3d4-0003-4000-8000-000000000003', 'a1b2c3d4-0002-4000-8000-000000000002', 'Weather delay - snowstorm in Boise area causing road closures', false, TIMESTAMPADD(DAY, -1, NOW()), NULL, TIMESTAMPADD(DAY, -1, NOW()))
ON CONFLICT DO NOTHING;
