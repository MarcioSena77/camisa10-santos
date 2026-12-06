package com.camisa10.santos;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class SenhaUtil {

    private static final String PREFIXO_PBKDF2 = "pbkdf2$";
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACOES = 65536;
    private static final int TAMANHO_CHAVE_BITS = 256;
    private static final int TAMANHO_SALT_BYTES = 16;

    private SenhaUtil() {
    }

    public static String gerarHash(String senhaPlana) {
        byte[] salt = new byte[TAMANHO_SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        byte[] hash = derivar(senhaPlana.toCharArray(), salt);
        return PREFIXO_PBKDF2
                + Base64.getEncoder().encodeToString(salt)
                + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verificar(String senhaPlana, String senhaArmazenada) {
        if (senhaPlana == null || senhaArmazenada == null || senhaArmazenada.isBlank()) {
            return false;
        }
        if (senhaArmazenada.startsWith(PREFIXO_PBKDF2)) {
            String[] partes = senhaArmazenada.split("\\$");
            if (partes.length != 3) {
                return false;
            }
            try {
                byte[] salt = Base64.getDecoder().decode(partes[1]);
                byte[] hashEsperado = Base64.getDecoder().decode(partes[2]);
                byte[] hashCalculado = derivar(senhaPlana.toCharArray(), salt);
                return MessageDigest.isEqual(hashEsperado, hashCalculado);
            } catch (IllegalArgumentException ex) {
                return false;
            }
        }
        return MessageDigest.isEqual(
                senhaPlana.getBytes(StandardCharsets.UTF_8),
                senhaArmazenada.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static byte[] derivar(char[] senha, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(senha, salt, ITERACOES, TAMANHO_CHAVE_BITS);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITMO);
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException ex) {
            throw new IllegalStateException("Erro ao gerar hash de senha", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
