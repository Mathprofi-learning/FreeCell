package ru.freecell.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

/** Автопилот игрока (паттерн Strategy). */
@FunctionalInterface
public interface SolitaireBot {
    /** @param state снимок @param random единый генератор @return ход или пусто */
    Optional<Move> choose(GameState state, Random random);

    /** @return жадный бот: автосбор, затем лучшие перекладывания без повторов позиций */
    static SolitaireBot greedy() {
        return new SolitaireBot() {
            private final Set<String> seen = new HashSet<>();
            @Override public Optional<Move> choose(GameState state, Random random) {
                List<Move> candidates = new ArrayList<>();
                if (!MoveGenerator.safeHomeMoves(state).isEmpty()) candidates.add(new Move.AutoCollect());
                // лямбда + компаратор: сначала вскрытие, потом освобождение столбца
                candidates.addAll(MoveGenerator.transfers(state).stream()
                        .filter(t -> !pointless(state, t))
                        .sorted(Comparator.comparingInt(t -> priority(state, t)))
                        .toList());
                for (Move move : candidates)
                    if (seen.add(Moves.preview(state, move).signature())) return Optional.of(move);
                return Optional.empty();
            }
            private boolean pointless(GameState s, Move.Transfer t) {
                return t.from().kind() == Slot.Kind.COLUMN && t.to().kind() == Slot.Kind.COLUMN
                        && s.column(t.to().index()).isEmpty() && t.count() == s.column(t.from().index()).size();
            }
            private int priority(GameState s, Move.Transfer t) {
                Column c = s.column(t.from().index());
                if (t.count() == c.faceUpCount() && c.hidden() > 0) return 0;
                if (t.count() == c.size()) return 1;
                return 2;
            }
        };
    }
}