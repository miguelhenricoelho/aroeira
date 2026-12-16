package br.com.aroeira.fila.filas;

/**
 * IMEDIATA: qualquer guichê chama a fila P antes da N (Lei 10.048/2000, §4º, sem guichê exclusivo).
 * GUICHE_PREFERENCIAL: o guichê preferencial chama a fila P primeiro; os comuns chamam uma senha P
 * a cada X normais quando a fila P passa de Y pessoas.
 */
public enum ModoPrioridade {
    IMEDIATA,
    GUICHE_PREFERENCIAL
}
