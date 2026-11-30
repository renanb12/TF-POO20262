package br.pucrs.poo.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.router.RouterLink;

/** Menu comum a todas as telas. */
@Layout
public class MainLayout extends AppLayout {
    public MainLayout() {
        H1 titulo = new H1("Gestão de Eventos");
        titulo.getStyle().set("font-size", "1.25rem").set("margin", "0");
        addToNavbar(new DrawerToggle(), titulo);
        addToDrawer(new VerticalLayout(
                new RouterLink("Eventos", EventosView.class),
                new RouterLink("Novo evento", NovoEventoView.class),
                new RouterLink("Vendas", VendaView.class),
                new RouterLink("Relatórios", RelatoriosView.class)));
    }
}
