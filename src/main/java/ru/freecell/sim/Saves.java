package ru.freecell.sim;

import java.nio.file.Path;
import java.util.List;
import ru.freecell.model.GameState;
import ru.freecell.model.Rules;

/** Сохранение, загрузка и повтор партии. */
public final class Saves {

    private Saves() { }

    /** Пишет партию в JSON. */
    public static void save(Path file, Session s) {
        Json.write(file, Save.of(s.seed(), s.state(), s.journal()));
    }

    /** Загрузка = повтор журнала + сверка с сохранённой позицией. */
    public static Session load(Path file) {
        Save save = Json.read(file, Save.class);
        if (save.rules() == null || save.columns() == null || save.cells() == null
                || save.foundations() == null || save.journal() == null)
            throw new IllegalStateException("файл неполный: " + file);

        Session s;
        GameState expected;
        try {
            s = replay(save.seed(), save.rules(), save.journal());
            expected = save.toState();
        } catch (RuntimeException e) {
            throw new IllegalStateException("журнал или позиция повреждены", e);
        }
        if (!s.state().equals(expected))
            throw new IllegalStateException("журнал не сходится с позицией");
        return s;
    }

    /** Повтор партии из журнала с тем же зерном. */
    public static Session replay(long seed, Rules rules, List<String> journal) {
        Session s = new Session(seed, rules);
        journal.forEach(s::execute);
        return s;
    }
}