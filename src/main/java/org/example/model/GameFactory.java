package org.example.model;

import org.example.controller.DifficultyEnum;
import org.example.exceptions.NotFoundException;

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
