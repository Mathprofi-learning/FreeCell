package ru.freecell.model;

import java.util.List;

/** События механики (механика ничего не печатает — только возвращает события). */
public sealed interface GameEvent {
    // раздача
    record Dealt(int columns, int cells, int cards, boolean closedCards) implements GameEvent { }
    // перенос стопки
    record CardsMoved(List<Card> cards, Slot from, Slot to) implements GameEvent { }
    // карта в дом
    record CardHome(Card card, Slot from, int foundationRank) implements GameEvent { }
    // вскрытие карты
    record CardRevealed(Card card, int column) implements GameEvent { }
    // автосбор
    record AutoCollected(int cards) implements GameEvent { }
    // отмена хода
    record MoveUndone(Move move, int moveNumber) implements GameEvent { }
    //повтор хода
    record MoveRedone(Move move, int moveNumber) implements GameEvent { }
    //окончание партии
    record Finished(GameStatus status, FinishReason reason, int moveNumber) implements GameEvent { }
}