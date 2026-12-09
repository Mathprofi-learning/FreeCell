package ru.freecell.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static ru.freecell.model.Fixtures.*;

class EndGameTest {

    @Test @DisplayName("16. Победа: все карты в домах")
    void victory() {
        FreeCellGame g = game(new Rules(0, false, 200),
                Column.of(c("AC")), Column.of(c("AD")), Column.of(c("AH")), Column.of(c("AS")));
        g.apply(new Move.Home(col(0))); g.apply(new Move.Home(col(1))); g.apply(new Move.Home(col(2)));
        TurnResult last = g.apply(new Move.Home(col(3)));
        assertEquals(GameStatus.WON, last.status());
        assertEquals(FinishReason.VICTORY, last.events(GameEvent.Finished.class).get(0).reason());
    }

    @Test @DisplayName("17. Тупик: нет допустимых ходов")
    void deadlock() {
        Map<Suit, Integer> homes = Map.of(Suit.CLUBS, 10, Suit.DIAMONDS, 10, Suit.HEARTS, 10, Suit.SPADES, 10);
        List<Card> cells = List.of(c("KC"), c("KD"), c("KH"), c("KS"));
        FreeCellGame g = game(TEST, homes, cells,
                Column.of(c("QC")), Column.of(c("QD")), Column.of(c("QH")), Column.of(c("QS")));
        assertEquals(GameStatus.LOST, g.state().status());
        assertEquals(FinishReason.DEADLOCK, g.journal(GameEvent.Finished.class).get(0).reason());
        assertTrue(g.legalMoves().isEmpty());
    }

    @Test @DisplayName("18. Лимит ходов завершает партию")
    void moveLimit() {
        FreeCellGame g = game(new Rules(4, false, 1), Column.of(c("KC")), Column.empty());
        TurnResult last = g.apply(new Move.Transfer(col(0), 1, col(1)));
        assertEquals(GameStatus.LOST, last.status());
        assertEquals(FinishReason.MOVE_LIMIT, last.events(GameEvent.Finished.class).get(0).reason());
    }
}