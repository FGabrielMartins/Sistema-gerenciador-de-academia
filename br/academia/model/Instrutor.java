package br.academia.model;

import java.util.ArrayList;
import java.util.List;

public class Instrutor extends Usuario {

    private static List<Instrutor> instrutores = new ArrayList<>();
    
    private String especialidade;
    private boolean ehGerente;
    public Instrutor(String nome, String cpf, String login, String senha, String especialidade, boolean ehGerente){
        super(nome, cpf, login, senha);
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
        verUsuario();
        System.out.println("Especialidade: " + especialidade);
        System.out.println("Gerente: " + (ehGerente ? "Sim" : "Não"));
    }

    public static List<Instrutor> listarInstrutores(){
        return new ArrayList<>(instrutores);
    }

    public static Instrutor criarInstrutor(String nome, String cpf, String login, String senha, String especialidade, boolean ehGerente){
        Instrutor novo = new Instrutor(nome, cpf, login, senha, especialidade, ehGerente);
        
        registrar(novo);
        instrutores.add(novo);
        return novo;
    }

    public static void editarInstrutor(Instrutor instrutor, String nome, String cpf, String login, String senha, boolean ativo, String especialidade, boolean ehGerente){

        if(instrutor == null){
            System.out.println("Instrutor invalido");
            return;
        }

        validarUnicidade(instrutor, cpf.replaceAll("[^0-9]", ""), login.trim());
        instrutor.setNome(nome);
        instrutor.setCpf(cpf);
        instrutor.setLogin(login);
        instrutor.setSenha(senha);
        instrutor.setAtivo(ativo);
        instrutor.especialidade = especialidade;
        instrutor.ehGerente = ehGerente;

    }

    public static void excluirInstrutor(Instrutor instrutor){
        if(instrutor == null || !instrutores.contains(instrutor)){
            throw new IllegalArgumentException("Instrutor nao encontrado.");
        }
        
        int vinculados = Aluno.listarAlunosVinculados(instrutor).size();
        if(vinculados > 0){
            throw new IllegalArgumentException("Instrutor possui " + vinculados + " aluno(s) vinculados. Transfira-os antes de excluir.");
        }

        instrutores.remove(instrutor);
        remover(instrutor);
        System.out.println("Instrutor " + instrutor.getNome() + "excluido");
    
    }

    static void limpar() { instrutores.clear(); }
}
