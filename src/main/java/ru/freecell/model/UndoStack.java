package ru.freecell.model;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

/** Обобщённый стек для отмены/повтора (паттерн Memento + обобщённые типы). */
public final class UndoStack<T> {
    private final Deque<T> items = new ArrayDeque<>();
    /** @param item элемент на вершину */
    public void push(T item) { items.addLast(item); }
    /** @return снятый с вершины элемент */
    public Optional<T> pop() { return Optional.ofNullable(items.pollLast()); }
    /** @return вершина без снятия */
    public Optional<T> peek() { return Optional.ofNullable(items.peekLast()); }
    /** @return размер */
    public int size() { return items.size(); }
    /** @return пуст ли */
    public boolean isEmpty() { return items.isEmpty(); }
    /** Очищает стек. */
    public void clear() { items.clear(); }
    /** @return список от основания к вершине */
    public List<T> toList() { return List.copyOf(items); }
}