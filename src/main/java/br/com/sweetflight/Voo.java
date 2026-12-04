package br.com.sweetflight;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Voo da companhia. Guarda as vendas feitas para ele e calcula a partir
 * delas os assentos ocupados e o total vendido.
 */
public class Voo {

    private final String codigo;
    private final String origem;
    private final String destino;
    private final LocalDateTime partida;
    private final int capacidade;
    private final BigDecimal tarifa;
    private final List<Venda> vendas = new ArrayList<>();

    public Voo(String codigo, String origem, String destino,
            LocalDateTime partida, int capacidade, BigDecimal tarifa) {
        this.codigo = codigo;
        this.origem = origem;
        this.destino = destino;
        this.partida = partida;
        this.capacidade = capacidade;
        this.tarifa = tarifa;
    }

    /** Assentos ocupados = vendas confirmadas deste voo. */
    public int getAssentosOcupados() {
        int ocupados = 0;
        for (Venda venda : vendas) {
            if (venda.isConfirmada()) {
                ocupados++;
            }
        }
        return ocupados;
    }

    public int getAssentosDisponiveis() {
        return capacidade - getAssentosOcupados();
    }

    public boolean temVaga() {
        return getAssentosDisponiveis() > 0;
    }

    /** Soma dos valores das vendas confirmadas (canceladas ficam de fora). */
    public BigDecimal getTotalVendasConfirmadas() {
        BigDecimal total = BigDecimal.ZERO;
        for (Venda venda : vendas) {
            if (venda.isConfirmada()) {
                total = total.add(venda.getValor());
            }
        }
        return total;
    }

    public boolean possuiVendaConfirmadaPara(Passageiro passageiro) {
        for (Venda venda : vendas) {
            if (venda.isConfirmada() && venda.getPassageiro() == passageiro) {
                return true;
            }
        }
        return false;
    }

    /** Usado apenas pelo SistemaVendas, depois de validar as regras. */
    void adicionarVenda(Venda venda) {
        vendas.add(venda);
    }

    /** Lista somente leitura: ninguém de fora altera as vendas do voo. */
    public List<Venda> getVendas() {
        return Collections.unmodifiableList(vendas);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getOrigem() {
        return origem;
    }

    public String getDestino() {
        return destino;
    }

    public LocalDateTime getPartida() {
        return partida;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public BigDecimal getTarifa() {
        return tarifa;
    }
}
