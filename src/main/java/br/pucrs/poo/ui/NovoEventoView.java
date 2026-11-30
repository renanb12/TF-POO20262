package br.pucrs.poo.ui;

import br.pucrs.poo.contrato.EventoDTO;
import br.pucrs.poo.contrato.RegraNegocioException;
import br.pucrs.poo.contrato.ServicoEventos;
import br.pucrs.poo.servico.GerenciadorEventos;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("novo-evento")
@PageTitle("Novo evento")
public class NovoEventoView extends VerticalLayout {

    public NovoEventoView() {
        ServicoEventos servico = GerenciadorEventos.getInstance();
        TextField id = new TextField("Identificador");
        TextField titulo = new TextField("Título");
        TextField descricao = new TextField("Descrição");
        DatePicker data = new DatePicker("Data");
        TimePicker horario = new TimePicker("Horário de início");
        TextField local = new TextField("Local");
        IntegerField capacidade = new IntegerField("Capacidade máxima");
        BigDecimalField precoBase = new BigDecimalField("Preço-base (R$)");
        IntegerField desconto = new IntegerField("Desconto promocional (%)");
        IntegerField limite = new IntegerField("Limite de ingressos promocionais");

        Button salvar = new Button("Cadastrar", e -> {
            // As demais regras sao validadas pelo backend.
            if (capacidade.getValue() == null || desconto.getValue() == null
                    || limite.getValue() == null) {
                Telas.avisar("Informe capacidade, desconto e limite promocional.");
                return;
            }
            try {
                servico.cadastrarEvento(new EventoDTO(id.getValue(), titulo.getValue(),
                        descricao.getValue(), data.getValue(), horario.getValue(),
                        local.getValue(), capacidade.getValue(), precoBase.getValue(),
                        desconto.getValue(), limite.getValue()));
                Telas.avisar("Evento cadastrado.");
                UI.getCurrent().navigate(EventosView.class);
            } catch (RegraNegocioException erro) {
                Telas.avisar(erro.getMessage());
            }
        });

        add(new H2("Novo evento"),
                new FormLayout(id, titulo, descricao, data, horario, local,
                        capacidade, precoBase, desconto, limite),
                salvar);
    }
}
