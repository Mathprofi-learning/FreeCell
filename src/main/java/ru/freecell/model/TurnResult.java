package ru.freecell.model;

import java.util.List;

/** Результат хода: состояние и события (то, что механика возвращает наружу). */
public record TurnResult(int moveNumber, GameStatus status, List<GameEvent> events, GameState state) {
    public TurnResult { events = List.copyOf(events); }
    /** @param type тип события @param <T> подтип @return события этого типа (обобщённый метод) */
    public <T extends GameEvent> List<T> events(Class<T> type) {
        return events.stream().filter(type::isInstance).map(type::cast).toList();
    }
}