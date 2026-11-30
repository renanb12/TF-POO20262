package br.pucrs.poo.ui;

import br.pucrs.poo.contrato.DisponibilidadeDTO;
import br.pucrs.poo.contrato.EventoDTO;
import br.pucrs.poo.contrato.RegraNegocioException;
import br.pucrs.poo.contrato.ServicoEventos;
import br.pucrs.poo.servico.GerenciadorEventos;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("")
@PageTitle("Eventos")
public class EventosView extends VerticalLayout {
    private final ServicoEventos servico = GerenciadorEventos.getInstance();
    private final Grid<EventoDTO> grade = new Grid<>();

    public EventosView() {

        grade.addColumn(EventoDTO::id).setHeader("ID");
        grade.addColumn(EventoDTO::titulo).setHeader("Título");
        grade.addColumn(e -> Telas.data(e.data())).setHeader("Data");
        grade.addColumn(EventoDTO::horarioInicio).setHeader("Início");
        grade.addColumn(EventoDTO::local).setHeader("Local");
        grade.addItemClickListener(e -> mostrarDetalhes(e.getItem()));
        grade.setItems(servico.listarEventos());

        HorizontalLayout listas = new HorizontalLayout(
                new Button("Todos", e -> grade.setItems(servico.listarEventos())),
                new Button("Futuros", e -> grade.setItems(servico.listarEventosFuturos())),
                new Button("Realizados", e -> grade.setItems(servico.listarEventosRealizados())));

        DatePicker inicio = new DatePicker("De");
        DatePicker fim = new DatePicker("Até");
        Button porPeriodo = new Button("Filtrar período", e -> {
            try {
                grade.setItems(servico.filtrarPorPeriodo(inicio.getValue(), fim.getValue()));
            } catch (RegraNegocioException erro) {
                Telas.avisar(erro.getMessage());
            }
        });
        TextField local = new TextField("Local");
        Button porLocal = new Button("Filtrar local", e -> {
            try {
                grade.setItems(servico.filtrarPorLocal(local.getValue()));
            } catch (RegraNegocioException erro) {
                Telas.avisar(erro.getMessage());
            }
        });
        HorizontalLayout filtros = new HorizontalLayout(inicio, fim, porPeriodo, local, porLocal);
        filtros.setDefaultVerticalComponentAlignment(Alignment.END);
        filtros.getStyle().set("flex-wrap", "wrap");

        add(new H2("Eventos"), listas, filtros,
                new Paragraph("Clique em um evento para ver os detalhes."), grade);
    }

    private void mostrarDetalhes(EventoDTO evento) {
        DisponibilidadeDTO disponivel = servico.consultarDisponibilidade(evento.id());
        Dialog janela = new Dialog();
        janela.setHeaderTitle(evento.id() + " - " + evento.titulo());
        janela.add(new VerticalLayout(
                new Paragraph(evento.descricao()),
                new Paragraph("Data: " + Telas.data(evento.data()) + " às " + evento.horarioInicio()),
                new Paragraph("Local: " + evento.local()),
                new Paragraph("Capacidade: " + evento.capacidade()),
                new Paragraph("Preço-base: " + Telas.dinheiro(evento.precoBase())),
                new Paragraph("Promocional: " + evento.descontoPromocionalPercentual()
                        + "% de desconto, limite de " + evento.limitePromocional()),
                new Paragraph("Vagas disponíveis: " + disponivel.geral()),
                new Paragraph("Vagas promocionais: " + disponivel.promocional())));
        janela.getFooter().add(new Button("Fechar", e -> janela.close()));
        janela.open();
    }
}
