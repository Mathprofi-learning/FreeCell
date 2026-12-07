package ru.freecell.model;

/** Статус партии (паттерн State). */
public enum GameStatus {
    RUNNING { @Override public void ensurePlayable() { } },
    WON { @Override public void ensurePlayable() { throw new IllegalMoveException("партия уже выиграна"); } },
    LOST { @Override public void ensurePlayable() { throw new IllegalMoveException("партия завершена проигрышем"); } };
    /** @throws IllegalMoveException если ходы запрещены */
    public abstract void ensurePlayable();
    /** @return завершена ли партия */
    public boolean finished() { return this != RUNNING; }
}