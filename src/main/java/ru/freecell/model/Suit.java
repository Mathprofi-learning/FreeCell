package ru.freecell.model;

import java.util.Arrays;
import java.util.Optional;

/** Масти колоды; цвет задаётся признаком «красная». */
public enum Suit {
    CLUBS(false, 'C'), DIAMONDS(true, 'D'), HEARTS(true, 'H'), SPADES(false, 'S');

    private final boolean red;
    private final char symbol;
    Suit(boolean red, char symbol) { this.red = red; this.symbol = symbol; }

    /** @return true для красных мастей */
    public boolean red() { return red; }
    /** @return символ масти: C, D, H, S */
    public char symbol() { return symbol; }

    /** @param ch символ без учёта регистра @return масть, если известна */
    public static Optional<Suit> bySymbol(char ch) {
        char up = Character.toUpperCase(ch);
        return Arrays.stream(values()).filter(s -> s.symbol == up).findFirst();
    }
}