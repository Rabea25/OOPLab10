package org.example.view;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Set;

public class GamePanel extends JPanel {

    private JPanel mainPanel;
    private JPanel gridPanel;
    private JPanel buttonPanel;
    private JPanel numberPadPanel;
    private JButton verifyButton;
    private JButton solveButton;
    private JButton undoButton;
    private JButton btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9;
    private JButton clearButton;
    private JButton backButton;

    private final JTextField[][] cells = new JTextField[9][9];
    private final boolean[][] isFixed = new boolean[9][9];

    private final Set<String> editableCells = new HashSet<>();

    private JTextField currentSelectedCell = null;
    private int currentRow = -1;
    private int currentCol = -1;

    private CellChangeListener changeListener;
    private ButtonActionListener actionListener;

    public interface CellChangeListener {
        void onCellChanged(int row, int col, int newVal, int oldVal);
    }

    public interface ButtonActionListener {
        void onVerify();
        void onSolve();
        void onUndo();
        void onBack();
    }

    public GamePanel(int[][] initialBoard) {
        this(initialBoard, null);
    }

    public GamePanel(int[][] initialBoard, Set<String> previouslyEditedCells) {

        if(previouslyEditedCells!=null) editableCells.addAll(previouslyEditedCells);

        setLayout(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);

        createGrid(initialBoard);
        wireUpButtons();
        wireUpNumberPad();
        checkSolveButton();
    }

    private void createGrid(int[][] initialBoard) {
        gridPanel.setLayout(new GridLayout(9, 9, 0, 0));

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                int value = initialBoard[row][col];

                if (value != 0 && !editableCells.contains((row + "," + col))) {
                    isFixed[row][col] = true;
                } else {
                    isFixed[row][col] = false;
                }

                JTextField cell = makeCell(row, col, value, isFixed[row][col]);
                cells[row][col] = cell;
                gridPanel.add(cell);
            }
        }
    }

    private JTextField makeCell(int row, int col, int value, boolean fixed) {
        JTextField cell = new JTextField();
        cell.setHorizontalAlignment(JTextField.CENTER);
        cell.setFont(new Font("Times New Roman", Font.BOLD, 24));

        if(value != 0) cell.setText(String.valueOf(value));

        if (fixed) {
            cell.setEditable(false);
            cell.setBackground(new Color(220, 220, 220));
            cell.setForeground(Color.BLACK);
            cell.setFocusable(false);
        } else {
            cell.setEditable(false);
            cell.setBackground(Color.WHITE);
            cell.setForeground(Color.BLUE);
            cell.setFocusable(true);
            addCellListeners(cell, row, col);
        }

        cell.setBorder(makeBorder(row, col, false));
        return cell;
    }



    private void addCellListeners(JTextField cell, int row, int col) {
        cell.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                selectCell(row, col);
            }

            @Override
            public void focusLost(FocusEvent e) {
                cell.setBorder(makeBorder(row, col, false));
            }
        });

        cell.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cell.requestFocusInWindow();
            }
        });

        cell.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {

                char c = e.getKeyChar();
                if(c >= '1' && c <= '9'){
                    updateCell(row, col, Character.getNumericValue(c), false);
                }
                else if(c == '\b') {
                    updateCell(row, col, 0, false);
                }
                e.consume();
            }
        });
    }

    private void selectCell(int row, int col) {
        if(currentSelectedCell != null){
            currentSelectedCell.setBorder(makeBorder(currentRow, currentCol, false));
        }

        currentSelectedCell = cells[row][col];
        currentRow = row;
        currentCol = col;

        currentSelectedCell.setBorder(makeBorder(row, col, true));

        JTextField cell = cells[row][col];
        cell.requestFocusInWindow();
    }

    private void updateCell(int row, int col, int val, boolean isUndo){
        if(isFixed[row][col]) return;

        int oldVal = readCellValue(row, col);
        if(oldVal == val) return;

        cells[row][col].setText(val == 0 ? "" : String.valueOf(val));
        cells[row][col].setBackground(Color.WHITE);

        if(val != 0){
            editableCells.add(row + "," + col);
        }

        checkSolveButton();

        if(changeListener != null && !isUndo){
            changeListener.onCellChanged(row, col, val, oldVal);
        }
    }

    private MatteBorder makeBorder(int row, int col, boolean selected) {
        int tmp = selected ? 1 : 0;


        int top = (row % 3 == 0 && row != 0) ? 3+tmp : 1+tmp;
        int left = (col % 3 == 0 && col != 0) ? 3+tmp : 1+tmp;
        int bottom = (row == 8) ? 3+tmp : 1+tmp;
        int right = (col == 8) ? 3+tmp : 1+tmp;

        return new MatteBorder(top, left, bottom, right, Color.BLACK);
    }

    private void wireUpButtons() {
        verifyButton.addActionListener(e -> {
            if (actionListener != null) {
                actionListener.onVerify();
            }
        });

        solveButton.addActionListener(e -> {
            if (actionListener != null) {
                actionListener.onSolve();
            }
        });

        undoButton.addActionListener(e -> {
            if (actionListener != null) {
                actionListener.onUndo();
            }
        });

        backButton.addActionListener(e -> {
            if (actionListener != null) {
                actionListener.onBack();
            }
        });

        solveButton.setEnabled(false);
    }

    private void wireUpNumberPad() {
        JButton[] buttons = {btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9};

        for (int i = 0; i < buttons.length; i++) {
            int num = i + 1;
            buttons[i].setFocusable(false);
            buttons[i].addActionListener(e -> {if(currentRow >=0 && currentCol >=0) updateCell(currentRow, currentCol, num, false);});
        }

        clearButton.setFocusable(false);
        clearButton.addActionListener(e -> {if(currentRow >=0 && currentCol >=0) updateCell(currentRow, currentCol, 0, false);});
    }

    private int readCellValue(int row, int col) {
        String text = cells[row][col].getText().trim();
        if (text.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(text);
    }

    private void checkSolveButton() {
        int empty = 0;
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (readCellValue(row, col) == 0) {
                    empty++;
                }
            }
        }
        solveButton.setEnabled(empty <= 5);
    }

    public void setCellChangeListener(CellChangeListener listener) {
        this.changeListener = listener;
    }

    public void setButtonActionListener(ButtonActionListener listener) {
        this.actionListener = listener;
    }

    public int[][] getCurrentBoard() {
        int[][] board = new int[9][9];
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                board[row][col] = readCellValue(row, col);
            }
        }
        return board;
    }

    public void highlightCells(boolean[][] validationResult) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (isFixed[row][col]) {
                    continue;
                }
                int val = readCellValue(row, col);

                if (val == 0) {
                    cells[row][col].setBackground(Color.WHITE);
                } else if (validationResult[row][col]) {
                    cells[row][col].setBackground(new Color(144, 238, 144));
                } else {
                    cells[row][col].setBackground(new Color(255, 150, 150));
                }
            }
        }
    }

    public void setCellValue(int row, int col, int value) {
        if (isFixed[row][col]) {
            return;
        }

        if (value == 0) {
            cells[row][col].setText("");
        } else {
            cells[row][col].setText(String.valueOf(value));
        }
        cells[row][col].setBackground(Color.WHITE);
        checkSolveButton();
    }

    public void applySolution(int[][] solution) {
        for (int i = 0; i < solution.length; i++) {
            int row = solution[i][0];
            int col = solution[i][1];
            int value = solution[i][2];
            setCellValue(row, col, value);
        }
    }


    public void disableUndo(){
        undoButton.setEnabled(false);
    }
    public void enableUndo(){
        undoButton.setEnabled(true);
    }
    public void undoAction(int row, int col, int value){
        updateCell(row, col, value, true);
    }
}