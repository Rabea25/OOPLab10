package org.example.controller;

import org.example.exceptions.NotFoundException;
import org.example.model.DifficultyEnum;
import org.example.model.Game;
import org.example.model.Loader;

import java.io.IOException;

public class GameFactory {
    public static Game getDifficultyGame(DifficultyEnum difficulty) throws NotFoundException {
        try{
            return Loader.loadGame(difficulty);
        } catch (IOException e) {
            throw new NotFoundException();
        }
    }

    public static Game getIncompleteGame() throws NotFoundException {
        try{
            return Loader.loadCurrentGame();
        } catch (IOException e) {
            throw new NotFoundException();
        }
    }

    public static Game getBoardGame(int[][] board, DifficultyEnum difficulty) {
        return new Game(difficulty, board);
    }

    public static Game getBoardGame(int[][] board ) {
        return new Game(null, board);
    }


}
