package ru.sbp.osiptsoff.tictactoe.model;

import java.util.concurrent.atomic.AtomicIntegerArray;

import lombok.Getter;
import lombok.Setter;

/**
 * State of game.
 */
public class GameState {
    /**
     * field dimension
     */
    private final int fieldDimension;

    /**
     * Game field content
     */
    private final AtomicIntegerArray field;

    /**
     * current state of game
     */
    @Getter
    @Setter
    private volatile CurrentState currentState;

    /**
     * game-specific id of current turn owner
     */
    @Getter
    @Setter
    private volatile int currentPlayer;

    /**
     * @param fieldDimension field dimension
     */
    public GameState(int fieldDimension) {
        this.fieldDimension = fieldDimension;
        this.field = new AtomicIntegerArray(fieldDimension * fieldDimension);
        currentState = CurrentState.NOT_STARTED;
    }

    /**
     * @return copy of game field
     */
    public int[][] getField() {
        int[][] fieldCopy = new int[fieldDimension][fieldDimension];

        for (int i = 0; i < fieldDimension; i++) {
            for (int j = 0; j < fieldDimension; j++) {
                fieldCopy[i][j] = field.get(toIndex(i, j));
            }
        }

        return fieldCopy;
    }

    /**
     * Set cell value.
     * 
     * @param row row
     * @param col column
     * @param value cell value
     */
    public void setCell(int row, int col, int value) {
        field.set(toIndex(row, col), value);
    }

    private int toIndex(int row, int col) {
        checkIndexBounds(row);
        checkIndexBounds(col);

        return row * fieldDimension + col;
    }

    private void checkIndexBounds(int index) {
        if (index < 0 || index > fieldDimension) {
            throw new IndexOutOfBoundsException();
        }
    }

    public enum CurrentState {
        NOT_STARTED,
        IN_PROGRESS,
        ENDED
    }
}
