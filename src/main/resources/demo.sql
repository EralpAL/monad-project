INSERT INTO hasta_dca ("id", "name", "surname", "tc") VALUES
('H1', 'İpek', 'Örnek', '00000000001'),
('H2', 'Deniz', 'Demo', '00000000002'),
('H3', 'Ege', 'Örnek', '00000000003');

INSERT INTO personal (id, first_name, last_name, identity_number) VALUES
('P1', 'Ada', 'Demo', '00000000011'),
('P2', 'Can', 'Örnek', '00000000012');

INSERT INTO hastapersoneleralp (id, hasta_id, personel_id)
VALUES (NEXT VALUE FOR hastapersoneleralp_seq, 'H1', 'P1');
