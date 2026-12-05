CREATE TABLE IF NOT EXISTS members (id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL, email VARCHAR(254) NOT NULL UNIQUE);
CREATE TABLE IF NOT EXISTS payments (id BIGINT AUTO_INCREMENT PRIMARY KEY, member_id BIGINT NOT NULL, amount DECIMAL(12,2) NOT NULL, reference VARCHAR(255) NOT NULL UNIQUE, INDEX idx_payments_member (member_id));
CREATE TABLE IF NOT EXISTS orders (id BIGINT AUTO_INCREMENT PRIMARY KEY, member_id BIGINT NOT NULL, product VARCHAR(255) NOT NULL, quantity INT NOT NULL);
CREATE TABLE IF NOT EXISTS notifications (id BIGINT AUTO_INCREMENT PRIMARY KEY, channel VARCHAR(40) NOT NULL, recipient VARCHAR(254) NOT NULL, message VARCHAR(500) NOT NULL);
INSERT IGNORE INTO members (id, name, email) VALUES (1, 'Demo Member', 'demo.member@example.invalid');
INSERT IGNORE INTO payments (id, member_id, amount, reference) VALUES (1, 1, 25.00, 'DEMO-001');
INSERT IGNORE INTO orders (id, member_id, product, quantity) VALUES (1, 1, 'Lab starter kit', 1);
INSERT IGNORE INTO notifications (id, channel, recipient, message) VALUES (1, 'EMAIL', 'demo.member@example.invalid', 'Welcome to the platform lab');
