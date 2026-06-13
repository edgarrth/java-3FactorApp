INSERT INTO payments (id, external_id, debtor_account, creditor_account, amount, currency, status, description, risk_score, created_at, updated_at)
VALUES
('11111111-1111-1111-1111-111111111111', 'seed-pay-001', '001-000111', '001-000222', 150.00, 'PEN', 'APPROVED', 'Pago seed aprobado', 20, now(), now()),
('22222222-2222-2222-2222-222222222222', 'seed-pay-002', '001-000333', '001-000444', 7500.00, 'USD', 'REJECTED', 'Pago seed rechazado por riesgo', 80, now(), now())
ON CONFLICT (external_id) DO NOTHING;
