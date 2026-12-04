package br.com.sweetflight;

import java.math.BigDecimal;

/**
 * Venda de uma passagem: liga um passageiro a um voo e guarda o valor
 * cobrado no momento da confirmação.
 */
public class Venda {

    private final String codigo;
    private final Voo voo;
    private final Passageiro passageiro;
    private final BigDecimal valor;
    private SituacaoVenda situacao;

    public Venda(String codigo, Voo voo, Passageiro passageiro, BigDecimal valor) {
        this.codigo = codigo;
        this.voo = voo;
        this.passageiro = passageiro;
        this.valor = valor;
        this.situacao = SituacaoVenda.CONFIRMADA;
    }

    /**
     * Cancela a venda. Só uma venda confirmada pode ser cancelada; ao mudar a
     * situação, a vaga volta a ficar livre, porque o voo só conta como
     * ocupadas as vendas confirmadas.
     */
    public void cancelar() throws OperacaoRecusadaException {
        if (situacao != SituacaoVenda.CONFIRMADA) {
            throw new OperacaoRecusadaException(
                    "A venda " + codigo + " já está cancelada.");
        }
        situacao = SituacaoVenda.CANCELADA;
    }

    public boolean isConfirmada() {
        return situacao == SituacaoVenda.CONFIRMADA;
    }

    public String getCodigo() {
        return codigo;
    }

    public Voo getVoo() {
        return voo;
    }

    public Passageiro getPassageiro() {
        return passageiro;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public SituacaoVenda getSituacao() {
        return situacao;
    }
}
