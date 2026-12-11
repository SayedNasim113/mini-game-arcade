
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class SnakeGame extends JFrame {

    private JLabel scoreLabel;
    private JLabel statusLabel;
    private SnakeBoard board;

    @Override
    public void dispose() {
        board.timer.stop();
        super.dispose();
    }

    public SnakeGame() {

        setTitle("Snake Game");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        // Main container
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(35, 25, 75));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        // Header
        JLabel title = new JLabel("SNAKE GAME", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(new Color(255, 220, 80));

        scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 18));
        scoreLabel.setForeground(Color.WHITE);

        statusLabel = new JLabel(
            "Use arrow keys to move!",
            SwingConstants.CENTER
        );
        statusLabel.setForeground(Color.WHITE);

        JPanel header = new JPanel(new GridLayout(3, 1, 5, 5));
        header.setOpaque(false);
        header.add(title);
        header.add(scoreLabel);
        header.add(statusLabel);

        // Game board
        board = new SnakeBoard();

        // Bottom buttons
        JButton restartButton = new JButton("RESTART");
        JButton backButton = new JButton("BACK TO ARCADE");

        restartButton.addActionListener(e -> board.restartGame());

        backButton.addActionListener(e -> MainMenu.backFrom(this));

        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.add(restartButton);
        bottomPanel.add(backButton);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(board, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Inner class for the actual game board
    class SnakeBoard extends JPanel {

        private final int TILE_SIZE = 20;
        private final int COLS = 30;
        private final int ROWS = 30;

        private ArrayList<Point> snake = new ArrayList<>();

        private Point food;

        private char direction = 'R';
        private char nextDirection = 'R';

        private int score = 0;

        private boolean running = true;

        private Random random = new Random();

        private Timer timer;

        SnakeBoard() {

            setPreferredSize(new Dimension(COLS * TILE_SIZE + 1, ROWS * TILE_SIZE + 1));
            setBackground(new Color(20, 20, 45));

            initializeSnake();
            spawnFood();
            setupControls();

            timer = new Timer(120, e -> moveSnake());
            timer.start();
        }

        // Create initial snake
        private void initializeSnake() {

            snake.clear();

            snake.add(new Point(10, 15));
            snake.add(new Point(9, 15));
            snake.add(new Point(8, 15));
        }

        // Keyboard controls
        private void setupControls() {

            bindKey("UP", 'U');
            bindKey("DOWN", 'D');
            bindKey("LEFT", 'L');
            bindKey("RIGHT", 'R');
        }

        private void bindKey(String key, char newDirection) {

            getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(key), key);

            getActionMap().put(key, new AbstractAction() {

                @Override
                public void actionPerformed(ActionEvent e) {

                    if (!running) return;

                    if (newDirection == 'U' && direction != 'D') {
                        nextDirection = 'U';
                    }

                    if (newDirection == 'D' && direction != 'U') {
                        nextDirection = 'D';
                    }

                    if (newDirection == 'L' && direction != 'R') {
                        nextDirection = 'L';
                    }

                    if (newDirection == 'R' && direction != 'L') {
                        nextDirection = 'R';
                    }
                }
            });
        }

        // Move snake
        private void moveSnake() {

            if (!running) return;

            direction = nextDirection;

            Point head = new Point(snake.get(0));

            switch (direction) {

                case 'U': head.y--; break;
                case 'D': head.y++; break;
                case 'L': head.x--; break;
                case 'R': head.x++; break;
            }

            // Wall collision
            if (head.x < 0 || head.x >= COLS ||
                head.y < 0 || head.y >= ROWS) {

                gameOver();
                return;
            }

            boolean eating = head.equals(food);

            // Body collision
            Point tail = snake.get(snake.size() - 1);

            if (snake.contains(head) &&
                (eating || !head.equals(tail))) {

                gameOver();
                return;
            }

            snake.add(0, head);

            // Eat food
            if (eating) {

                score += 10;

                scoreLabel.setText("Score: " + score);

                if (snake.size() == COLS * ROWS) {
                    food = null;
                    running = false;
                    timer.stop();
                    statusLabel.setText("YOU WIN!");
                } else {
                    spawnFood();
                }

            } else {

                snake.remove(snake.size() - 1);
            }

            repaint();
        }

        // Generate food
        private void spawnFood() {

            do {

                food = new Point(
                    random.nextInt(COLS),
                    random.nextInt(ROWS)
                );

            } while (snake.contains(food));
        }

        // Game over
        private void gameOver() {

            running = false;

            timer.stop();

            statusLabel.setText("GAME OVER!");

            repaint();
        }

        // Restart game
        public void restartGame() {

            timer.stop();

            score = 0;

            direction = 'R';
            nextDirection = 'R';

            running = true;

            initializeSnake();
            spawnFood();

            scoreLabel.setText("Score: 0");
            statusLabel.setText("Use arrow keys to move!");

            timer.start();

            repaint();
        }

        // Draw game objects
        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            int boardWidth = COLS * TILE_SIZE + 1;
            int boardHeight = ROWS * TILE_SIZE + 1;
            double scale = Math.min((double) getWidth() / boardWidth,
                                    (double) getHeight() / boardHeight);
            g2.translate((getWidth() - boardWidth * scale) / 2,
                         (getHeight() - boardHeight * scale) / 2);
            g2.scale(scale, scale);

            // Draw grid
            g2.setColor(new Color(35, 35, 65));

            for (int x = 0; x <= COLS; x++) {
                g2.drawLine(
                    x * TILE_SIZE, 0,
                    x * TILE_SIZE, ROWS * TILE_SIZE
                );
            }

            for (int y = 0; y <= ROWS; y++) {
                g2.drawLine(
                    0, y * TILE_SIZE,
                    COLS * TILE_SIZE, y * TILE_SIZE
                );
            }

            // Draw food
            if (food != null) {
                g2.setColor(new Color(255, 80, 100));
                g2.fillOval(
                    food.x * TILE_SIZE + 2,
                    food.y * TILE_SIZE + 2,
                    TILE_SIZE - 4,
                    TILE_SIZE - 4
                );
            }

            // Draw snake
            for (int i = 0; i < snake.size(); i++) {

                Point part = snake.get(i);

                if (i == 0) {
                    g2.setColor(new Color(80, 220, 255));
                } else {
                    g2.setColor(new Color(50, 200, 120));
                }

                g2.fillRoundRect(
                    part.x * TILE_SIZE + 1,
                    part.y * TILE_SIZE + 1,
                    TILE_SIZE - 2,
                    TILE_SIZE - 2,
                    7,
                    7
                );
            }

            // Game over screen
            if (!running) {

                g2.setColor(new Color(0, 0, 0, 180));

                g2.fillRect(0, 0, boardWidth, boardHeight);

                g2.setColor(Color.WHITE);

                g2.setFont(new Font("Arial", Font.BOLD, 35));

                String message = food == null ? "YOU WIN!" : "GAME OVER";

                FontMetrics fm = g2.getFontMetrics();

                int x = (boardWidth - fm.stringWidth(message)) / 2;
                int y = boardHeight / 2;

                g2.drawString(message, x, y);

                g2.setFont(new Font("Arial", Font.PLAIN, 18));

                g2.drawString(
                    "Final Score: " + score,
                    boardWidth / 2 - 65,
                    y + 35
                );
            }
            g2.dispose();
        }
    }
}
