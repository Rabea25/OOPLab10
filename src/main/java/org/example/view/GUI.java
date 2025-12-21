package org.example.view;

import org.example.controller.*;
import org.example.exceptions.InvalidGame;
import org.example.exceptions.NotFoundException;
import org.example.exceptions.SolutionInvalidException;
import org.example.model.Catalog;
import org.example.model.Game;
import org.example.model.Loader;
import org.example.model.UserAction;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class GUI extends JFrame implements Controllable{

    private GameController gc;
    private JPanel root;
    private JPanel contentPanel;
    private JButton continueButton;
    private JPanel continuePanel;
    private boolean hasUnfinished;
    private boolean hasEasyMediumHard;
    private int[][] currentGame;
    DifficultyEnum currentDifficulty;
    ArrayList<UserAction> actionLog = new ArrayList<>();

    public GUI(){

        continueButton.addActionListener(e -> {
            setCurrentGame('i');
        });

        this.setTitle("SUDOKU");
        this.setContentPane(root);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        //this.setSize(800, 800);
        this.pack();
        this.setLocationRelativeTo(null);
        this.setVisible(true);
        refresh();
    }

    public void refresh(){
        gc = new GameController();
        boolean[] tmp = getCatalog();
        hasUnfinished=tmp[0];
        hasEasyMediumHard = tmp[1];

        continuePanel.setVisible(hasUnfinished);

        if(hasEasyMediumHard){
            setSelectPanel();
        }
        else{
            setSolutionPanel();
        }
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
            JOptionPane.showMessageDialog(this, "Error reading the source file.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Game sourceGame = new Game(DifficultyEnum.hard, source);
        gc.driveGames(sourceGame);
        refresh();
    }

    @Override
    public boolean[][] verifyGame(int[][] game) {
        boolean[][] check = new boolean[9][9];
        for(int i=0; i<9; i++) for(int j=0; j<9; j++) check[i][j] = true;

        String result = gc.verifyGame(new Game(currentDifficulty, game));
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
        int[] sol = gc.solveGame(new Game(currentDifficulty, game));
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
        actionLog.add(userAction);
        gc.logUserAction(userAction);
    }


    public void setSelectPanel(){
        JPanel selectPanel = new JPanel();
        selectPanel.setLayout(new GridLayout(4, 1, 10, 10));
        selectPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel label = new JLabel("Select Difficulty Level", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 20));
        JButton easyButton = new JButton("Easy");
        JButton mediumButton = new JButton("Medium");
        JButton hardButton = new JButton("Hard");

        easyButton.addActionListener(_ -> setCurrentGame('e'));
        mediumButton.addActionListener(_ -> setCurrentGame('m'));
        hardButton.addActionListener(_ -> setCurrentGame('h'));

        selectPanel.add(label);
        selectPanel.add(easyButton);
        selectPanel.add(mediumButton);
        selectPanel.add(hardButton);

        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.add(selectPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
        this.pack();
    }
    public void setSolutionPanel(){
        JPanel solutionPanel = new JPanel();
        solutionPanel.setLayout(new GridLayout(2, 1, 10, 10));
        solutionPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel("Please select a valid source solution", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        JButton openFileButton = new JButton("Open File");


        openFileButton.addActionListener(_ -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Select Source Solution");
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));

            int result = fileChooser.showOpenDialog(this);
            if(result == JFileChooser.APPROVE_OPTION){
                try{
                    driveGames(fileChooser.getSelectedFile().getAbsolutePath());
                }
                catch(SolutionInvalidException ex){
                    JOptionPane.showMessageDialog(this, "The selected source solution is invalid or incomplete.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }

        });
        solutionPanel.add(label);
        solutionPanel.add(openFileButton);

        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.add(solutionPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
        this.pack();
    }

    public void setCurrentGame(char level){
        continuePanel.setVisible(false);
        try {
            if(level != 'i'){
                Loader.deleteCurrentGame();
                currentGame = getGame(level);
                currentDifficulty = (level == 'e') ? DifficultyEnum.easy : (level == 'm') ? DifficultyEnum.medium : DifficultyEnum.hard;
                actionLog.clear();
            }
            else{
                try{
                    currentGame = Loader.loadCurrentGame().getBoard();
                    currentDifficulty = Loader.loadCurrentGame().getDifficulty();
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(this, "Error loading the unfinished game.", "Error", JOptionPane.ERROR_MESSAGE);
                    Loader.deleteCurrentGame();
                    return;
                }

            }
            actionLog = Loader.loadUserActions();
        }
        catch(Exception _){
            return;
        }
        Set<String> editedCells = new HashSet<>();
        for (UserAction action : actionLog) {
            editedCells.add(action.x() + "," + action.y());
        }
        GamePanel gamePanel = new GamePanel(currentGame, editedCells);

        if(actionLog.isEmpty()) gamePanel.disableUndo();
        else gamePanel.enableUndo();

        gamePanel.setButtonActionListener(new GamePanel.ButtonActionListener() {
            @Override
            public void onVerify() {
                int[][] currentBoard = gamePanel.getCurrentBoard();
                boolean[][] results = verifyGame(currentBoard);
                gamePanel.highlightCells(results);

                boolean won = true;
                for(int r = 0; r < 9; r++){
                    for(int c = 0; c < 9; c++){
                        if(currentBoard[r][c] == 0 || !results[r][c]){
                            won = false;
                            break;
                        }
                    }
                    if(!won) break;
                }

                if(won){
                    JOptionPane.showMessageDialog(GUI.this, "Congrats! You have completed the puzzle successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    Loader.deleteCurrentGame();
                    Loader.deleteGameFromFolder(currentDifficulty);
                    refresh();
                }
            }

            @Override
            public void onSolve() {
                currentGame = gamePanel.getCurrentBoard();
                try{
                    int[][] sol = solveGame(currentGame);
                    gamePanel.applySolution(sol);
                    JOptionPane.showMessageDialog(GUI.this, "The puzzle has been solved! Press back to leave.", "Solved", JOptionPane.INFORMATION_MESSAGE);
                    Loader.deleteCurrentGame();
                } catch (InvalidGame e){
                    JOptionPane.showMessageDialog(GUI.this, "The current game state is invalid and cannot be solved.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }

            @Override
            public void onUndo() {
                if(actionLog.isEmpty()) {gamePanel.disableUndo(); return;}
                try{
                    UserAction lastAction = actionLog.removeLast();
                    System.out.println("Undoing action at (" + lastAction.x() + ", " + lastAction.y() + ") from " + lastAction.val() + " to " + lastAction.prev());
                    gamePanel.undoAction(lastAction.x(), lastAction.y(), lastAction.prev());
                    Loader.undoAction();
                    currentGame = gamePanel.getCurrentBoard();
                    Loader.writeCurrentGame(new Game(currentDifficulty, currentGame));

                    if(actionLog.isEmpty()) gamePanel.disableUndo();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

            @Override
            public void onBack() {
                refresh();
            }
        });

        gamePanel.setCellChangeListener((row, col, newVal, prevVal) -> {
            try{
                logUserAction(new UserAction(row, col, newVal, prevVal));
                currentGame = gamePanel.getCurrentBoard();
                Loader.writeCurrentGame(new Game(currentDifficulty, currentGame));
                gamePanel.enableUndo();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.add(gamePanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
        this.setSize(new Dimension(600, 700));
    }
}
