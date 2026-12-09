package ru.freecell.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Общие сборки партий: раскладка строится напрямую, без парсера. */
final class Fixtures {
    static final Rules TEST = new Rules(4, false, 200);
    private Fixtures() { }

    static FreeCellGame game(Column... cols) { return game(TEST, Map.of(), List.of(), cols); }
    static FreeCellGame game(Rules rules, Column... cols) { return game(rules, Map.of(), List.of(), cols); }
    static FreeCellGame game(Rules rules, List<Card> cells, Column... cols) { return game(rules, Map.of(), cells, cols); }

    static FreeCellGame game(Rules rules, Map<Suit, Integer> homes, List<Card> cells, Column... cols) {
        List<Card> padded = new ArrayList<>(cells);
        while (padded.size() < rules.cellCount()) padded.add(null);
        return FreeCellGame.builder().seed(1L).rules(rules)
                .layout(new Layout(List.of(cols), padded, homes)).build();
    }

    static Card c(String id) { return Card.parse(id); }
    static Slot col(int i) { return Slot.column(i); }
    static Slot cell(int i) { return Slot.cell(i); }
}