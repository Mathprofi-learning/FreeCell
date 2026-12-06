package ru.freecell.model;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Немутабельная карта. */
public record Card(Suit suit, Rank rank) {

    /** Полная колода из 52 карт. */
    public static final List<Card> DECK = Arrays.stream(Suit.values())
            .flatMap(s -> Arrays.stream(Rank.values()).map(r -> new Card(s, r)))
            .toList();

    public Card { Objects.requireNonNull(suit); Objects.requireNonNull(rank); }

    /** @return числовое достоинство */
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

    /** @param text идентификатор (AS, 10h, kd) @return карта */
    public static Card parse(String text) {
        String t = Objects.requireNonNull(text).trim().toUpperCase();
        if (t.length() < 2) throw new IllegalArgumentException("не понял карту: " + text);
        Suit suit = Suit.bySymbol(t.charAt(t.length() - 1))
                .orElseThrow(() -> new IllegalArgumentException("масть в «" + text + "»"));
        Rank rank = Rank.byLabel(t.substring(0, t.length() - 1))
                .orElseThrow(() -> new IllegalArgumentException("достоинство в «" + text + "»"));
        return new Card(suit, rank);
    }

    @Override public String toString() { return id(); }
}