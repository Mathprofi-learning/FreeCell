package ru.freecell.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static ru.freecell.model.Fixtures.*;

class ClosedCardsTest {

    @Test @DisplayName("19. Снятие последней открытой карты вскрывает следующую")
    void revealOnRemoval() {
        FreeCellGame g = game(Column.closed(List.of(c("KD"), c("4C"))), Column.of(c("5D")));
        TurnResult r = g.apply(new Move.Transfer(col(0), 1, col(1)));
        assertEquals(Column.of(c("KD")), r.state().column(0));
        assertEquals(1, r.events(GameEvent.CardRevealed.class).size());
        assertEquals(c("KD"), r.events(GameEvent.CardRevealed.class).get(0).card());
    }
}