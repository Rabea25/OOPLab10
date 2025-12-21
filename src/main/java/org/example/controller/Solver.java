package org.example.controller;

import org.example.exceptions.InvalidGame;
import org.example.model.Game;

import java.util.ArrayList;
import java.util.List;

public class Solver {

    private static final int SIZE = 9;

        public int[] solveGame(Game game) throws InvalidGame {
        int[][] board = game.getBoard();
        List<Cell> emptyCells = findEmptyCells(board);

        if (emptyCells.size() != 5) {
            throw new InvalidGame();
        }

        PermutationIterator iterator = new PermutationIterator(5);

        while (iterator.hasNext()) {
            int[] values = iterator.next();

            if (isValid(board, emptyCells, values)) {
                return buildSolution(emptyCells, values);
            }
        }

        throw new InvalidGame();
    }


    // public String verifyGame(int[][] board) {

    //     StringBuilder sb = new StringBuilder();
    //     for (int r = 0; r < 9; r++) {
    //         if (!RowIsValid(board, r)) {
    //             sb.append("Row ").append(r + 1).append("invalid.\n");
    //         }
    //     }
    //     for (int c = 0; c < 9; c++) {
    //         if (!ColumnIsValid(board, c)) {
    //             sb.append("Column ").append(c + 1).append("invalid.\n");
    //         }
    //     }
    //     for (int b = 0; b < 9; b++) {
    //         if (!BoxIsValid(board, b)) {
    //             sb.append("Box ").append(b + 1).append("invalid.\n");
    //         }
    //     }

    //     if (sb.isEmpty()) {
    //         return "The game is valid";
    //     }
    //     return sb.toString().trim();
    // }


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
            if (i!=col && getValue(board, emptyCells, values, row, i) == num) return false;
            if (i!=row && getValue(board, emptyCells, values, i, col) == num) return false;
        }

        int sr = (row / 3) *3;
        int sc = (col / 3) *3;

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if ((sr+r != row || sc+c != col) && getValue(board, emptyCells, values, sr + r, sc + c) == num) {return false;}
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
        }}

// private boolean RowIsValid(int[][] b, int r) {
//     boolean[] seen = new boolean[10];
//     for (int c = 0; c < 9; c++) {
//         int val = b[r][c];
//         if (val != 0) {
//             if (seen[val]) return false;
//             seen[val] = true;
//         }}return true;}

// private boolean ColumnIsValid(int[][] b, int c) {
//     boolean[] seen = new boolean[10];
//     for (int r = 0; r < 9; r++) {
//         int val = b[r][c];
//         if (val != 0) {
//             if (seen[val]) return false;
//             seen[val] = true;
//         }}return true;}


// private boolean BoxIsValid(int[][] b, int box) {
//     boolean[] seen = new boolean[10];
//     int SR = (box / 3) * 3;
//     int SC = (box % 3) * 3;
//     for (int r = 0; r < 3; r++) {
//         for (int c = 0; c < 3; c++) {
//             int val = b[SR + r][SC + c];
//             if (val != 0) {
//                 if (seen[val]) return false;
//                 seen[val] = true;
//             }
//         }
//     }
//     return true;
//     }

}