package br.academia.model;

import java.util.ArrayList;
import java.util.List;

public abstract class Usuario {

    private static List<Usuario> usuarios = new ArrayList<>();

    private String nome;
    private String cpf;
    private String login;
    private String senha;
    private boolean ativo;

    // Construtor
    public Usuario(String nome, String  cpf,String login, String senha){
        this.nome = nome;
        this.cpf = cpf;
        this.login = login;
        this.senha = senha;
        this.ativo = true;
    }

    public String getNome(){
        return nome;
    }

    public void setNome(String nome){
        this.nome = nome;
    }

    public String getCpf(){
        return cpf;
    }

    public void setCpf(String cpf){
        this.cpf = cpf;
    }

    public String getLogin(){
        return login;
    }

    public void setLogin(String login){
        this.login = login;
    }

    public String getSenha(){
        return senha;
    }

    public void setSenha(String senha){
        this.senha = senha;
    }

    public boolean getAtivo(){
        return ativo;
    }

    public void setAtivo(boolean ativo){
        this.ativo = ativo;
    }

    public void verUsuario(){
        System.out.println("Nome: " + this.nome);
        System.out.println("CPF: " + this.cpf);
        System.out.println("E-Mail: " + this.login);
        System.out.println("Situacao: " + (this.ativo ? "ativo" : "Inativo"));
    }

    public void desativarUsuario(Usuario usuario){

        if(usuario == null){
            System.out.println("Usuario invalido");
            return;
        }

        if(usuario.getAtivo()){  
            usuario.setAtivo(false);
            System.out.println("Usuario " + usuario.getNome() + " desativado");
        } else {
            System.out.println("Usuario " + usuario.getNome() + "já esta inativo");
        }

    }

    public boolean autenticar(String login, String senha){

        return this.ativo && this.login.equals(login) && this.senha.equals(senha);  // o equals compara se o login e senha na memoria é igual o que foi digitado

    }

    public List <Usuario> listarUsuarios(){
        return new ArrayList<>(usuarios); // devolve uma cópia para proteger a lista
    }

    public static Usuario criarUsuario(String nome, String cpf, String login, String senha) {
        // Usuario é abstrata, então não dá para fazer "new Usuario(...)".
        // As chaves {} criam uma subclasse anônima só para satisfazer o diagrama.
        Usuario novo = new Usuario(nome, cpf, login, senha) {};
        usuarios.add(novo);
        return novo;
    }

    // Usados pelas subclasses (Aluno, Instrutor) para entrar e sair da lista geral
    protected static void registrar(Usuario usuario){
        usuarios.add(usuario);
    }

    protected static void remover(Usuario usuario){
        usuarios.remove(usuario);
    }

    public static void editarUsuario(Usuario usuario, String nome, String cpf,
                                     String login, String senha, boolean ativo) {
        if (usuario == null) {
            System.out.println("Usuario invalido.");
            return;
        }
        usuario.setNome(nome);
        usuario.setCpf(cpf);
        usuario.setLogin(login);
        usuario.setSenha(senha);
        usuario.setAtivo(ativo);
    }

}