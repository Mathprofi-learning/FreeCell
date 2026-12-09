package ru.freecell.model;

import java.util.Arrays;
import java.util.Optional;

/** Масти колоды; цвет задаётся признаком «красная». */
public enum Suit {
    CLUBS, DIAMONDS, HEARTS, SPADES;

    /** @return true для красных мастей (бубны, червы) */
    public boolean red() { return this == DIAMONDS || this == HEARTS; }

    /** @return символ масти: C, D, H, S */
    public char symbol() { return name().charAt(0); }

    /** @param ch символ масти (C, D, H, S) @return масть, если известна */
    public static Optional<Suit> bySymbol(char ch) {
        return Arrays.stream(values()).filter(s -> s.symbol() == ch).findFirst();
    }
}