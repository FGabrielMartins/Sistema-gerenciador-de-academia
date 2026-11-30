package br.academia.model;
import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
final class Senhas {
    static String hash(String senha) {
        byte[] salt = new byte[16]; new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(derivar(senha, salt));
    }
    private static byte[] derivar(String senha, byte[] salt) {
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(new PBEKeySpec(senha.toCharArray(), salt, 60000, 256)).getEncoded(); }
        catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
    }
    static boolean confere(String senha, String hash) {
        if (senha == null || hash == null) return false;
        String[] partes = hash.split(":", -1);
        if (partes.length != 2) return false;
        try {
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] chave = Base64.getDecoder().decode(partes[1]);
            if (salt.length != 16 || chave.length != 32) return false;
            return MessageDigest.isEqual(derivar(senha, salt), chave);
        } catch (IllegalArgumentException e) { return false; }
    }
}
