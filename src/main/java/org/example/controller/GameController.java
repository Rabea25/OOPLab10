package org.example.controller;

import org.example.exceptions.InvalidGame;
import org.example.exceptions.NotFoundException;
import org.example.exceptions.SolutionInvalidException;
import org.example.model.Catalog;
import org.example.model.Game;
import org.example.model.Loader;
import org.example.model.UserAction;

import java.io.IOException;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class GameController implements Viewable {
    private Solver solver;

    public GameController() {
        this.solver = new Solver();
    }

    @Override
    public Catalog getCatalog() {
        Catalog c = new Catalog();
        return c;
    }


    @Override
    public void driveGames(Game s) throws SolutionInvalidException {
        String verification = verifyGame(s);
        if (verification.contains("invalid")) {
            throw new SolutionInvalidException("Invalid");
        }
        if (verification.contains("incomplete")) {
            throw new SolutionInvalidException("Incomplete");
        }
//        int[] solved;
//        try {
//            solved = solver.solveGame(s);
//        } catch (InvalidGame e) {
//            throw new SolutionInvalidException("Invalid");
//        }
//        int[][] solved2 = solutionArrayTo2D(solved);
        generateAndSave(s.getBoard(), DifficultyEnum.easy, 10);
        generateAndSave(s.getBoard(), DifficultyEnum.medium, 20);
        generateAndSave(s.getBoard(), DifficultyEnum.hard, 25);
    }

    @Override
    public String verifyGame(Game game) {
        int incomplete = 0;
        int[][] board = game.getBoard();
        Set<String> faults = new HashSet<>();
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board[i][j] == 0) {
                    faults.add(i + "," + j + ",0");
                    incomplete++;
                    continue;
                }
                for (int k = 0; k < 9; k++) {
                    if (k != j && board[i][k] == board[i][j]) {
                        faults.add(i + "," + j + ",-1");
                        faults.add(i + "," + k + ",-1");
                    }
                    if (k != i && board[k][j] == board[i][j]) {
                        faults.add(i + "," + j + ",-1");
                        faults.add(k + "," + j + ",-1");
                    }
                }
                int rStart = (i / 3) * 3;
                int cStart = (j / 3) * 3;
                for (int r = rStart; r < rStart + 3; r++) {
                    for (int c = cStart; c < cStart + 3; c++) {
                        if ((r != i || c != j) && board[r][c] == board[i][j]) {
                            faults.add(i + "," + j + ",-1");
                            faults.add(r + "," + c + ",-1");
                        }
                    }
                }
            }
        }

        if (!faults.isEmpty()) return String.join(",", faults) + ",invalid";
        else if (incomplete > 0) return String.join(",", faults) + ",incomplete";
        else return "valid";
    }

    @Override
    public int[] solveGame(Game game) throws InvalidGame {
        return solver.solveGame(game);
    }


    @Override
    public Game getGame(DifficultyEnum d) throws NotFoundException {
        Game b = null;
        try {
            b = Loader.loadGame(d);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if (b == null) {
            throw new NotFoundException();
        }
        return b;
    }

    @Override
    public void logUserAction(UserAction user) throws IOException {
        Loader.writeUserAction(user);
    }


// private helper methods

    private void generateAndSave(int[][] solved, DifficultyEnum difficulty, int cellsToRemove) {
        RandomPairs randomPairs = new RandomPairs();
        int[][] board = copyBoard(solved);
        List<int[]> positions = randomPairs.generateDistinctPairs(cellsToRemove);
        for (int[] p : positions) {
            board[p[0]][p[1]] = 0;
        }
        Game game = new Game(difficulty, board);
        Loader.saveGame(game);
    }

    private int[][] copyBoard(int[][] board) {
        int[][] copy = new int[9][9];
        for (int i = 0; i < 9; i++) {
            System.arraycopy(board[i], 0, copy[i], 0, 9);
        }
        return copy;
    }


    public void undoLastAction() {

    }
}





