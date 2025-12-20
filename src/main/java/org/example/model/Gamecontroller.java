package org.example;

import org.example.controller.DifficultyEnum;
import org.example.controller.RandomPairs;
import org.example.exceptions.InvalidGameException;
import org.example.exceptions.NotFoundException;
import org.example.exceptions.SolutionInvalidException;
import org.example.model.Catalog;
import org.example.model.Game;
import org.example.model.Loader;
import org.example.model.UserAction;
import org.example.view.Controllable;

import java.io.IOException;
import java.util.List;

public class Gamecontroller implements Controllable {
    private Solver solver;
    private Loader Loader ;
    private RandomPairs randomPairs;
    public Gamecontroller() {
        this.solver = new Solver();
        this.Loader = new Loader();
    }

    @Override
    public Catalog getCatalog() {
        Catalog c = new Catalog();
        return c;
    }
    @Override
    public int[][] getGame(char level) throws NotFoundException {
        DifficultyEnum d = charToDiff(level);
        int [][] b = null;
        try {
            b = Loader.loadGame(d);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if( b == null){
         throw new NotFoundException();
     }
     return b;
    }
     public void driveGames(int[][] s) throws SolutionInvalidException {
        if (!isComplete(s)) {throw new SolutionInvalidException("Invalid");}
         int[] solved;
         try {
             solved = solver.solveGame(s);
         } catch (InvalidGameException e) {
             throw new SolutionInvalidException("Invalid");
         }
         int[][] solved2 = solutionArrayTo2D(solved);
         generateAndSave(solved2, DifficultyEnum.easy, 40);
         generateAndSave(solved2, DifficultyEnum.medium, 50);
         generateAndSave(solved2, DifficultyEnum.hard, 60);}
    @Override
  public boolean[][] verifyGame(int[][] game) {
      String result = solver.verifyGame(game);
   return parseVerificationString(result, game);
  }
  @Override
  public int[][] solveGame(int[][] game) throws InvalidGameException {
      int[] solution = null;
      try {
          solution = solver.solveGame(game);
      } catch (InvalidGameException e) {
          throw new RuntimeException(e);
      }
      return solutionArrayTo2D(solution);
  }

public void logUserAction(UserAction user) throws IOException {
    Loader.writeUserAction(user) ;
}






// private helper methods

private DifficultyEnum charToDiff(char level) throws NotFoundException {
    return switch (Character.toLowerCase(level)) {
        case 'e' -> DifficultyEnum.easy;
        case 'm' -> DifficultyEnum.medium;
        case 'h' -> DifficultyEnum.hard;
        default -> throw new NotFoundException();
    };}
private boolean isComplete(int[][] board) {
    // Check all cells are filled (1-9)
    for (int i = 0; i < 9; i++) {
        for (int j = 0; j < 9; j++) {
            if (board[i][j] < 1 || board[i][j] > 9) {
                return false;
            }
        }
    }

    // Check validity using solver
    String result = solver.verifyGame(board);
    return result.toLowerCase().contains("valid") &&
            !result.toLowerCase().contains("invalid");
}


private void generateAndSave(int[][] solved, DifficultyEnum difficulty, int cellsToRemove) {
        int[][] board = copyBoard(solved);
    List<int[]> positions = randomPairs.generateDistinctPairs(cellsToRemove);
    for (int[] p : positions) {
        if (p[0] < 9 && p[1] < 9) {
            board[p[0]][p[1]] = 0;
        }}
    Game game = new Game(difficulty, board);
    Loader.saveGame(game);
}


private int[][] copyBoard(int[][] board) {
    int[][] copy = new int[9][9];
    for (int i = 0; i < 9; i++) {
        System.arraycopy(board[i], 0, copy[i], 0, 9);
    }return copy;}


private int[][] solutionArrayTo2D(int[] solution) {
    int cells = solution.length / 3;
    int[][] result = new int[cells][3];
    for (int i = 0; i < cells; i++) {
        result[i][0] = solution[i *3];     // row
        result[i][1] = solution[i *3 + 1]; // col
        result[i][2] = solution[i * 3 + 2]; // value
    }return result;}


private boolean[][] parseVerificationString(String result, int[][] board) {
    boolean[][] valid = new boolean[9][9];

    for (int i = 0; i < 9; i++) {
        for (int j = 0; j < 9; j++) {
            valid[i][j] = true;
        }
    }
    if (result.toLowerCase().contains("valid") &&
            !result.toLowerCase().contains("invalid")) {
        return valid;}

    String[] lines = result.split("\n");

    for (String line : lines) {
        line = line.trim();

        if (line.contains("Row") && line.contains("invalid")) {
            markInvalidRow(line, board, valid);
        } else if (line.contains("Column") && line.contains("invalid")) {
            markInvalidColumn(line, board, valid);
        } else if (line.contains("Box") && line.contains("invalid")) {
            markInvalidBox(line, board, valid);
        }
    }

    return valid;
}

private void markInvalidRow(String line, int[][] board, boolean[][] valid) {
    try {
        // Extract row number from "Row X is invalid"
        String[] parts = line.split("\\s+");
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equalsIgnoreCase("Row") && i + 1 < parts.length) {
                int row = Integer.parseInt(parts[i + 1]) - 1;
                for (int col = 0; col < 9; col++) {
                    if (board[row][col] != 0) {
                        valid[row][col] = false;
                    }}break;}
        }
    } catch (Exception e) {}
}

private void markInvalidColumn(String line, int[][] board, boolean[][] valid) {
    try {
        String[] parts = line.split("\\s+");
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equalsIgnoreCase("Column") && i + 1 < parts.length) {
                int col = Integer.parseInt(parts[i + 1]) - 1; // 0-indexed

                for (int row = 0; row < 9; row++) {
                    if (board[row][col] != 0) {
                        valid[row][col] = false;
                    }}break;}
        }
    } catch (Exception e) {}
}


private void markInvalidBox(String line, int[][] board, boolean[][] valid) {
    try {
        String[] parts = line.split("\\s+");
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equalsIgnoreCase("Box") && i + 1 < parts.length) {
                int box = Integer.parseInt(parts[i + 1]) - 1;
                int startRow = (box / 3) * 3;
                int startCol = (box % 3) * 3;
                for (int r = startRow; r < startRow + 3; r++) {
                    for (int c = startCol; c < startCol + 3; c++) {
                        if (board[r][c] != 0) {
                            valid[r][c] = false;
                        }
                    }
                }break;}}
    } catch (Exception e) {}}
}

