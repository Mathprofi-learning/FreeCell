package ru.freecell.model;

import java.util.Arrays;
import java.util.Optional;

/** Достоинство карты: туз (1) … король (13); порядок констант задаёт достоинство. */
public enum Rank {
    ACE("A"), TWO("2"), THREE("3"), FOUR("4"), FIVE("5"), SIX("6"), SEVEN("7"),
    EIGHT("8"), NINE("9"), TEN("10"), JACK("J"), QUEEN("Q"), KING("K");

    private final String label;
    Rank(String label) { this.label = label; }

    /** @return числовое достоинство 1..13 */
    public int value() { return ordinal() + 1; }

    /** @return метка: A, 2..10, J, Q, K */
    public String label() { return label; }

    /** @param value достоинство @return достоинство, если в диапазоне 1..13 */
    public static Optional<Rank> byValue(int value) {
        Rank[] all = values();
        return value >= 1 && value <= all.length ? Optional.of(all[value - 1]) : Optional.empty();
    }

    /** @param label метка без учёта регистра @return достоинство, если известно */
    public static Optional<Rank> byLabel(String label) {
        return Arrays.stream(values()).filter(r -> r.label.equalsIgnoreCase(label)).findFirst();
    }
}