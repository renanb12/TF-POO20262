package br.pucrs.poo.contrato;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VendaDTO(String id, String eventoId, String comprador, LocalDateTime dataHora,
                       List<IngressoDTO> ingressos, BigDecimal valorTotal) { }
