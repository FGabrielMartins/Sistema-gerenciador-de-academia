package br.academia.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Pagamento {

    private static List<Pagamento> pagamentos = new ArrayList<>();
    
    private double valor;
    private LocalDate dataVencimento;
    private LocalDate dataPagamento; // fica null até o pagamento ser registrado
    private StatusPagamento status;

    /*
    Associação do diagrama: cada Pagamento é de 1 Aluno (1..1);
    um Aluno pode ter vários Pagamentos (0..*)
    */
    private Aluno aluno;

    //Construtor
    public Pagamento(Aluno aluno, double valor, LocalDate dataVencimento){
        this.aluno = aluno;
        this.valor = valor;
        this.dataVencimento = dataVencimento;
        this.dataPagamento = null;
        this.status = StatusPagamento.PENDENTE; // todo pagamento novo começa pendente
    }

    public Aluno getAluno(){
        return aluno;
    }

    public double getValor(){
        return valor;
    }

    public void setValor(double valor){
        this.valor = valor;
    }

    public LocalDate getDataVencimento(){
        return dataVencimento;
    }

    public void setDataVencimento(LocalDate dataVencimento){
        this.dataVencimento = dataVencimento;
    }

    public LocalDate getDataPagamento(){
        return dataPagamento;
    }

    public void setStatus(StatusPagamento status){
        this.status = status;
    }

    public void verPagamento(){
    System.out.println("Aluno: " + aluno.getNome());
    System.out.println("Valor: R$ " + valor);
    System.out.println("Vencimento: " + dataVencimento);
    System.out.println("Pago em: " + (dataPagamento != null ? dataPagamento : "-"));
    System.out.println("Status: " + status);
    }

    public void registrarPagamento() {
        if (status == StatusPagamento.PAGO) {
            System.out.println("Pagamento ja estava registrado");
            return;
        }
        this.dataPagamento = LocalDate.now();
        this.status = StatusPagamento.PAGO;
        aluno.renovarMatricula(); // pagou a mensalidade, matrícula ganha mais 1 mês
        System.out.println("Pagamento de " + aluno.getNome() + " registrado");
    }

    public static void verificaPagamentosAtrasados() {
        LocalDate hoje = LocalDate.now();
        for (Pagamento p : pagamentos) {
            // só quem está PENDENTE pode virar ATRASADO (PAGO não muda)
            if (p.status == StatusPagamento.PENDENTE && p.dataVencimento.isBefore(hoje)) {
                p.status = StatusPagamento.ATRASADO;
            }
        }
    }

    public static Pagamento criarPagamento(Aluno aluno, double valor, LocalDate dataVencimento) {
        if (aluno == null) {
            System.out.println("Aluno invalido");
            return null;
        }
        Pagamento novo = new Pagamento(aluno, valor, dataVencimento);
        pagamentos.add(novo);
        return novo;
    }

    public static void editarPagamento(Pagamento pagamento, double valor, LocalDate dataVencimento,
        LocalDate dataPagamento, StatusPagamento status) {
        if (pagamento == null) {
            System.out.println("Pagamento invalido");
            return;
        }
        pagamento.valor = valor;
        pagamento.dataVencimento = dataVencimento;
        pagamento.dataPagamento = dataPagamento;
        pagamento.status = status;
    }

    public static void excluirPagamento(Pagamento pagamento) {
        if (pagamentos.remove(pagamento)) {
            System.out.println("Pagamento excluido");
        } else {
            System.out.println("Pagamento nao encontrado");
        }
    }

    public static List<Pagamento> listarPagamentos() {
        return new ArrayList<>(pagamentos);
    }

    public static List<Pagamento> listarPagamentosAtrasados() {
        verificaPagamentosAtrasados(); // atualiza os status antes de filtrar
        List<Pagamento> resultado = new ArrayList<>();
        for (Pagamento p : pagamentos) {
            if (p.status == StatusPagamento.ATRASADO) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    public static List<Pagamento> listarPagamentosPorAluno(Aluno aluno) {
        List<Pagamento> resultado = new ArrayList<>();
        for (Pagamento p : pagamentos) {
            if (p.aluno == aluno) {
                resultado.add(p);
            }
        }
        return resultado;
    }

}
