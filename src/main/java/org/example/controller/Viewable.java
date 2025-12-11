package org.example.controller;

import org.example.exceptions.*;
import org.example.model.Catalog;
import org.example.model.Game;
import org.example.model.UserAction;

import java.io.IOException;

public interface Viewable {
    Catalog getCatalog();

    Game getGame(DifficultyEnum level) throws NotFoundException;

    void driveGames(Game source) throws SolutionInvalidException;

    String verifyGame(Game game);

    int[] solveGame(Game game) throws InvalidGameException;

    void logUserAction(UserAction userAction) throws IOException;
}
