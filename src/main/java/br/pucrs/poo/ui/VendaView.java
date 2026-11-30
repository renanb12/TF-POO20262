package br.pucrs.poo.ui;

import br.pucrs.poo.contrato.ServicoEventos;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("vendas")
@PageTitle("Vendas")
public class VendaView extends VerticalLayout {
    public VendaView(ServicoEventos servico) {
        // TODO (frontend): registrar venda com lista de ingressos, consultar vendas e disponibilidade
        add(new H2("Vendas"), new Paragraph("Em construção."));
    }
}
