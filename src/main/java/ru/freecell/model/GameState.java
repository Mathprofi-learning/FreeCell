package ru.freecell.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/** Немутабельный снимок партии. В {@code cells} элемент {@code null} — пустая ячейка. */
public record GameState(int moveNumber, GameStatus status, Rules rules,
                        List<Column> columns, List<Card> cells, Map<Suit, Integer> foundations) {

    public GameState {
        columns = List.copyOf(columns);
        cells = Collections.unmodifiableList(new ArrayList<>(cells));
        if (cells.size() != rules.cellCount())
            throw new IllegalArgumentException("ячеек " + cells.size() + ", нужно " + rules.cellCount());
        EnumMap<Suit, Integer> homes = new EnumMap<>(Suit.class);
        for (Suit s : Suit.values()) {
            int r = foundations.getOrDefault(s, 0);
            if (r < 0 || r > 13) throw new IllegalArgumentException("дом " + s);
            homes.put(s, r);
        }
        foundations = Collections.unmodifiableMap(homes);
        if (columns.stream().anyMatch(Column::topHidden))
            throw new IllegalArgumentException("верхняя карта столбца должна быть открыта");
    }

    /** @return число столбцов */
    public int columnCount() { return columns.size(); }
    /** @param i индекс @return столбец */
    public Column column(int i) { return columns.get(i); }
    /** @param i индекс @return карта ячейки */
    public Optional<Card> cell(int i) { return Optional.ofNullable(cells.get(i)); }
    /** @param slot адрес @return карта в столбце/ячейке */
    public Optional<Card> cardAt(Slot slot) {
        return slot.kind() == Slot.Kind.COLUMN ? column(slot.index()).top() : cell(slot.index());
    }
    /** @return число пустых ячеек */
    public int emptyCellCount() { return (int) cells.stream().filter(Objects::isNull).count(); }
    /** @return число пустых столбцов */
    public int emptyColumnCount() { return (int) columns.stream().filter(Column::isEmpty).count(); }
    /** @param suit масть @return достоинство вершины дома (0 — пуст) */
    public int foundationRank(Suit suit) { return foundations.getOrDefault(suit, 0); }
    /** @return сколько карт в домах */
    public int cardsAtHome() { return foundations.values().stream().mapToInt(Integer::intValue).sum(); }
    /** @return сошёлся ли пасьянс */
    public boolean won() { return columns.stream().allMatch(Column::isEmpty) && cells.stream().allMatch(Objects::isNull); }

    /** @return все карты партии, включая дома (проверка сохранности колоды) */
    public List<Card> allCards() {
        List<Card> all = new ArrayList<>();
        columns.forEach(c -> all.addAll(c.cards()));
        cells.stream().filter(Objects::nonNull).forEach(all::add);
        foundations.forEach((s, r) -> { for (int v = 1; v <= r; v++) all.add(new Card(s, Rank.byValue(v).orElseThrow())); });
        return List.copyOf(all);
    }

    /** @param targetColumn столбец-приёмник @return максимальный размер переносимой стопки */
    public int maxMovableTo(int targetColumn) {
        return rules.maxMovable(emptyCellCount(), emptyColumnCount(), column(targetColumn).isEmpty());
    }

    /** @return канонический ключ позиции (столбцы и ячейки взаимозаменяемы) */
    public String signature() {
        String homes = Arrays.stream(Suit.values()).map(s -> s.symbol() + ":" + foundationRank(s)).collect(Collectors.joining(","));
        String cols = columns.stream().map(c -> c.cards().stream().map(Card::id).collect(Collectors.joining("-")))
                .sorted().collect(Collectors.joining("|"));
        String free = cells.stream().map(c -> c == null ? "-" : c.id()).sorted().collect(Collectors.joining(","));
        return homes + "#" + cols + "#" + free;
    }

    /** @param newStatus новый статус @return копия */
    public GameState withStatus(GameStatus newStatus) {
        return new GameState(moveNumber, newStatus, rules, columns, cells, foundations);
    }
}