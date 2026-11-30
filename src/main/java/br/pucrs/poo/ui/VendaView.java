package br.pucrs.poo.ui;

import br.pucrs.poo.contrato.*;
import br.pucrs.poo.servico.GerenciadorEventos;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;
import java.util.List;

@Route("vendas")
@PageTitle("Vendas")
public class VendaView extends VerticalLayout {
    private final ServicoEventos servico = GerenciadorEventos.getInstance();
    private final ComboBox<EventoDTO> evento = new ComboBox<>("Evento");
    private final Paragraph disponibilidade = new Paragraph();
    private final List<NovoIngressoDTO> carrinho = new ArrayList<>();
    private final Grid<NovoIngressoDTO> gradeCarrinho = new Grid<>();
    private final Grid<VendaDTO> gradeVendas = new Grid<>();
    private final Grid<IngressoDTO> gradeIngressos = new Grid<>();

    public VendaView() {

        evento.setItems(servico.listarEventos());
        evento.setItemLabelGenerator(e ->
                e.id() + " - " + e.titulo() + " (" + Telas.data(e.data()) + ")");
        evento.setWidth("30em");
        evento.addValueChangeListener(e -> atualizar());

        TextField comprador = new TextField("Nome do comprador");

        // ---------- ingressos da venda ----------
        ComboBox<Modalidade> modalidade = new ComboBox<>("Modalidade");
        modalidade.setItems(Modalidade.values());
        modalidade.setItemLabelGenerator(Telas::nome);
        TextField nome = new TextField("Nome do participante");
        TextField cpf = new TextField("CPF (11 dígitos)");
        TextField justificativa = new TextField("Justificativa (meia-entrada)");

        Button adicionar = new Button("Adicionar ingresso", e -> {
            if (modalidade.getValue() == null) {
                Telas.avisar("Escolha a modalidade.");
                return;
            }
            carrinho.add(new NovoIngressoDTO(modalidade.getValue(), nome.getValue(),
                    cpf.getValue().trim(), justificativa.getValue()));
            gradeCarrinho.setItems(carrinho);
            nome.clear();
            cpf.clear();
            justificativa.clear();
        });
        HorizontalLayout campos = new HorizontalLayout(modalidade, nome, cpf, justificativa, adicionar);
        campos.setDefaultVerticalComponentAlignment(Alignment.END);
        campos.getStyle().set("flex-wrap", "wrap");

        gradeCarrinho.addColumn(i -> Telas.nome(i.modalidade())).setHeader("Modalidade");
        gradeCarrinho.addColumn(NovoIngressoDTO::participanteNome).setHeader("Participante");
        gradeCarrinho.addColumn(NovoIngressoDTO::participanteCpf).setHeader("CPF");
        gradeCarrinho.addColumn(NovoIngressoDTO::justificativa).setHeader("Justificativa");
        gradeCarrinho.addComponentColumn(i -> new Button("Remover", e -> {
            carrinho.remove(i);
            gradeCarrinho.setItems(carrinho);
        }));
        gradeCarrinho.setAllRowsVisible(true);

        Button registrar = new Button("Registrar venda", e -> {
            if (evento.getValue() == null) {
                Telas.avisar("Escolha o evento.");
                return;
            }
            try {
                VendaDTO venda = servico.registrarVenda(evento.getValue().id(),
                        comprador.getValue(), List.copyOf(carrinho));
                Telas.avisar("Venda " + venda.id() + " registrada. Total: "
                        + Telas.dinheiro(venda.valorTotal()));
                carrinho.clear();
                gradeCarrinho.setItems(carrinho);
                comprador.clear();
                atualizar();
            } catch (RegraNegocioException erro) {
                // Nada foi registrado; os ingressos continuam na tela para correcao.
                Telas.avisar(erro.getMessage());
            }
        });

        // ---------- consulta ----------
        gradeVendas.addColumn(VendaDTO::id).setHeader("Venda");
        gradeVendas.addColumn(VendaDTO::comprador).setHeader("Comprador");
        gradeVendas.addColumn(v -> Telas.data(v.dataHora().toLocalDate())).setHeader("Data");
        gradeVendas.addColumn(v -> v.ingressos().size()).setHeader("Ingressos");
        gradeVendas.addColumn(v -> Telas.dinheiro(v.valorTotal())).setHeader("Total");
        gradeVendas.addItemClickListener(e -> gradeIngressos.setItems(e.getItem().ingressos()));

        gradeIngressos.addColumn(IngressoDTO::id).setHeader("Ingresso");
        gradeIngressos.addColumn(i -> Telas.nome(i.modalidade())).setHeader("Modalidade");
        gradeIngressos.addColumn(IngressoDTO::participanteNome).setHeader("Participante");
        gradeIngressos.addColumn(IngressoDTO::participanteCpf).setHeader("CPF");
        gradeIngressos.addColumn(IngressoDTO::justificativa).setHeader("Justificativa");
        gradeIngressos.addColumn(i -> Telas.dinheiro(i.preco())).setHeader("Preço");
        gradeIngressos.addColumn(i -> i.entradaAntecipada() ? "Sim" : "Não")
                .setHeader("Entrada antecipada");

        add(new H2("Vendas"), evento, disponibilidade,
                new H3("Nova venda"), comprador, campos, gradeCarrinho, registrar,
                new H3("Vendas do evento (clique para ver os ingressos)"),
                gradeVendas, gradeIngressos);
    }

    private void atualizar() {
        gradeIngressos.setItems(List.of());
        if (evento.getValue() == null) {
            disponibilidade.setText("");
            gradeVendas.setItems(List.of());
            return;
        }
        String id = evento.getValue().id();
        DisponibilidadeDTO disponivel = servico.consultarDisponibilidade(id);
        disponibilidade.setText("Vagas disponíveis: " + disponivel.geral()
                + " | Promocionais: " + disponivel.promocional());
        gradeVendas.setItems(servico.listarVendas(id));
    }
}
