package br.pucrs.poo.servico;

import br.pucrs.poo.contrato.*;
import br.pucrs.poo.dados.LeitorDadosCsv;
import br.pucrs.poo.dados.LeitorDadosCsv.IngressoCsv;
import br.pucrs.poo.dados.LeitorDadosCsv.ModalidadeEventoCsv;
import br.pucrs.poo.modelo.*;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Regras de negocio e consultas. Os dados ficam somente em memoria.
 * Singleton: existe uma unica instancia, compartilhada por todas as telas.
 */
public class GerenciadorEventos implements ServicoEventos {

    /** LinkedHashMap: impede ids repetidos e mantem a ordem de cadastro. */
    private final Map<String, Evento> eventos = new LinkedHashMap<>();
    private final List<Venda> vendas = new ArrayList<>();
    private int ultimaVenda;
    private int ultimoIngresso;

    private static GerenciadorEventos instance;

    /** Na primeira chamada cria a instancia e carrega os CSV. */
    public static synchronized GerenciadorEventos getInstance() {
        if (instance == null) {
            instance = new GerenciadorEventos();
        }
        return instance;
    }

    private GerenciadorEventos() {
        carregarDadosIniciais(Path.of("dados"));
    }

    // ---------- Carga dos CSV ----------

    private void carregarDadosIniciais(Path pasta) {
        try {
            Map<String, ModalidadeEventoCsv> modalidades =
                    LeitorDadosCsv.lerModalidades(pasta.resolve("modalidades_evento.csv")).stream()
                            .collect(Collectors.toMap(ModalidadeEventoCsv::eventoId, Function.identity()));

            for (var e : LeitorDadosCsv.lerEventos(pasta.resolve("eventos.csv"))) {
                ModalidadeEventoCsv m = modalidades.get(e.id());
                if (m == null) {
                    throw new IllegalStateException("Evento sem modalidade no CSV: " + e.id());
                }
                cadastrarEvento(new EventoDTO(e.id(), e.titulo(), e.descricao(), e.data(),
                        e.horarioInicio(), e.local(), e.capacidade(), e.precoBase(),
                        m.descontoPromocionalPercentual(), m.limitePromocional()));
            }

            Map<String, List<IngressoCsv>> ingressosPorVenda =
                    LeitorDadosCsv.lerIngressos(pasta.resolve("ingressos.csv")).stream()
                            .collect(Collectors.groupingBy(IngressoCsv::vendaId));
            Set<String> idsDeIngresso = new HashSet<>();

            for (var v : LeitorDadosCsv.lerVendas(pasta.resolve("vendas.csv"))) {
                Venda venda = new Venda(v.id(), obterEvento(v.eventoId()), v.comprador(), v.dataHora());
                for (IngressoCsv i : ingressosPorVenda.getOrDefault(v.id(), List.of())) {
                    if (!idsDeIngresso.add(i.id())) {
                        throw new IllegalStateException("Ingresso repetido no CSV: " + i.id());
                    }
                    venda.adicionarIngresso(criarIngresso(i.id(), venda.getEvento(),
                            Modalidade.valueOf(i.modalidade()), i.participanteNome(),
                            i.participanteCpf(), i.justificativa()));
                    ultimoIngresso = Math.max(ultimoIngresso, numeroDoId(i.id()));
                }
                if (vendas.stream().anyMatch(outra -> outra.getId().equals(venda.getId()))) {
                    throw new IllegalStateException("Venda repetida no CSV: " + venda.getId());
                }
                // Vendas do CSV sao historicas: o evento pode ja ter passado.
                validarVenda(venda);
                vendas.add(venda);
                ultimaVenda = Math.max(ultimaVenda, numeroDoId(venda.getId()));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler os CSV da pasta " + pasta, e);
        }
    }

    private static int numeroDoId(String id) {
        return Integer.parseInt(id.replaceAll("\\D", ""));
    }

    // ---------- Eventos ----------

    @Override
    public void cadastrarEvento(EventoDTO dto) {
        Evento evento = new Evento(dto.id(), dto.titulo(), dto.descricao(), dto.data(),
                dto.horarioInicio(), dto.local(), dto.capacidade(), dto.precoBase(),
                new ModalidadeEvento(dto.descontoPromocionalPercentual(), dto.limitePromocional()));
        if (eventos.putIfAbsent(evento.getId(), evento) != null) {
            throw new RegraNegocioException("Já existe um evento com o id " + evento.getId() + ".");
        }
    }

    @Override
    public List<EventoDTO> listarEventos() {
        return paraDTOs(eventos.values().stream());
    }

    @Override
    public List<EventoDTO> listarEventosFuturos() {
        return paraDTOs(eventos.values().stream()
                .filter(e -> !e.isPassado())
                .sorted(Comparator.comparing(Evento::getData)
                        .thenComparing(Evento::getHorarioInicio)));
    }

    @Override
    public List<EventoDTO> listarEventosRealizados() {
        return paraDTOs(eventos.values().stream().filter(Evento::isPassado));
    }

    @Override
    public Optional<EventoDTO> buscarEvento(String eventoId) {
        return Optional.ofNullable(eventos.get(normalizar(eventoId))).map(this::paraDTO);
    }

    // ---------- Vendas ----------

    /**
     * Tudo ou nada: a venda e montada e validada antes de entrar na lista.
     * Se qualquer regra falhar, a excecao interrompe e nada e registrado.
     */
    @Override
    public VendaDTO registrarVenda(String eventoId, String comprador, List<NovoIngressoDTO> novos) {
        Evento evento = obterEvento(eventoId);
        if (evento.isPassado()) {
            throw new RegraNegocioException("Não é possível vender para eventos passados.");
        }
        if (novos == null || novos.isEmpty()) {
            throw new RegraNegocioException("A venda precisa de pelo menos um ingresso.");
        }

        Venda venda = new Venda(String.format("V%03d", ultimaVenda + 1), evento,
                comprador, LocalDateTime.now());
        int numeroIngresso = ultimoIngresso;
        for (NovoIngressoDTO novo : novos) {
            numeroIngresso++;
            venda.adicionarIngresso(criarIngresso(String.format("I%04d", numeroIngresso), evento,
                    novo.modalidade(), novo.participanteNome(), novo.participanteCpf(),
                    novo.justificativa()));
        }
        validarVenda(venda);

        vendas.add(venda);
        ultimaVenda++;
        ultimoIngresso = numeroIngresso;
        return paraDTO(venda);
    }

    /** Unico ponto que escolhe a subclasse. O preco NAO e decidido aqui. */
    private Ingresso criarIngresso(String id, Evento evento, Modalidade modalidade,
                                   String nome, String cpf, String justificativa) {
        if (modalidade == null) {
            throw new RegraNegocioException("Informe a modalidade do ingresso.");
        }
        return switch (modalidade) {
            case INTEIRA -> new Inteira(id, evento, nome, cpf);
            case MEIA_ENTRADA -> new MeiaEntrada(id, evento, nome, cpf, justificativa);
            case VIP -> new VIP(id, evento, nome, cpf);
            case PROMOCIONAL -> new Promocional(id, evento, nome, cpf);
        };
    }

    /** Capacidade e cota promocional, considerando a venda inteira. */
    private void validarVenda(Venda venda) {
        if (venda.getIngressos().isEmpty()) {
            throw new RegraNegocioException("A venda precisa de pelo menos um ingresso.");
        }
        DisponibilidadeDTO disponivel = consultarDisponibilidade(venda.getEvento().getId());
        if (venda.getIngressos().size() > disponivel.geral()) {
            throw new RegraNegocioException(
                    "Capacidade insuficiente. Restam " + disponivel.geral() + " ingressos.");
        }
        long promocionais = venda.getIngressos().stream()
                .filter(i -> i.getModalidade() == Modalidade.PROMOCIONAL)
                .count();
        if (promocionais > disponivel.promocional()) {
            throw new RegraNegocioException("Cota promocional insuficiente. Restam "
                    + disponivel.promocional() + " ingressos promocionais.");
        }
    }

    @Override
    public List<VendaDTO> listarVendas(String eventoId) {
        return vendasDoEvento(obterEvento(eventoId)).map(this::paraDTO).toList();
    }

    @Override
    public DisponibilidadeDTO consultarDisponibilidade(String eventoId) {
        Evento evento = obterEvento(eventoId);
        int geral = evento.getCapacidade() - contarIngressosVendidos(eventoId);
        long promocionaisVendidos = ingressosDoEvento(evento)
                .filter(i -> i.getModalidade() == Modalidade.PROMOCIONAL)
                .count();
        int cotaRestante = evento.getModalidadeEvento().getLimitePromocional()
                - (int) promocionaisVendidos;
        // A disponibilidade promocional nunca passa da disponibilidade geral.
        return new DisponibilidadeDTO(geral, Math.min(geral, cotaRestante));
    }

    // ---------- Consultas gerenciais ----------

    @Override
    public BigDecimal calcularArrecadacao(String eventoId) {
        return vendasDoEvento(obterEvento(eventoId))
                .map(Venda::calcularValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public double calcularOcupacao(String eventoId) {
        return contarIngressosVendidos(eventoId) * 100.0 / obterEvento(eventoId).getCapacidade();
    }

    /** Considera todos os eventos. */
    @Override
    public Map<Modalidade, BigDecimal> arrecadacaoPorModalidade() {
        return vendas.stream()
                .flatMap(v -> v.getIngressos().stream())
                .collect(Collectors.groupingBy(Ingresso::getModalidade,
                        () -> new EnumMap<>(Modalidade.class),
                        Collectors.reducing(BigDecimal.ZERO, Ingresso::calcularPreco, BigDecimal::add)));
    }

    @Override
    public List<EventoDTO> rankingPorIngressosVendidos() {
        Comparator<Evento> porVendidos =
                Comparator.comparingInt(e -> contarIngressosVendidos(e.getId()));
        return paraDTOs(eventos.values().stream().sorted(porVendidos.reversed()));
    }

    @Override
    public int contarIngressosVendidos(String eventoId) {
        return vendasDoEvento(obterEvento(eventoId))
                .collect(Collectors.summingInt(v -> v.getIngressos().size()));
    }

    /** Polimorfismo: cada ingresso responde se permite entrada antecipada. */
    @Override
    public int contarEntradaAntecipada(String eventoId) {
        return (int) ingressosDoEvento(obterEvento(eventoId))
                .filter(Ingresso::permiteEntradaAntecipada)
                .count();
    }

    /** Em caso de empate, retorna uma das modalidades empatadas (a primeira do enum). */
    @Override
    public Optional<Modalidade> modalidadeMaisVendida(String eventoId) {
        Map<Modalidade, Long> quantidades = ingressosDoEvento(obterEvento(eventoId))
                .collect(Collectors.groupingBy(Ingresso::getModalidade,
                        () -> new EnumMap<>(Modalidade.class), Collectors.counting()));
        return quantidades.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }

    /** Inicio e fim entram no periodo. */
    @Override
    public List<EventoDTO> filtrarPorPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null || inicio.isAfter(fim)) {
            throw new RegraNegocioException("Informe um período válido.");
        }
        return paraDTOs(eventos.values().stream()
                .filter(e -> !e.getData().isBefore(inicio) && !e.getData().isAfter(fim))
                .sorted(Comparator.comparing(Evento::getData)));
    }

    /** Nome do local, sem diferenciar maiusculas de minusculas. */
    @Override
    public List<EventoDTO> filtrarPorLocal(String local) {
        if (local == null || local.isBlank()) {
            throw new RegraNegocioException("Informe o local.");
        }
        return paraDTOs(eventos.values().stream()
                .filter(e -> e.getLocal().equalsIgnoreCase(local.trim())));
    }

    // ---------- Auxiliares ----------

    private static String normalizar(String id) {
        return id == null ? "" : id.trim().toUpperCase();
    }

    private Evento obterEvento(String eventoId) {
        Evento evento = eventos.get(normalizar(eventoId));
        if (evento == null) {
            throw new RegraNegocioException("Evento não encontrado: " + eventoId);
        }
        return evento;
    }

    private Stream<Venda> vendasDoEvento(Evento evento) {
        return vendas.stream().filter(v -> v.getEvento() == evento);
    }

    private Stream<Ingresso> ingressosDoEvento(Evento evento) {
        return vendasDoEvento(evento).flatMap(v -> v.getIngressos().stream());
    }

    private List<EventoDTO> paraDTOs(Stream<Evento> stream) {
        return stream.map(this::paraDTO).toList();
    }

    private EventoDTO paraDTO(Evento e) {
        return new EventoDTO(e.getId(), e.getTitulo(), e.getDescricao(), e.getData(),
                e.getHorarioInicio(), e.getLocal(), e.getCapacidade(), e.getPrecoBase(),
                e.getModalidadeEvento().getDescontoPromocionalPercentual(),
                e.getModalidadeEvento().getLimitePromocional());
    }

    private VendaDTO paraDTO(Venda v) {
        List<IngressoDTO> ingressos = v.getIngressos().stream()
                .map(i -> new IngressoDTO(i.getId(), i.getModalidade(), i.getParticipanteNome(),
                        i.getParticipanteCpf(), i.getJustificativa(), i.calcularPreco(),
                        i.permiteEntradaAntecipada()))
                .toList();
        return new VendaDTO(v.getId(), v.getEvento().getId(), v.getComprador(), v.getDataHora(),
                ingressos, v.calcularValorTotal());
    }
}
