package br.pucrs.poo.contrato;

/** Lancada pelo backend quando uma regra e violada. A tela mostra a mensagem. */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
