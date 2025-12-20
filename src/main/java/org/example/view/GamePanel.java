package org.example.view;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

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

    private final JTextField[][] cells = new JTextField[9][9];
    private final boolean[][] isFixed = new boolean[9][9];
    private final int[][] previousValues = new int[9][9];

    private JTextField currentSelectedCell = null;
    private int currentRow = -1;
    private int currentCol = -1;

    private CellChangeListener changeListener;
    private ButtonActionListener actionListener;

    public interface CellChangeListener {
        void onCellChanged(int row, int col, int oldVal, int newVal);
    }

    public interface ButtonActionListener {
        void onVerify();
        void onSolve();
        void onUndo();
    }

    public GamePanel(int[][] initialBoard) {
        setLayout(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);

        createGrid(initialBoard);
        wireUpButtons();
        wireUpNumberPad();
    }

    private void createGrid(int[][] initialBoard) {
        gridPanel.setLayout(new GridLayout(9, 9, 0, 0));

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                int value = initialBoard[row][col];
                JTextField cell = makeCell(row, col, value);

                if (value != 0) {
                    isFixed[row][col] = true;
                } else {
                    isFixed[row][col] = false;
                }

                cells[row][col] = cell;
                gridPanel.add(cell);
            }
        }
    }

    private JTextField makeCell(int row, int col, int value) {
        JTextField cell = new JTextField();
        cell.setHorizontalAlignment(JTextField.CENTER);
        cell.setFont(new Font("Times New Roman", Font.BOLD, 24));

        if (value != 0) {
            cell.setText(String.valueOf(value));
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

        cell.setBorder(makeBorder(row, col));
        return cell;
    }

    private void addCellListeners(JTextField cell, int row, int col) {
        cell.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                currentSelectedCell = cell;
                currentRow = row;
                currentCol = col;
                previousValues[row][col] = readCellValue(row, col);

                cell.setBorder(makeSelectedBorder(row, col));

                Color bg = cell.getBackground();
                if (bg.getRed() > 200 && bg.getGreen() < 200) {
                    cell.setBackground(Color.WHITE);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                cell.setBorder(makeBorder(row, col));
            }
        });

        cell.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cell.requestFocusInWindow();
            }
        });
    }

    private MatteBorder makeBorder(int row, int col) {
        int top = 1;
        int left = 1;
        int bottom = 1;
        int right = 1;

        if (row % 3 == 2) {
            bottom = 3;
        }
        if (col % 3 == 2) {
            right = 3;
        }

        return new MatteBorder(top, left, bottom, right, Color.BLACK);
    }

    private MatteBorder makeSelectedBorder(int row, int col) {
        int top = 2;
        int left = 2;
        int bottom = 2;
        int right = 2;

        if (row % 3 == 2) {
            bottom = 4;
        }
        if (col % 3 == 2) {
            right = 4;
        }

        return new MatteBorder(top, left, bottom, right, new Color(0, 120, 215));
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

        solveButton.setEnabled(false);
    }

    private void wireUpNumberPad() {
        JButton[] buttons = {btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9};

        for (int i = 0; i < buttons.length; i++) {
            int num = i + 1;
            buttons[i].setFocusable(false);
            buttons[i].addActionListener(e -> putNumber(num));
        }

        clearButton.setFocusable(false);
        clearButton.addActionListener(e -> clearCell());
    }

    private void putNumber(int number) {
        if (currentSelectedCell == null) {
            return;
        }
        if (isFixed[currentRow][currentCol]) {
            return;
        }

        int oldVal = readCellValue(currentRow, currentCol);
        currentSelectedCell.setText(String.valueOf(number));
        currentSelectedCell.setBackground(Color.WHITE);

        checkSolveButton();

        if (changeListener != null && oldVal != number) {
            changeListener.onCellChanged(currentRow, currentCol, oldVal, number);
        }
    }

    private void clearCell() {
        if (currentSelectedCell == null) {
            return;
        }
        if (isFixed[currentRow][currentCol]) {
            return;
        }

        int oldVal = readCellValue(currentRow, currentCol);
        currentSelectedCell.setText("");
        currentSelectedCell.setBackground(Color.WHITE);

        checkSolveButton();

        if (changeListener != null && oldVal != 0) {
            changeListener.onCellChanged(currentRow, currentCol, oldVal, 0);
        }
    }

    private int readCellValue(int row, int col) {
        String text = cells[row][col].getText().trim();
        if (text.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(text);
    }

    private void checkSolveButton() {
        int empty = countEmptyCells();
        if (empty == 5) {
            solveButton.setEnabled(true);
        } else {
            solveButton.setEnabled(false);
        }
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

    public int countEmptyCells() {
        int count = 0;
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (readCellValue(row, col) == 0) {
                    count++;
                }
            }
        }
        return count;
    }

    public void highlightCells(boolean[][] validationResult) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (isFixed[row][col]) {
                    continue;
                }

                JTextField cell = cells[row][col];
                int val = readCellValue(row, col);

                if (val == 0) {
                    cell.setBackground(Color.WHITE);
                } else if (validationResult[row][col]) {
                    cell.setBackground(new Color(144, 238, 144));
                } else {
                    cell.setBackground(new Color(255, 150, 150));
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

    public void resetColors() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (!isFixed[row][col]) {
                    cells[row][col].setBackground(Color.WHITE);
                }
            }
        }
    }
}