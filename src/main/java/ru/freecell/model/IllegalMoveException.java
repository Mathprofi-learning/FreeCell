package ru.freecell.model;

/** Недопустимый ход; состояние при этом не меняется. */
public class IllegalMoveException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    /** @param message причина отказа */
    public IllegalMoveException(String message) { super(message); }
}