package ru.freecell.sim;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import ru.freecell.model.*;

/** Партия и журнал успешных команд. Одно зерно на всю партию. */
public final class Session {

    private final FreeCellGame game;
    private final long seed;
    private final Random random;
    private final List<String> journal = new ArrayList<>();

    public Session(long seed, Rules rules) {
        this.seed = seed;
        this.random = new Random(seed);
        this.game = FreeCellGame.builder().seed(seed).rules(rules).build();
    }

    public long seed() { return seed; }
    public Random random() { return random; }
    public GameState state() { return game.state(); }
    /** Копия журнала — снаружи его не испортить. */
    public List<String> journal() { return List.copyOf(journal); }

    /** Применяет ход, записывая его командой в журнал. */
    public TurnResult apply(Move move) { return execute(Commands.of(move)); }

    /** Выполняет команду; в журнал попадает только успешная. */
    public TurnResult execute(String command) {
        String cmd = command.trim().toLowerCase();
        TurnResult r = switch (cmd.split("\\s+")[0]) {
            case "undo" -> game.undo();
            case "redo" -> game.redo();
            default -> game.apply(Commands.parse(cmd));
        };
        journal.add(cmd);
        return r;
    }
}