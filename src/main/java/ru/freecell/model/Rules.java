package ru.freecell.model;

/**
 * Параметры правил.
 * @param cellCount число свободных ячеек
 * @param closedCards режим закрытых карт (открыта только верхняя)
 * @param moveLimit лимит ходов
 */
public record Rules(int cellCount, boolean closedCards, int moveLimit) {
    public Rules {
        if (cellCount < 0 || cellCount > 10) throw new IllegalArgumentException("ячеек 0..10");
        if (moveLimit < 1) throw new IllegalArgumentException("лимит ходов должен быть положительным");
    }
    /** @return классика: 4 ячейки, карты открыты, лимит 500 */
    public static Rules classic() { return new Rules(4, false, 500); }

    /**
     * Ёмкость суперхода: (пустыеЯчейки + 1) * 2^пустыеСтолбцы;
     * пустой столбец-приёмник свободным не считается.
     */
    public int maxMovable(int emptyCells, int emptyColumns, boolean toEmptyColumn) {
        int cols = Math.max(0, emptyColumns - (toEmptyColumn ? 1 : 0));
        long cap = (long) (emptyCells + 1) << Math.min(cols, 20);
        return (int) Math.min(cap, 1_000_000L);
    }
}