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
        if (columns.stream().anyMatch(c -> c.topHidden()))
            throw new IllegalArgumentException("верхняя карта столбца должна быть открыта");
        EnumMap<Suit, Integer> homes = new EnumMap<>(Suit.class);
        for (Suit s : Suit.values())
            homes.put(s, foundations.getOrDefault(s, 0));
        foundations = Collections.unmodifiableMap(homes);
    }

    /** @return число столбцов */
    public int columnCount() { return columns.size(); }
    /** @param i индекс @return столбец */
    public Column column(int i) { return columns.get(i); }
    /** @param i индекс @return карта ячейки, если она занята */
    public Optional<Card> cell(int i) { return Optional.ofNullable(cells.get(i)); }
    /** @param slot адрес @return карта в столбце или ячейке */
    public Optional<Card> cardAt(Slot slot) {
        return slot.kind() == Slot.Kind.COLUMN ? column(slot.index()).top() : cell(slot.index());
    }
    /** @param suit масть @return достоинство вершины дома (0 — дом пуст) */
    public int foundationRank(Suit suit) { return foundations.get(suit); }
    /** @return сколько карт уже в домах */
    public int cardsAtHome() { return foundations.values().stream().mapToInt(n -> n.intValue()).sum(); }

    /** @return сошёлся ли пасьянс: в столбцах и ячейках не осталось карт */
    public boolean won() {
        return columns.stream().allMatch(c -> c.isEmpty()) && cells.stream().allMatch(c -> c == null);
    }
    /** @return завершена ли партия (победа или поражение) */
    public boolean finished() { return status.finished(); }

    /** @return все карты партии, включая лежащие в домах (проверка сохранности колоды) */
    public List<Card> allCards() {
        List<Card> all = new ArrayList<>();
        columns.forEach(c -> all.addAll(c.cards()));
        cells.stream().filter(Objects::nonNull).forEach(all::add);
        foundations.forEach((s, r) -> {
            for (int v = 1; v <= r; v++) all.add(new Card(s, Rank.byValue(v).orElseThrow()));
        });
        return all;
    }

    /** @param targetColumn столбец-приёмник @return максимальный размер переносимой стопки */
    public int maxMovableTo(int targetColumn) {
        int freeCells = (int) cells.stream().filter(Objects::isNull).count();
        int freeColumns = (int) columns.stream().filter(Column::isEmpty).count();
        return rules.maxMovable(freeCells, freeColumns, column(targetColumn).isEmpty());
    }

    /** @return канонический ключ позиции (столбцы и ячейки взаимозаменяемы) */
    public String signature() {
        String homes = Arrays.stream(Suit.values()).map(s -> s.symbol() + ":" + foundationRank(s))
                .collect(Collectors.joining(","));
        String cols = columns.stream().map(c -> c.cards().stream().map(Card::id).collect(Collectors.joining("-")))
                .sorted().collect(Collectors.joining("|"));
        String free = cells.stream().map(c -> c == null ? "-" : c.id()).sorted().collect(Collectors.joining(","));
        return homes + "#" + cols + "#" + free;
    }

    /** @param newStatus новый статус @return копия снимка с другим статусом */
    public GameState withStatus(GameStatus newStatus) {
        return new GameState(moveNumber, newStatus, rules, columns, cells, foundations);
    }
}