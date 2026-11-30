package br.pucrs.poo.contrato;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** Dados de um evento. Usado na listagem e no cadastro. */
public record EventoDTO(String id, String titulo, String descricao,
                        LocalDate data, LocalTime horarioInicio, String local,
                        int capacidade, BigDecimal precoBase,
                        int descontoPromocionalPercentual, int limitePromocional) { }
