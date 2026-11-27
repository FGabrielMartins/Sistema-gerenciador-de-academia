package br.academia.model;

import java.util.ArrayList;
import java.util.List;

public class Instrutor extends Usuario {

    private static List<Instrutor> instrutores = new ArrayList<>();
    
    private String especialidade;
    private boolean ehGerente;

    //construtor
    public Instrutor(String nome, String cpf, String login, String senha, String especialidade, boolean ehGerente){
        super(nome, cpf, login, senha); //essas informações vem do Usuario.java
        this.especialidade = especialidade;
        this.ehGerente = ehGerente;

    }

    public String getEspecialidade(){
        return especialidade;
    }

    public void setEspecialidade(String especialidade){
        this.especialidade = especialidade;
    }

    public boolean getEhGerente(){
        return ehGerente;
    }

    public void setEhGerente(boolean ehGerente){
        this.ehGerente = ehGerente;
    }

    public void verInstrutor(){
        verUsuario(); //nome, cpf, login, senha
        System.out.println("Especialidade: " + especialidade);
        System.out.println("Gerente: " + (ehGerente ? "Sim" : "Não"));
    }

    public static List<Instrutor> listarInstrutores(){
        return new ArrayList<>(instrutores);
    }

    public static Instrutor criarInstrutor(String nome, String cpf, String login, String senha, String especialidade, boolean ehGerente){
        Instrutor novo = new Instrutor(nome, cpf, login, senha, especialidade, ehGerente);
        
        instrutores.add(novo);
        registrar(novo); //também na lista geral do usuario
        return novo;
    }

    public static void editarInstrutor(Instrutor instrutor, String nome, String cpf, String login, String senha, boolean ativo, String especialidade, boolean ehGerente){

        if(instrutor == null){
            System.out.println("Instrutor invalido");
            return;
        }

        instrutor.setNome(nome);
        instrutor.setCpf(cpf);
        instrutor.setLogin(login);
        instrutor.setSenha(senha);
        instrutor.setAtivo(ativo);

        //Campos do instrutor
        instrutor.especialidade = especialidade;
        instrutor.ehGerente = ehGerente;

    }

    public static void excluirInstrutor(Instrutor instrutor){
        if(instrutor == null || !instrutores.contains(instrutor)){
            System.out.println("Instrutor não encontrado");
            return;
        }
        /*
        Pelo diagrama todo aluno tem 1 instrutor (1..1),
        então não deixa excluir quem ainda tem alunos vinculados.
        */
        int vinculados = Aluno.listarAlunosVinculados(instrutor).size();
        if(vinculados > 0){
            System.out.println("Não é possivel excluir " + instrutor.getNome() + ": Ainda tem " + vinculados + " aluno(s) vinculados");
            return;
        }

        instrutores.remove(instrutor);
        remover(instrutor); // sai da lista geral do usuario
        System.out.println("Instrutor " + instrutor.getNome() + "excluido");
    
    }

}
