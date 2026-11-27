package br.academia.view;

import java.time.LocalDate;

import br.academia.model.Aluno;
import br.academia.model.Instrutor;
import br.academia.model.Pagamento;
import br.academia.model.Usuario;

public class Menu {

    public static void main(String[] args) {

        //  Instrutor
        Instrutor gabriel = Instrutor.criarInstrutor("Gabriel", "999.999.999-99", "gabriel@gmail.com", "senha", "Musculacao", true);

        // Alunos (vinculados a gabriel)
        Aluno paulo = Aluno.criarAluno("Paulo", "111.111.111-11", "paulo@gmail.com", "123",
                gabriel, LocalDate.of(2005, 3, 15), "(84) 99999-0000", "paulo@gmail.com", 99.90);

        Aluno verissimo = Aluno.criarAluno("Verissimo", "222.222.222-22", "verissimo@hotmail.com", "456",
                gabriel, LocalDate.of(2003, 7, 1), "(84) 98888-0000", "verrisimo@hotmail.com", 99.90);

        // Pagamentos 
        // paulo: vence daqui a 5 dias (fica PENDENTE) e depois paga
        Pagamento p1 = Pagamento.criarPagamento(paulo, 99.90, LocalDate.now().plusDays(5));
        // verissimo: venceu há 10 dias e não pagou (vira ATRASADO)
        Pagamento.criarPagamento(verissimo, 99.90, LocalDate.now().minusDays(10));

        p1.registrarPagamento();

        System.out.println("\n--- Pagamentos atrasados ---");
        for (Pagamento p : Pagamento.listarPagamentosAtrasados()) {
            p.verPagamento();
        }

        System.out.println("\n--- Alunos inadimplentes ---");
        for (Aluno a : Aluno.listarAlunosInadimplentes()) {
            System.out.println(a.getNome());
        }

        System.out.println("\n--- Pagamentos do Gabriel ---");
        for (Pagamento p : Pagamento.listarPagamentosPorAluno(paulo)) {
            p.verPagamento();
        }

        // ---------- Lista geral (Usuario) agora mostra alunos e instrutores ----------
        System.out.println("\n--- Todos os usuarios ---");
        for (Usuario u : gabriel.listarUsuarios()) {
            System.out.println(u.getNome() + " (" + u.getClass().getSimpleName() + ")");
        }

        // ---------- Exclusões ----------
        System.out.println();
        Aluno.excluirAluno(paulo);
        System.out.println("Pagamentos restantes: " + Pagamento.listarPagamentos().size());
        System.out.println("Usuarios restantes: " + gabriel.listarUsuarios().size());
    }
}
