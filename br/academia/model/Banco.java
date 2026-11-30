package br.academia.model;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.time.LocalDate;


public final class Banco implements AutoCloseable {
    private final Connection conexao;
    public Banco(String arquivo) throws Exception {
        Class.forName("org.sqlite.JDBC");
        Path pasta = Paths.get(arquivo).toAbsolutePath().getParent();
        if (pasta != null) Files.createDirectories(pasta);
        conexao = DriverManager.getConnection("jdbc:sqlite:" + arquivo);
        try (Statement s = conexao.createStatement()) {
            s.execute("PRAGMA foreign_keys=ON");
            s.execute("PRAGMA busy_timeout=5000");
            String schema = new String(Files.readAllBytes(Paths.get("br", "academia", "util", "schema.sql")), StandardCharsets.UTF_8);
            for (String comando : schema.split(";")) if (!comando.trim().isEmpty()) s.execute(comando);
        } catch (Exception e) {
            conexao.close();
            throw e;
        }
    }
    private void executar(String sql, Object... valores) throws SQLException {
        try (PreparedStatement s = conexao.prepareStatement(sql)) {
            for (int i=0;i<valores.length;i++) s.setObject(i+1, valores[i] instanceof LocalDate ? valores[i].toString() : valores[i]);
            s.executeUpdate();
        }
    }
    public void salvar() throws SQLException {
        Pagamento.verificaPagamentosAtrasados();
        conexao.setAutoCommit(false);
        try {
            executar("DELETE FROM pagamentos"); executar("DELETE FROM alunos");
            executar("DELETE FROM instrutores"); executar("DELETE FROM usuarios");
            for (Usuario u : Usuario.listarUsuarios())
                executar("INSERT INTO usuarios VALUES (?,?,?,?,?,?)",u.getId(),u.getNome(),u.getCpf(),u.getLogin(),u.getSenha(),u.getAtivo()?1:0);
            for (Instrutor i : Instrutor.listarInstrutores())
                executar("INSERT INTO instrutores VALUES (?,?,?)",i.getId(),i.getEspecialidade(),i.getEhGerente()?1:0);
            for (Aluno a : Aluno.listarAlunos())
                executar("INSERT INTO alunos VALUES (?,?,?,?,?,?,?,?,?)",a.getId(),a.getInstrutor().getId(),a.getDataNascimento(),a.getTelefone(),a.getEmail(),a.getDataInicioMatricula(),a.getDataFimMatricula(),a.getValorMensal(),a.getMatriculaAtiva()?1:0);
            for (Pagamento p : Pagamento.listarPagamentos())
                executar("INSERT INTO pagamentos VALUES (?,?,?,?,?,?)",p.getId(),p.getAluno().getId(),p.getValor(),p.getDataVencimento(),p.getDataPagamento(),p.getStatus().name());
            executar("INSERT OR REPLACE INTO controle VALUES ('usuario_id',?)",Usuario.proximoId);
            executar("INSERT OR REPLACE INTO controle VALUES ('pagamento_id',?)",Pagamento.proximoId);
            conexao.commit();
        } catch (SQLException | RuntimeException e) { conexao.rollback(); throw e; }
        finally { conexao.setAutoCommit(true); }
    }
    public void carregar() throws SQLException {
        Usuario.limpar(); Aluno.limpar(); Instrutor.limpar(); Pagamento.limpar();
        Usuario.proximoId=1; Pagamento.proximoId=1;
        try (Statement s=conexao.createStatement()) {
            try (ResultSet r=s.executeQuery("SELECT * FROM usuarios JOIN instrutores ON id=usuario_id ORDER BY id")) {
                while(r.next()) {
                    Instrutor i=Instrutor.criarInstrutor(r.getString("nome"),r.getString("cpf"),r.getString("login"),"restauracao",r.getString("especialidade"),r.getBoolean("eh_gerente"));
                    i.restaurar(r.getLong("id"),r.getString("senha")); i.setAtivo(r.getBoolean("ativo"));
                }
            }
            try (ResultSet r=s.executeQuery("SELECT * FROM usuarios JOIN alunos ON id=usuario_id ORDER BY id")) {
                while(r.next()) {
                    Aluno a=Aluno.criarAluno(r.getString("nome"),r.getString("cpf"),r.getString("login"),"restauracao",(Instrutor)Usuario.buscarPorId(r.getLong("instrutor_id")),LocalDate.parse(r.getString("nascimento")),r.getString("telefone"),r.getString("email"),r.getDouble("mensalidade"));
                    a.restaurar(r.getLong("id"),r.getString("senha")); a.setAtivo(r.getBoolean("ativo"));
                    a.restaurarMatricula(LocalDate.parse(r.getString("inicio")),LocalDate.parse(r.getString("fim")),r.getBoolean("matricula_ativa"));
                }
            }
            try (ResultSet r=s.executeQuery("SELECT * FROM pagamentos ORDER BY id")) {
                while(r.next()) {
                    Pagamento p=Pagamento.criarPagamento((Aluno)Usuario.buscarPorId(r.getLong("aluno_id")),r.getDouble("valor"),LocalDate.parse(r.getString("vencimento")));
                    String data=r.getString("data_pagamento");
                    p.restaurar(r.getLong("id"),data==null?null:LocalDate.parse(data),StatusPagamento.valueOf(r.getString("status")));
                }
            }
            try (ResultSet r=s.executeQuery("SELECT * FROM controle")) {
                while(r.next()) {
                    if(r.getString("chave").equals("usuario_id")) Usuario.proximoId=Math.max(Usuario.proximoId,r.getLong("valor"));
                    if(r.getString("chave").equals("pagamento_id")) Pagamento.proximoId=Math.max(Pagamento.proximoId,r.getLong("valor"));
                }
            }
        }
        Pagamento.verificaPagamentosAtrasados();
    }
    public void popular() throws SQLException {
        try (Statement s=conexao.createStatement(); ResultSet r=s.executeQuery("SELECT count(*) FROM controle")) {
            if(r.next() && r.getInt(1)>0) return;
        }
        if(!Usuario.listarUsuarios().isEmpty()) return;
        for(int i=1;i<=10;i++) Instrutor.criarInstrutor("Instrutor Exemplo "+i,Usuario.completarCpf(String.format("900%06d",i)),i==1?"admin":"instrutor"+i,"Academia@123",i%2==0?"Pilates":"Musculacao",i==1);
        for(int i=1;i<=100;i++) {
            Aluno a=Aluno.criarAluno("Aluno Exemplo "+i,Usuario.completarCpf(String.format("800%06d",i)),"aluno"+i,"Aluno@123",Instrutor.listarInstrutores().get((i-1)%10),LocalDate.of(1990+i%15,1+i%12,1+i%27),String.format("119%08d",i),"aluno"+i+"@example.com",99.90+i%4*20);
            Pagamento pago=Pagamento.criarPagamento(a,a.getValorMensal(),LocalDate.now().minusMonths(1));
            pago.restaurar(pago.getId(),LocalDate.now().minusMonths(1),StatusPagamento.PAGO);
            Pagamento.criarPagamento(a,a.getValorMensal(),LocalDate.now().plusDays(i%3==0?-10:10));
        }
        salvar();
    }
    public void close() throws SQLException { conexao.close(); }
}
