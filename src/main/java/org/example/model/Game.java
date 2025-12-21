package org.example.model;

import org.example.controller.DifficultyEnum;

public class Game {
    DifficultyEnum difficulty;
    int[][] board;
    public Game(DifficultyEnum difficulty, int[][] board){
        this.difficulty = difficulty;
        this.board = board.clone();
    }

    public int[][] getBoard(){
        return board;
    }
    public DifficultyEnum getDifficulty(){
        return difficulty;
    }

}
