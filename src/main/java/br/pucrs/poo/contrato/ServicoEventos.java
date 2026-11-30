package br.pucrs.poo.contrato;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Contrato entre a interface (Vaadin) e a logica de negocio.
 * So altere depois de combinar com a dupla.
 */
public interface ServicoEventos {

    // Eventos
    List<EventoDTO> listarEventos();
    List<EventoDTO> listarEventosFuturos();      // ordenados por data
    List<EventoDTO> listarEventosRealizados();
    Optional<EventoDTO> buscarEvento(String eventoId);
    void cadastrarEvento(EventoDTO evento);      // RegraNegocioException se o id ja existir

    // Vendas
    /** Tudo ou nada: se um ingresso for invalido, nada e registrado. */
    VendaDTO registrarVenda(String eventoId, String comprador, List<NovoIngressoDTO> ingressos);
    List<VendaDTO> listarVendas(String eventoId);
    DisponibilidadeDTO consultarDisponibilidade(String eventoId);

    // Consultas gerenciais
    BigDecimal calcularArrecadacao(String eventoId);
    double calcularOcupacao(String eventoId);    // de 0 a 100
    Map<Modalidade, BigDecimal> arrecadacaoPorModalidade();
    List<EventoDTO> rankingPorIngressosVendidos();
    int contarIngressosVendidos(String eventoId);
    int contarEntradaAntecipada(String eventoId);
    Optional<Modalidade> modalidadeMaisVendida(String eventoId);
    List<EventoDTO> filtrarPorPeriodo(LocalDate inicio, LocalDate fim);
    List<EventoDTO> filtrarPorLocal(String local);
}
