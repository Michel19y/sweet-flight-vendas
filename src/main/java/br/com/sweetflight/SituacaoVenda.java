package br.com.sweetflight;

/**
 * Situações possíveis de uma venda.
 */
public enum SituacaoVenda {
    CONFIRMADA("Confirmada"),
    CANCELADA("Cancelada");

    private final String descricao;

    SituacaoVenda(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
