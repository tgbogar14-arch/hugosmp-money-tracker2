package de.hugosmp.tracker;

import java.time.LocalDate;
import java.time.LocalTime;

public record Transaction(LocalDate date, LocalTime time, String source, String counterparty,
                          long amount, String raw) {
    public boolean income() { return amount > 0; }
    public long absoluteAmount() { return Math.abs(amount); }
    public String fingerprint() {
        return date + "|" + time + "|" + source + "|" + counterparty + "|" + amount;
    }
}
