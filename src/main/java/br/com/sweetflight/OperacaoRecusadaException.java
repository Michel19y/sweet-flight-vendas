package br.com.sweetflight;

/**
 * Lançada quando uma regra de negócio impede a operação. A mensagem explica
 * o motivo da recusa para o atendente.
 */
public class OperacaoRecusadaException extends Exception {

    public OperacaoRecusadaException(String motivo) {
        super(motivo);
    }
}
