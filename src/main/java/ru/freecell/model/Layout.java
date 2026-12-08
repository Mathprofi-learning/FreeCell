package ru.freecell.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.stream.IntStream;

/** Стартовая раскладка (паттерн Factory через {@link #deal}). */
public record Layout(List<Column> columns, List<Card> cells, Map<Suit, Integer> foundations) {

    /** Число столбцов классики. */
    public static final int COLUMN_COUNT = 8;

    public Layout {
        columns = List.copyOf(columns);
        cells = Collections.unmodifiableList(new ArrayList<>(cells));
        if (columns.stream().anyMatch(Column::topHidden))
            throw new IllegalArgumentException("верхняя карта должна быть открыта");
        java.util.Set<Card> unique = new java.util.HashSet<>();
        columns.forEach(c -> unique.addAll(c.cards()));
        cells.stream().filter(Objects::nonNull).forEach(unique::add);
        int total = columns.stream().mapToInt(Column::size).sum()
                + (int) cells.stream().filter(Objects::nonNull).count()
                + foundations.values().stream().mapToInt(Integer::intValue).sum();
        if (unique.size() != total) throw new IllegalArgumentException("есть одинаковые карты");
    }

    /**
     * Классика: тасовка переданным генератором, раздача по кругу в 8 столбцов (7,7,7,7,6,6,6,6).
     * @param random единый генератор партии @param rules правила
     * @return раскладка на 52 карты
     */
    public static Layout deal(Random random, Rules rules) {
        Objects.requireNonNull(random); Objects.requireNonNull(rules);
        List<Card> deck = new ArrayList<>(Card.DECK);
        Collections.shuffle(deck, random);
        List<List<Card>> piles = IntStream.range(0, COLUMN_COUNT).mapToObj(i -> new ArrayList<Card>()).toList();
        for (int i = 0; i < deck.size(); i++) piles.get(i % COLUMN_COUNT).add(deck.get(i));
        List<Column> columns = piles.stream()
                .map(p -> rules.closedCards() ? Column.closed(p) : Column.of(p.toArray(new Card[0]))).toList();
        List<Card> cells = new ArrayList<>(Collections.nCopies(rules.cellCount(), (Card) null));
        return new Layout(columns, cells, Map.of());
    }
}