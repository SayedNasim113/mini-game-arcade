
import javax.swing.*;
import java.awt.*;

public class TicTacToe extends JFrame {

    // Game variables
    private JButton[][] buttons = new JButton[3][3];

    private char currentPlayer = 'X';

    private int xScore = 0;
    private int oScore = 0;

    private JLabel statusLabel;
    private JLabel scoreLabel;

    private boolean gameOver = false;

    // Constructor
    public TicTacToe() {

        setTitle("Tic Tac Toe");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));

        mainPanel.setBackground(new Color(35, 25, 75));

        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        // Heading
        JLabel title = new JLabel(
            "TIC TAC TOE",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(new Color(255, 220, 80));

        // Status
        statusLabel = new JLabel(
            "Player X's Turn",
            SwingConstants.CENTER
        );

        statusLabel.setFont(new Font("Arial", Font.BOLD, 20));
        statusLabel.setForeground(Color.WHITE);

        scoreLabel = new JLabel(
            "X: 0     |     O: 0",
            SwingConstants.CENTER
        );

        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel headingPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        headingPanel.setOpaque(false);

        headingPanel.add(title);
        headingPanel.add(statusLabel);
        headingPanel.add(scoreLabel);

        // Game board
        JPanel boardPanel = new JPanel(new GridLayout(3, 3, 8, 8));

        boardPanel.setBackground(new Color(35, 25, 75));

        for (int row = 0; row < 3; row++) {

            for (int col = 0; col < 3; col++) {

                JButton button = new JButton("");

                button.setFont(new Font("Arial", Font.BOLD, 55));
                button.setBackground(new Color(65, 55, 110));
                button.setForeground(Color.WHITE);
                button.setFocusPainted(false);

                buttons[row][col] = button;

                // Button click event
                final int r = row;
                final int c = col;

                button.addActionListener(e -> playMove(r, c));

                boardPanel.add(button);
            }
        }

        // Bottom buttons
        JButton restartButton = new JButton("NEW ROUND");

        JButton backButton = new JButton("BACK TO ARCADE");

        restartButton.addActionListener(e -> resetBoard());

        backButton.addActionListener(e -> MainMenu.backFrom(this));

        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 15, 0));

        bottomPanel.setOpaque(false);

        bottomPanel.add(restartButton);
        bottomPanel.add(backButton);

        // Add components
        mainPanel.add(headingPanel, BorderLayout.NORTH);
        mainPanel.add(boardPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        setVisible(true);
    }

    // Handle player moves
    private void playMove(int row, int col) {

        if (gameOver || !buttons[row][col].getText().isEmpty()) {
            return;
        }

        JButton button = buttons[row][col];

        button.setText(String.valueOf(currentPlayer));

        if (currentPlayer == 'X') {
            button.setForeground(new Color(255, 99, 132));
        } else {
            button.setForeground(new Color(80, 220, 255));
        }

        // Check winner
        if (checkWinner()) {

            gameOver = true;

            if (currentPlayer == 'X') {
                xScore++;
            } else {
                oScore++;
            }

            updateScore();

            statusLabel.setText("Player " + currentPlayer + " Wins!");

            JOptionPane.showMessageDialog(
                this,
                "Congratulations! Player " + currentPlayer + " wins!"
            );

            return;
        }

        // Check draw
        if (isBoardFull()) {

            gameOver = true;

            statusLabel.setText("It's a Draw!");

            JOptionPane.showMessageDialog(
                this,
                "The game is a Draw!"
            );

            return;
        }

        // Switch player
        currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';

        statusLabel.setText("Player " + currentPlayer + "'s Turn");
    }

    // Check winning combinations
    private boolean checkWinner() {

        // Check rows and columns
        for (int i = 0; i < 3; i++) {

            if (same(buttons[i][0], buttons[i][1], buttons[i][2])) {
                return true;
            }

            if (same(buttons[0][i], buttons[1][i], buttons[2][i])) {
                return true;
            }
        }

        // Check diagonals
        if (same(buttons[0][0], buttons[1][1], buttons[2][2])) {
            return true;
        }

        if (same(buttons[0][2], buttons[1][1], buttons[2][0])) {
            return true;
        }

        return false;
    }

    // Check whether three buttons contain the same symbol
    private boolean same(JButton a, JButton b, JButton c) {

        String first = a.getText();

        return !first.isEmpty()
            && first.equals(b.getText())
            && first.equals(c.getText());
    }

    // Check whether all cells are filled
    private boolean isBoardFull() {

        for (int row = 0; row < 3; row++) {

            for (int col = 0; col < 3; col++) {

                if (buttons[row][col].getText().isEmpty()) {
                    return false;
                }
            }
        }

        return true;
    }

    // Restart current round
    private void resetBoard() {

        for (int row = 0; row < 3; row++) {

            for (int col = 0; col < 3; col++) {

                buttons[row][col].setText("");
                buttons[row][col].setEnabled(true);
            }
        }

        currentPlayer = 'X';
        gameOver = false;

        statusLabel.setText("Player X's Turn");
    }

    // Update scoreboard
    private void updateScore() {

        scoreLabel.setText(
            "X: " + xScore + "     |     O: " + oScore
        );
    }
}
