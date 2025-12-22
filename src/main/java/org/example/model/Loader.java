package org.example.model;

import org.example.controller.DifficultyEnum;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class Loader {

    //da el base directory le kol el game data el mawgooda
    private static final String basePath = "src/main/java/org/example/storage/";
    private static final String incompletePath = basePath + "incomplete/";

    //files bta3t el current game session
    //private static final String currentGameFile = incompletePath + "current_game.csv";
    private static final String logFile = incompletePath + "user_actions.log";

    //unnecessary
//    public static void initializeFolders()
//    {
//        for (DifficultyEnum d : DifficultyEnum.values())
//        {
//            new File(basePath + d.name()).mkdirs();
//        }
//        new File(incompletePath).mkdirs();
//    }

    //check law fi unfinished game
    public static boolean checkCurrentGame()
    {
        File folder = new File(incompletePath);
        if(!folder.exists()) return false;
        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".csv"));
        return files != null && files.length > 0;
    }

    //check law fi at least one game exists per difficulty
    public static boolean checkGeneratedGames()
    {
        for (DifficultyEnum d : DifficultyEnum.values())
        {
            File folder = new File(basePath + d.name());
            File[] files = folder.listFiles((dir, name) -> name.endsWith(".csv"));
            if (files == null || files.length == 0) return false;
        }
        return true;
    }

    //to delete el current game and log lama solved
    public static void deleteCurrentGame(boolean won)
    {
        File folder = new File(incompletePath);
        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".csv"));
        if(files!=null && files.length > 0){
            String fileName = files[0].getName().toLowerCase();
            DifficultyEnum difficulty;
            if (fileName.contains("easy")) difficulty = DifficultyEnum.easy;
            else if (fileName.contains("medium")) difficulty = DifficultyEnum.medium;
            else difficulty = DifficultyEnum.hard;
            if(won) deleteGameFromFolder(difficulty);
            for(File f: folder.listFiles()) f.delete();
        }
    }
    public static void deleteGameFromFolder(DifficultyEnum difficultyEnum){
        File folder = new File(basePath + difficultyEnum.name());
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".csv"));
        if(files != null && files.length >0){
            files[0].delete();
        }
    }



    //law fi missing values aw short lines bahot fehom 0 (incomplete)
    public static int[][] readCSV(String path) throws IOException
    {
        int[][] board = new int[9][9];
        File file = new File(path);

        if(!file.exists()) { throw new FileNotFoundException("Game file not found" + path); }

        try(BufferedReader br = new BufferedReader(new FileReader(file)))
        {
            for(int i=0; i<9; i++)
            {
                String line = br.readLine();
                if(line == null) break; //law el file a2al men 9 lines stop (remaing rows btefdal 0)

                String[] values = line.split(",");
                for(int j=0; j<9; j++)
                {
                    //parsing b padding (0) lel empty/missing values
                    if(j < values.length && !values[j].trim().isEmpty())
                    {
                        try
                        {
                            board[i][j] = Integer.parseInt(values[j].trim());
                        } catch (NumberFormatException e)
                        {
                            board[i][j] = 0; //law mesh integer ha3tebro empty
                        }
                    } else
                    {
                        board[i][j] = 0; //missing column hahot fi 0
                    }
                }
            }
        }
        return board;
    }

    //save el 9x9 board to CSV
    public static void writeCSV(String path, int[][] board) throws IOException
    {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path)))
        {
            for (int[] row : board)
            {
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < 9; j++)
                {
                    sb.append(row[j]);
                    if (j < 8) sb.append(",");
                }
                pw.println(sb.toString());
            }
        }
    }

    //loads random game for specific diffuclty
    public static Game loadGame(DifficultyEnum level) throws IOException
    {
        File folder = new File(basePath + level.name());
        File[] files = folder.listFiles(((dir, name) -> name.endsWith(".csv")));

        if(files == null || files.length == 0) return null; //bykhaly el solver y throw NotFoundException

        return new Game(level, readCSV(files[0].getPath())); //hay return awel available game
    }

    public static Game loadCurrentGame() throws IOException {
        File folder = new File(incompletePath);
        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".csv"));

        if (files == null || files.length == 0) return null;

        File file = files[0];
        String fileName = file.getName().toLowerCase();
        DifficultyEnum difficulty;
        if (fileName.contains("easy")) difficulty = DifficultyEnum.easy;
        else if (fileName.contains("medium")) difficulty = DifficultyEnum.medium;
        else difficulty = DifficultyEnum.hard;

        return new Game(difficulty, readCSV(file.getPath()));
    }

    //saves el generated game le its difficulty folder
    public static void saveGame(Game game)
    {
        String path = basePath + game.getDifficulty().name() + "/" + "board.csv";

        try
        {
            writeCSV(path, game.getBoard());
        } catch (IOException e)
        {
            System.err.println("Failed to save generated game: " + e.getMessage());
        }
    }

    //saves el board state le incomplete folder (mafrood teb2a called by Controller kol ma ay move tt3mal)
    public static void writeCurrentGame(Game game) throws IOException
    {
        String path = incompletePath + game.getDifficulty().name().toLowerCase() + ".csv";
        writeCSV(path, game.getBoard());
    }

    //ba append el user action to log
    public static void writeUserAction(String a) throws IOException
    {
        //lama a3mel FileWriter(file, true) da bey enable append mode
        try(PrintWriter pw = new PrintWriter(new FileWriter(logFile, true)))
        {
            pw.println(a);
        }
    }

    //reads all lines, ba removes akher line, and rewrited the file
    public static void undoAction() throws IOException
    {
        File file = new File(logFile);
        if(!file.exists()) return;

        List<String> lines = Files.readAllLines(file.toPath());
        if(!lines.isEmpty())
        {
            lines.remove(lines.size()-1); //removes akher action
            Files.write(file.toPath(), lines); //rewrites file
        }
    }

    //loads the entire history bta3t user action
    public static ArrayList<UserAction> loadUserActions() throws IOException
    {
        ArrayList<UserAction> actions = new ArrayList<>();
        File file = new File(logFile);

        if(!file.exists()) return actions;

        List<String> lines = Files.readAllLines(file.toPath());
        for(String line : lines)
        {
            if(line.trim().isEmpty()) continue;

            String[] p = line.split(",");
            if(p.length == 4)
            {
                try
                {
                    actions.add(new UserAction(
                            Integer.parseInt(p[0]), //x
                            Integer.parseInt(p[1]), //y
                            Integer.parseInt(p[2]), //val
                            Integer.parseInt(p[3]) //prev

                    ));
                } catch (NumberFormatException e) { //skips corrupt lines
                }
            }
        }
        return actions;
    }



}
