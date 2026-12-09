package ru.freecell.console;

import ru.freecell.model.*;

import java.util.stream.Collectors;

/** Вывод: состояние и события. Печатает только этот слой, не механика. */
public final class ConsoleView {

    /** @param state снимок — печатает стол и строку состояния */
    public void render(GameState state) {
        System.out.print(board(state));
        System.out.println("Ход %d/%d | в домах %d | %s".formatted(
                state.moveNumber(), state.rules().moveLimit(), state.cardsAtHome(), state.status()));
    }

    /** @param s снимок @return текстовый стол */
    public String board(GameState s) {
        StringBuilder sb = new StringBuilder();
        sb.append("Дома:   ");
        for (Suit suit : Suit.values())
            sb.append(suit.symbol()).append("=")
                    .append(Rank.byValue(s.foundationRank(suit)).map(Rank::label).orElse("-")).append("   ");
        sb.append('\n').append("Ячейки: ");
        for (int i = 0; i < s.rules().cellCount(); i++)
            sb.append('[').append(i + 1).append(']').append(s.cell(i).map(Card::id).orElse("--")).append("  ");
        sb.append('\n').append("        ");
        for (int c = 0; c < s.columnCount(); c++) sb.append(String.format("%-4d", c + 1));
        sb.append('\n');
        int height = s.columns().stream().mapToInt(Column::size).max().orElse(0);
        for (int row = 0; row < height; row++) {
            sb.append("        ");
            for (Column c : s.columns())
                sb.append(String.format("%-4s", row >= c.size() ? "" : c.cards().get(row).id()));
            sb.append('\n');
        }
        return sb.toString();
    }

    /** @param event событие — печатает строку журнала */
    public void narrate(GameEvent event) { System.out.println("  · " + text(event)); }

    /** @param e событие @return описание */
    public String text(GameEvent e) {
        if (e instanceof GameEvent.Dealt d) return "Раскладка: столбцов %d, ячеек %d, карт %d".formatted(d.columns(), d.cells(), d.cards());
        if (e instanceof GameEvent.CardsMoved m) return "%s → %s: %s".formatted(m.from(), m.to(), m.cards().stream().map(Card::id).collect(Collectors.joining(" ")));
        if (e instanceof GameEvent.CardHome h) return "%s из %s в дом".formatted(h.card().id(), h.from());
        if (e instanceof GameEvent.CardRevealed r) return "Вскрыта %s в столбце %d".formatted(r.card().id(), r.column() + 1);
        if (e instanceof GameEvent.AutoCollected a) return "Автосбор: %d карт".formatted(a.cards());
        if (e instanceof GameEvent.MoveUndone u) return "Отмена (ход %d)".formatted(u.moveNumber());
        if (e instanceof GameEvent.MoveRedone r) return "Повтор (ход %d)".formatted(r.moveNumber());
        if (e instanceof GameEvent.Finished f) return "Партия окончена: %s (%s)".formatted(f.status(), f.reason());
        return e.toString();
    }

    /** @param message произвольное сообщение */
    public void message(String message) { System.out.println(message); }
}