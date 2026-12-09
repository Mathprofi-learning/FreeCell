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
        return moves;
    }

    /** @param state снимок @return отправки в дом, безопасные по {@link Moves#isSafeToCollect} */
    public static List<Move.Home> safeHomeMoves(GameState state) {
        return homeMoves(state).stream()
                .filter(h -> Moves.isSafeToCollect(state, state.cardAt(h.from()).orElseThrow()))
                .toList();
    }

    /** @param state снимок @return все допустимые перекладывания карт и стопок */
    public static List<Move.Transfer> transfers(GameState state) {
        List<Move.Transfer> result = new ArrayList<>();
        List<Slot> slots = slots(state);
        for (Slot from : slots) {
            int max = from.kind() == Slot.Kind.COLUMN ? state.column(from.index()).runLength() : 1;
            for (Slot to : slots)
                for (int count = 1; count <= max; count++) {
                    Move.Transfer t = new Move.Transfer(from, count, to);
                    if (Moves.isLegal(state, t)) result.add(t);
                }
        }
        return result;
    }

    private static List<Move.Home> homeMoves(GameState state) {
        List<Move.Home> moves = new ArrayList<>();
        for (Slot slot : slots(state)) {
            Move.Home h = new Move.Home(slot);
            if (Moves.isLegal(state, h)) moves.add(h);
        }
        return moves;
    }

    private static List<Slot> slots(GameState state) {
        List<Slot> slots = new ArrayList<>();
        for (int i = 0; i < state.columnCount(); i++) slots.add(Slot.column(i));
        for (int i = 0; i < state.rules().cellCount(); i++) slots.add(Slot.cell(i));
        return slots;
    }
}