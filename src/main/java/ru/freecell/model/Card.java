package ru.freecell.model;

import java.util.Arrays;
import java.util.List;

/** Немутабельная карта: масть + достоинство. */
public record Card(Suit suit, Rank rank) {

    /** Полная колода из 52 карт (тема: Stream API, flatMap). */
    public static final List<Card> DECK = Arrays.stream(Suit.values())
            .flatMap(s -> Arrays.stream(Rank.values()).map(r -> new Card(s, r)))
            .toList();

    /** @return числовое достоинство 1..13 */
    public int value() { return rank.value(); }

    /**
     * Правило укладки в столбец: на единицу младше и другого цвета.
     * @param top карта-приёмник @return можно ли положить эту карту на top
     */
    public boolean canBePlacedOn(Card top) {
        return suit.red() != top.suit.red() && value() == top.value() - 1;
    }

    /** @return короткий идентификатор: AS, 10H, KD */
    public String id() { return rank.label() + suit.symbol(); }

    /** @param text идентификатор (AS, 10h, kd) @return разобранная карта */
    public static Card parse(String text) {
        String t = text.trim().toUpperCase();
        Suit suit = Suit.bySymbol(t.charAt(t.length() - 1)).orElseThrow();
        Rank rank = Rank.byLabel(t.substring(0, t.length() - 1)).orElseThrow();
        return new Card(suit, rank);
    }

    @Override public String toString() { return id(); }
}