package ru.freecell.model;

import java.util.ArrayDeque;
import java.util.Optional;

/** Обобщённый стек для отмены/повтора (паттерн Memento + обобщённые типы). */
public final class UndoStack<T> {

    private final ArrayDeque<T> items = new ArrayDeque<>();

    /** @param item элемент, кладётся на вершину */
    public void push(T item) { items.addLast(item); }

    /** @return снятый с вершины элемент, если стек не пуст */
    public Optional<T> pop() { return Optional.ofNullable(items.pollLast()); }

    /** @return пуст ли стек */
    public boolean isEmpty() { return items.isEmpty(); }

    /** Удаляет все элементы. */
    public void clear() { items.clear(); }
}