package ru.freecell.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/** Партия «Свободная ячейка» (паттерн Facade). Механика не выполняет ввод-вывод. */
public final class FreeCellGame {

    private final Random random;
    private final Rules rules;
    private final List<GameEvent> log = new ArrayList<>();
    private final List<TurnResult> history = new ArrayList<>();
    private final UndoStack<HistoryEntry> undoStack = new UndoStack<>();
    private final UndoStack<HistoryEntry> redoStack = new UndoStack<>();
    private GameState state;

    private record HistoryEntry(Move move, GameState before, GameState after) { }

    private FreeCellGame(Builder b) {
        this.random = b.random;
        this.rules = b.rules;
        Layout layout = b.layout != null ? b.layout : Layout.deal(random, rules);
        if (layout.cells().size() != rules.cellCount())
            throw new IllegalArgumentException("ячеек в раскладке " + layout.cells().size());
        this.state = new GameState(0, GameStatus.RUNNING, rules, layout.columns(), layout.cells(), layout.foundations());
        log.add(new GameEvent.Dealt(state.columnCount(), rules.cellCount(),
                layout.columns().stream().mapToInt(Column::size).sum(), rules.closedCards()));
        List<GameEvent> ev = new ArrayList<>();
        GameState checked = checkTerminal(state, ev);
        if (checked != state) { state = checked; log.addAll(ev); }
    }

    /** @return строитель партии */
    public static Builder builder() { return new Builder(); }

    /** @return текущий снимок */
    public GameState state() { return state; }
    /** @return правила */
    public Rules rules() { return rules; }

    /**
     * Выполняет ход.
     * @throws IllegalMoveException если ход недопустим или партия завершена
     */
    public TurnResult apply(Move move) {
        Objects.requireNonNull(move);
        state.status().ensurePlayable();
        Moves.Outcome outcome = Moves.perform(state, move);
        GameState before = state;
        GameState next = outcome.state();
        List<GameEvent> events = new ArrayList<>(outcome.events());
        next = checkTerminal(next, events);
        undoStack.push(new HistoryEntry(move, before, next));
        redoStack.clear();
        return publishTurn(next, events);
    }

    /** @param bot автопилот @return результат хода или пусто, если бот отказался */
    public Optional<TurnResult> playBot(SolitaireBot bot) {
        state.status().ensurePlayable();
        return bot.choose(state, random).map(this::apply);
    }

    /** @return результат отмены @throws IllegalMoveException если отменять нечего */
    public TurnResult undo() {
        HistoryEntry e = undoStack.pop().orElseThrow(() -> new IllegalMoveException("отменять нечего"));
        redoStack.push(e);
        return publishTurn(e.before(), List.of(new GameEvent.MoveUndone(e.move(), e.before().moveNumber())));
    }

    /** @return результат повтора @throws IllegalMoveException если повторять нечего */
    public TurnResult redo() {
        HistoryEntry e = redoStack.pop().orElseThrow(() -> new IllegalMoveException("повторять нечего"));
        undoStack.push(e);
        return publishTurn(e.after(), List.of(new GameEvent.MoveRedone(e.move(), e.after().moveNumber())));
    }

    /** @return есть ли что отменять */
    public boolean canUndo() { return !undoStack.isEmpty(); }
    /** @return есть ли что повторять */
    public boolean canRedo() { return !redoStack.isEmpty(); }

    /** @return журнал ходов */
    public List<TurnResult> history() { return List.copyOf(history); }
    /** @return полный журнал событий */
    public List<GameEvent> journal() { return List.copyOf(log); }
    /** @param type тип @param <T> подтип @return события типа (обобщённый метод) */
    public <T extends GameEvent> List<T> journal(Class<T> type) {
        return log.stream().filter(type::isInstance).map(type::cast).toList();
    }
    /** @return допустимые ходы позиции */
    public List<Move> legalMoves() { return MoveGenerator.legalMoves(state); }

    private GameState checkTerminal(GameState s, List<GameEvent> events) {
        if (s.won()) return finish(s, GameStatus.WON, FinishReason.VICTORY, events);
        if (s.moveNumber() >= rules.moveLimit()) return finish(s, GameStatus.LOST, FinishReason.MOVE_LIMIT, events);
        if (MoveGenerator.legalMoves(s).isEmpty()) return finish(s, GameStatus.LOST, FinishReason.DEADLOCK, events);
        return s;
    }

    private GameState finish(GameState s, GameStatus st, FinishReason r, List<GameEvent> events) {
        events.add(new GameEvent.Finished(st, r, s.moveNumber()));
        return s.withStatus(st);
    }

    private TurnResult publishTurn(GameState newState, List<GameEvent> events) {
        state = newState;
        TurnResult r = new TurnResult(newState.moveNumber(), newState.status(), events, newState);
        history.add(r);
        log.addAll(events);
        return r;
    }

    /** Строитель партии (паттерн Builder). */
    public static final class Builder {
        private Random random = new Random(0);
        private Rules rules = Rules.classic();
        private Layout layout;

        /** @param seed зерно генератора @return this */
        public Builder seed(long seed) { this.random = new Random(seed); return this; }
        /** @param rules правила @return this */
        public Builder rules(Rules rules) { this.rules = Objects.requireNonNull(rules); return this; }
        /** @param layout готовая раскладка @return this */
        public Builder layout(Layout layout) { this.layout = Objects.requireNonNull(layout); return this; }
        /** @return партия */
        public FreeCellGame build() { return new FreeCellGame(this); }
    }
}