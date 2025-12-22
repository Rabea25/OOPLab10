package org.example.view;

import org.example.controller.DifficultyEnum;
import org.example.controller.GameController;
import org.example.controller.Viewable;
import org.example.exceptions.InvalidGame;
import org.example.exceptions.NotFoundException;
import org.example.exceptions.SolutionInvalidException;
import org.example.model.Game;
import org.example.model.GameFactory;
import org.example.model.Loader;
import org.example.model.UserAction;

import javax.swing.*;
import java.io.IOException;
import java.util.ArrayList;

public class ControllerAdapter implements Controllable{
    private final Viewable gc;

    public ControllerAdapter() {
        this.gc = new GameController();
    }

    @Override
    public boolean[] getCatalog() {
        return gc.getCatalog().checkGames();
    }

    @Override
    public int[][] getGame(char level) throws NotFoundException {
        if(level == 'e') return gc.getGame(DifficultyEnum.easy).getBoard();
        else if(level == 'm') return gc.getGame(DifficultyEnum.medium).getBoard();
        return gc.getGame(DifficultyEnum.hard).getBoard();
    }

    @Override
    public void driveGames(String sourcePath) throws SolutionInvalidException {
        int[][] source = null;
        try {
            source = Loader.readCSV(sourcePath);
        } catch (IOException _) {
            JOptionPane.showMessageDialog(null, "Error reading the source file.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Game sourceGame = GameFactory.getBoardGame(source);
        gc.driveGames(sourceGame);
    }

    @Override
    public boolean[][] verifyGame(int[][] game) {
        boolean[][] check = new boolean[9][9];
        for(int i=0; i<9; i++) for(int j=0; j<9; j++) check[i][j] = true;

        String result = gc.verifyGame(GameFactory.getBoardGame(game));
        if(result.equals("valid")) return check;
        String[] cells = result.split(",");
        for(int i=0; i<cells.length - 1; i+=3){
            int r = Integer.parseInt(cells[i]);
            int c = Integer.parseInt(cells[i+1]);
            int status = Integer.parseInt(cells[i+2]);
            check[r][c] = false;
        }
        return check;
    }

    @Override
    public int[][] solveGame(int[][] game) throws InvalidGame {
        int[] sol = gc.solveGame(GameFactory.getBoardGame(game));
        int[][] e = new int[sol.length/3][3];
        for(int i=0; i<sol.length; i+=3){
            e[i/3][0] = sol[i];
            e[i/3][1] = sol[i+1];
            e[i/3][2] = sol[i+2];
        }
        return e;
    }

    @Override
    public void logUserAction(UserAction userAction) throws IOException {
        gc.logUserAction(userAction.toString());
    }

    @Override
    public void undoLastAction() throws IOException {
        Loader.undoAction();
    }

    @Override
    public ArrayList<UserAction> getUserActions() throws IOException {
        return Loader.loadUserActions();
    }

    @Override
    public void saveCurrentGame(DifficultyEnum difficulty, int[][] game) throws IOException {
        Loader.writeCurrentGame(GameFactory.getBoardGame(game, difficulty));
    }

    @Override
    public int[][] loadCurrentGame() throws IOException {
        return Loader.loadCurrentGame().getBoard();
    }

    @Override
    public void deleteCurrentGame(boolean won) throws IOException {
        Loader.deleteCurrentGame(won);
    }

    @Override
    public DifficultyEnum loadCurrentGameDifficulty() throws IOException {
        return Loader.loadCurrentGame().getDifficulty();
    }

}
