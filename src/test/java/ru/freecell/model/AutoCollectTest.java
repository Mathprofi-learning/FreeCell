package ru.freecell.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static ru.freecell.model.Fixtures.*;

class AutoCollectTest {

    @Test @DisplayName("11. Автосбор собирает безопасное одним ходом и выигрывает")
    void autoCollectWins() {
        FreeCellGame g = game(new Rules(0, false, 200),
                Column.of(c("AC")), Column.of(c("AD")), Column.of(c("2C")));
        TurnResult r = g.apply(new Move.AutoCollect());
        assertEquals(3, r.events(GameEvent.CardHome.class).size());
        assertEquals(1, r.state().moveNumber());
        assertEquals(GameStatus.WON, r.status());
    }

    @Test @DisplayName("12. Автосбор без безопасных карт отклоняется")
    void autoCollectRejected() {
        Map<Suit, Integer> homes = Map.of(Suit.CLUBS, 2, Suit.DIAMONDS, 2, Suit.HEARTS, 1, Suit.SPADES, 2);
        FreeCellGame g = game(TEST, homes, List.of(), Column.of(c("3S")));
        assertThrows(IllegalMoveException.class, () -> g.apply(new Move.AutoCollect()));
    }
}