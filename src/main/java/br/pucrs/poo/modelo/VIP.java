package br.pucrs.poo.modelo;

import br.pucrs.poo.contrato.Modalidade;

import java.math.BigDecimal;

/** 150% do preco-base e entrada 60 minutos antes. */
public class VIP extends Ingresso {

    public VIP(String id, Evento evento, String participanteNome, String participanteCpf) {
        super(id, evento, participanteNome, participanteCpf);
    }

    @Override
    public BigDecimal calcularPreco() {
        return percentualDoPrecoBase(150);
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        return true;
    }

    @Override
    public Modalidade getModalidade() {
        return Modalidade.VIP;
    }
}
