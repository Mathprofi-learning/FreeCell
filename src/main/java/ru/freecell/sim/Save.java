package ru.freecell.sim;

import java.util.List;
import java.util.Map;
import ru.freecell.model.*;

/**
 * Содержимое файла сохранения: только простые типы, модель Jackson не отдаётся.
 * Карты пишутся короткими id ("AS", "10H"), null в cells — пустая ячейка.
 */
public record Save(long seed, Rules rules, int moveNumber, GameStatus status,
                   List<Pile> columns, List<String> cells,
                   Map<Suit, Integer> foundations, List<String> journal) {

    /** Столбец в файле: карты снизу вверх и число закрытых снизу. */
    public record Pile(List<String> cards, int hidden) { }

    /** Снимок партии → формат файла. */
    public static Save of(long seed, GameState s, List<String> journal) {
        return new Save(seed, s.rules(), s.moveNumber(), s.status(),
                s.columns().stream()
                        .map(c -> new Pile(c.cards().stream().map(Card::id).toList(), c.hidden())).toList(),
                s.cells().stream().map(c -> c == null ? null : c.id()).toList(),
                s.foundations(), List.copyOf(journal));
    }

    /** Формат файла → снимок; инварианты проверит конструктор GameState. */
    public GameState toState() {
        return new GameState(moveNumber, status, rules,
                columns.stream()
                        .map(p -> new Column(p.cards().stream().map(Card::parse).toList(), p.hidden())).toList(),
                cells.stream().map(id -> id == null ? null : Card.parse(id)).toList(),
                foundations);
    }
}