package br.pucrs.poo.modelo;

import br.pucrs.poo.contrato.Modalidade;

import java.math.BigDecimal;

/** 100% do preco-base. */
public class Inteira extends Ingresso {

    public Inteira(String id, Evento evento, String participanteNome, String participanteCpf) {
        super(id, evento, participanteNome, participanteCpf);
    }

    @Override
    public BigDecimal calcularPreco() {
        return percentualDoPrecoBase(100);
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        return false;
    }

    @Override
    public Modalidade getModalidade() {
        return Modalidade.INTEIRA;
    }
}
