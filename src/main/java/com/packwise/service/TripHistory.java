package com.packwise.service;

import com.packwise.model.TripMemento;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/**
 * Caretaker in the Memento pattern: keeps the most recent TripMementos on a stack so the
 * last changes can be undone. It never looks inside a memento; it only stores and returns them.
 */
public class TripHistory {
    public static final int DEFAULT_LIMIT = 30;

    private final Deque<TripMemento> mementos = new ArrayDeque<>();
    private final int limit;

    public TripHistory() {
        this(DEFAULT_LIMIT);
    }

    public TripHistory(int limit) {
        if (limit < 1) {
            throw new IllegalArgumentException("History must keep at least one step.");
        }
        this.limit = limit;
    }

    /** Saves the state from before a change; the oldest step is dropped once the limit is reached. */
    public void save(TripMemento memento) {
        if (memento == null) {
            throw new IllegalArgumentException("Memento cannot be null.");
        }
        mementos.push(memento);
        if (mementos.size() > limit) {
            mementos.removeLast();
        }
    }

    /** The most recent saved state, removed from the history; empty when there is nothing to undo. */
    public Optional<TripMemento> undo() {
        return Optional.ofNullable(mementos.poll());
    }

    public boolean canUndo() {
        return !mementos.isEmpty();
    }

    public void clear() {
        mementos.clear();
    }
}
