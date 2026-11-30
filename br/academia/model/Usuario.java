package br.academia.model;

import java.util.ArrayList;
import java.util.List;

public abstract class Usuario {

    static long proximoId = 1;
    private long id;
    private static List<Usuario> usuarios = new ArrayList<>();

    private String nome;
    private String cpf;
    private String login;
    private String senha;
    private boolean ativo;
    public Usuario(String nome, String  cpf,String login, String senha){
        this.nome = obrigatorio(nome, "Nome");
        this.cpf = obrigatorio(cpf, "CPF").replaceAll("[^0-9]", "");
        if (!cpfValido(this.cpf)) throw new IllegalArgumentException("CPF invalido. Confira os 11 digitos e os verificadores.");
        this.login = obrigatorio(login, "Login");
        this.senha = Senhas.hash(obrigatorio(senha, "Senha"));
        this.ativo = true;
        this.id = proximoId++;
    }

    public String getNome(){
        return nome;
    }

    public void setNome(String nome){
        this.nome = obrigatorio(nome, "Nome");
    }

    public String getCpf(){
        return cpf;
    }

    public void setCpf(String cpf){
        String normalizado = obrigatorio(cpf, "CPF").replaceAll("[^0-9]", "");
        if (!cpfValido(normalizado)) throw new IllegalArgumentException("CPF invalido. Confira os 11 digitos e os verificadores.");
        this.cpf = normalizado;
    }

    public String getLogin(){
        return login;
    }

    public void setLogin(String login){
        this.login = obrigatorio(login, "Login");
    }

    public String getSenha(){
        return senha;
    }

    public void setSenha(String senha){
        this.senha = Senhas.hash(obrigatorio(senha, "Senha"));
    }

    public boolean getAtivo(){
        return ativo;
    }

    public void setAtivo(boolean ativo){
        this.ativo = ativo;
    }

    public void verUsuario(){
        System.out.println("ID: " + id);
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

        return this.ativo && this.login.equals(login) && Senhas.confere(senha, this.senha);

    }

    public static List <Usuario> listarUsuarios(){
        return new ArrayList<>(usuarios);
    }

    public static Usuario criarUsuario(String nome, String cpf, String login, String senha) {
        throw new UnsupportedOperationException("Cadastre um Aluno ou Instrutor: Usuario e abstrata.");
    }
    protected static void registrar(Usuario usuario){
        validarUnicidade(usuario, usuario.cpf, usuario.login);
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
        validarUnicidade(usuario, cpf.replaceAll("[^0-9]", ""), login.trim());
        usuario.setNome(nome);
        usuario.setCpf(cpf);
        usuario.setLogin(login);
        usuario.setSenha(senha);
        usuario.setAtivo(ativo);
    }

    public long getId() { return id; }
    void restaurar(long id, String hash) { this.id = id; this.senha = hash; proximoId = Math.max(proximoId, id + 1); }
    static void limpar() { usuarios.clear(); }
    public static Usuario buscarPorId(long id) {
        for (Usuario u : usuarios) if (u.id == id) return u;
        throw new IllegalArgumentException("Usuario nao encontrado: " + id);
    }
    static String obrigatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) throw new IllegalArgumentException(campo + " obrigatorio.");
        if (valor.trim().length() > 150 || valor.chars().anyMatch(Character::isISOControl))
            throw new IllegalArgumentException(campo + " deve ter ate 150 caracteres e nao pode conter caracteres de controle.");
        return valor.trim();
    }
    static void validarUnicidade(Usuario alvo, String cpf, String login) {
        for (Usuario u : usuarios) if (u != alvo && (u.cpf.equals(cpf) || u.login.equalsIgnoreCase(login)))
            throw new IllegalArgumentException("CPF ou login ja cadastrado.");
    }
    public static boolean cpfValido(String cpf) {
        if (cpf == null || !cpf.matches("[0-9]{11}") || cpf.matches("([0-9])\\1{10}")) return false;
        return cpf.equals(completarCpf(cpf.substring(0,9)));
    }
    static String completarCpf(String base) {
        String resultado=base;
        for(int tamanho=9;tamanho<=10;tamanho++) {
            int soma=0;
            for(int i=0;i<tamanho;i++) soma+=(resultado.charAt(i)-'0')*(tamanho+1-i);
            int digito=11-soma%11; resultado+=digito>=10?0:digito;
        }
        return resultado;
    }
}
