package br.pucrs.poo.ui.mock;

import br.pucrs.poo.contrato.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Dados falsos para desenvolver as telas sem o backend. Nao tem regra de negocio. */
@Service
@Profile("mock")
public class MockServicoEventos implements ServicoEventos {

    private final List<EventoDTO> eventos = new ArrayList<>(List.of(
            new EventoDTO("E900", "Evento futuro (mock)", "Exemplo", LocalDate.now().plusDays(10),
                    LocalTime.of(19, 0), "Auditorio", 100, new BigDecimal("100.00"), 20, 20),
            new EventoDTO("E901", "Evento passado (mock)", "Exemplo", LocalDate.now().minusDays(10),
                    LocalTime.of(14, 0), "Ginasio", 80, new BigDecimal("50.00"), 10, 10)));

    @Override
    public List<EventoDTO> listarEventos() {
        return List.copyOf(eventos);
    }

    @Override
    public List<EventoDTO> listarEventosFuturos() {
        return eventos.stream()
                .filter(e -> !e.data().isBefore(LocalDate.now()))
                .sorted(Comparator.comparing(EventoDTO::data))
                .toList();
    }

    @Override
    public List<EventoDTO> listarEventosRealizados() {
        return eventos.stream()
                .filter(e -> e.data().isBefore(LocalDate.now()))
                .toList();
    }

    @Override
    public Optional<EventoDTO> buscarEvento(String eventoId) {
        return eventos.stream().filter(e -> e.id().equals(eventoId)).findFirst();
    }

    @Override
    public void cadastrarEvento(EventoDTO evento) {
        eventos.add(evento);
    }

    @Override
    public VendaDTO registrarVenda(String eventoId, String comprador, List<NovoIngressoDTO> ingressos) {
        throw new RegraNegocioException("Mock: a venda sera implementada pelo backend.");
    }

    @Override
    public List<VendaDTO> listarVendas(String eventoId) {
        return List.of();
    }

    @Override
    public DisponibilidadeDTO consultarDisponibilidade(String eventoId) {
        return new DisponibilidadeDTO(100, 20);
    }

    @Override
    public BigDecimal calcularArrecadacao(String eventoId) {
        return BigDecimal.ZERO;
    }

    @Override
    public double calcularOcupacao(String eventoId) {
        return 0;
    }

    @Override
    public Map<Modalidade, BigDecimal> arrecadacaoPorModalidade() {
        return Map.of();
    }

    @Override
    public List<EventoDTO> rankingPorIngressosVendidos() {
        return List.copyOf(eventos);
    }

    @Override
    public int contarIngressosVendidos(String eventoId) {
        return 0;
    }

    @Override
    public int contarEntradaAntecipada(String eventoId) {
        return 0;
    }

    @Override
    public Optional<Modalidade> modalidadeMaisVendida(String eventoId) {
        return Optional.empty();
    }

    @Override
    public List<EventoDTO> filtrarPorPeriodo(LocalDate inicio, LocalDate fim) {
        return List.copyOf(eventos);
    }

    @Override
    public List<EventoDTO> filtrarPorLocal(String local) {
        return List.copyOf(eventos);
    }
}
