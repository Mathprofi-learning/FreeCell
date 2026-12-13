package ru.freecell.sim;

import ru.freecell.model.Move;
import ru.freecell.model.Slot;

/** Перевод хода в команду журнала и обратно. */
public final class Commands {

    private Commands() { }

    /** Ход → команда: "c0 3 c1", "home c0", "auto". */
    public static String of(Move m) {
        if (m instanceof Move.Transfer t) return t.from() + " " + t.count() + " " + t.to();
        if (m instanceof Move.Home h) return "home " + h.from();
        return "auto";
    }

    /** Команда → ход. Отмену и повтор разбирает Session. */
    public static Move parse(String command) {
        String[] p = command.trim().toLowerCase().split("\\s+");
        int need = switch (p[0]) { case "auto" -> 1; case "home" -> 2; default -> 3; };
        if (p.length != need) throw new IllegalArgumentException("плохая команда: " + command);
        return switch (p[0]) {
            case "auto" -> new Move.AutoCollect();
            case "home" -> new Move.Home(slot(p[1]));
            default -> new Move.Transfer(slot(p[0]), Integer.parseInt(p[1]), slot(p[2]));
        };
    }

    private static Slot slot(String s) {
        if (s.length() < 2) throw new IllegalArgumentException("плохой адрес: " + s);
        int i = Integer.parseInt(s.substring(1));
        if (i < 0) throw new IllegalArgumentException("отрицательный индекс: " + s);
        return switch (s.charAt(0)) {
            case 'c' -> Slot.column(i);
            case 'f' -> Slot.cell(i);
            default -> throw new IllegalArgumentException("неизвестный тип места: " + s);
        };
    }
}