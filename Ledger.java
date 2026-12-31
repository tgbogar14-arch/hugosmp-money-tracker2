package de.hugosmp.tracker;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Small local ledger. One fingerprint per transaction prevents duplicate counting. */
public final class Ledger {
    private final Map<String, Transaction> entries = new LinkedHashMap<>();
    private final Path file;

    public Ledger(Path file) { this.file = file; load(); }

    public synchronized boolean add(Transaction tx) {
        if (entries.containsKey(tx.fingerprint())) return false;
        entries.put(tx.fingerprint(), tx);
        save();
        return true;
    }

    public synchronized List<Transaction> all() { return new ArrayList<>(entries.values()); }
    public synchronized long income(LocalDate day) {
        return entries.values().stream().filter(t -> t.date().equals(day) && t.amount() > 0).mapToLong(Transaction::amount).sum();
    }
    public synchronized long expenses(LocalDate day) {
        return entries.values().stream().filter(t -> t.date().equals(day) && t.amount() < 0).mapToLong(Transaction::absoluteAmount).sum();
    }
    public synchronized long profit(LocalDate day) { return income(day) - expenses(day); }

    private void load() {
        if (!Files.exists(file)) return;
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                // Stored as Base64 of the original server row; parser remains the single source of truth.
                try {
                    String raw = new String(java.util.Base64.getDecoder().decode(line), StandardCharsets.UTF_8);
                    TransactionParser.parse(raw).ifPresent(t -> entries.put(t.fingerprint(), t));
                } catch (IllegalArgumentException ignored) { }
            }
        } catch (IOException ignored) { }
    }

    private void save() {
        try {
            Files.createDirectories(file.getParent());
            List<String> rows = entries.values().stream()
                .map(t -> java.util.Base64.getEncoder().encodeToString(t.raw().getBytes(StandardCharsets.UTF_8)))
                .toList();
            Files.write(file, rows, StandardCharsets.UTF_8);
        } catch (IOException ignored) { }
    }
}
