package br.pucrs.poo.contrato;

import java.math.BigDecimal;

public record IngressoDTO(String id, Modalidade modalidade, String participanteNome,
                          String participanteCpf, String justificativa,
                          BigDecimal preco, boolean entradaAntecipada) { }
