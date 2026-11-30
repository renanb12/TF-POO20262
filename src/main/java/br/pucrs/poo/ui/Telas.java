package br.pucrs.poo.ui;

import br.pucrs.poo.contrato.Modalidade;
import com.vaadin.flow.component.notification.Notification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatacao e mensagens usadas por varias telas. */
final class Telas {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Telas() { }

    static String data(LocalDate data) {
        return data.format(DATA);
    }

    static String dinheiro(BigDecimal valor) {
        return String.format(Locale.of("pt", "BR"), "R$ %,.2f", valor);
    }

    static String percentual(double valor) {
        return String.format(Locale.of("pt", "BR"), "%.1f%%", valor);
    }

    static String nome(Modalidade modalidade) {
        return switch (modalidade) {
            case INTEIRA -> "Inteira";
            case MEIA_ENTRADA -> "Meia-entrada";
            case VIP -> "VIP";
            case PROMOCIONAL -> "Promocional";
        };
    }

    static void avisar(String mensagem) {
        Notification.show(mensagem, 5000, Notification.Position.MIDDLE);
    }
}
