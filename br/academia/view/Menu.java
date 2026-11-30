package br.academia.view;

import br.academia.model.*;
import java.time.LocalDate;
import java.time.format.*;
import java.util.*;

public class Menu {
    private static final Scanner entrada = new Scanner(System.in, "UTF-8");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static Usuario sessao;
    private static Banco banco;
    private static class FimEntrada extends RuntimeException { private static final long serialVersionUID=1L; }
    public static void main(String[] args) {
        try (Banco db = new Banco(args.length>0?args[0]:"br/academia/util/academia.db")) {
            banco=db; banco.carregar(); banco.popular();
            while(true) {
                titulo("ACADEMIA | Acesso ao sistema");
                System.out.println("1 - Entrar como instrutor\n2 - Entrar como aluno\n0 - Encerrar");
                int perfil=opcao(0,2);
                if(perfil==0) break;
                String login=texto("Login"), senha=senha();
                sessao=null;
                for(Usuario u:Usuario.listarUsuarios())
                    if((perfil==1 && u instanceof Instrutor || perfil==2 && u instanceof Aluno) && u.autenticar(login,senha)) { sessao=u; break; }
                if(sessao==null) { System.out.println("Login ou senha incorretos para o perfil escolhido, ou usuario inativo."); aguardarContinuacao(); continue; }
                painel();
            }
            System.out.println("Sistema encerrado. Dados salvos.");
        } catch(FimEntrada e) { System.out.println("\nEntrada encerrada. Operacoes concluidas ja foram salvas."); }
        catch(ClassNotFoundException e) { System.err.println("Driver SQLite ausente. Execute preparar.ps1 para baixar as dependencias."); System.exit(1); }
        catch(Exception e) { System.err.println("Nao foi possivel abrir ou manter o banco. Verifique o caminho, as permissoes e se outra instancia esta aberta. Detalhe: "+e.getMessage()); System.exit(1); }
    }
    private static void painel() throws Exception {
        while(sessao!=null) {
            titulo("ACADEMIA | "+sessao.getNome()+" | ID "+sessao.getId());
            if (sessao instanceof Aluno) {
                System.out.println("1 - Meus dados\n2 - Meus pagamentos\n0 - Sair da conta");
            } else if (ehGerente()) {
                System.out.println("1 - Meu cadastro\n2 - Alunos / matriculas\n3 - Pagamentos\n4 - Instrutores\n5 - Usuarios\n0 - Sair da conta");
            } else {
                System.out.println("1 - Meu cadastro\n2 - Alunos vinculados\n3 - Pagamentos dos alunos vinculados\n0 - Sair da conta");
            }
            int op=opcao(0,sessao instanceof Aluno ? 2 : ehGerente() ? 5 : 3); if(op==0) { sessao=null; return; }
            long id=sessao.getId();
            try {
                switch(op) {
                    case 1: if(sessao instanceof Aluno) ((Aluno)sessao).verAluno(); else ((Instrutor)sessao).verInstrutor(); break;
                    case 2: if(sessao instanceof Aluno) pagamentos(); else alunos(); break;
                    case 3: if(sessao instanceof Aluno) throw new IllegalArgumentException("Opcao invalida."); else pagamentos(); break;
                    case 4: gerente(); instrutores(); break;
                    case 5: gerente(); usuarios(); break;
                    default: break;
                }
                banco.salvar();
                System.out.println("Operacao concluida. Dados salvos.");
                aguardarContinuacao();
            } catch(FimEntrada e) { throw e; }
            catch(IllegalArgumentException | IllegalStateException e) {
                System.out.println("Operacao nao realizada: "+e.getMessage());
                banco.carregar(); sessao=Usuario.buscarPorId(id);
            } catch(java.sql.SQLException e) {
                System.out.println("Nao foi possivel salvar. A operacao foi desfeita. Verifique CPF/login duplicado, vinculos e acesso ao banco.");
                banco.carregar(); sessao=Usuario.buscarPorId(id);
            }
        }
    }
    private static boolean ehGerente() { return sessao instanceof Instrutor && ((Instrutor)sessao).getEhGerente(); }
    private static void gerente() { if(!ehGerente()) throw new IllegalArgumentException("Opcao exclusiva de gerente."); }
    private static void permite(Aluno a) {
        if(ehGerente()) return;
        if(sessao instanceof Aluno && sessao.getId()==a.getId()) return;
        if(sessao instanceof Instrutor && a.getInstrutor().getId()==sessao.getId()) return;
        throw new IllegalArgumentException("Voce nao possui acesso a este aluno.");
    }
    private static void resumo(Usuario u) { System.out.printf("#%-5d %-28s %-12s %s%n",u.getId(),u.getNome(),u.getClass().getSimpleName(),u.getAtivo()?"Ativo":"Inativo"); }
    private static void usuarios() {
        titulo("USUARIOS"); System.out.println("1 - Listar\n2 - Consultar por ID\n3 - Ativar/desativar\n0 - Voltar");
        switch(opcao(0,3)) {
            case 1: for(Usuario u:Usuario.listarUsuarios()) resumo(u); break;
            case 2: Usuario.buscarPorId(id()).verUsuario(); break;
            case 3: Usuario u=Usuario.buscarPorId(id());
                if(u.getId()==sessao.getId()) throw new IllegalArgumentException("Nao desative sua propria conta.");
                u.setAtivo(sim("Usuario deve ficar ativo?")); break;
            default: break;
        }
    }
    private static String[] cadastro() { return new String[]{texto("Nome"),cpf(),texto("Login"),senha()}; }
    private static void instrutores() {
        titulo("INSTRUTORES"); System.out.println("1 - Listar\n2 - Cadastrar\n3 - Editar\n4 - Excluir\n5 - Consultar\n0 - Voltar");
        int op=opcao(0,5); if(op==0) return;
        if(op==1) { for(Instrutor i:Instrutor.listarInstrutores()) resumo(i); return; }
        if(op==2) { String[] c=cadastro(); Instrutor.criarInstrutor(c[0],c[1],c[2],c[3],texto("Especialidade"),sim("E gerente?")); return; }
        Instrutor i=instrutor();
        if(op==5) { i.verInstrutor(); return; }
        if(i.getId()==sessao.getId()) throw new IllegalArgumentException("Use outra conta gerente para editar ou excluir esta conta.");
        if(op==4) { if(sim("Confirma exclusao?")) Instrutor.excluirInstrutor(i); return; }
        String[] c=cadastro(); String especialidade=texto("Especialidade"); boolean ativo=sim("Ativo?"), gerente=sim("E gerente?");
        Instrutor.editarInstrutor(i,c[0],c[1],c[2],c[3],ativo,especialidade,gerente);
    }
    private static Instrutor instrutor() {
        Usuario u=Usuario.buscarPorId(id());
        if(!(u instanceof Instrutor)) throw new IllegalArgumentException("ID informado nao pertence a um instrutor.");
        return (Instrutor)u;
    }
    private static Aluno aluno() {
        Usuario u=Usuario.buscarPorId(id());
        if(!(u instanceof Aluno)) throw new IllegalArgumentException("ID informado nao pertence a um aluno.");
        Aluno a=(Aluno)u; permite(a); return a;
    }
    private static void alunos() {
        titulo("ALUNOS E MATRICULAS");
        if (ehGerente())
            System.out.println("1 - Listar alunos\n2 - Consultar\n3 - Cadastrar\n4 - Editar\n5 - Excluir\n6 - Trocar instrutor\n7 - Renovar matricula\n8 - Check-in\n9 - Inadimplentes\n0 - Voltar");
        else
            System.out.println("1 - Listar alunos vinculados\n2 - Consultar aluno vinculado\n8 - Check-in\n9 - Inadimplentes\n0 - Voltar");
        int op=opcao(0,9); if(op==0) return;
        if (!ehGerente() && op!=1 && op!=2 && op!=8 && op!=9)
            throw new IllegalArgumentException("Opcao invalida.");
        if(op==1 || op==9) {
            int total=0;
            for(Aluno a:op==1?Aluno.listarAlunos():Aluno.listarAlunosInadimplentes()) {
                try { permite(a); resumo(a); total++; } catch(IllegalArgumentException e) {  }
            }
            System.out.println("Total: "+total); return;
        }
        if(op>=3 && op<=7) gerente();
        if(op==3) {
            String[] c=cadastro(); System.out.println("Instrutor responsavel:"); Instrutor i=instrutor();
            if(!i.getAtivo()) throw new IllegalArgumentException("Selecione um instrutor ativo.");
            Aluno.criarAluno(c[0],c[1],c[2],c[3],i,nascimento(),telefone(),email(),valor("Mensalidade")); return;
        }
        Aluno a=aluno();
        switch(op) {
            case 2: a.verAluno(); break;
            case 4:
                String[] c=cadastro(); LocalDate data=nascimento(); String tel=telefone(),mail=email(); double mensal=valor("Mensalidade"); boolean ativo=sim("Ativo?");
                Aluno.editarAluno(a,c[0],c[1],c[2],c[3],ativo,a.getInstrutor(),data,tel,mail); a.setValorMensal(mensal); break;
            case 5: if(sim("Excluir aluno e seus pagamentos?")) Aluno.excluirAluno(a); break;
            case 6: System.out.println("Novo instrutor:"); Instrutor i=instrutor(); if(!i.getAtivo()) throw new IllegalArgumentException("Instrutor inativo."); a.vincularInstrutor(i); break;
            case 7: if(sim("Renovar por um mes sem registrar pagamento?")) a.renovarMatricula(); break;
            case 8: a.realizarCheckIn(); break;
            default: break;
        }
    }
    private static void pagamentos() {
        titulo(ehGerente()?"PAGAMENTOS | ADMINISTRACAO":sessao instanceof Aluno?"MEUS PAGAMENTOS":"PAGAMENTOS | ALUNOS VINCULADOS");
        int max=ehGerente()?7:2;
        if(ehGerente()) System.out.println("1 - Listar\n2 - Atrasados\n3 - Por aluno\n4 - Criar\n5 - Registrar recebimento\n6 - Editar\n7 - Excluir\n0 - Voltar");
        else System.out.println("1 - Meus pagamentos / pagamentos vinculados\n2 - Atrasados\n0 - Voltar");
        int op=opcao(0,max); if(op==0) return;
        Pagamento.verificaPagamentosAtrasados();
        if(op<=3) {
            List<Pagamento> lista=op==1?Pagamento.listarPagamentos():op==2?Pagamento.listarPagamentosAtrasados():Pagamento.listarPagamentosPorAluno(aluno()); int total=0;
            for(Pagamento p:lista) {
                try { permite(p.getAluno()); System.out.printf("#%d | Aluno #%d %s | R$ %.2f | %s | %s%n",p.getId(),p.getAluno().getId(),p.getAluno().getNome(),p.getValor(),p.getDataVencimento(),p.getStatus()); total++; }
                catch(IllegalArgumentException e) {  }
            }
            System.out.println("Total: "+total); return;
        }
        gerente();
        if(op==4) { Aluno a=aluno(); Pagamento.criarPagamento(a,valor("Valor"),data("Vencimento")); return; }
        System.out.println("Identificacao do pagamento:"); Pagamento p=Pagamento.buscarPorId(id());
        if(op==5) { if(sim("Confirmar recebimento e renovar matricula?")) p.registrarPagamento(); }
        if(op==6) {
            double valor=valor("Valor"); LocalDate venc=data("Vencimento");
            Pagamento.editarPagamento(p,valor,venc,p.getDataPagamento(),p.getStatus());
        }
        if(op==7 && sim("Confirma exclusao? A matricula nao sera alterada.")) Pagamento.excluirPagamento(p);
    }
    private static void titulo(String s) {
        limparTela();
        System.out.println("\n============================================================\n"+s+"\n============================================================");
    }
    private static void limparTela() {
        if (System.console() == null) return;
        try {
            if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win"))
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            else System.out.print("\033[H\033[2J");
        } catch (Exception e) {
            System.out.print("\033[H\033[2J");
            System.out.flush();
        }
    }
    private static void aguardarContinuacao() {
        if (System.console() == null) return;
        System.out.println("\nPressione Enter para voltar ao menu...");
        System.console().readLine();
    }
    private static String linha(String rotulo) {
        if (System.console() != null) {
            String valor = System.console().readLine("%s: ", rotulo);
            if (valor == null) throw new FimEntrada();
            return valor.trim();
        }
        System.out.print(rotulo+": "); if(!entrada.hasNextLine()) throw new FimEntrada(); return entrada.nextLine().trim();
    }
    private static String texto(String rotulo) {
        while(true) { String v=linha(rotulo); if(!v.isEmpty() && v.length()<=150 && v.chars().noneMatch(Character::isISOControl)) return v; System.out.println("Informe entre 1 e 150 caracteres, sem caracteres de controle."); }
    }
    private static String senha() {
        while(true) {
            String v;
            if(System.console()!=null) { char[] chars=System.console().readPassword("Senha (minimo 8 caracteres): "); if(chars==null) throw new FimEntrada(); v=new String(chars); Arrays.fill(chars,' '); }
            else v=texto("Senha (minimo 8 caracteres; visivel neste terminal)");
            v=v.trim();
            if(v.length()>=8 && v.length()<=150 && v.chars().noneMatch(Character::isISOControl)) return v;
            System.out.println("A senha deve ter de 8 a 150 caracteres.");
        }
    }
    private static int opcao(int min,int max) {
        while(true) { try { int v=Integer.parseInt(linha("Opcao")); if(v>=min && v<=max) return v; } catch(NumberFormatException e) { }
            System.out.println("Opcao invalida. Digite um numero de "+min+" a "+max+"."); }
    }
    private static long id() {
        while(true) { try { long v=Long.parseLong(linha("ID")); if(v>0) return v; } catch(NumberFormatException e) { }
            System.out.println("ID deve ser um numero inteiro positivo."); }
    }
    private static boolean sim(String pergunta) {
        while(true) { String v=linha(pergunta+" [s/n]"); if(v.equalsIgnoreCase("s")) return true; if(v.equalsIgnoreCase("n")) return false; System.out.println("Digite s ou n."); }
    }
    private static double valor(String rotulo) {
        while(true) { String v=linha(rotulo+" (ex.: 99,90)");
            if(v.matches("[0-9]{1,7}([.,][0-9]{1,2})?")) { double n=Double.parseDouble(v.replace(',','.')); if(n>0) return n; }
            System.out.println("Informe valor positivo, ate 9999999,99 e com no maximo duas casas decimais."); }
    }
    private static LocalDate data(String rotulo) {
        while(true) { try { LocalDate d=LocalDate.parse(linha(rotulo+" (dd/mm/aaaa)"),DATA); if(d.getYear()>=1900 && d.getYear()<=2200) return d; } catch(DateTimeParseException e) { }
            System.out.println("Data invalida. Use dd/mm/aaaa, entre 1900 e 2200."); }
    }
    private static LocalDate nascimento() {
        while(true) { LocalDate d=data("Nascimento"); if(!d.isAfter(LocalDate.now())) return d; System.out.println("Nascimento nao pode estar no futuro."); }
    }
    private static String cpf() {
        while(true) { String v=texto("CPF (11 digitos)"); if(v.matches("[0-9]{11}|[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2}")) { String cpf=v.replaceAll("[^0-9]",""); if(Usuario.cpfValido(cpf)) return cpf; } System.out.println("CPF invalido. Confira formato e digitos verificadores."); }
    }
    private static String telefone() {
        while(true) { String v=texto("Telefone com DDD"); if(v.matches("[0-9 ()+-]+")) { String n=v.replaceAll("[^0-9]",""); if(n.length()==10 || n.length()==11) return n; } System.out.println("Informe DDD e numero (10 ou 11 digitos)."); }
    }
    private static String email() {
        while(true) { String v=texto("E-mail"); if(v.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) return v; System.out.println("E-mail invalido. Exemplo: nome@example.com"); }
    }
}
