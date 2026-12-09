package ru.freecell.model;

/**
 * Параметры правил.
 * @param cellCount число свободных ячеек
 * @param closedCards режим закрытых карт (открыта только верхняя)
 * @param moveLimit лимит ходов
 */
public record Rules(int cellCount, boolean closedCards, int moveLimit) {

    public Rules {
        if (cellCount < 0 || moveLimit < 1) throw new IllegalArgumentException("некорректные правила");
    }

    /** @return классика: 4 ячейки, карты открыты, лимит 500 */
    public static Rules classic() { return new Rules(4, false, 500); }

    /**
     * Ёмкость суперхода: (пустыеЯчейки + 1) * 2^пустыеСтолбцы;
     * пустой столбец-приёмник свободным не считается.
     * @param emptyCells число пустых ячеек
     * @param emptyColumns число пустых столбцов до хода
     * @param toEmptyColumn перенос в пустой столбец
     * @return максимальное число карт в переносимой стопке
     */
    public int maxMovable(int emptyCells, int emptyColumns, boolean toEmptyColumn) {
        int cols = Math.max(0, emptyColumns - (toEmptyColumn ? 1 : 0));
        return (emptyCells + 1) << cols;
    }
}