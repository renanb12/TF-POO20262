# Sistema de Gestão de Eventos e Ingressos

Trabalho de Programação Orientada a Objetos (Java + Vaadin).

## Como executar

Requisitos: JDK 21 ou superior e Maven 3.9+ (ou o Maven da IDE). Na primeira vez é preciso internet.

    mvn spring-boot:run

Abra http://localhost:8080. Execute a partir da raiz do projeto (os CSV ficam em `dados/`).

- Perfil `mock` (padrão): telas com dados falsos.
- Perfil `real`: usa o backend. `mvn spring-boot:run -Dspring-boot.run.profiles=real`

## Estrutura e responsáveis

| Pasta (em `src/main/java/br/pucrs/poo/`) | Conteúdo | Responsável |
|---|---|---|
| `ui/` | telas Vaadin e mock | Frontend |
| `modelo/` | Evento, Venda, Ingresso e subclasses | Backend |
| `servico/` | GerenciadorEventos (regras e consultas) | Backend |
| `dados/` | leitura e carga dos CSV | Backend |
| `contrato/` | interface `ServicoEventos` e DTOs | **Os dois, combinando antes** |

`pom.xml`, `application.properties`, `Application.java` e este README também são compartilhados.

Regra principal: a `ui/` só importa `contrato/`. O backend nunca importa `ui/`.
Regras de negócio ficam no backend; a tela só mostra a mensagem da `RegraNegocioException`.

## Fluxo no Git

Cada tarefa em uma branch curta, a partir da `main` atualizada:

    git switch main
    git pull
    git switch -c front/lista-eventos     # backend usa back/...
    # ...codar...
    git add -A
    git commit -m "Lista de eventos"
    git push -u origin front/lista-eventos

Depois abra um Pull Request no GitHub e faça o merge. Faça isso com frequência.

## Pendências do frontend

- [ ] Detalhes do evento; futuros e realizados
- [ ] Cadastro de evento
- [ ] Registro de venda com vários ingressos e mensagem de erro
- [ ] Vendas, ingressos e disponibilidade
- [ ] Relatórios (ao menos 4 consultas, incluindo entrada antecipada)

## Decisões de modelagem

- `Ingresso` é abstrata; cada subclasse implementa `calcularPreco()` e `permiteEntradaAntecipada()`.
- Cada ingresso conhece seu evento, por isso `calcularPreco()` não precisa de parâmetros.
- `Evento` tem uma `ModalidadeEvento` com o desconto e o limite promocional.
- Venda tudo ou nada: ela é montada e validada antes de entrar na lista.
- Eventos ficam em um `LinkedHashMap` por id; vendas em um `ArrayList`.
- Valores em `BigDecimal`. Diagrama em `docs/classes.puml`.

## Esclarecimentos de requisitos

Pontos que o enunciado não define. **Confirmar com o professor** e registrar a resposta.

| Dúvida | Adotado por enquanto |
|---|---|
| Quando um evento é "passado"? | Quando data e horário de início já passaram |
| Como arredondar os preços? | 2 casas, `HALF_UP` |
| Arrecadação por modalidade é geral ou por evento? | Geral |
| Empate na modalidade mais vendida? | Retorna uma só (a primeira do enum) |
| Filtro por local é exato ou parcial? | Nome completo, ignorando maiúsculas |
| Dado inválido no CSV? | A aplicação não inicia e mostra o erro |
