package ru.freecell.model;

/** Статус партии. */
public enum GameStatus {
    RUNNING, WON, LOST;

    /** @throws IllegalMoveException если партия завершена и ходы запрещены */
    public void ensurePlayable() {
        if (finished()) throw new IllegalMoveException("партия завершена");
    }

    /** @return завершена ли партия */
    public boolean finished() { return this != RUNNING; }
}