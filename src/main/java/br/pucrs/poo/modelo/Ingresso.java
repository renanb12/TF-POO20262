package br.pucrs.poo.modelo;

import br.pucrs.poo.contrato.Modalidade;
import br.pucrs.poo.contrato.RegraNegocioException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Classe base de todos os ingressos. Cada subclasse define o seu preco. */
public abstract class Ingresso {
    private final String id;
    private final Evento evento;
    private final String participanteNome;
    private final String participanteCpf;

    protected Ingresso(String id, Evento evento, String participanteNome, String participanteCpf) {
        this.id = Validacao.obrigatorio(id, "o identificador do ingresso");
        this.evento = evento;
        this.participanteNome = Validacao.obrigatorio(participanteNome, "o nome do participante");
        this.participanteCpf = Validacao.obrigatorio(participanteCpf, "o CPF do participante");
        if (!this.participanteCpf.matches("\\d{11}")) {
            throw new RegraNegocioException("O CPF deve ter 11 dígitos: " + this.participanteCpf);
        }
    }

    public abstract BigDecimal calcularPreco();

    public abstract boolean permiteEntradaAntecipada();

    public abstract Modalidade getModalidade();

    /** Somente a meia-entrada tem justificativa. */
    public String getJustificativa() {
        return "";
    }

    /** Aplica um percentual sobre o preco-base, arredondando para centavos. */
    protected BigDecimal percentualDoPrecoBase(int percentual) {
        return evento.getPrecoBase()
                .multiply(BigDecimal.valueOf(percentual))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public String getId() { return id; }
    public Evento getEvento() { return evento; }
    public String getParticipanteNome() { return participanteNome; }
    public String getParticipanteCpf() { return participanteCpf; }
}
