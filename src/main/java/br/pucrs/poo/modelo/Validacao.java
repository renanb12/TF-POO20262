package br.pucrs.poo.modelo;

import br.pucrs.poo.contrato.RegraNegocioException;

/** Validacao de campos obrigatorios, usada pelas classes do modelo. */
final class Validacao {
    private Validacao() { }

    static String obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new RegraNegocioException("Informe " + campo + ".");
        }
        return valor.trim();
    }
}
