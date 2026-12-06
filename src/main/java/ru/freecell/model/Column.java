package ru.freecell.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Столбец: карты снизу вверх и число закрытых карт снизу. */
public record Column(List<Card> cards, int hidden) {

    public Column {
        cards = List.copyOf(cards);
        if (hidden < 0 || hidden > cards.size())
            throw new IllegalArgumentException("закрытых " + hidden + " при размере " + cards.size());
    }

    /** @return пустой столбец */
    public static Column empty() { return new Column(List.of(), 0); }
    /** @param cards карты снизу вверх @return открытый столбец */
    public static Column of(Card... cards) { return new Column(List.of(cards), 0); }
    /** @param cards карты снизу вверх @return столбец, где открыта только верхняя */
    public static Column closed(List<Card> cards) { return new Column(cards, Math.max(0, cards.size() - 1)); }

    /** @return число карт */
    public int size() { return cards.size(); }
    /** @return пуст ли */
    public boolean isEmpty() { return cards.isEmpty(); }
    /** @return верхняя карта */
    public Optional<Card> top() { return isEmpty() ? Optional.empty() : Optional.of(cards.get(size() - 1)); }
    /** @return число открытых карт */
    public int faceUpCount() { return size() - hidden; }
    /** @return закрыта ли верхняя карта (промежуточное состояние) */
    public boolean topHidden() { return !isEmpty() && hidden == size(); }
    /** @return открытые карты снизу вверх */
    public List<Card> faceUp() { return cards.subList(hidden, size()); }

    /** @param count сколько взять с верха @return последние count карт */
    public List<Card> tail(int count) {
        if (count < 0 || count > size()) throw new IllegalArgumentException("count=" + count);
        return cards.subList(size() - count, size());
    }
    /** @param count сколько снять @return столбец без верхних count карт */
    public Column withoutTop(int count) { return new Column(cards.subList(0, size() - count), hidden); }
    /** @param extra карты сверху @return столбец с добавленными картами */
    public Column withCards(List<Card> extra) {
        List<Card> merged = new ArrayList<>(cards); merged.addAll(extra);
        return new Column(merged, hidden);
    }
    /** @return столбец со вскрытой верхней картой, если она была закрыта */
    public Column revealTop() { return topHidden() ? new Column(cards, hidden - 1) : this; }

    /** @return длина убывающей разноцветной последовательности с верха */
    public int runLength() {
        List<Card> up = faceUp();
        if (up.isEmpty()) return 0;
        int len = 1;
        for (int i = up.size() - 1; i > 0; i--) {
            if (!up.get(i).canBePlacedOn(up.get(i - 1))) break;
            len++;
        }
        return len;
    }
}