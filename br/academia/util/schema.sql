PRAGMA foreign_keys = ON;
CREATE TABLE IF NOT EXISTS usuarios (
 id INTEGER PRIMARY KEY,
 nome TEXT NOT NULL, cpf TEXT NOT NULL UNIQUE CHECK(length(cpf)=11),
 login TEXT NOT NULL COLLATE NOCASE UNIQUE, senha TEXT NOT NULL,
 ativo INTEGER NOT NULL CHECK(ativo IN (0,1))
);
CREATE TABLE IF NOT EXISTS instrutores (
 usuario_id INTEGER PRIMARY KEY REFERENCES usuarios(id) ON DELETE CASCADE,
 especialidade TEXT NOT NULL, eh_gerente INTEGER NOT NULL CHECK(eh_gerente IN (0,1))
);
CREATE TABLE IF NOT EXISTS alunos (
 usuario_id INTEGER PRIMARY KEY REFERENCES usuarios(id) ON DELETE CASCADE,
 instrutor_id INTEGER NOT NULL REFERENCES instrutores(usuario_id) ON DELETE RESTRICT,
 nascimento TEXT NOT NULL, telefone TEXT NOT NULL, email TEXT NOT NULL,
 inicio TEXT NOT NULL, fim TEXT NOT NULL CHECK(fim >= inicio),
 mensalidade REAL NOT NULL CHECK(mensalidade > 0), matricula_ativa INTEGER NOT NULL CHECK(matricula_ativa IN (0,1))
);
CREATE TABLE IF NOT EXISTS pagamentos (
 id INTEGER PRIMARY KEY, aluno_id INTEGER NOT NULL REFERENCES alunos(usuario_id) ON DELETE CASCADE,
 valor REAL NOT NULL CHECK(valor > 0), vencimento TEXT NOT NULL, data_pagamento TEXT,
 status TEXT NOT NULL CHECK(status IN ('PAGO','PENDENTE','ATRASADO')),
 CHECK((status='PAGO' AND data_pagamento IS NOT NULL) OR (status<>'PAGO' AND data_pagamento IS NULL))
);
CREATE TABLE IF NOT EXISTS controle (chave TEXT PRIMARY KEY, valor INTEGER NOT NULL);
CREATE INDEX IF NOT EXISTS idx_alunos_instrutor ON alunos(instrutor_id);
CREATE INDEX IF NOT EXISTS idx_pagamentos_aluno ON pagamentos(aluno_id);
