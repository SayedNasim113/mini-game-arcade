
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class FlappyBird extends JFrame {

    private GamePanel gamePanel;

    @Override
    public void dispose() {
        gamePanel.timer.stop();
        super.dispose();
    }

    public FlappyBird() {
        setTitle("Flappy Bird");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        gamePanel = new GamePanel();
        add(gamePanel);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        gamePanel.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FlappyBird::new);
    }

    class GamePanel extends JPanel implements ActionListener, KeyListener {

        private Timer timer;
        private Random random = new Random();

        private int birdY = 300;
        private double velocity = 0;

        private final int BIRD_X = 100;
        private final int BIRD_SIZE = 30;

        private final int PIPE_WIDTH = 65;
        private final int PIPE_GAP = 180;

        private ArrayList<Rectangle> pipes = new ArrayList<>();

        private int score = 0;
        private int bestScore = 0;

        private boolean running = false;
        private boolean gameOver = false;

        private JButton startButton;
        private JButton restartButton;
        private JButton backButton;

        GamePanel() {
            setPreferredSize(new Dimension(500, 700));
            setBackground(new Color(110, 190, 240));
            setLayout(null);
            setFocusable(true);
            addKeyListener(this);

            startButton = new JButton("Start Game");
            restartButton = new JButton("Restart");
            backButton = new JButton("Back to Arcade");

            startButton.setBounds(175, 430, 140, 40);
            restartButton.setBounds(175, 475, 140, 40);
            backButton.setBounds(175, 520, 140, 40);

            add(startButton);
            add(restartButton);
            add(backButton);

            startButton.addActionListener(e -> startGame());
            restartButton.addActionListener(e -> startGame());
            backButton.addActionListener(e -> MainMenu.backFrom(FlappyBird.this));

            restartButton.setVisible(false);

            timer = new Timer(20, this);
        }

        private void startGame() {
            birdY = 300;
            velocity = 0;
            score = 0;
            pipes.clear();

            addPipe(500);

            running = true;
            gameOver = false;

            startButton.setVisible(false);
            restartButton.setVisible(false);

            timer.start();
            requestFocusInWindow();
        }

        private void addPipe(int x) {
            int topHeight = 100 + random.nextInt(250);

            pipes.add(new Rectangle(
                    x, 0, PIPE_WIDTH, topHeight
            ));

            pipes.add(new Rectangle(
                    x,
                    topHeight + PIPE_GAP,
                    PIPE_WIDTH,
                    700 - topHeight - PIPE_GAP
            ));
        }

        @Override
        public void actionPerformed(ActionEvent e) {

            if (running) {

                velocity += 0.5;
                birdY += (int) velocity;

                for (int i = 0; i < pipes.size(); i += 2) {
                    Rectangle top = pipes.get(i);
                    int previousRight = top.x + PIPE_WIDTH;
                    top.x -= 4;
                    pipes.get(i + 1).x = top.x;
                    if (previousRight >= BIRD_X && top.x + PIPE_WIDTH < BIRD_X) {
                        score++;
                    }
                }

                if (!pipes.isEmpty()
                        && pipes.get(pipes.size() - 1).x < 300) {
                    addPipe(500);
                }

                pipes.removeIf(pipe -> pipe.x + PIPE_WIDTH < 0);

                checkCollision();
            }

            repaint();
        }

        private void checkCollision() {

            Rectangle bird = new Rectangle(
                    BIRD_X, birdY, BIRD_SIZE, BIRD_SIZE
            );

            if (birdY < 0 || birdY + BIRD_SIZE > 630) {
                endGame();
                return;
            }

            for (Rectangle pipe : pipes) {
                if (bird.intersects(pipe)) {
                    endGame();
                    return;
                }
            }
        }

        private void endGame() {
            running = false;
            gameOver = true;
            timer.stop();

            bestScore = Math.max(bestScore, score);

            restartButton.setVisible(true);
            startButton.setVisible(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            // Ground
            g2.setColor(new Color(210, 180, 100));
            g2.fillRect(0, 630, getWidth(), 70);

            g2.setColor(new Color(90, 180, 70));
            g2.fillRect(0, 620, getWidth(), 12);

            // Pipes
            g2.setColor(new Color(30, 170, 60));

            for (Rectangle pipe : pipes) {
                g2.fillRect(
                        pipe.x, pipe.y,
                        pipe.width, pipe.height
                );

                g2.setColor(new Color(20, 130, 45));
                g2.drawRect(
                        pipe.x, pipe.y,
                        pipe.width, pipe.height
                );

                g2.setColor(new Color(30, 170, 60));
            }

            // Bird
            g2.setColor(Color.YELLOW);
            g2.fillOval(
                    BIRD_X, birdY,
                    BIRD_SIZE, BIRD_SIZE
            );

            g2.setColor(Color.ORANGE);
            g2.fillOval(
                    BIRD_X + 18, birdY + 12, 15, 10
            );

            g2.setColor(Color.BLACK);
            g2.fillOval(
                    BIRD_X + 20, birdY + 7, 6, 6
            );

            // Score
            g2.setFont(new Font("Arial", Font.BOLD, 30));
            g2.setColor(Color.WHITE);
            g2.drawString("Score: " + score, 20, 45);

            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.drawString("Best: " + bestScore, 20, 70);

            if (!running && !gameOver) {
                g2.setFont(new Font("Arial", Font.BOLD, 38));
                g2.drawString("FLAPPY BIRD", 105, 180);

                g2.setFont(new Font("Arial", Font.PLAIN, 18));
                g2.drawString("Press SPACE to fly", 155, 220);
            }

            if (gameOver) {
                g2.setColor(new Color(0, 0, 0, 150));
                g2.fillRoundRect(90, 250, 320, 140, 20, 20);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 35));
                g2.drawString("GAME OVER", 135, 300);

                g2.setFont(new Font("Arial", Font.BOLD, 22));
                g2.drawString("Final Score: " + score, 165, 345);
            }
        }

        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                if (!running && !gameOver) {
                    startGame();
                }
                if (running) {
                    velocity = -8;
                }
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {}

        @Override
        public void keyTyped(KeyEvent e) {}
    }
}

