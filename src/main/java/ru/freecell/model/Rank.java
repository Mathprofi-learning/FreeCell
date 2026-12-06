package ru.freecell.model;

import java.util.Arrays;
import java.util.Optional;

/** Достоинство карты: туз (1) … король (13). */
public enum Rank {
    ACE(1,"A"),TWO(2,"2"),THREE(3,"3"),FOUR(4,"4"),FIVE(5,"5"),SIX(6,"6"),SEVEN(7,"7"),
    EIGHT(8,"8"),NINE(9,"9"),TEN(10,"10"),JACK(11,"J"),QUEEN(12,"Q"),KING(13,"K");

    private final int value;
    private final String label;
    Rank(int value, String label) { this.value = value; this.label = label; }

    /** @return числовое достоинство 1..13 */
    public int value() { return value; }
    /** @return метка: A, 2..10, J, Q, K */
    public String label() { return label; }

    /** @param value достоинство @return достоинство, если в диапазоне 1..13 */
    public static Optional<Rank> byValue(int value) {
        return Arrays.stream(values()).filter(r -> r.value == value).findFirst();
    }
    /** @param label метка без учёта регистра @return достоинство, если известно */
    public static Optional<Rank> byLabel(String label) {
        return Arrays.stream(values()).filter(r -> r.label.equalsIgnoreCase(label)).findFirst();
    }
}