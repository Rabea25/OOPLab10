package org.example;

import org.example.exceptions.InvalidGameException;

import java.util.ArrayList;
import java.util.List;

public class Solver {

    private static final int SIZE = 9;

        public int[] solveGame(int[][] board) throws InvalidGameException {

        List<Cell> emptyCells = findEmptyCells(board);

        if (emptyCells.size() != 5) {
            throw new InvalidGameException();
        }

        PermutationIterator iterator = new PermutationIterator(5);

        while (iterator.hasNext()) {
            int[] values = iterator.next();

            if (isValid(board, emptyCells, values)) {
                return buildSolution(emptyCells, values);
            }
        }

        throw new InvalidGameException();
    }

    private List<Cell> findEmptyCells(int[][] board) {
        List<Cell> cells = new ArrayList<>();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (board[r][c] == 0) {
                    cells.add(new Cell(r, c));
                }
            }
        }
        return cells;
    }


    private boolean isValid(int[][] board, List<Cell> emptyCells, int[] values) {

        for (int i = 0; i < emptyCells.size(); i++) {
            Cell cell = emptyCells.get(i);
            if (!isSafe(board, emptyCells, values, cell.row, cell.col, values[i])) {
                return false;
            }
        }

        return true;
    }

    private boolean isSafe(int[][] board, List<Cell> emptyCells, int[] values,
                           int row, int col, int num) {

        for (int i = 0; i < SIZE; i++) {
            if (getValue(board, emptyCells, values, row, i) == num) return false;
            if (getValue(board, emptyCells, values, i, col) == num) return false;
        }

        int sr = (row / 3) *3;
        int sc = (col / 3) *3;

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (getValue(board, emptyCells, values, sr + r, sc + c) == num) {return false;}
            }
        }return true;}

    private int getValue(int[][] board, List<Cell> emptyCells,
                         int[] values, int r, int c) {

        for (int i = 0; i < emptyCells.size(); i++) {
            Cell cell = emptyCells.get(i);
            if (cell.row == r && cell.col == c) {
                return values[i];
            }
        }
        return board[r][c];
    }


    private int[] buildSolution(List<Cell> emptyCells, int[] values) {
        int[] result = new int[emptyCells.size() * 3];
        int index = 0;

        for (int i = 0; i < emptyCells.size(); i++) {
            result[index++] = emptyCells.get(i).row;
            result[index++] = emptyCells.get(i).col;
            result[index++] = values[i];
        }
        return result;
    }


    private static class Cell {
        int row, col;
        Cell(int r, int c) {
            row = r;
            col = c;
        }
    }


    private static class PermutationIterator {

        private final int[] current;
        private boolean hasNext = true;

        PermutationIterator(int length) {
            current = new int[length];
            for (int i = 0; i < length; i++) current[i] = 1;
        }

        boolean hasNext() {
            return hasNext;
        }

        int[] next() {
            int[] result = current.clone();
            increment();
            return result;
        }

        private void increment() {
            for (int i = current.length - 1; i >= 0; i--) {
                if (current[i] < 9) {
                    current[i]++;
                    return;
                }
                current[i] = 1;
            }hasNext = false;
        }}}

