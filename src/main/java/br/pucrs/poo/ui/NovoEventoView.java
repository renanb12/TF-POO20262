package br.pucrs.poo.ui;

import br.pucrs.poo.contrato.ServicoEventos;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("novo-evento")
@PageTitle("Novo evento")
public class NovoEventoView extends VerticalLayout {
    public NovoEventoView(ServicoEventos servico) {
        // TODO (frontend): formulario de cadastro, incluindo desconto e cota promocional
        add(new H2("Novo evento"), new Paragraph("Em construção."));
    }
}
