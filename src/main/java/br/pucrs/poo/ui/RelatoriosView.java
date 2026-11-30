package br.pucrs.poo.ui;

import br.pucrs.poo.contrato.EventoDTO;
import br.pucrs.poo.contrato.Modalidade;
import br.pucrs.poo.contrato.ServicoEventos;
import br.pucrs.poo.servico.GerenciadorEventos;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;
import java.util.Map;

@Route("relatorios")
@PageTitle("Relatórios")
public class RelatoriosView extends VerticalLayout {

    public RelatoriosView() {
        ServicoEventos servico = GerenciadorEventos.getInstance();
        // Um quadro com os indicadores de cada evento, na ordem do ranking.
        Grid<EventoDTO> eventos = new Grid<>();
        eventos.addColumn(e -> e.id() + " - " + e.titulo()).setHeader("Evento").setAutoWidth(true);
        eventos.addColumn(e -> servico.contarIngressosVendidos(e.id())).setHeader("Vendidos");
        eventos.addColumn(e -> Telas.dinheiro(servico.calcularArrecadacao(e.id())))
                .setHeader("Arrecadação");
        eventos.addColumn(e -> Telas.percentual(servico.calcularOcupacao(e.id())))
                .setHeader("Ocupação");
        eventos.addColumn(e -> servico.contarEntradaAntecipada(e.id()))
                .setHeader("Entrada antecipada");
        eventos.addColumn(e -> servico.modalidadeMaisVendida(e.id()).map(Telas::nome).orElse("-"))
                .setHeader("Mais vendida");
        eventos.setItems(servico.rankingPorIngressosVendidos());
        eventos.setAllRowsVisible(true);

        Grid<Map.Entry<Modalidade, BigDecimal>> modalidades = new Grid<>();
        modalidades.addColumn(m -> Telas.nome(m.getKey())).setHeader("Modalidade");
        modalidades.addColumn(m -> Telas.dinheiro(m.getValue())).setHeader("Arrecadação");
        modalidades.setItems(servico.arrecadacaoPorModalidade().entrySet());
        modalidades.setAllRowsVisible(true);

        add(new H2("Relatórios"),
                new H3("Ranking de eventos por ingressos vendidos"), eventos,
                new H3("Arrecadação por modalidade (todos os eventos)"), modalidades);
    }
}
