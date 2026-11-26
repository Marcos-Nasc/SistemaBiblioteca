package biblioteca.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

/**
 * Funções auxiliares de formatação e conversão (datas, moeda e números).
 *
 * @author Marcos Paulo do Nascimento Correia
 */
public final class Formato {

    private static final DateTimeFormatter DATA
            = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private Formato() {
    }

    public static String data(LocalDate data) {
        return data == null ? "" : data.format(DATA);
    }

    /** Converte "dd/MM/aaaa" em LocalDate; lança IllegalArgumentException se inválida. */
    public static LocalDate lerData(String texto) {
        try {
            return LocalDate.parse(texto.trim(), DATA);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Data inválida. Use o formato dd/mm/aaaa.");
        }
    }

    public static String moeda(double valor) {
        return MOEDA.format(valor).replace(' ', ' ');
    }

    /** Converte texto em inteiro; lança IllegalArgumentException com o nome do campo. */
    public static int lerInteiro(String texto, String nomeCampo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("O campo \"" + nomeCampo + "\" deve ser um número inteiro.");
        }
    }
}
