package ru.freecell.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Стартовая раскладка (паттерн Factory через {@link #deal}). */
public record Layout(List<Column> columns, List<Card> cells, Map<Suit, Integer> foundations) {

    /** Число столбцов классики. */
    public static final int COLUMN_COUNT = 8;

    public Layout {
        columns = List.copyOf(columns);
        cells = Collections.unmodifiableList(new ArrayList<>(cells));
        foundations = Map.copyOf(foundations);
    }

    /**
     * Классика: тасовка переданным генератором, раздача по кругу в 8 столбцов (7,7,7,7,6,6,6,6).
     * @param random единый генератор партии @param rules правила
     * @return раскладка на 52 карты
     */
    public static Layout deal(Random random, Rules rules) {
        List<Card> deck = new ArrayList<>(Card.DECK);
        Collections.shuffle(deck, random);
        List<List<Card>> piles = new ArrayList<>();
        for (int i = 0; i < COLUMN_COUNT; i++) piles.add(new ArrayList<>());
        for (int i = 0; i < deck.size(); i++) piles.get(i % COLUMN_COUNT).add(deck.get(i));
        List<Column> columns = piles.stream()
                .map(p -> rules.closedCards() ? Column.closed(p) : new Column(p, 0)).toList();
        return new Layout(columns, Collections.nCopies(rules.cellCount(), (Card) null), Map.of());
    }
}