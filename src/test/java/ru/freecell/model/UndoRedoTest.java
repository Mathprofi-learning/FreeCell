package ru.freecell.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static ru.freecell.model.Fixtures.*;

class UndoRedoTest {

    @Test @DisplayName("13. Отмена возвращает точный снимок")
    void undoRestores() {
        FreeCellGame g = game(Column.closed(List.of(c("KD"), c("4C"))), Column.of(c("5D")));
        GameState before = g.state();
        g.apply(new Move.Transfer(col(0), 1, col(1)));
        g.undo();
        assertEquals(before, g.state());
    }

    @Test @DisplayName("14. Повтор восстанавливает состояние после хода")
    void redoReapplies() {
        FreeCellGame g = game(Column.closed(List.of(c("KD"), c("4C"))), Column.of(c("5D")));
        GameState after = g.apply(new Move.Transfer(col(0), 1, col(1))).state();
        g.undo();
        g.redo();
        assertEquals(after, g.state());
    }

    @Test @DisplayName("15. Новый ход очищает стек повтора; отмена без истории — исключение")
    void redoClearedAndEmptyUndo() {
        FreeCellGame g = game(Column.of(c("AC")), Column.of(c("2D")));
        assertThrows(IllegalMoveException.class, g::undo);
        g.apply(new Move.Transfer(col(0), 1, cell(0)));
        g.undo();
        assertTrue(g.canRedo());
        g.apply(new Move.Home(col(0)));
        assertFalse(g.canRedo());
        assertThrows(IllegalMoveException.class, g::redo);
    }
}