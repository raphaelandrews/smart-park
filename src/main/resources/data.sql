-- Smart Park — carga inicial de dados para o H2 local (arquivo em ./data).

-- Tipos de vaga -------------------------------------------------------------
INSERT INTO TipoVaga (nome, descricao, exigeCredencial, ativo, dataCadastro)
SELECT 'Comum', 'Vagas regulares descobertas', FALSE, TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM TipoVaga WHERE nome = 'Comum');

INSERT INTO TipoVaga (nome, descricao, exigeCredencial, ativo, dataCadastro)
SELECT 'Coberta', 'Vagas cobertas', FALSE, TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM TipoVaga WHERE nome = 'Coberta');

INSERT INTO TipoVaga (nome, descricao, exigeCredencial, ativo, dataCadastro)
SELECT 'Moto', 'Vagas exclusivas para motocicletas', FALSE, TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM TipoVaga WHERE nome = 'Moto');

INSERT INTO TipoVaga (nome, descricao, exigeCredencial, ativo, dataCadastro)
SELECT 'Preferencial', 'Vagas preferenciais', TRUE, TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM TipoVaga WHERE nome = 'Preferencial');

INSERT INTO TipoVaga (nome, descricao, exigeCredencial, ativo, dataCadastro)
SELECT 'Idoso', 'Vagas reservadas para idosos', TRUE, TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM TipoVaga WHERE nome = 'Idoso');

-- Vagas ---------------------------------------------------------------------
INSERT INTO Vaga (codigo, bloqueada, ativo, dataCadastro, tipoVagaID)
SELECT 'A1', FALSE, TRUE, CURRENT_TIMESTAMP, tipoVagaID
  FROM TipoVaga
 WHERE nome = 'Comum'
   AND NOT EXISTS (SELECT 1 FROM Vaga WHERE codigo = 'A1');

INSERT INTO Vaga (codigo, bloqueada, ativo, dataCadastro, tipoVagaID)
SELECT 'A2', FALSE, TRUE, CURRENT_TIMESTAMP, tipoVagaID
  FROM TipoVaga
 WHERE nome = 'Comum'
   AND NOT EXISTS (SELECT 1 FROM Vaga WHERE codigo = 'A2');

INSERT INTO Vaga (codigo, bloqueada, ativo, dataCadastro, tipoVagaID)
SELECT 'A3', FALSE, TRUE, CURRENT_TIMESTAMP, tipoVagaID
  FROM TipoVaga
 WHERE nome = 'Comum'
   AND NOT EXISTS (SELECT 1 FROM Vaga WHERE codigo = 'A3');

INSERT INTO Vaga (codigo, bloqueada, ativo, dataCadastro, tipoVagaID)
SELECT 'B1', FALSE, TRUE, CURRENT_TIMESTAMP, tipoVagaID
  FROM TipoVaga
 WHERE nome = 'Coberta'
   AND NOT EXISTS (SELECT 1 FROM Vaga WHERE codigo = 'B1');

INSERT INTO Vaga (codigo, bloqueada, ativo, dataCadastro, tipoVagaID)
SELECT 'B2', FALSE, TRUE, CURRENT_TIMESTAMP, tipoVagaID
  FROM TipoVaga
 WHERE nome = 'Coberta'
   AND NOT EXISTS (SELECT 1 FROM Vaga WHERE codigo = 'B2');

INSERT INTO Vaga (codigo, bloqueada, ativo, dataCadastro, tipoVagaID)
SELECT 'M1', FALSE, TRUE, CURRENT_TIMESTAMP, tipoVagaID
  FROM TipoVaga
 WHERE nome = 'Moto'
   AND NOT EXISTS (SELECT 1 FROM Vaga WHERE codigo = 'M1');

INSERT INTO Vaga (codigo, bloqueada, ativo, dataCadastro, tipoVagaID)
SELECT 'M2', FALSE, TRUE, CURRENT_TIMESTAMP, tipoVagaID
  FROM TipoVaga
 WHERE nome = 'Moto'
   AND NOT EXISTS (SELECT 1 FROM Vaga WHERE codigo = 'M2');

INSERT INTO Vaga (codigo, bloqueada, ativo, dataCadastro, tipoVagaID)
SELECT 'P1', FALSE, TRUE, CURRENT_TIMESTAMP, tipoVagaID
  FROM TipoVaga
 WHERE nome = 'Preferencial'
   AND NOT EXISTS (SELECT 1 FROM Vaga WHERE codigo = 'P1');

INSERT INTO Vaga (codigo, bloqueada, ativo, dataCadastro, tipoVagaID)
SELECT 'P2', FALSE, TRUE, CURRENT_TIMESTAMP, tipoVagaID
  FROM TipoVaga
 WHERE nome = 'Preferencial'
   AND NOT EXISTS (SELECT 1 FROM Vaga WHERE codigo = 'P2');

INSERT INTO Vaga (codigo, bloqueada, ativo, dataCadastro, tipoVagaID)
SELECT 'I1', FALSE, TRUE, CURRENT_TIMESTAMP, tipoVagaID
  FROM TipoVaga
 WHERE nome = 'Idoso'
   AND NOT EXISTS (SELECT 1 FROM Vaga WHERE codigo = 'I1');

-- Tarifas -------------------------------------------------------------------
INSERT INTO Tarifa (descricao, valorPrimeiraHora, valorHoraAdicional, toleranciaMinutos, tipoVeiculo, ativo, dataCadastro)
SELECT 'Padrão', 10.00, 5.00, 15, NULL, TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Tarifa WHERE descricao = 'Padrão');

INSERT INTO Tarifa (descricao, valorPrimeiraHora, valorHoraAdicional, toleranciaMinutos, tipoVeiculo, ativo, dataCadastro)
SELECT 'Carro', 10.00, 5.00, 15, 'CARRO', TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Tarifa WHERE descricao = 'Carro');

INSERT INTO Tarifa (descricao, valorPrimeiraHora, valorHoraAdicional, toleranciaMinutos, tipoVeiculo, ativo, dataCadastro)
SELECT 'Moto', 6.00, 3.00, 10, 'MOTO', TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Tarifa WHERE descricao = 'Moto');

INSERT INTO Tarifa (descricao, valorPrimeiraHora, valorHoraAdicional, toleranciaMinutos, tipoVeiculo, ativo, dataCadastro)
SELECT 'Caminhão', 18.00, 9.00, 30, 'CAMINHAO', TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Tarifa WHERE descricao = 'Caminhão');

INSERT INTO Tarifa (descricao, valorPrimeiraHora, valorHoraAdicional, toleranciaMinutos, tipoVeiculo, ativo, dataCadastro)
SELECT 'Ônibus', 25.00, 12.00, 30, 'ONIBUS', TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Tarifa WHERE descricao = 'Ônibus');

-- Veículos ------------------------------------------------------------------
INSERT INTO Veiculo (placa, modelo, cor, tipo, ativo, dataCadastro)
SELECT 'ABC1D23', 'HB20', 'Prata', 'CARRO', TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Veiculo WHERE placa = 'ABC1D23');

INSERT INTO Veiculo (placa, modelo, cor, tipo, ativo, dataCadastro)
SELECT 'CIV1C23', 'Civic', 'Prata', 'CARRO', TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Veiculo WHERE placa = 'CIV1C23');

INSERT INTO Veiculo (placa, modelo, cor, tipo, ativo, dataCadastro)
SELECT 'CIV1D23', 'CIVIC Touring', 'Preto', 'CARRO', TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Veiculo WHERE placa = 'CIV1D23');

INSERT INTO Veiculo (placa, modelo, cor, tipo, ativo, dataCadastro)
SELECT 'MOT1A23', 'CG 160', 'Vermelha', 'MOTO', TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Veiculo WHERE placa = 'MOT1A23');

INSERT INTO Veiculo (placa, modelo, cor, tipo, ativo, dataCadastro)
SELECT 'TRK1A23', 'Delivery', 'Branco', 'CAMINHAO', TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Veiculo WHERE placa = 'TRK1A23');

INSERT INTO Veiculo (placa, modelo, cor, tipo, ativo, dataCadastro)
SELECT 'BUS1A23', 'Urbano', 'Azul', 'ONIBUS', TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Veiculo WHERE placa = 'BUS1A23');
