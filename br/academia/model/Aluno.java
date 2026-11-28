package br.academia.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Aluno extends Usuario{
    
    private static List<Aluno> alunos = new ArrayList<>();

    private LocalDate dataNascimento;
    private String telefone;
    private String email;
    private LocalDate dataInicioMatricula;
    private LocalDate dataFimMatricula;
    private double valorMensal;
    private boolean matriculaAtiva;
    private Instrutor instrutor;
    public Aluno(String nome, String cpf, String login, String senha,
        Instrutor instrutor,
        LocalDate dataNascimento, String telefone, String email, double valorMensal){

            super(nome, cpf, login, senha);

            if (instrutor == null) throw new IllegalArgumentException("Instrutor obrigatorio.");
        this.instrutor = instrutor;
            if (dataNascimento == null || dataNascimento.isAfter(LocalDate.now())) throw new IllegalArgumentException("Nascimento invalido.");
        this.dataNascimento = dataNascimento;
            this.telefone = telefone;
            this.email = email;
            if (!Double.isFinite(valorMensal) || valorMensal <= 0) throw new IllegalArgumentException("Mensalidade deve ser positiva.");
        this.valorMensal = valorMensal;
            this.dataInicioMatricula = LocalDate.now();
            this.dataFimMatricula = LocalDate.now().plusMonths(1);
            this.matriculaAtiva = true;
        
    }

    public LocalDate getDataNascimento(){
        return dataNascimento;
    }

    public void setData(LocalDate dataNascimento){
        if (dataNascimento == null || dataNascimento.isAfter(LocalDate.now())) throw new IllegalArgumentException("Nascimento invalido.");
        this.dataNascimento = dataNascimento;
    }

    public String getTelefone(){
        return telefone;
    }

    public void setTelefone(String telefone){
        this.telefone = telefone;
    }

    public String getEmail(){
        return email;
    }

    public void SetEmail(String email){
        this.email = email;
    }

    public LocalDate getDataInicioMatricula(){
        return dataInicioMatricula;
    }

    public LocalDate getDataFimMatricula(){
        return dataFimMatricula;
    }

    public double getValorMensal(){
        return valorMensal;
    }

    public void setValorMensal(double valorMensal){
        if (!Double.isFinite(valorMensal) || valorMensal <= 0) throw new IllegalArgumentException("Mensalidade deve ser positiva.");
        this.valorMensal = valorMensal;
    }

    public boolean getMatriculaAtiva(){
        return matriculaAtiva;
    }

    public void verAluno(){
        verUsuario();
        System.out.println("Nascimento: " + dataNascimento);
        System.out.println("Telefone: " + telefone);
        System.out.println("E-mail" + email);
        System.out.println("Valor mensal R$: " + valorMensal);
        System.out.println("Matricula: " + dataInicioMatricula + "Até" + dataFimMatricula + (estaVigente() ? "(vigente)" : " (vencida)"));
        System.out.println("Instrutor: " + (instrutor != null ? instrutor.getNome() : "Nenhum"));
    }

    public void vincularInstrutor(Instrutor instrutor){
        if (instrutor == null) throw new IllegalArgumentException("Instrutor obrigatorio.");
        this.instrutor = instrutor;
    }

    public void renovarMatricula(){
        if(estaVigente()){
            this.dataFimMatricula = this.dataFimMatricula.plusMonths(1);
        } else{
            this.dataInicioMatricula = LocalDate.now();
            this.dataFimMatricula = LocalDate.now().plusMonths(1);
        }
        this.matriculaAtiva = true;
    }

    public boolean estaVigente(){
        return matriculaAtiva && !LocalDate.now().isAfter(dataFimMatricula);
    }

    public boolean realizarCheckIn(){
        if (getAtivo() && estaVigente()){
            System.out.println("Check-in liberado para " + getNome());
            return true;
        }
        System.out.println("Check-in negado para " + getNome());
        return false;
    }

    public static Aluno criarAluno(String nome, String cpf, String login, String senha,
        Instrutor instrutor, LocalDate dataNascimento, String telefone, String email, double valorMensal){
            Aluno novo = new Aluno(nome, cpf, login, senha, instrutor, dataNascimento, telefone, email, valorMensal);
            registrar(novo);
            alunos.add(novo);
            return novo;
    }

    public static void editarAluno(Aluno aluno, String nome, String cpf, String login, String senha, boolean ativo,
        Instrutor instrutor, LocalDate dataNascimento, String telefone, String email){
            if(aluno == null){
                System.out.println("Aluno invalido");
                return;
            }
            validarUnicidade(aluno, cpf.replaceAll("[^0-9]", ""), login.trim());
        aluno.setNome(nome);
            aluno.setCpf(cpf);
            aluno.setLogin(login);
            aluno.setSenha(senha);
            aluno.setAtivo(ativo);
            aluno.vincularInstrutor(instrutor);
            aluno.setData(dataNascimento);
            aluno.telefone = telefone;
            aluno.email = email;
    }

    public static List<Aluno> listarAlunos(){
        return new ArrayList<>(alunos);
    }

    public static void excluirAluno(Aluno aluno){
        if (alunos.remove(aluno)) {
            remover(aluno);
            for (Pagamento p : Pagamento.listarPagamentosPorAluno(aluno)) {
                Pagamento.excluirPagamento(p);
                }
            System.out.println("Aluno " + aluno.getNome() + " excluido");
        }
    }

    public static List<Aluno> listarAlunosVinculados(Instrutor instrutor){
        List<Aluno> resultado = new ArrayList<>();
        for(Aluno a : alunos){
            if (a.instrutor == instrutor){
                resultado.add(a);
            }
        }
        return resultado;
    }

    public static List<Aluno> listarAlunosInadimplentes(){
        List<Aluno> resultado = new ArrayList<>();
        for (Pagamento p : Pagamento.listarPagamentosAtrasados()) {
            if (!resultado.contains(p.getAluno())) {
                resultado.add(p.getAluno());
            }
        }
        return resultado;
}

    static void limpar() { alunos.clear(); }
    public Instrutor getInstrutor() { return instrutor; }
    public void setEmail(String email) { SetEmail(email); }
    public void setDataNascimento(LocalDate data) { setData(data); }
    void restaurarMatricula(LocalDate inicio, LocalDate fim, boolean ativa) {
        dataInicioMatricula = inicio; dataFimMatricula = fim; matriculaAtiva = ativa;
    }
}
