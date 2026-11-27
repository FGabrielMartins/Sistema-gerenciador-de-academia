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

    //Associação do diagrama: cada aluno tem 1 instrutor (1..1)
    private Instrutor instrutor;

    //construtor
    public Aluno(String nome, String cpf, String login, String senha,
        Instrutor instrutor,
        LocalDate dataNascimento, String telefone, String email, double valorMensal){

            super(nome, cpf, login, senha); // Preenche as informações e se esta ativo o usuario

            this.instrutor = instrutor;
            this.dataNascimento = dataNascimento;
            this.telefone = telefone;
            this.email = email;
            this.valorMensal = valorMensal;

            //Matricula começa hoje e vale 1 mês
            this.dataInicioMatricula = LocalDate.now();
            this.dataFimMatricula = LocalDate.now().plusMonths(1);
            this.matriculaAtiva = true;
        
    }

    public LocalDate getDataNascimento(){
        return dataNascimento;
    }

    public void setData(LocalDate dataNascimento){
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
        this.valorMensal = valorMensal;
    }

    public boolean getMatriculaAtiva(){
        return matriculaAtiva;
    }

    public void verAluno(){
        verUsuario(); //reaproveita o código do usuario nome, cpf, login, senha
        System.out.println("Nascimento: " + dataNascimento);
        System.out.println("Telefone: " + telefone);
        System.out.println("E-mail" + email);
        System.out.println("Valor mensal R$: " + valorMensal);
        System.out.println("Matricula: " + dataInicioMatricula + "Até" + dataFimMatricula + (estaVigente() ? "(vigente)" : " (vencida)"));
        System.out.println("Instrutor: " + (instrutor != null ? instrutor.getNome() : "Nenhum"));
    }

    public void vincularInstrutor(Instrutor instrutor){
        this.instrutor = instrutor;
    }

    public void renovarMatricula(){
        // Se ainda está vigente soma 1 mês no fim, se já venceu, recomeça de hoje
        if(estaVigente()){
            this.dataFimMatricula = this.dataFimMatricula.plusMonths(1);
        } else{
            this.dataInicioMatricula = LocalDate.now();
            this.dataFimMatricula = LocalDate.now().plusMonths(1);
        }
        this.matriculaAtiva = true;
    }

    public boolean estaVigente(){
        // vigente se a matricula esta ativa e hoje não passou da data final de 1 mês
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
            alunos.add(novo);
            registrar(novo);
            return novo;
    }

    public static void editarAluno(Aluno aluno, String nome, String cpf, String login, String senha, boolean ativo,
        Instrutor instrutor, LocalDate dataNascimento, String telefone, String email){
            if(aluno == null){
                System.out.println("Aluno invalido");
                return;
            }

            //Como vem do Usuario usa o setters herdados
            aluno.setNome(nome);
            aluno.setCpf(cpf);
            aluno.setLogin(login);
            aluno.setSenha(senha);
            aluno.setAtivo(ativo);

            //Campos do aluno
            aluno.instrutor = instrutor;
            aluno.dataNascimento = dataNascimento;
            aluno.telefone = telefone;
            aluno.email = email;
    }

    public static List<Aluno> listarAlunos(){
        return new ArrayList<>(alunos);
    }

    public static void excluirAluno(Aluno aluno){
        if (alunos.remove(aluno)) {
            remover(aluno); // sai da lista geral do Usuario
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
            if (!resultado.contains(p.getAluno())) { // evita repetir o mesmo aluno
                resultado.add(p.getAluno());
            }
        }
        return resultado;
}

}
