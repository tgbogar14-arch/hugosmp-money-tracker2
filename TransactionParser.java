package de.hugosmp.tracker;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parser for the dated HugoSMP /money log rows shown in the supplied screenshot. */
public final class TransactionParser {
    private static final Pattern ROW = Pattern.compile(
        "^\\[(\\d{2}\\.\\d{2}\\.\\d{2,4})]\\s*\\[(\\d{2}:\\d{2})]\\s*(.*?)\\s+«?([A-Za-z0-9_]{2,16})?\\s*-\\s*([+-])\\s*\\$?([0-9][0-9.,]*)\\s*$"
    );
    private static final DateTimeFormatter DATE_2 = DateTimeFormatter.ofPattern("dd.MM.yy");
    private static final DateTimeFormatter DATE_4 = DateTimeFormatter.ofPattern("dd.MM.uuuu");

    private TransactionParser() {}

    public static Optional<Transaction> parse(String line) {
        if (line == null) return Optional.empty();
        String clean = line.replaceAll("§[0-9A-FK-ORa-fk-or]", "").trim();
        Matcher m = ROW.matcher(clean);
        if (!m.matches()) return Optional.empty();
        try {
            String dateText = m.group(1);
            LocalDate date = LocalDate.parse(dateText, dateText.length() == 8 ? DATE_2 : DATE_4);
            LocalTime time = LocalTime.parse(m.group(2));
            String detail = m.group(3).trim();
            String player = m.group(4) == null ? "" : m.group(4);
            String sign = m.group(5);
            long value = parseMoney(m.group(6));
            long signed = sign.equals("-") ? -value : value;
            String source = detail.isBlank() ? "Unbekannt" : detail;
            return Optional.of(new Transaction(date, time, source, player, signed, clean));
        } catch (DateTimeParseException | NumberFormatException ex) {
            return Optional.empty();
        }
    }

    private static long parseMoney(String raw) {
        // HugoSMP screenshot uses dots as thousands separators (e.g. 372.400).
        String digits = raw.replace(".", "").replace(",", "");
        return Long.parseLong(digits);
    }
}
