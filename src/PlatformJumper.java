
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PlatformJumper extends JFrame {

    private static final int WIDTH = 900;
    private static final int HEIGHT = 600;
    private static final int TOTAL_LEVELS = 20;

    private GamePanel gamePanel;
    private Timer timer;
    private Timer nextLevelTimer;

    private int level = 1;
    private int score = 0;
    private int coins = 0;
    private int lives = 3;

    private boolean gameOver = false;
    private boolean levelComplete = false;

    private JLabel infoLabel;

    private double playerX;
    private double playerY;
    private double velocityX;
    private double velocityY;

    private final int playerWidth = 32;
    private final int playerHeight = 42;

    private boolean left;
    private boolean right;

    private boolean grounded = false;
    private boolean jumpPressed = false;

    private double cameraX = 0;

    private final double gravity = 0.55;
    private final double jumpPower = -12.5;
    private final double moveSpeed = 5.0;

    private double worldWidth;

    private final List<Rectangle> platforms = new ArrayList<>();
    private final List<Coin> coinList = new ArrayList<>();
    private final List<Hazard> hazards = new ArrayList<>();

    private final Random random = new Random();

    @Override
    public void dispose() {
        timer.stop();
        if (nextLevelTimer != null) {
            nextLevelTimer.stop();
        }
        super.dispose();
    }

    public PlatformJumper() {

        setTitle("Platform Jumper");
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout());
        top.setBackground(new Color(30, 35, 50));

        infoLabel = new JLabel();
        infoLabel.setForeground(Color.WHITE);
        infoLabel.setFont(new Font("Arial", Font.BOLD, 17));

        top.add(infoLabel);
        add(top, BorderLayout.NORTH);

        gamePanel = new GamePanel();
        gamePanel.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        add(gamePanel, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setBackground(new Color(30, 35, 50));

        JButton restart = createButton("Restart");
        JButton back = createButton("Back to Arcade");

        restart.addActionListener(e -> restartLevel());

        back.addActionListener(e -> MainMenu.backFrom(this));

        bottom.add(restart);
        bottom.add(back);

        add(bottom, BorderLayout.SOUTH);

        setupKeyboard();

        loadLevel();

        timer = new Timer(16, e -> updateGame());
        timer.start();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        gamePanel.requestFocusInWindow();
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(30, 160, 140));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }

    private void setupKeyboard() {

        InputMap input = gamePanel.getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        ActionMap actions = gamePanel.getActionMap();

        input.put(KeyStroke.getKeyStroke("pressed LEFT"), "leftOn");
        input.put(KeyStroke.getKeyStroke("released LEFT"), "leftOff");

        input.put(KeyStroke.getKeyStroke("pressed RIGHT"), "rightOn");
        input.put(KeyStroke.getKeyStroke("released RIGHT"), "rightOff");

        input.put(KeyStroke.getKeyStroke("pressed A"), "leftOn");
        input.put(KeyStroke.getKeyStroke("released A"), "leftOff");

        input.put(KeyStroke.getKeyStroke("pressed D"), "rightOn");
        input.put(KeyStroke.getKeyStroke("released D"), "rightOff");

        input.put(KeyStroke.getKeyStroke("pressed SPACE"), "jump");

        actions.put("leftOn", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                left = true;
            }
        });

        actions.put("leftOff", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                left = false;
            }
        });

        actions.put("rightOn", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                right = true;
            }
        });

        actions.put("rightOff", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                right = false;
            }
        });

        actions.put("jump", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                jumpPressed = true;
            }
        });
    }

    private void loadLevel() {

        platforms.clear();
        coinList.clear();
        hazards.clear();

        playerX = 60;
        playerY = 400;

        velocityX = 0;
        velocityY = 0;

        cameraX = 0;

        grounded = false;
        gameOver = false;
        levelComplete = false;

        left = false;
        right = false;
        jumpPressed = false;

        worldWidth = 1800 + level * 140;

        // Starting platform
        platforms.add(new Rectangle(0, 480, 220, 30));

        int platformX = 250;
        int previousY = 480;

        int finishX = (int) worldWidth - 220;
        while (platformX < finishX - 35) {

            int maxChange = Math.min(80 + level * 3, 100);

            int change = random.nextInt(maxChange * 2 + 1)
                    - maxChange;

            int platformY = previousY + change;

            platformY = Math.max(220, Math.min(480, platformY));

            int platformWidth = Math.max(
                    90,
                    160 - level * 3
            );

            platforms.add(new Rectangle(
                    platformX,
                    platformY,
                    platformWidth,
                    25
            ));

            // Coins above platforms
            if (random.nextInt(100) < 85) {
                coinList.add(new Coin(
                        platformX + platformWidth / 2,
                        platformY - 45
                ));
            }

            // Moving hazards on selected platforms
            if (level >= 3 && random.nextInt(100) < 35) {
                hazards.add(new Hazard(
                        platformX + 15,
                        platformY - 28,
                        Math.max(20, platformWidth - 30),
                        level
                ));
            }

            previousY = platformY;

            platformX += platformWidth + 55;
        }

        // Finish platform
        platforms.add(new Rectangle(
                finishX,
                450,
                220,
                30
        ));

        updateInfo();
        gamePanel.repaint();
    }

    private void updateGame() {

        if (gameOver || levelComplete) {
            return;
        }

        double previousBottom = playerY + playerHeight;

        if (left) {
            velocityX = -moveSpeed;
        } else if (right) {
            velocityX = moveSpeed;
        } else {
            velocityX *= 0.75;
        }

        if (jumpPressed && grounded) {
            velocityY = jumpPower;
            grounded = false;
        }

        jumpPressed = false;

        playerX += velocityX;

        playerX = Math.max(
                0,
                Math.min(worldWidth - playerWidth, playerX)
        );

        velocityY += gravity;
        velocityY = Math.min(14, velocityY);

        playerY += velocityY;
        grounded = false;

        // Platform collision
        if (velocityY >= 0) {

            double currentBottom = playerY + playerHeight;

            for (Rectangle platform : platforms) {

                boolean horizontalOverlap =
                        playerX + playerWidth > platform.x &&
                        playerX < platform.x + platform.width;

                boolean crossedPlatform =
                        previousBottom <= platform.y + 8 &&
                        currentBottom >= platform.y;

                if (horizontalOverlap && crossedPlatform) {

                    playerY = platform.y - playerHeight;
                    velocityY = 0;
                    grounded = true;
                    break;
                }
            }
        }

        Rectangle playerBounds = new Rectangle(
                (int) playerX,
                (int) playerY,
                playerWidth,
                playerHeight
        );

        // Coin collection
        for (Coin coin : coinList) {

            if (!coin.collected) {

                Rectangle coinBounds = new Rectangle(
                        coin.x - 10,
                        coin.y - 10,
                        20,
                        20
                );

                if (playerBounds.intersects(coinBounds)) {
                    coin.collected = true;
                    coins++;
                    score += 10;
                }
            }
        }

        // Moving obstacles
        for (Hazard hazard : hazards) {

            hazard.move();

            Rectangle hazardBounds = new Rectangle(
                    (int) hazard.x,
                    hazard.y,
                    hazard.width,
                    hazard.height
            );

            if (playerBounds.intersects(hazardBounds)) {
                loseLife();
                return;
            }
        }

        // Falling below screen
        if (playerY > 650) {
            loseLife();
            return;
        }

        // Camera follows player
        cameraX = Math.max(
                0,
                Math.min(worldWidth - WIDTH,
                        playerX - WIDTH / 2.0)
        );

        // Finish
        if (grounded && playerY + playerHeight == 450 && playerX > worldWidth - 150) {
            completeLevel();
        }

        updateInfo();
        gamePanel.repaint();
    }

    private void loseLife() {

        lives--;

        if (lives <= 0) {
            gameOver = true;
            timer.stop();

            JOptionPane.showMessageDialog(
                    this,
                    "Game Over!\nFinal Score: " + score,
                    "Game Over",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        playerX = 60;
        playerY = 400;

        velocityX = 0;
        velocityY = 0;

        cameraX = 0;
        grounded = false;
    }

    private void completeLevel() {

        levelComplete = true;

        score += 100;

        if (level >= TOTAL_LEVELS) {

            timer.stop();

            JOptionPane.showMessageDialog(
                    this,
                    "Congratulations!\nYou completed all 20 levels!\nScore: " + score,
                    "Game Completed",
                    JOptionPane.INFORMATION_MESSAGE
            );

            gameOver = true;
            return;
        }

        nextLevelTimer = new Timer(1200, e -> {
            level++;
            loadLevel();
        });

        nextLevelTimer.setRepeats(false);
        nextLevelTimer.start();
    }

    private void restartLevel() {

        timer.stop();
        if (nextLevelTimer != null && nextLevelTimer.isRunning()) {
            nextLevelTimer.stop();
            score -= 100;
        }

        lives = 3;
        loadLevel();

        timer.start();
        gamePanel.requestFocusInWindow();
    }

    private void updateInfo() {

        infoLabel.setText(
                "LEVEL: " + level +
                " / 20     SCORE: " + score +
                "     COINS: " + coins +
                "     LIVES: " + lives
        );
    }

    private class Coin {

        int x;
        int y;

        boolean collected = false;

        Coin(int x, int y) {
            this.x = x;
            this.y = y;
        }

        void draw(Graphics2D g) {

            if (collected) return;

            g.setColor(new Color(255, 190, 30));
            g.fillOval(x - 10, y - 10, 20, 20);

            g.setColor(new Color(255, 235, 120));
            g.fillOval(x - 5, y - 5, 10, 10);
        }
    }

    private class Hazard {

        double x;
        int y;

        int width;
        int height = 25;

        double speed;
        int direction = 1;

        double startX;
        double endX;

        Hazard(int x, int y, int range, int level) {

            this.x = x;
            this.y = y;

            width = 28;

            speed = 1.5 + level * 0.12;

            startX = x;
            endX = x + range;
        }

        void move() {

            x += speed * direction;

            if (x <= startX || x >= endX) {
                direction *= -1;
            }
        }

        void draw(Graphics2D g) {

            g.setColor(new Color(220, 55, 65));
            g.fillOval((int) x, y, width, height);

            g.setColor(Color.WHITE);
            g.fillOval((int) x + 6, y + 6, 5, 5);
            g.fillOval((int) x + 18, y + 6, 5, 5);
        }
    }

    private class GamePanel extends JPanel {

        GamePanel() {
            setBackground(new Color(135, 205, 245));
            setFocusable(true);
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g.translate(-cameraX, 0);

            drawBackground(g);
            drawPlatforms(g);
            drawCoins(g);
            drawHazards(g);
            drawFinish(g);
            drawPlayer(g);

            g.dispose();

            if (gameOver) {
                drawOverlay(graphics, "GAME OVER");
            } else if (levelComplete) {
                drawOverlay(graphics, "LEVEL COMPLETED!");
            }
        }

        private void drawBackground(Graphics2D g) {

            g.setColor(new Color(160, 220, 250));

            for (int i = 0; i < worldWidth; i += 250) {

                g.setColor(new Color(245, 250, 255, 180));
                g.fillOval(i + 30, 65, 90, 35);
                g.fillOval(i + 60, 45, 85, 50);
            }

            g.setColor(new Color(110, 185, 115));
            g.fillRect(0, 530, (int) worldWidth, 70);
        }

        private void drawPlatforms(Graphics2D g) {

            for (Rectangle platform : platforms) {

                g.setColor(new Color(90, 65, 45));

                g.fillRoundRect(
                        platform.x,
                        platform.y,
                        platform.width,
                        platform.height,
                        8,
                        8
                );

                g.setColor(new Color(70, 190, 95));

                g.fillRoundRect(
                        platform.x,
                        platform.y,
                        platform.width,
                        9,
                        8,
                        8
                );
            }
        }

        private void drawCoins(Graphics2D g) {

            for (Coin coin : coinList) {
                coin.draw(g);
            }
        }

        private void drawHazards(Graphics2D g) {

            for (Hazard hazard : hazards) {
                hazard.draw(g);
            }
        }

        private void drawFinish(Graphics2D g) {

            int finishX = (int) worldWidth - 120;

            g.setColor(new Color(55, 55, 65));
            g.fillRect(finishX, 340, 8, 110);

            g.setColor(new Color(255, 210, 50));

            int[] xs = {finishX + 8, finishX + 65, finishX + 8};
            int[] ys = {340, 360, 380};

            g.fillPolygon(xs, ys, 3);

            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 13));
            g.drawString("FINISH", finishX - 15, 325);
        }

        private void drawPlayer(Graphics2D g) {

            int x = (int) playerX;
            int y = (int) playerY;

            // Body
            g.setColor(new Color(35, 105, 220));
            g.fillRoundRect(x + 3, y + 15, 26, 27, 8, 8);

            // Face
            g.setColor(new Color(255, 210, 165));
            g.fillOval(x + 4, y, 24, 25);

            // Hair
            g.setColor(new Color(65, 40, 25));
            g.fillArc(x + 3, y - 3, 26, 18, 0, 180);

            // Eyes
            g.setColor(Color.BLACK);
            g.fillOval(x + 10, y + 10, 3, 4);
            g.fillOval(x + 20, y + 10, 3, 4);

            // Legs
            g.setColor(Color.DARK_GRAY);
            g.drawLine(x + 10, y + 39, x + 7, y + 42);
            g.drawLine(x + 23, y + 39, x + 26, y + 42);
        }

        private void drawOverlay(Graphics graphics, String text) {

            Graphics2D g = (Graphics2D) graphics.create();

            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 35));

            FontMetrics fm = g.getFontMetrics();

            int x = (getWidth() - fm.stringWidth(text)) / 2;
            int y = getHeight() / 2;

            g.drawString(text, x, y);

            g.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PlatformJumper::new);
    }
}
