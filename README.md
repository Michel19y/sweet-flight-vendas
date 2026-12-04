# Sweet Flight – Controle de Vendas de Passagens Aéreas

3ª Avaliação – Situação de Aprendizagem · Programação Orientada a Objetos · IFSC Lages · 2026/2

Protótipo em Java (menu de console, dados em memória) para o atendente cadastrar voos e
passageiros, registrar, consultar e cancelar vendas e ver o resumo de cada voo.

## Integrantes (Grupo 1)

- Felipe de Liz Moraes
- Giovana Silva de Souza
- João Pedro Santolin Salomon
- Michel Augusto Gabiatti
- Otávio Rodrigo Pereira Brignoni

## Ambiente

- **JDK:** 18 (o código usa `switch` com `->`, então precisa do JDK 14 ou mais novo)
- **IDE:** Apache NetBeans 12.6, projeto Maven
- **Classe de entrada:** `br.com.sweetflight.Main`

## Como compilar e executar

**No NetBeans:** File > Open Project > selecione a pasta `sweet-flight-vendas` > Run Project (F6).
O menu aparece na janela Output, onde também se digitam as opções.

**No terminal, sem Maven** (na pasta do projeto):

```
javac -encoding UTF-8 -d target/classes src/main/java/br/com/sweetflight/*.java
java -cp target/classes br.com.sweetflight.Main
```

**No terminal, com Maven:**

```
mvn package
java -cp target/classes br.com.sweetflight.Main
```

## Estrutura

| Classe | Responsabilidade |
|---|---|
| `Main` | Inicia o programa: cria o `SistemaVendas` e o `Menu`. |
| `Menu` | Entradas e saídas do console. Não contém regras de negócio. |
| `SistemaVendas` | Regras de negócio: cadastros, venda, consulta, cancelamento. Guarda voos, passageiros e vendas em coleções. |
| `Voo` | Dados do voo e a lista das suas vendas. Calcula assentos ocupados, disponíveis e total confirmado. |
| `Passageiro` | Código e nome do passageiro. |
| `Venda` | Liga voo e passageiro, guarda o código, o valor cobrado e a situação. |
| `SituacaoVenda` | `CONFIRMADA` ou `CANCELADA`. |
| `OperacaoRecusadaException` | Leva ao menu o motivo de uma operação recusada. |

Pontos para a apresentação:

- **Verificação de vagas:** `SistemaVendas.verificarVenda` chama `Voo.temVaga()` e
  `Voo.possuiVendaConfirmadaPara(...)`.
- **Ligação da venda ao voo e ao passageiro:** `SistemaVendas.registrarVenda` cria a `Venda`
  com o voo e o passageiro e chama `voo.adicionarVenda(venda)`.
- **Liberação da vaga no cancelamento:** `Venda.cancelar()` muda a situação para `CANCELADA`.
  Como `Voo.getAssentosOcupados()` e `getTotalVendasConfirmadas()` contam só vendas confirmadas,
  a vaga volta e o valor sai do total. A venda continua no histórico.
- **Encapsulamento:** os atributos são privados; `Voo.getVendas()` devolve uma lista somente
  leitura e `adicionarVenda` não é público, então só o `SistemaVendas` (depois de validar as
  regras) consegue incluir uma venda no voo. Ocupação e total são calculados, nunca digitados.
- **Valores em dinheiro:** `BigDecimal` com 2 casas decimais (precisão de centavos).

## Dados usados na demonstração (caso SF101)

| Item | Dados |
|---|---|
| Voo | Código `SF101`, origem `Lages`, destino `Florianópolis`, partida `15/12/2026 08:00`, capacidade `1`, tarifa `250,00` |
| Passageiro 1 | Código `P1`, nome `Ana Souza` |
| Passageiro 2 | Código `P2`, nome `Bruno Lima` |

Roteiro no menu:

1. Opção 1: cadastrar o voo SF101. Opção 2: cadastrar Ana (P1) e Bruno (P2).
2. Opção 3: vender SF101 para P1 e confirmar o pagamento com `S`. É gerada a venda `V0001`.
   Opção 7 (SF101): 0 vagas disponíveis e total R$ 250,00.
3. Opção 3: vender SF101 para P2. O sistema recusa porque o voo está lotado.
   Opção 4 (SF101) e opção 5 (P1): aparece a venda V0001 confirmada.
4. Opção 6: cancelar `V0001`. Opção 7 (SF101): 1 vaga disponível e total R$ 0,00.
   Opção 4: V0001 aparece como cancelada.
5. Opção 6 de novo com `V0001`: o sistema recusa porque a venda já está cancelada.
   Opção 7: o voo continua com 1 vaga.
6. Opção 0: encerrar.
