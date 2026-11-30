# Sistema de Gestão de Eventos e Ingressos

Trabalho de implementação de Programação Orientada a Objetos, em Java com Vaadin.

## Como executar

Requisitos: JDK 21 ou superior, Maven 3.9 ou superior e internet na primeira execução.

Na pasta raiz do projeto:

    mvn jetty:run

Depois, abra http://localhost:8080.

Os dados iniciais são carregados dos arquivos CSV da pasta `dados/`. As alterações ficam somente em memória e são perdidas ao encerrar a aplicação.

## Decisões de modelagem

- **Herança e polimorfismo:** `Ingresso` é abstrata e tem as subclasses `Inteira`, `MeiaEntrada`, `VIP` e `Promocional`. Cada uma implementa `calcularPreco()` e `permiteEntradaAntecipada()`.
- **Relacionamentos:** cada `Venda` pertence a um `Evento` e tem um ou mais ingressos. Cada `Evento` tem uma `ModalidadeEvento`, com o desconto e o limite promocional.
- **Venda como um todo:** a venda é montada e validada antes de ser registrada. Se uma regra falhar, nenhum ingresso é incluído.
- **Coleções:** os eventos ficam em um `LinkedHashMap`, indexados pelo identificador, e as vendas em um `ArrayList`.
- **Consultas:** usam Stream API e expressões lambda.
- **Separação de camadas:** `modelo` (classes do domínio), `servico` (regras e consultas), `dados` (leitura dos CSV), `contrato` (interface e objetos trocados com as telas) e `ui` (telas Vaadin).
- **Instância única:** `GerenciadorEventos` é um singleton, compartilhado por todas as telas.
- **Valores monetários:** usam `BigDecimal`.

O diagrama de classes está em `docs/classes.puml`.

## Esclarecimentos de requisitos

Nenhum esclarecimento registrado até o momento.
