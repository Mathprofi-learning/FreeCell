package ru.freecell.model;

import java.util.List;

/** События механики (механика ничего не печатает — только возвращает события). */
public sealed interface GameEvent {
    record Dealt(int columns, int cells, int cards, boolean closedCards) implements GameEvent { }
    record CardsMoved(List<Card> cards, Slot from, Slot to) implements GameEvent {
        public CardsMoved { cards = List.copyOf(cards); } }
    record CardHome(Card card, Slot from, int foundationRank) implements GameEvent { }
    record CardRevealed(Card card, int column) implements GameEvent { }
    record AutoCollected(int cards) implements GameEvent { }
    record MoveUndone(Move move, int moveNumber) implements GameEvent { }
    record MoveRedone(Move move, int moveNumber) implements GameEvent { }
    record Finished(GameStatus status, FinishReason reason, int moveNumber) implements GameEvent { }
}