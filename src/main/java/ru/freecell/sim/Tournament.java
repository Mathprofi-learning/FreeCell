package ru.freecell.sim;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import ru.freecell.model.Rules;

/** Турнир: много партий, последовательно или параллельно. */
public final class Tournament {

    private Tournament() { }

    /**
     * Каждый бот играет games партий с зёрнами seed..seed+games-1.
     * threads=1 — последовательно, иначе пул. invokeAll сохраняет порядок задач.
     */
    public static List<Sim.Report> run(List<String> bots, int games, long seed, Rules rules, int threads) {
        if (games < 1) throw new IllegalArgumentException("games должен быть ≥ 1");
        List<Callable<Sim.Report>> tasks = new ArrayList<>();
        for (String b : bots)
            for (int i = 0; i < games; i++) {
                long gameSeed = seed + i;
                tasks.add(() -> Sim.play(b, gameSeed, rules, null));   // всё локально → гонок нет
            }
        ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, threads));
        try {
            List<Sim.Report> out = new ArrayList<>();
            for (Future<Sim.Report> f : pool.invokeAll(tasks)) out.add(f.get());
            return out;
        } catch (InterruptedException | ExecutionException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            throw new IllegalStateException("турнир не выполнен", e);
        } finally {
            pool.shutdown();
        }
    }
}