package br.com.aroeira.fila.senhas;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Gera o token secreto do link de acompanhamento (128 bits) e o código curto de 4 caracteres
 * impresso no papel. O alfabeto do código curto não tem letras e números que se confundem (0/O, 1/I, 5/S…).
 */
public final class GeradorDeCodigos {

    static final String ALFABETO_CODIGO_CURTO = "ACDEFHJKMNPRTUVWXY3479";
    static final int TAMANHO_CODIGO_CURTO = 4;
    private static final int BYTES_DO_TOKEN = 16;

    private final SecureRandom aleatorio;

    public GeradorDeCodigos(SecureRandom aleatorio) {
        this.aleatorio = aleatorio;
    }

    public String token() {
        byte[] bytes = new byte[BYTES_DO_TOKEN];
        aleatorio.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public String codigoCurto() {
        StringBuilder codigo = new StringBuilder(TAMANHO_CODIGO_CURTO);
        for (int i = 0; i < TAMANHO_CODIGO_CURTO; i++) {
            codigo.append(ALFABETO_CODIGO_CURTO.charAt(aleatorio.nextInt(ALFABETO_CODIGO_CURTO.length())));
        }
        return codigo.toString();
    }

    /** Normaliza o que a pessoa digitou: tira espaços e hífen e passa para maiúsculas. */
    public static String normalizarCodigoCurto(String digitado) {
        if (digitado == null) {
            return "";
        }
        return digitado.replaceAll("[\\s-]", "").toUpperCase();
    }

    public static boolean codigoCurtoValido(String codigo) {
        if (codigo.length() != TAMANHO_CODIGO_CURTO) {
            return false;
        }
        return codigo.chars().allMatch(c -> ALFABETO_CODIGO_CURTO.indexOf(c) >= 0);
    }

    public static String codigoDaSenha(String serie, int numero) {
        return serie + String.format("%03d", numero);
    }
}
