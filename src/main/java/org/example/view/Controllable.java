package org.example.view;

import org.example.controller.DifficultyEnum;
import org.example.exceptions.*;
import org.example.model.UserAction;
import org.example.model.Game;

import java.io.IOException;
import java.util.ArrayList;

public interface Controllable
{
    boolean[] getCatalog();
    int[][] getGame(char level) throws NotFoundException;
    void driveGames(String sourcePath) throws SolutionInvalidException;
    boolean[][] verifyGame(int[][] game);
    int[][] solveGame(int[][] game) throws InvalidGame;
    void logUserAction(UserAction userAction) throws IOException;

    void undoLastAction() throws IOException;
    ArrayList<UserAction> getUserActions() throws IOException;

    void saveCurrentGame(DifficultyEnum difficulty, int[][] game) throws IOException;
    int[][] loadCurrentGame() throws IOException;
    DifficultyEnum loadCurrentGameDifficulty() throws IOException;
    void deleteCurrentGame(boolean won) throws IOException;
}
