package org.example.model;

public class Catalog {
    static boolean current;
    static boolean allModesExist;

    public Catalog(){
        current = Loader.checkCurrentGame();
        allModesExist = Loader.checkGeneratedGames();
    }

    public boolean[] checkGames(){
        return new boolean[]{current, allModesExist};
    }
}
