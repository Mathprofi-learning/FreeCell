package ru.freecell.model;

import java.util.ArrayList;
import java.util.List;

/** Полная детерминированная генерация допустимых ходов. */
public final class MoveGenerator {
    private MoveGenerator() { }

    /** @param state снимок @return ходы в дом, затем перекладывания (автосбор не включается) */
    public static List<Move> legalMoves(GameState state) {
        List<Move> moves = new ArrayList<>(homeMoves(state));
        moves.addAll(transfers(state));
        return List.copyOf(moves);
    }

    /** @param state снимок @return допустимые отправки в дом */
    public static List<Move.Home> homeMoves(GameState state) {
        List<Move.Home> moves = new ArrayList<>();
        for (int i = 0; i < state.columnCount(); i++) {
            Move.Home h = new Move.Home(Slot.column(i));
            if (Moves.isLegal(state, h)) moves.add(h);
        }
        for (int i = 0; i < state.rules().cellCount(); i++) {
            Move.Home h = new Move.Home(Slot.cell(i));
            if (Moves.isLegal(state, h)) moves.add(h);
        }
        return List.copyOf(moves);
    }

    /** @param state снимок @return отправки в дом, безопасные по {@link Moves#isSafeToCollect} */
    public static List<Move.Home> safeHomeMoves(GameState state) {
        return homeMoves(state).stream()
                .filter(h -> state.cardAt(h.from()).filter(c -> Moves.isSafeToCollect(state, c)).isPresent())
                .toList();
    }

    /** @param state снимок @return все допустимые перекладывания */
    public static List<Move.Transfer> transfers(GameState state) {
        List<Move.Transfer> result = new ArrayList<>();
        List<Integer> freeCells = new ArrayList<>();
        for (int i = 0; i < state.rules().cellCount(); i++) if (state.cell(i).isEmpty()) freeCells.add(i);

        for (int from = 0; from < state.columnCount(); from++) {
            int run = state.column(from).runLength();
            for (int to = 0; to < state.columnCount(); to++) {
                if (to == from) continue;
                for (int count = 1; count <= run; count++) {
                    Move.Transfer t = new Move.Transfer(Slot.column(from), count, Slot.column(to));
                    if (Moves.isLegal(state, t)) result.add(t);
                }
            }
            for (int cell : freeCells) {
                Move.Transfer t = new Move.Transfer(Slot.column(from), 1, Slot.cell(cell));
                if (Moves.isLegal(state, t)) result.add(t);
            }
        }
        for (int cell = 0; cell < state.rules().cellCount(); cell++) {
            if (state.cell(cell).isEmpty()) continue;
            for (int to = 0; to < state.columnCount(); to++) {
                Move.Transfer t = new Move.Transfer(Slot.cell(cell), 1, Slot.column(to));
                if (Moves.isLegal(state, t)) result.add(t);
            }
        }
        return List.copyOf(result);
    }
}