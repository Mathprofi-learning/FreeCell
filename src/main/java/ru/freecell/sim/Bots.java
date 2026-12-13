package ru.freecell.sim;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import ru.freecell.model.*;

/** Фабрика стратегий: на каждую партию — новый экземпляр. */
public final class Bots {

    public static final List<String> NAMES = List.of("greedy", "random");

    private Bots() { }

    /** Создаёт бота по имени; неизвестное имя — исключение. */
    public static SolitaireBot create(String name) {
        return switch (name) {
            case "greedy" -> SolitaireBot.greedy();
            case "random" -> Bots::randomMove;
            default -> throw new IllegalArgumentException("неизвестный бот: " + name);
        };
    }

    private static Optional<Move> randomMove(GameState s, Random rnd) {
        if (!MoveGenerator.safeHomeMoves(s).isEmpty()) return Optional.of(new Move.AutoCollect());
        List<Move> ms = MoveGenerator.legalMoves(s);
        return ms.isEmpty() ? Optional.empty() : Optional.of(ms.get(rnd.nextInt(ms.size())));
    }
}