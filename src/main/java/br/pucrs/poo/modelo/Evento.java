package br.pucrs.poo.modelo;

import br.pucrs.poo.contrato.RegraNegocioException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Evento. Nao tem setters porque nao pode ser editado depois do cadastro. */
public class Evento {
    private final String id;
    private final String titulo;
    private final String descricao;
    private final LocalDate data;
    private final LocalTime horarioInicio;
    private final String local;
    private final int capacidade;
    private final BigDecimal precoBase;
    private final ModalidadeEvento modalidadeEvento;

    public Evento(String id, String titulo, String descricao, LocalDate data,
                  LocalTime horarioInicio, String local, int capacidade,
                  BigDecimal precoBase, ModalidadeEvento modalidadeEvento) {
        this.id = Validacao.obrigatorio(id, "o identificador do evento").toUpperCase();
        this.titulo = Validacao.obrigatorio(titulo, "o título");
        this.descricao = Validacao.obrigatorio(descricao, "a descrição");
        this.local = Validacao.obrigatorio(local, "o local");
        if (data == null || horarioInicio == null) {
            throw new RegraNegocioException("Informe a data e o horário de início.");
        }
        if (capacidade <= 0) {
            throw new RegraNegocioException("A capacidade deve ser maior que zero.");
        }
        if (precoBase == null || precoBase.signum() < 0) {
            throw new RegraNegocioException("Informe um preço-base não negativo.");
        }
        this.data = data;
        this.horarioInicio = horarioInicio;
        this.capacidade = capacidade;
        this.precoBase = precoBase;
        this.modalidadeEvento = modalidadeEvento;
    }

    /** O evento e passado quando seu inicio ja ficou para tras. */
    public boolean isPassado() {
        return LocalDateTime.of(data, horarioInicio).isBefore(LocalDateTime.now());
    }

    public String getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public LocalDate getData() { return data; }
    public LocalTime getHorarioInicio() { return horarioInicio; }
    public String getLocal() { return local; }
    public int getCapacidade() { return capacidade; }
    public BigDecimal getPrecoBase() { return precoBase; }
    public ModalidadeEvento getModalidadeEvento() { return modalidadeEvento; }
}
