package ru.freecell.console;

import ru.freecell.model.*;

/** Прогон партии ботом с журналом происходящего. */
public final class Main {
    /** @param args первый аргумент — зерно генератора (по умолчанию 2026) */
    public static void main(String[] args) {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : 2026;
        FreeCellGame game = FreeCellGame.builder().seed(seed).rules(Rules.classic()).build();
        ConsoleView view = new ConsoleView();
        SolitaireBot bot = SolitaireBot.greedy();

        view.message("Свободная ячейка | зерно " + seed);
        view.render(game.state());
        while (!game.state().status().finished()) {
            var turn = game.playBot(bot);
            if (turn.isEmpty()) { view.message("Бот остановился: ходов нет."); break; }
            turn.get().events().forEach(view::narrate);
            view.render(game.state());
        }
        view.message("Итог: " + game.state().status() + ", в домах " + game.state().cardsAtHome());
    }
}