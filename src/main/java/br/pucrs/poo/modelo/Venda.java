package br.pucrs.poo.modelo;

import br.pucrs.poo.contrato.RegraNegocioException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Venda {
    private final String id;
    private final Evento evento;
    private final String comprador;
    private final LocalDateTime dataHora;
    private final List<Ingresso> ingressos = new ArrayList<>();

    public Venda(String id, Evento evento, String comprador, LocalDateTime dataHora) {
        this.id = Validacao.obrigatorio(id, "o identificador da venda").toUpperCase();
        this.comprador = Validacao.obrigatorio(comprador, "o nome do comprador");
        this.evento = evento;
        this.dataHora = dataHora;
    }

    /** O ingresso deve ser do mesmo evento e o CPF nao pode se repetir na venda. */
    public void adicionarIngresso(Ingresso ingresso) {
        if (ingresso.getEvento() != evento) {
            throw new RegraNegocioException("O ingresso é de outro evento.");
        }
        boolean cpfRepetido = ingressos.stream()
                .anyMatch(i -> i.getParticipanteCpf().equals(ingresso.getParticipanteCpf()));
        if (cpfRepetido) {
            throw new RegraNegocioException(
                    "CPF repetido na mesma venda: " + ingresso.getParticipanteCpf());
        }
        ingressos.add(ingresso);
    }

    /** Polimorfismo: cada ingresso calcula o proprio preco. */
    public BigDecimal calcularValorTotal() {
        return ingressos.stream()
                .map(Ingresso::calcularPreco)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getId() { return id; }
    public Evento getEvento() { return evento; }
    public String getComprador() { return comprador; }
    public LocalDateTime getDataHora() { return dataHora; }
    public List<Ingresso> getIngressos() { return List.copyOf(ingressos); }
}
