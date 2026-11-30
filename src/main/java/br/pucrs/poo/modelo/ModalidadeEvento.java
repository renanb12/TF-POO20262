package br.pucrs.poo.modelo;

import br.pucrs.poo.contrato.RegraNegocioException;

/** Parametros da modalidade promocional, configurados para cada evento. */
public class ModalidadeEvento {
    private final int descontoPromocionalPercentual;
    private final int limitePromocional;

    public ModalidadeEvento(int descontoPromocionalPercentual, int limitePromocional) {
        if (descontoPromocionalPercentual < 0 || descontoPromocionalPercentual > 100) {
            throw new RegraNegocioException("O desconto promocional deve estar entre 0 e 100.");
        }
        if (limitePromocional < 0) {
            throw new RegraNegocioException("O limite promocional não pode ser negativo.");
        }
        this.descontoPromocionalPercentual = descontoPromocionalPercentual;
        this.limitePromocional = limitePromocional;
    }

    public int getDescontoPromocionalPercentual() {
        return descontoPromocionalPercentual;
    }

    public int getLimitePromocional() {
        return limitePromocional;
    }
}
