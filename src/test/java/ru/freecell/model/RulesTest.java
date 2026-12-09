package ru.freecell.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static ru.freecell.model.Fixtures.*;

class RulesTest {

    private static final Rules R0 = new Rules(0, false, 200);
    private static final Rules R1 = new Rules(1, false, 200);

    @Test @DisplayName("1. Карта кладётся на карту другого цвета на 1 старше")
    void legalTransfer() {
        FreeCellGame g = game(Column.of(c("AC")), Column.of(c("2D")));
        TurnResult r = g.apply(new Move.Transfer(col(0), 1, col(1)));
        assertEquals(List.of(c("2D"), c("AC")), r.state().column(1).cards());
        assertEquals(1, r.state().moveNumber());
    }

    @Test @DisplayName("2. Тот же цвет запрещён")
    void sameColourRejected() {
        FreeCellGame g = game(Column.of(c("AS")), Column.of(c("2C")));
        assertThrows(IllegalMoveException.class, () -> g.apply(new Move.Transfer(col(0), 1, col(1))));
    }

    @Test @DisplayName("3. Несоседнее достоинство запрещено")
    void wrongRankRejected() {
        FreeCellGame g = game(Column.of(c("AC")), Column.of(c("3D")));
        assertThrows(IllegalMoveException.class, () -> g.apply(new Move.Transfer(col(0), 1, col(1))));
    }

    @Test @DisplayName("4. Без ячеек стопка из 2 карт не переносится")
    void runNeedsFreeCell() {
        FreeCellGame g = game(R0, Column.of(c("5D"), c("4C")), Column.of(c("6C")), Column.of(c("KD")));
        IllegalMoveException ex = assertThrows(IllegalMoveException.class,
                () -> g.apply(new Move.Transfer(col(0), 2, col(1))));
        assertTrue(ex.getMessage().contains("не больше 1"));
    }

    @Test @DisplayName("5. Одна ячейка позволяет перенести 2 карты")
    void oneFreeCellAllowsRun() {
        FreeCellGame g = game(R1, Column.of(c("5D"), c("4C")), Column.of(c("6C")), Column.of(c("KD")));
        assertEquals(List.of(c("6C"), c("5D"), c("4C")),
                g.apply(new Move.Transfer(col(0), 2, col(1))).state().column(1).cards());
    }

    @Test @DisplayName("6. Закрытые карты двигать нельзя")
    void hiddenCannotMove() {
        FreeCellGame g = game(Column.closed(List.of(c("KD"), c("5D"), c("4C"))), Column.of(c("5H")));
        assertThrows(IllegalMoveException.class, () -> g.apply(new Move.Transfer(col(0), 2, col(1))));
    }

    @Test @DisplayName("7. Ячейка → ячейка запрещена")
    void cellToCellRejected() {
        FreeCellGame g = game(TEST, List.of(c("AC")), Column.of(c("2D")));
        assertThrows(IllegalMoveException.class, () -> g.apply(new Move.Transfer(cell(0), 1, cell(1))));
    }

    @Test @DisplayName("8. Недопустимый ход не меняет состояние и историю")
    void illegalKeepsState() {
        FreeCellGame g = game(Column.of(c("AS")), Column.of(c("2C")));
        GameState before = g.state();
        assertThrows(IllegalMoveException.class, () -> g.apply(new Move.Transfer(col(0), 1, col(1))));
        assertEquals(before, g.state());
        assertTrue(g.history().isEmpty());
    }

    @Test @DisplayName("9. Туз уходит в пустой дом")
    void homeAce() {
        FreeCellGame g = game(Column.of(c("AC")), Column.of(c("KD")));
        assertEquals(1, g.apply(new Move.Home(col(0))).state().foundationRank(Suit.CLUBS));
    }

    @Test @DisplayName("10. Порядок в доме соблюдается")
    void homeOrder() {
        FreeCellGame g = game(Column.of(c("AC")), Column.of(c("3C")));
        g.apply(new Move.Home(col(0)));
        assertThrows(IllegalMoveException.class, () -> g.apply(new Move.Home(col(1))));
    }
}