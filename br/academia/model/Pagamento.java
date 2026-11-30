package br.academia.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Pagamento {

    static long proximoId = 1;
    private long id;
    private static List<Pagamento> pagamentos = new ArrayList<>();
    
    private double valor;
    private LocalDate dataVencimento;
    private LocalDate dataPagamento;
    private StatusPagamento status;

    
    private Aluno aluno;
    public Pagamento(Aluno aluno, double valor, LocalDate dataVencimento){
        if (aluno == null) throw new IllegalArgumentException("Aluno obrigatorio.");
        this.id = proximoId++;
        this.aluno = aluno;
        if (!Double.isFinite(valor) || valor <= 0) throw new IllegalArgumentException("Valor deve ser positivo.");
        this.valor = valor;
        if (dataVencimento == null) throw new IllegalArgumentException("Vencimento obrigatorio.");
        this.dataVencimento = dataVencimento;
        this.dataPagamento = null;
        this.status = StatusPagamento.PENDENTE;
    }

    public Aluno getAluno(){
        return aluno;
    }

    public double getValor(){
        return valor;
    }

    public void setValor(double valor){
        if (!Double.isFinite(valor) || valor <= 0) throw new IllegalArgumentException("Valor deve ser positivo.");
        this.valor = valor;
    }

    public LocalDate getDataVencimento(){
        return dataVencimento;
    }

    public void setDataVencimento(LocalDate dataVencimento){
        if (dataVencimento == null) throw new IllegalArgumentException("Vencimento obrigatorio.");
        this.dataVencimento = dataVencimento;
    }

    public LocalDate getDataPagamento(){
        return dataPagamento;
    }

    public void setStatus(StatusPagamento status){
        this.status = status;
    }

    public void verPagamento(){
    System.out.println("Pagamento ID: " + id);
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
        aluno.renovarMatricula();
        System.out.println("Pagamento de " + aluno.getNome() + " registrado");
    }

    public static void verificaPagamentosAtrasados() {
        LocalDate hoje = LocalDate.now();
        for (Pagamento p : pagamentos) {
            if (p.status != StatusPagamento.PAGO) p.status = p.dataVencimento.isBefore(hoje) ? StatusPagamento.ATRASADO : StatusPagamento.PENDENTE;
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
        if (status == null || ((status == StatusPagamento.PAGO) != (dataPagamento != null)) || (dataPagamento != null && dataPagamento.isAfter(LocalDate.now())))
            throw new IllegalArgumentException("Status e data de pagamento inconsistentes.");
        boolean renovar = pagamento.status != StatusPagamento.PAGO && status == StatusPagamento.PAGO;
        if (pagamento.status == StatusPagamento.PAGO && status != StatusPagamento.PAGO)
            throw new IllegalArgumentException("Pagamento quitado nao pode voltar a pendente.");
        pagamento.setValor(valor);
        pagamento.setDataVencimento(dataVencimento);
        pagamento.dataPagamento = dataPagamento;
        pagamento.status = status;
        if (renovar) pagamento.aluno.renovarMatricula();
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
        verificaPagamentosAtrasados();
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

    public long getId() { return id; }
    public StatusPagamento getStatus() { return status; }
    static void limpar() { pagamentos.clear(); }
    void restaurar(long id, LocalDate data, StatusPagamento status) {
        this.id = id; this.dataPagamento = data; this.status = status; proximoId = Math.max(proximoId, id + 1);
    }
    public static Pagamento buscarPorId(long id) {
        for (Pagamento p : pagamentos) if (p.id == id) return p;
        throw new IllegalArgumentException("Pagamento nao encontrado.");
    }
}
