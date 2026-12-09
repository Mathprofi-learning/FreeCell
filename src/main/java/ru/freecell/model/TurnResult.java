package ru.freecell.model;

import java.util.List;

/** Результат хода: события и снимок состояния (номер хода и статус берутся из снимка). */
public record TurnResult(List<GameEvent> events, GameState state) {

    public TurnResult { events = List.copyOf(events); }

    /** @return статус партии после хода */
    public GameStatus status() { return state.status(); }

    /** @param type тип события @param <T> подтип @return события этого типа (обобщённый метод) */
    public <T extends GameEvent> List<T> events(Class<T> type) {
        return events.stream().filter(type::isInstance).map(type::cast).toList();
    }
}