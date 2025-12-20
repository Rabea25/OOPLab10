package org.example;

import org.example.controller.DifficultyEnum;
import org.example.controller.RandomPairs;
import org.example.controller.Viewable;
import org.example.exceptions.*;
import org.example.model.*;
import java.io.*;
import java.util.*;

public class Solver implements Viewable {
    private Catalog catalog;
    private RandomPairs randomPairs;

    public Solver() {
        this.catalog = new Catalog();
        this.randomPairs = new RandomPairs();
    }

    public Catalog getCatalog() {
        return catalog;
    }

    @Override
    public Game getGame(DifficultyEnum level) throws NotFoundException {
        int[][] board = Loader.loadGame(level);
        if (board == null) {
            throw new NotFoundException();
        }
        return new Game(level, board);
    }

    @Override
    public void driveGames(Game source) throws SolutionInvalidException {
        int[][] b = source.getBoard();
        if (!isComp(b)) {
            throw new SolutionInvalidException("Invalid");
        }
        generateGame(b, DifficultyEnum.easy, 10);
        generateGame(b, DifficultyEnum.medium, 20);
        generateGame(b, DifficultyEnum.hard, 25);
    }

    @Override
    public String verifyGame(Game game) {
        int[][] board = game.getBoard();
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < 9; r++) {
            if (!RowIsValid(board, r)) {
                sb.append("Row ").append(r + 1).append(" is invalid.\n");
            }
        }
        for (int c = 0; c < 9; c++) {
            if (!ColumnIsValid(board, c)) {
                sb.append("Column ").append(c + 1).append(" is invalid.\n");
            }
        }
        for (int b = 0; b < 9; b++) {
            if (!BoxIsValid(board, b)) {
                sb.append("Box ").append(b + 1).append(" is invalid.\n");
            }
        }
        if (sb.isEmpty()) {
            return "The game is valid";
        } else return sb.toString().trim();
    }

    @Override
    public int[] solveGame(Game game) throws InvalidGameException {
        int[][] n = game.getBoard();
        if (!solveSod(n, 0, 0)) {
            throw new InvalidGameException();
        }

        return boardtoArray(n);
    }

    @Override
    public void logUserAction(UserAction userAction) throws IOException {
        String logPath = "user_actions.log";
        try (FileWriter f = new FileWriter(logPath, true);
             BufferedWriter b = new BufferedWriter(f)) {
            b.write(userAction.toString());
            b.newLine();
        }
    }

    private boolean solveSod(int[][] board, int row, int col) {
        if (row == 9) return true;
        if (col == 9) return solveSod(board, row + 1, 0);
        if (board[row][col] != 0) return solveSod(board, row, col + 1);
        for (int num = 1; num <= 9; num++) {
            if (isSafe(board, row, col, num)) {
                board[row][col] = num;
                if (solveSod(board, row, col + 1)) return true;
                board[row][col] = 0;
            }
        }
        return false;
    }

    private void generateGame(int[][] solved, DifficultyEnum diff, int cellsToRemove) {
        int[][] board = CopyBoard(solved);
        List<int[]> positions = randomPairs.generateDistinctPairs(cellsToRemove);

        for (int[] pos : positions) {
            if (pos[0] < 9 && pos[1] < 9) {
                board[pos[0]][pos[1]] = 0;
            }
        }
        Loader.saveGame(new Game(diff, board));
    }


    private boolean isSafe(int[][] board, int row, int col, int num) {
        for (int x = 0; x < 9; x++) {
            if (board[row][x] == num || board[x][col] == num) return false;
        }
        int SR = (row / 3) * 3;
        int SC = (col / 3) * 3;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r + SR][c + SC] == num) return false;
            }
        }
        return true;
    }

    private boolean RowIsValid(int[][] b, int r) {
        boolean[] seen = new boolean[10];
        for (int c = 0; c < 9; c++) {
            int val = b[r][c];
            if (val != 0) {
                if (seen[val]) return false;
                seen[val] = true;
            }
        }
        return true;
    }

    private boolean ColumnIsValid(int[][] b, int c) {
        boolean[] seen = new boolean[10];
        for (int r = 0; r < 9; r++) {
            int val = b[r][c];
            if (val != 0) {
                if (seen[val]) return false;
                seen[val] = true;
            }
        }
        return true;
    }

    private boolean BoxIsValid(int[][] b, int box) {
        boolean[] seen = new boolean[10];
        int SR = (box / 3) * 3;
        int SC = (box % 3) * 3;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                int val = b[SR + r][SC + c];
                if (val != 0) {
                    if (seen[val]) return false;
                    seen[val] = true;
                }
            }
        }
        return true;
    }

    private boolean isComp(int[][] b) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (b[r][c] < 1 || b[r][c] > 9) return false;
            }
        }
        return isValid(b);
    }

    private boolean isValid(int[][] b) {
        for (int i = 0; i < 9; i++) {
            if (!RowIsValid(b, i) || !ColumnIsValid(b, i) || !BoxIsValid(b, i)) {
                return false;
            }
        }
        return true;
    }

    private int[] boardtoArray(int[][] b) {
        int[] res = new int[81];
        int index = 0;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                res[index++] = b[r][c];
            }
        }
        return res;
    }

    private int[][] CopyBoard(int[][] b) {
        int[][] copy = new int[9][9];
        for (int r = 0; r < 9; r++) {
            System.arraycopy(b[r], 0, copy[r], 0, 9);
        }
        return copy;
    }
}
