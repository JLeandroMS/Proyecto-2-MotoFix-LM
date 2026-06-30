INSERT IGNORE INTO roles (id, name, description) VALUES
    (1, 'ADMIN', 'Administrador con acceso total'),
    (2, 'MECHANIC', 'Mecánico o encargado del taller'),
    (3, 'VENDOR', 'Vendedor con acceso a ventas y funciones mecánicas');

-- Usuarios iniciales del sistema.
INSERT IGNORE INTO users (id, full_name, email, password_hash, role_id, active) VALUES
    (1, 'Administrador MotoFix', 'admin@motofix.com', '$2a$10$P/GkLlBxag91YIhTroU/BOcfMULsx5Pd6cY96lm/wcRMbkRJT4JcK', 1, TRUE),
    (2, 'Mecánico MotoFix', 'mecanico@motofix.com', '$2a$10$2Kc3SVGKjRsG/BrfZKqYEuI6DUD1mB0FEJpPrfnvg80qUmDPxWC2u', 2, TRUE),
    (3, 'Vendedor MotoFix', 'vendedor@motofix.com', '$2a$10$2vyIzAyiNiHmF5aF87pbhOu31cCSTYK5uox.Tfu5Y/1/fgwvAhbFC', 3, TRUE);

INSERT IGNORE INTO clients (id, identification, full_name, phone, email, address, active) VALUES
    (1, '1-1111-1111', 'Carlos Méndez', '8888-1111', 'carlos@example.com', 'Golfito, Puntarenas', TRUE),
    (2, '2-2222-2222', 'Andrea Solís', '8888-2222', 'andrea@example.com', 'Río Claro, Puntarenas', TRUE),
    (3, '3-3333-3333', 'Luis Vargas', '8888-3333', 'luis@example.com', 'Ciudad Neily, Puntarenas', TRUE);

INSERT IGNORE INTO motorcycles (id, client_id, plate, brand, model, model_year, color, vin, active) VALUES
    (1, 1, 'M-001111', 'Yamaha', 'YBR 125', 2022, 'Negro', 'VIN-YBR-001', TRUE),
    (2, 2, 'M-002222', 'Honda', 'XR 150', 2021, 'Rojo', 'VIN-XR-002', TRUE),
    (3, 3, 'M-003333', 'Suzuki', 'GN 125', 2020, 'Azul', 'VIN-GN-003', TRUE);

INSERT IGNORE INTO workshop_services (id, name, description, base_price, active) VALUES
    (1, 'Cambio de aceite', 'Cambio de aceite y revisión general de niveles', 12000.00, TRUE),
    (2, 'Revisión de frenos', 'Inspección, limpieza y ajuste del sistema de frenos', 18000.00, TRUE),
    (3, 'Ajuste de cadena', 'Limpieza, lubricación y ajuste de tensión', 8000.00, TRUE),
    (4, 'Diagnóstico eléctrico', 'Revisión de batería, luces y sistema de carga', 25000.00, TRUE);

INSERT IGNORE INTO spare_parts (id, code, name, description, stock, minimum_stock, unit_price, active) VALUES
    (1, 'REP-ACE-10W40', 'Aceite 10W-40', 'Aceite semisintético para motocicleta, 1 litro', 20, 5, 6500.00, TRUE),
    (2, 'REP-FIL-001', 'Filtro de aceite', 'Filtro compatible con motos de baja cilindrada', 15, 4, 4500.00, TRUE),
    (3, 'REP-PAD-001', 'Pastillas de freno delanteras', 'Juego de pastillas de freno', 10, 3, 9500.00, TRUE),
    (4, 'REP-BUJ-001', 'Bujía estándar', 'Bujía de encendido', 18, 5, 3200.00, TRUE);
