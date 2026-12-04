package br.com.sweetflight;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Entrada e saída no console. Lê os dados do atendente, chama o
 * SistemaVendas e mostra o resultado ou o motivo da recusa.
 */
public class Menu {

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);
    private static final NumberFormat MOEDA =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private final SistemaVendas sistema;
    private final Scanner entrada;

    public Menu(SistemaVendas sistema, Scanner entrada) {
        this.sistema = sistema;
        this.entrada = entrada;
    }

    public void executar() {
        boolean continuar = true;
        while (continuar) {
            mostrarOpcoes();
            String opcao = lerTexto("Opção: ");
            if (opcao == null) {
                break; // fim da entrada
            }
            try {
                switch (opcao) {
                    case "1" -> cadastrarVoo();
                    case "2" -> cadastrarPassageiro();
                    case "3" -> registrarVenda();
                    case "4" -> consultarPorVoo();
                    case "5" -> consultarPorPassageiro();
                    case "6" -> cancelarVenda();
                    case "7" -> exibirResumo();
                    case "0" -> continuar = false;
                    default -> System.out.println("Opção inválida.");
                }
            } catch (OperacaoRecusadaException e) {
                System.out.println("Operação recusada: " + e.getMessage());
            }
        }
        System.out.println("Programa encerrado.");
    }

    private void mostrarOpcoes() {
        System.out.println();
        System.out.println("===== SWEET FLIGHT - VENDAS DE PASSAGENS =====");
        System.out.println("1 - Cadastrar voo");
        System.out.println("2 - Cadastrar passageiro");
        System.out.println("3 - Registrar venda");
        System.out.println("4 - Consultar vendas por voo");
        System.out.println("5 - Consultar vendas por passageiro");
        System.out.println("6 - Cancelar venda");
        System.out.println("7 - Exibir resumo por voo");
        System.out.println("0 - Encerrar");
    }

    private void cadastrarVoo() throws OperacaoRecusadaException {
        String codigo = lerTexto("Código do voo: ");
        String origem = lerTexto("Origem: ");
        String destino = lerTexto("Destino: ");
        LocalDateTime partida = lerDataHora("Partida (dd/mm/aaaa hh:mm): ");
        int capacidade = lerInteiro("Capacidade de assentos: ");
        BigDecimal tarifa = lerValor("Tarifa (R$): ");
        Voo voo = sistema.cadastrarVoo(codigo, origem, destino, partida, capacidade, tarifa);
        System.out.println("Voo " + voo.getCodigo() + " cadastrado.");
    }

    private void cadastrarPassageiro() throws OperacaoRecusadaException {
        String codigo = lerTexto("Código do passageiro: ");
        String nome = lerTexto("Nome completo: ");
        Passageiro passageiro = sistema.cadastrarPassageiro(codigo, nome);
        System.out.println("Passageiro " + passageiro + " cadastrado.");
    }

    private void registrarVenda() throws OperacaoRecusadaException {
        String codigoVoo = lerTexto("Código do voo: ");
        String codigoPassageiro = lerTexto("Código do passageiro: ");
        Voo voo = sistema.verificarVenda(codigoVoo, codigoPassageiro);

        System.out.println("Valor da passagem: " + MOEDA.format(voo.getTarifa()));
        String resposta = lerTexto("Confirmar pagamento? (S/N): ");
        if (resposta == null || !resposta.equalsIgnoreCase("S")) {
            System.out.println("Pagamento não confirmado. Venda não registrada.");
            return;
        }
        Venda venda = sistema.registrarVenda(codigoVoo, codigoPassageiro);
        System.out.println("Venda " + venda.getCodigo() + " confirmada. Valor: "
                + MOEDA.format(venda.getValor()));
    }

    private void consultarPorVoo() throws OperacaoRecusadaException {
        List<Venda> vendas = sistema.consultarVendasPorVoo(lerTexto("Código do voo: "));
        imprimirVendas(vendas);
    }

    private void consultarPorPassageiro() throws OperacaoRecusadaException {
        List<Venda> vendas = sistema.consultarVendasPorPassageiro(lerTexto("Código do passageiro: "));
        imprimirVendas(vendas);
    }

    private void cancelarVenda() throws OperacaoRecusadaException {
        Venda venda = sistema.cancelarVenda(lerTexto("Código da venda: "));
        System.out.println("Venda " + venda.getCodigo() + " cancelada. Vaga liberada no voo "
                + venda.getVoo().getCodigo() + ".");
    }

    private void exibirResumo() throws OperacaoRecusadaException {
        Voo voo = sistema.buscarVoo(lerTexto("Código do voo: "));
        System.out.println("Voo " + voo.getCodigo() + " | " + voo.getOrigem() + " -> "
                + voo.getDestino() + " | " + voo.getPartida().format(FORMATO_DATA));
        System.out.println("Capacidade:            " + voo.getCapacidade());
        System.out.println("Assentos ocupados:     " + voo.getAssentosOcupados());
        System.out.println("Assentos disponíveis:  " + voo.getAssentosDisponiveis());
        System.out.println("Total confirmado:      " + MOEDA.format(voo.getTotalVendasConfirmadas()));
    }

    private void imprimirVendas(List<Venda> vendas) {
        if (vendas.isEmpty()) {
            System.out.println("Nenhuma venda encontrada.");
            return;
        }
        System.out.printf("%-7s %-7s %-25s %-14s %s%n", "Venda", "Voo", "Passageiro", "Valor", "Situação");
        for (Venda venda : vendas) {
            System.out.printf("%-7s %-7s %-25s %-14s %s%n",
                    venda.getCodigo(),
                    venda.getVoo().getCodigo(),
                    venda.getPassageiro().getNome(),
                    MOEDA.format(venda.getValor()),
                    venda.getSituacao().getDescricao());
        }
    }

    // ---------- leitura de dados ----------

    /**
     * Mostra a pergunta em uma linha própria (println): a janela Output do
     * NetBeans só exibe o texto quando a linha termina.
     */
    private String lerTexto(String rotulo) {
        System.out.println(rotulo.trim());
        if (!entrada.hasNextLine()) {
            return null;
        }
        return entrada.nextLine().trim();
    }

    private int lerInteiro(String rotulo) throws OperacaoRecusadaException {
        String texto = lerTexto(rotulo);
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException | NullPointerException e) {
            throw new OperacaoRecusadaException("A capacidade deve ser um número inteiro positivo.");
        }
    }

    /** Aceita "250", "250,00", "250.00" e "1.250,00". */
    private BigDecimal lerValor(String rotulo) throws OperacaoRecusadaException {
        String texto = lerTexto(rotulo);
        try {
            String normalizado = texto.replace("R$", "").trim();
            if (normalizado.contains(",")) {
                normalizado = normalizado.replace(".", "").replace(",", ".");
            }
            return new BigDecimal(normalizado);
        } catch (NumberFormatException | NullPointerException e) {
            throw new OperacaoRecusadaException("A tarifa deve ser um valor numérico positivo.");
        }
    }

    private LocalDateTime lerDataHora(String rotulo) throws OperacaoRecusadaException {
        String texto = lerTexto(rotulo);
        try {
            return LocalDateTime.parse(texto, FORMATO_DATA);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new OperacaoRecusadaException("Data e hora inválidas. Use o formato dd/mm/aaaa hh:mm.");
        }
    }
}
