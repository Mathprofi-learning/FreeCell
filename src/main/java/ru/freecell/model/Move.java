package ru.freecell.model;

import java.util.Objects;

/** Ход как объект-команда (паттерн Command). */
public sealed interface Move {
    /** Перенос связной стопки из from в to. */
    record Transfer(Slot from, int count, Slot to) implements Move {
        public Transfer { Objects.requireNonNull(from); Objects.requireNonNull(to); }
    }
    /** Отправка верхней карты в дом её масти. */
    record Home(Slot from) implements Move { public Home { Objects.requireNonNull(from); } }
    /** Автосбор безопасных карт в дома одним ходом. */
    record AutoCollect() implements Move { }
}