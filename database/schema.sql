-- MotoFix LM
-- Crea la base de datos y todas las tablas.
CREATE DATABASE IF NOT EXISTS motofix_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE motofix_db;

CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE,
    description VARCHAR(120) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role_id BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS clients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    identification VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    email VARCHAR(120),
    address VARCHAR(250),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS motorcycles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    client_id BIGINT NOT NULL,
    plate VARCHAR(20) NOT NULL UNIQUE,
    brand VARCHAR(60) NOT NULL,
    model VARCHAR(80) NOT NULL,
    model_year INT,
    color VARCHAR(40),
    vin VARCHAR(60),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_motorcycles_client FOREIGN KEY (client_id) REFERENCES clients(id),
    INDEX idx_motorcycles_client (client_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS workshop_services (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(250),
    base_price DECIMAL(12,2) NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS spare_parts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(250),
    stock INT NOT NULL DEFAULT 0,
    minimum_stock INT NOT NULL DEFAULT 0,
    unit_price DECIMAL(12,2) NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_spare_parts_stock CHECK (stock >= 0),
    CONSTRAINT chk_spare_parts_minimum CHECK (minimum_stock >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS work_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(25) NOT NULL UNIQUE,
    client_id BIGINT NOT NULL,
    motorcycle_id BIGINT NOT NULL,
    mechanic_id BIGINT,
    status VARCHAR(25) NOT NULL,
    entry_date DATE NOT NULL,
    estimated_delivery DATE,
    problem_description VARCHAR(1000) NOT NULL,
    observations VARCHAR(1000),
    labor_cost DECIMAL(12,2) NOT NULL DEFAULT 0,
    services_cost DECIMAL(12,2) NOT NULL DEFAULT 0,
    parts_cost DECIMAL(12,2) NOT NULL DEFAULT 0,
    total_cost DECIMAL(12,2) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_client FOREIGN KEY (client_id) REFERENCES clients(id),
    CONSTRAINT fk_orders_motorcycle FOREIGN KEY (motorcycle_id) REFERENCES motorcycles(id),
    CONSTRAINT fk_orders_mechanic FOREIGN KEY (mechanic_id) REFERENCES users(id),
    CONSTRAINT chk_orders_status CHECK (status IN ('PENDIENTE','EN_PROCESO','FINALIZADA','CANCELADA')),
    INDEX idx_orders_status (status),
    INDEX idx_orders_entry_date (entry_date),
    INDEX idx_orders_client (client_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS work_order_services (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    work_order_id BIGINT NOT NULL,
    service_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_order_services_order FOREIGN KEY (work_order_id) REFERENCES work_orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_order_services_service FOREIGN KEY (service_id) REFERENCES workshop_services(id),
    CONSTRAINT uq_order_service UNIQUE (work_order_id, service_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS work_order_parts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    work_order_id BIGINT NOT NULL,
    spare_part_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_order_parts_order FOREIGN KEY (work_order_id) REFERENCES work_orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_order_parts_part FOREIGN KEY (spare_part_id) REFERENCES spare_parts(id),
    CONSTRAINT uq_order_part UNIQUE (work_order_id, spare_part_id),
    CONSTRAINT chk_order_parts_quantity CHECK (quantity > 0)
) ENGINE=InnoDB;


CREATE TABLE IF NOT EXISTS work_order_payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_number VARCHAR(30) NOT NULL UNIQUE,
    work_order_id BIGINT NOT NULL UNIQUE,
    received_by BIGINT NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    tax_amount DECIMAL(12,2) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    paid_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    notes VARCHAR(500),
    CONSTRAINT fk_payments_order FOREIGN KEY (work_order_id) REFERENCES work_orders(id),
    CONSTRAINT fk_payments_user FOREIGN KEY (received_by) REFERENCES users(id),
    CONSTRAINT chk_payment_method CHECK (payment_method IN ('CASH','CARD','SINPE','TRANSFER'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS quick_sales (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sale_number VARCHAR(30) NOT NULL UNIQUE,
    seller_id BIGINT NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    tax_amount DECIMAL(12,2) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    buyer_name VARCHAR(120),
    buyer_identification VARCHAR(30),
    buyer_email VARCHAR(120),
    notes VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_quick_sales_seller FOREIGN KEY (seller_id) REFERENCES users(id),
    CONSTRAINT chk_quick_sale_payment_method CHECK (payment_method IN ('CASH','CARD','SINPE','TRANSFER')),
    INDEX idx_quick_sales_created_at (created_at)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS quick_sale_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    quick_sale_id BIGINT NOT NULL,
    spare_part_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_quick_sale_items_sale FOREIGN KEY (quick_sale_id) REFERENCES quick_sales(id) ON DELETE CASCADE,
    CONSTRAINT fk_quick_sale_items_part FOREIGN KEY (spare_part_id) REFERENCES spare_parts(id),
    CONSTRAINT uq_quick_sale_part UNIQUE (quick_sale_id, spare_part_id),
    CONSTRAINT chk_quick_sale_quantity CHECK (quantity > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS electronic_document_sequences (
    document_type VARCHAR(40) PRIMARY KEY,
    next_value BIGINT NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS electronic_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_number VARCHAR(40) NOT NULL UNIQUE,
    document_type VARCHAR(40) NOT NULL,
    source_type VARCHAR(30) NOT NULL,
    source_id BIGINT NOT NULL,
    clave VARCHAR(50) NOT NULL UNIQUE,
    consecutive_number VARCHAR(20) NOT NULL UNIQUE,
    issue_date DATETIME NOT NULL,
    receiver_name VARCHAR(120),
    receiver_identification VARCHAR(30),
    receiver_email VARCHAR(120),
    payment_method VARCHAR(20) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    tax_amount DECIMAL(12,2) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    xml_content LONGTEXT NOT NULL,
    response_message VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_electronic_document_source UNIQUE (source_type, source_id),
    CONSTRAINT chk_electronic_document_type CHECK (document_type IN ('FACTURA_ELECTRONICA','TIQUETE_ELECTRONICO')),
    CONSTRAINT chk_electronic_document_payment_method CHECK (payment_method IN ('CASH','CARD','SINPE','TRANSFER')),
    INDEX idx_electronic_documents_issue_date (issue_date)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS electronic_document_lines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_id BIGINT NOT NULL,
    line_number INT NOT NULL,
    item_code VARCHAR(60) NOT NULL,
    description VARCHAR(250) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    tax_amount DECIMAL(12,2) NOT NULL,
    total_line DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_document_lines_document FOREIGN KEY (document_id) REFERENCES electronic_documents(id) ON DELETE CASCADE,
    CONSTRAINT uq_document_line UNIQUE (document_id, line_number),
    CONSTRAINT chk_document_line_quantity CHECK (quantity > 0)
) ENGINE=InnoDB;
