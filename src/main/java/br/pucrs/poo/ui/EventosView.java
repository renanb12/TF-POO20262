package br.pucrs.poo.ui;

import br.pucrs.poo.contrato.EventoDTO;
import br.pucrs.poo.contrato.ServicoEventos;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("")
@PageTitle("Eventos")
public class EventosView extends VerticalLayout {
    public EventosView(ServicoEventos servico) {
        Grid<EventoDTO> grade = new Grid<>();
        grade.addColumn(EventoDTO::id).setHeader("ID");
        grade.addColumn(EventoDTO::titulo).setHeader("Título");
        grade.addColumn(EventoDTO::data).setHeader("Data");
        grade.addColumn(EventoDTO::local).setHeader("Local");
        grade.setItems(servico.listarEventos());
        add(new H2("Eventos"), grade);
    }
}
