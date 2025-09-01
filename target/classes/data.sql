-- Empresas com horários de funcionamento diferentes
INSERT INTO empresa (nome, cnpj, telefone, endereco, cidade, estado, cep, hora_abertura, hora_fechamento, intervalo_minutos, tipo_negocio) VALUES 
('Barbearia Silva', '12.345.678/0001-90', '11999998888', 'Rua das Flores, 123', 'São Paulo', 'SP', '01234-567', '08:00:00', '18:00:00', 30, 'BARBEARIA'),
('Quadra Esportiva Central', '98.765.432/0001-10', '11988887777', 'Av. dos Esportes, 456', 'São Paulo', 'SP', '04567-890', '06:00:00', '22:00:00', 60, 'QUADRA'),
('Oficina Mecânica Santos', '11.222.333/0001-44', '11977776666', 'Rua das Máquinas, 789', 'São Paulo', 'SP', '07890-123', '07:00:00', '19:00:00', 30, 'BARBEARIA');

-- Usuários (senha: 123456 para todos)
INSERT INTO usuarios (nome, email, senha, tipo_usuario, empresa_id) VALUES 
('Admin Silva', 'admin@barbearia.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'ADMIN', 1),
('Admin Central', 'admin@quadra.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'ADMIN', 2),
('Admin Santos', 'admin@oficina.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'ADMIN', 3);

-- Clientes
INSERT INTO cliente (nome, telefone, email, empresa_id) VALUES 
('João da Silva', '11999998888', 'joao@gmail.com', 1),
('Maria Oliveira', '11988887777', 'maria@gmail.com', 1),
('Pedro Santos', '11977776666', 'pedro@gmail.com', 2),
('Ana Costa', '11966665555', 'ana@gmail.com', 2),
('Carlos Ferreira', '11955554444', 'carlos@gmail.com', 2),
('Lucia Mendes', '11944443333', 'lucia@gmail.com', 2);

-- Profissionais
INSERT INTO profissional (nome, descricao, ativo, especialidade, empresa_id) VALUES 
('Carlos Souza', 'Barbeiro experiente com 10 anos de experiência', true, 'BARBEIRO', 1),
('Fernanda Lima', 'Cabeleireira especializada em cortes modernos', true, 'CABELEIREIRO', 1),
('Juliana Pereira', 'Manicure e pedicure profissional', true, 'MANICURE', 3);

-- Recursos (Quadras)
INSERT INTO recurso (nome, tipo_quadra, descricao, ativo, empresa_id) VALUES 
('Quadra 1 - Futebol Society', 'FUTEBOL_SOCIETY', 'Quadra oficial de futebol society com grama sintética profissional', true, 2),
('Quadra 2 - Futebol Society', 'FUTEBOL_SOCIETY', 'Quadra oficial de futebol society com grama sintética profissional', true, 2),
('Quadra 3 - Futebol Society', 'FUTEBOL_SOCIETY', 'Quadra oficial de futebol society com grama sintética profissional', true, 2);

-- Serviços
INSERT INTO servico (nome, duracao_em_minutos, preco, empresa_id) VALUES
('Corte de Cabelo', 30, 40.00, 1),
('Barba', 20, 25.00, 1),
('Corte + Barba', 45, 60.00, 1),
('Aluguel de Quadra', 60, 80.00, 2),
('Manutenção de Motor', 120, 200.00, 3),
('Troca de Óleo', 30, 80.00, 3);

-- Agendamentos para Barbearia (usando profissionais)
INSERT INTO agendamento (cliente_id, profissional_id, servico_id, empresa_id, data, hora, status) VALUES
(1, 1, 1, 1, CURRENT_DATE, '09:00:00', 'AGENDADO'),
(2, 2, 2, 1, CURRENT_DATE, '10:30:00', 'AGENDADO'),
(1, 1, 3, 1, CURRENT_DATE, '10:00:00', 'AGENDADO'),
(2, 2, 1, 1, CURRENT_DATE, '15:00:00', 'AGENDADO');

-- Agendamentos para Quadras (usando recursos)
INSERT INTO agendamento (cliente_id, recurso_id, servico_id, empresa_id, data, hora, status) VALUES
(3, 1, 4, 2, CURRENT_DATE, '14:00:00', 'AGENDADO'),
(4, 2, 4, 2, CURRENT_DATE, '16:00:00', 'AGENDADO'),
(3, 3, 4, 2, CURRENT_DATE, '18:00:00', 'AGENDADO'),
(5, 1, 4, 2, CURRENT_DATE, '20:00:00', 'AGENDADO'),
(6, 2, 4, 2, CURRENT_DATE, '21:00:00', 'AGENDADO');
