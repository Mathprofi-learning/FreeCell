package ru.freecell.sim;

import static org.junit.jupiter.api.Assertions.*;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.freecell.model.*;

class Stage3Test {

    @TempDir Path dir;

    private Session busy() {
        Session s = new Session(2026L, new Rules(4, true, 500));
        s.execute("c0 1 f0");
        s.execute("c1 1 f1");
        return s;
    }

    @Test void roundTrip() {
        Session s = busy(); Path f = dir.resolve("s.json");
        Saves.save(f, s);
        assertEquals(s.state(), Saves.load(f).state());
    }

    @Test void replaySamePosition() {
        Session s = busy(); Path f = dir.resolve("s.json");
        Saves.save(f, s);
        Save sv = Json.read(f, Save.class);
        assertEquals(sv.toState(), Saves.replay(sv.seed(), sv.rules(), sv.journal()).state());
    }

    @Test void undoRedoReplays() {
        Session s = busy(); s.execute("undo"); s.execute("redo");
        Path f = dir.resolve("s.json"); Saves.save(f, s);
        assertEquals(s.state(), Saves.load(f).state());
    }

    @Test void tamperedJournal() {
        Session s = busy(); Path f = dir.resolve("bad.json");
        Json.write(f, Save.of(s.seed(), s.state(), List.of("c2 1 f0")));
        assertThrows(IllegalStateException.class, () -> Saves.load(f));
    }

    @Test void missingFile() {
        assertThrows(UncheckedIOException.class, () -> Saves.load(dir.resolve("no.json")));
    }

    @Test void brokenJson() throws Exception {
        Path f = dir.resolve("b.json"); Files.writeString(f, "{ не json");
        assertThrows(UncheckedIOException.class, () -> Saves.load(f));
    }

    @Test void emptyJsonObject() throws Exception {
        Path f = dir.resolve("e.json"); Files.writeString(f, "{}");
        assertThrows(IllegalStateException.class, () -> Saves.load(f));
    }

    @Test void failedCommandNotJournaled() {
        Session s = new Session(1L, Rules.classic());
        assertThrows(RuntimeException.class, () -> s.execute("c0 99 c1"));
        assertTrue(s.journal().isEmpty());
    }

    @Test void illegalMoveThrows() {
        Session s = new Session(1L, Rules.classic());
        assertThrows(IllegalMoveException.class, () -> s.execute("f0 1 f1"));
    }

    @Test void badSlotThrows() {
        assertThrows(IllegalArgumentException.class, () -> Commands.parse("x0 1 c1"));
    }

    @Test void shortCommandThrows() {
        assertThrows(IllegalArgumentException.class, () -> Commands.parse("home"));
    }

    @Test void commandRoundTrip() {
        Move m = new Move.Transfer(Slot.column(0), 3, Slot.column(1));
        assertEquals(m, Commands.parse(Commands.of(m)));
    }

    @Test void parallelEqualsSequential() {
        Rules r = Rules.classic();
        assertEquals(Tournament.run(Bots.NAMES, 6, 2026L, r, 1),
                Tournament.run(Bots.NAMES, 6, 2026L, r, 4));
    }

    @Test void sameSeedSameReport() {
        assertEquals(Sim.play("greedy", 7L, Rules.classic(), null),
                Sim.play("greedy", 7L, Rules.classic(), null));
    }

    @Test void unknownBot() {
        assertThrows(IllegalArgumentException.class, () -> Bots.create("cheater"));
    }

    @Test void printsNothing() {
        var buf = new java.io.ByteArrayOutputStream(); var old = System.out;
        try { System.setOut(new java.io.PrintStream(buf)); Sim.play("greedy", 2026L, Rules.classic(), null); }
        finally { System.setOut(old); }
        assertEquals("", buf.toString());
    }

    @Test void logReplayable() throws Exception {
        Path log = dir.resolve("g.log");
        Sim.play("greedy", 5L, Rules.classic(), log);
        List<String> cmds = new ArrayList<>(Files.readAllLines(log));
        cmds.remove(cmds.size() - 1);            // последняя строка — отчёт
        cmds.removeIf(String::isBlank);
        assertDoesNotThrow(() -> Saves.replay(5L, Rules.classic(), cmds));
    }
}