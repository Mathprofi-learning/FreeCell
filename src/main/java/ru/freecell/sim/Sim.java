package ru.freecell.sim;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import ru.freecell.model.*;

/** Прогон одной партии ботом. В консоль ничего не печатает. */
public final class Sim {

    /** Итог партии без времени — результаты детерминированы. RUNNING = бот упёрся в повторы. */
    public record Report(String bot, long seed, int moves, GameStatus status, int home) { }

    private Sim() { }

    /** Играет партию; если log != null — пишет журнал команд и итог в файл. */
    public static Report play(String botName, long seed, Rules rules, Path log) {
        Session s = new Session(seed, rules);
        SolitaireBot bot = Bots.create(botName);
        while (!s.state().finished()) {
            Optional<Move> m = bot.choose(s.state(), s.random());
            if (m.isEmpty()) break;
            s.apply(m.get());
        }
        GameState st = s.state();
        Report r = new Report(botName, seed, st.moveNumber(), st.status(), st.cardsAtHome());
        if (log != null) try {
            Files.writeString(log, String.join("\n", s.journal()) + "\n" + r + "\n");
        } catch (IOException e) { throw new UncheckedIOException("не записать журнал " + log, e); }
        return r;
    }
}