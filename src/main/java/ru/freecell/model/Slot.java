package ru.freecell.model;

/** Адрес: столбец или свободная ячейка (индексы с нуля). */
public record Slot(Kind kind, int index) {
    /** Тип места. */
    public enum Kind { COLUMN, CELL }
    public Slot { if (index < 0) throw new IllegalArgumentException("index < 0"); }
    /** @param index индекс столбца @return адрес столбца */
    public static Slot column(int index) { return new Slot(Kind.COLUMN, index); }
    /** @param index индекс ячейки @return адрес ячейки */
    public static Slot cell(int index) { return new Slot(Kind.CELL, index); }
    @Override public String toString() { return (kind == Kind.COLUMN ? "c" : "f") + index; }
}