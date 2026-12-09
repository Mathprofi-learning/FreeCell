package ru.freecell.model;

/** Ход как объект-команда (паттерн Command). */
public sealed interface Move {

    /** Перенос связной стопки: {@code count} карт из {@code from} в {@code to}. */
    record Transfer(Slot from, int count, Slot to) implements Move { }

    /** Отправка верхней карты источника в дом её масти. */
    record Home(Slot from) implements Move { }

    /** Автосбор безопасных карт в дома одним ходом. */
    record AutoCollect() implements Move { }
}