package br.pucrs.poo.modelo;

import br.pucrs.poo.contrato.Modalidade;

import java.math.BigDecimal;

/** Preco-base com o desconto configurado no evento. */
public class Promocional extends Ingresso {

    public Promocional(String id, Evento evento, String participanteNome, String participanteCpf) {
        super(id, evento, participanteNome, participanteCpf);
    }

    @Override
    public BigDecimal calcularPreco() {
        return percentualDoPrecoBase(100 - getEvento().getModalidadeEvento().getDescontoPromocionalPercentual());
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        return false;
    }

    @Override
    public Modalidade getModalidade() {
        return Modalidade.PROMOCIONAL;
    }
}
