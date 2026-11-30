package br.pucrs.poo.ui;

import br.pucrs.poo.contrato.ServicoEventos;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("relatorios")
@PageTitle("Relatórios")
public class RelatoriosView extends VerticalLayout {
    public RelatoriosView(ServicoEventos servico) {
        // TODO (frontend): arrecadacao, ocupacao, entrada antecipada e demais consultas
        add(new H2("Relatórios"), new Paragraph("Em construção."));
    }
}
