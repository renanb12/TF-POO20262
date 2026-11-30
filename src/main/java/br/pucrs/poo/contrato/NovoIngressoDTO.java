package br.pucrs.poo.contrato;

/** O que a tela envia para cada ingresso. Justificativa so para meia-entrada. */
public record NovoIngressoDTO(Modalidade modalidade, String participanteNome,
                              String participanteCpf, String justificativa) { }
