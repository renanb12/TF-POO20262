package br.pucrs.poo.modelo;

import br.pucrs.poo.contrato.Modalidade;

import java.math.BigDecimal;

/** 50% do preco-base, com justificativa. */
public class MeiaEntrada extends Ingresso {
    private final String justificativa;

    public MeiaEntrada(String id, Evento evento, String participanteNome, String participanteCpf,
                       String justificativa) {
        super(id, evento, participanteNome, participanteCpf);
        this.justificativa = Validacao.obrigatorio(justificativa, "a justificativa da meia-entrada");
    }

    @Override
    public String getJustificativa() {
        return justificativa;
    }

    @Override
    public BigDecimal calcularPreco() {
        return percentualDoPrecoBase(50);
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        return false;
    }

    @Override
    public Modalidade getModalidade() {
        return Modalidade.MEIA_ENTRADA;
    }
}
