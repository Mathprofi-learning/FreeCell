package ru.freecell.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReproducibilityTest {

    private static final Rules RULES = new Rules(4, false, 300);

    private static List<TurnResult> replay(long seed) {
        FreeCellGame g = FreeCellGame.builder().seed(seed).rules(RULES).build();
        SolitaireBot bot = SolitaireBot.greedy();
        int guard = 0;
        while (!g.state().status().finished() && guard++ < 300) {
            if (g.playBot(bot).isEmpty()) break;
        }
        return g.history();
    }

    @Test @DisplayName("20. Полная партия из фиксированного посева воспроизводима")
    void fullGameFromSeedReplays() {
        List<TurnResult> first = replay(2026);
        List<TurnResult> second = replay(2026);
        assertEquals(first, second);
        assertFalse(first.isEmpty());
    }

    @Test @DisplayName("21. Механика не печатает в консоль за всю партию")
    void modelNeverPrints() {
        PrintStream out = System.out, err = System.err;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            PrintStream capture = new PrintStream(buffer, true, StandardCharsets.UTF_8);
            System.setOut(capture); System.setErr(capture);
            FreeCellGame g = FreeCellGame.builder().seed(7).rules(RULES).build();
            SolitaireBot bot = SolitaireBot.greedy();
            int guard = 0;
            while (!g.state().status().finished() && guard++ < 300) {
                if (g.playBot(bot).isEmpty()) break;
                assertEquals(52, new HashSet<>(g.state().allCards()).size());
            }
        } finally { System.setOut(out); System.setErr(err); }
        assertEquals("", buffer.toString(StandardCharsets.UTF_8));
    }
}