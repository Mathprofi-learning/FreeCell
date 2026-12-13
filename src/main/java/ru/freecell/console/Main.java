package ru.freecell.console;

import java.nio.file.Path;
import java.util.Optional;
import java.util.Random;
import java.util.Scanner;
import ru.freecell.model.Move;
import ru.freecell.model.Rules;
import ru.freecell.model.SolitaireBot;
import ru.freecell.sim.Bots;
import ru.freecell.sim.Saves;
import ru.freecell.sim.Session;
import ru.freecell.sim.Sim;
import ru.freecell.sim.Tournament;

/** Консольное приложение: партия человека или бота, сохранение, симуляции, турниры. */
public final class Main {

    public static void main(String[] args) {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : new Random().nextLong();
        Session s = new Session(seed, Rules.classic());
        SolitaireBot bot = Bots.create("greedy");
        ConsoleView view = new ConsoleView();
        Scanner in = new Scanner(System.in);
        System.out.println("seed=" + seed);

        while (true) {
            view.render(s.state());
            System.out.print("> ");
            if (!in.hasNextLine()) return;
            String line = in.nextLine().trim();
            if (line.isEmpty()) continue;
            String[] p = line.split("\\s+");
            try {
                switch (p[0]) {
                    case "quit" -> { return; }
                    case "save" -> Saves.save(Path.of(p[1]), s);
                    case "load" -> s = Saves.load(Path.of(p[1]));
                    case "bot" -> {
                        Optional<Move> m = bot.choose(s.state(), s.random());
                        if (m.isEmpty()) System.out.println("Бот не нашёл хода");
                        else view.printEvents(s.apply(m.get()).events());   // ← строка 42
                    }
                    case "sim" -> System.out.println(Sim.play(p[1], Long.parseLong(p[2]),
                            s.state().rules(), Path.of(p[1] + "-" + p[2] + ".log")));
                    case "tournament" -> Tournament.run(Bots.NAMES, Integer.parseInt(p[1]),
                            Long.parseLong(p[2]), s.state().rules(),
                            p.length > 3 ? Integer.parseInt(p[3]) : 1).forEach(System.out::println);
                    default -> view.printEvents(s.execute(line).events());  // ← строка 49
                }
            } catch (ArrayIndexOutOfBoundsException e) {
                System.out.println("Не хватает аргументов команды");
            } catch (RuntimeException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }
}