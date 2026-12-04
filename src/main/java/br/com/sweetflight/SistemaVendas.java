package br.com.sweetflight;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Regras de negócio do controle de vendas. Não lê nem escreve no console:
 * quando uma operação é recusada, lança OperacaoRecusadaException com o motivo.
 */
public class SistemaVendas {

    private final Map<String, Voo> voos = new LinkedHashMap<>();
    private final Map<String, Passageiro> passageiros = new LinkedHashMap<>();
    private final Map<String, Venda> vendas = new LinkedHashMap<>();
    private int proximoNumeroVenda = 1;

    public Voo cadastrarVoo(String codigo, String origem, String destino,
            LocalDateTime partida, int capacidade, BigDecimal tarifa)
            throws OperacaoRecusadaException {
        String cod = normalizarCodigo(codigo);
        exigirPreenchido(cod, "O código do voo");
        exigirPreenchido(origem, "A origem");
        exigirPreenchido(destino, "O destino");
        if (partida == null) {
            throw new OperacaoRecusadaException("Informe a data e a hora de partida.");
        }
        if (voos.containsKey(cod)) {
            throw new OperacaoRecusadaException("Já existe um voo com o código " + cod + ".");
        }
        if (capacidade <= 0) {
            throw new OperacaoRecusadaException("A capacidade deve ser um número inteiro positivo.");
        }
        if (tarifa == null || tarifa.compareTo(BigDecimal.ZERO) <= 0) {
            throw new OperacaoRecusadaException("A tarifa deve ser positiva.");
        }
        Voo voo = new Voo(cod, origem.trim(), destino.trim(), partida, capacidade,
                tarifa.setScale(2, RoundingMode.HALF_UP));
        voos.put(cod, voo);
        return voo;
    }

    public Passageiro cadastrarPassageiro(String codigo, String nome)
            throws OperacaoRecusadaException {
        String cod = normalizarCodigo(codigo);
        exigirPreenchido(cod, "O código do passageiro");
        exigirPreenchido(nome, "O nome");
        if (passageiros.containsKey(cod)) {
            throw new OperacaoRecusadaException("Já existe um passageiro com o código " + cod + ".");
        }
        Passageiro passageiro = new Passageiro(cod, nome.trim());
        passageiros.put(cod, passageiro);
        return passageiro;
    }

    /**
     * Confere se a venda pode ser feita e devolve o voo, para o menu mostrar
     * o valor antes de simular o pagamento. Não altera nada.
     */
    public Voo verificarVenda(String codigoVoo, String codigoPassageiro)
            throws OperacaoRecusadaException {
        Voo voo = buscarVoo(codigoVoo);
        Passageiro passageiro = buscarPassageiro(codigoPassageiro);
        if (!voo.temVaga()) {
            throw new OperacaoRecusadaException("O voo " + voo.getCodigo()
                    + " está lotado: não há vagas disponíveis.");
        }
        if (voo.possuiVendaConfirmadaPara(passageiro)) {
            throw new OperacaoRecusadaException("O passageiro " + passageiro.getNome()
                    + " já tem uma venda confirmada no voo " + voo.getCodigo() + ".");
        }
        return voo;
    }

    /**
     * Registra a venda depois da confirmação do pagamento. Repete as
     * verificações, liga a venda ao voo e ao passageiro e guarda a tarifa
     * vigente como valor da venda.
     */
    public Venda registrarVenda(String codigoVoo, String codigoPassageiro)
            throws OperacaoRecusadaException {
        Voo voo = verificarVenda(codigoVoo, codigoPassageiro);
        Passageiro passageiro = buscarPassageiro(codigoPassageiro);
        String codigoVenda = String.format("V%04d", proximoNumeroVenda++);
        Venda venda = new Venda(codigoVenda, voo, passageiro, voo.getTarifa());
        voo.adicionarVenda(venda);
        vendas.put(codigoVenda, venda);
        return venda;
    }

    /** Cancela a venda; a vaga é liberada porque ela deixa de estar confirmada. */
    public Venda cancelarVenda(String codigoVenda) throws OperacaoRecusadaException {
        Venda venda = vendas.get(normalizarCodigo(codigoVenda));
        if (venda == null) {
            throw new OperacaoRecusadaException("Venda " + codigoVenda + " não encontrada.");
        }
        venda.cancelar();
        return venda;
    }

    public List<Venda> consultarVendasPorVoo(String codigoVoo) throws OperacaoRecusadaException {
        return buscarVoo(codigoVoo).getVendas();
    }

    public List<Venda> consultarVendasPorPassageiro(String codigoPassageiro)
            throws OperacaoRecusadaException {
        Passageiro passageiro = buscarPassageiro(codigoPassageiro);
        List<Venda> resultado = new ArrayList<>();
        for (Venda venda : vendas.values()) {
            if (venda.getPassageiro() == passageiro) {
                resultado.add(venda);
            }
        }
        return resultado;
    }

    public Voo buscarVoo(String codigo) throws OperacaoRecusadaException {
        Voo voo = voos.get(normalizarCodigo(codigo));
        if (voo == null) {
            throw new OperacaoRecusadaException("Voo " + codigo + " não cadastrado.");
        }
        return voo;
    }

    public Passageiro buscarPassageiro(String codigo) throws OperacaoRecusadaException {
        Passageiro passageiro = passageiros.get(normalizarCodigo(codigo));
        if (passageiro == null) {
            throw new OperacaoRecusadaException("Passageiro " + codigo + " não cadastrado.");
        }
        return passageiro;
    }

    private static String normalizarCodigo(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase();
    }

    private static void exigirPreenchido(String valor, String campo)
            throws OperacaoRecusadaException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new OperacaoRecusadaException(campo + " deve ser preenchido.");
        }
    }
}
