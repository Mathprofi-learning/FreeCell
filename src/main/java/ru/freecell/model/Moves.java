package ru.freecell.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Ядро правил: проверка и применение ходов. Ввода-вывода не знает. */
public final class Moves {
    private Moves() { }

    /** Результат применения хода. */
    public record Outcome(GameState state, List<GameEvent> events) {
        public Outcome { events = List.copyOf(events); }
    }

    /** @param state снимок @param move ход @return нарушение или пусто, если ход допустим */
    public static Optional<String> validate(GameState state, Move move) {
        if (move instanceof Move.Transfer t) return validateTransfer(state, t);
        if (move instanceof Move.Home h) return validateHome(state, h.from());
        if (move instanceof Move.AutoCollect)
            return MoveGenerator.safeHomeMoves(state).isEmpty()
                    ? Optional.of("автосбор невозможен: безопасных карт нет") : Optional.empty();
        return Optional.of("неподдерживаемый ход");
    }

    /** @param state снимок @param move ход @return допустим ли ход */
    public static boolean isLegal(GameState state, Move move) { return validate(state, move).isEmpty(); }

    /**
     * Применяет ход.
     * @throws IllegalMoveException если ход нарушает правила (исходный снимок не меняется)
     */
    public static Outcome perform(GameState state, Move move) {
        Optional<String> error = validate(state, move);
        if (error.isPresent()) throw new IllegalMoveException(error.get());

        List<Column> columns = new ArrayList<>(state.columns());
        List<Card> cells = new ArrayList<>(state.cells());
        Map<Suit, Integer> homes = new EnumMap<>(state.foundations());
        List<GameEvent> events = new ArrayList<>();

        if (move instanceof Move.Transfer t) {
            List<GameEvent> reveals = new ArrayList<>();
            List<Card> group = take(columns, cells, t.from(), t.count(), reveals);
            if (t.to().kind() == Slot.Kind.CELL) cells.set(t.to().index(), group.get(0));
            else columns.set(t.to().index(), columns.get(t.to().index()).withCards(group));
            events.add(new GameEvent.CardsMoved(group, t.from(), t.to()));
            events.addAll(reveals);
        } else if (move instanceof Move.Home h) {
            sendHome(columns, cells, homes, h.from(), events);
        } else if (move instanceof Move.AutoCollect) {
            int collected = 0;
            while (true) {
                GameState cur = new GameState(state.moveNumber(), state.status(), state.rules(), columns, cells, homes);
                Optional<Move.Home> next = MoveGenerator.safeHomeMoves(cur).stream().findFirst();
                if (next.isEmpty()) break;
                sendHome(columns, cells, homes, next.get().from(), events);
                collected++;
            }
            events.add(new GameEvent.AutoCollected(collected));
        }
        return new Outcome(new GameState(state.moveNumber() + 1, state.status(), state.rules(), columns, cells, homes), events);
    }

    /** @param state снимок @param move ход @return состояние после хода (для бота) */
    public static GameState preview(GameState state, Move move) { return perform(state, move).state(); }

    /**
     * Доказанно безопасный автосбор: ранг ≤ 2, либо оба противоположных цвета собрали ранг−1.
     * @param state снимок @param card кандидат @return можно ли отправить без риска
     */
    public static boolean isSafeToCollect(GameState state, Card card) {
        int rank = card.value();
        if (rank <= 2) return true;
        return Arrays.stream(Suit.values())
                .filter(s -> s.red() != card.suit().red())
                .allMatch(s -> state.foundationRank(s) >= rank - 1);
    }

    private static List<Card> take(List<Column> columns, List<Card> cells, Slot from, int count, List<GameEvent> reveals) {
        if (from.kind() == Slot.Kind.CELL) {
            Card card = cells.get(from.index());
            cells.set(from.index(), null);
            return List.of(card);
        }
        Column column = columns.get(from.index());
        List<Card> group = List.copyOf(column.tail(count));
        Column rest = column.withoutTop(count);
        if (rest.topHidden()) {
            rest = rest.revealTop();
            reveals.add(new GameEvent.CardRevealed(rest.top().orElseThrow(), from.index()));
        }
        columns.set(from.index(), rest);
        return group;
    }

    private static void sendHome(List<Column> columns, List<Card> cells, Map<Suit, Integer> homes, Slot from, List<GameEvent> events) {
        List<GameEvent> reveals = new ArrayList<>();
        Card card = take(columns, cells, from, 1, reveals).get(0);
        int rank = homes.getOrDefault(card.suit(), 0) + 1;
        homes.put(card.suit(), rank);
        events.add(new GameEvent.CardHome(card, from, rank));
        events.addAll(reveals);
    }

    private static Optional<String> checkSlot(GameState state, Slot slot) {
        int limit = slot.kind() == Slot.Kind.COLUMN ? state.columnCount() : state.rules().cellCount();
        return slot.index() >= limit ? Optional.of("нет места " + slot) : Optional.empty();
    }

    private static Optional<String> validateTransfer(GameState state, Move.Transfer t) {
        Optional<String> bad = checkSlot(state, t.from()); if (bad.isPresent()) return bad;
        bad = checkSlot(state, t.to()); if (bad.isPresent()) return bad;
        if (t.count() < 1) return Optional.of("число карт должно быть ≥ 1");
        if (t.from().equals(t.to())) return Optional.of("источник и приёмник совпадают");

        List<Card> group;
        if (t.from().kind() == Slot.Kind.COLUMN) {
            Column source = state.column(t.from().index());
            if (source.isEmpty()) return Optional.of("столбец " + t.from() + " пуст");
            if (t.count() > source.faceUpCount()) return Optional.of("нельзя двигать закрытые карты");
            if (t.count() > source.runLength()) return Optional.of("стопка не убывающая разноцветная");
            group = source.tail(t.count());
        } else {
            if (t.count() != 1) return Optional.of("из ячейки берётся одна карта");
            Optional<Card> card = state.cell(t.from().index());
            if (card.isEmpty()) return Optional.of("ячейка " + t.from() + " пуста");
            group = List.of(card.get());
        }

        if (t.to().kind() == Slot.Kind.CELL) {
            if (t.from().kind() == Slot.Kind.CELL) return Optional.of("ячейка → ячейка нельзя");
            if (t.count() != 1) return Optional.of("в ячейку одна карта");
            if (state.cell(t.to().index()).isPresent()) return Optional.of("ячейка " + t.to() + " занята");
            return Optional.empty();
        }

        int capacity = state.maxMovableTo(t.to().index());
        if (t.count() > capacity) return Optional.of("можно перенести не больше " + capacity + " карт");
        Column target = state.column(t.to().index());
        if (!target.isEmpty() && !group.get(0).canBePlacedOn(target.top().orElseThrow()))
            return Optional.of(group.get(0).id() + " нельзя положить на " + target.top().orElseThrow().id());
        return Optional.empty();
    }

    private static Optional<String> validateHome(GameState state, Slot from) {
        Optional<String> bad = checkSlot(state, from); if (bad.isPresent()) return bad;
        Optional<Card> found = state.cardAt(from);
        if (found.isEmpty()) return Optional.of("в " + from + " нет карты");
        Card card = found.get();
        int expected = state.foundationRank(card.suit()) + 1;
        if (expected > 13) return Optional.of("дом " + card.suit().symbol() + " заполнен");
        if (card.value() != expected) return Optional.of("в дом " + card.suit().symbol() + " нужна карта " + expected);
        return Optional.empty();
    }
}