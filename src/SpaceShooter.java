
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class SpaceShooter extends JFrame {

    private final GamePanel gamePanel;

    @Override
    public void dispose() {
        gamePanel.timer.stop();
        super.dispose();
    }

    public SpaceShooter() {
        setTitle("Space Shooter - Mini Game Arcade");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        gamePanel = new GamePanel();
        add(gamePanel);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        gamePanel.requestFocusInWindow();
    }

    class GamePanel extends JPanel {

        private final Timer timer;
        private final Random random = new Random();

        private int playerX = 425;
        private final int playerY = 570;

        private int score = 0;
        private int lives = 3;
        private int level = 1;

        private boolean started = false;
        private boolean paused = false;
        private boolean gameOver = false;

        private boolean movingLeft = false;
        private boolean movingRight = false;
        private boolean shooting = false;

        private int shootCooldown = 0;
        private int enemySpawnCounter = 0;

        private final ArrayList<Rectangle> bullets = new ArrayList<>();
        private final ArrayList<Rectangle> enemies = new ArrayList<>();
        private final ArrayList<Point> stars = new ArrayList<>();

        private final JButton restartButton = new JButton("RESTART");
        private final JButton pauseButton = new JButton("PAUSE");
        private final JButton backButton = new JButton("BACK TO ARCADE");

        GamePanel() {
            setPreferredSize(new Dimension(900, 700));
            setLayout(null);
            setBackground(new Color(8, 8, 30));
            setFocusable(true);

            // Initialize timer before using it
            timer = new Timer(16, e -> updateGame());

            // Create stars
            for (int i = 0; i < 80; i++) {
                stars.add(new Point(
                    random.nextInt(900),
                    random.nextInt(700)
                ));
            }

            // Buttons
            restartButton.setBounds(350, 15, 100, 35);
            pauseButton.setBounds(460, 15, 100, 35);
            backButton.setBounds(570, 15, 150, 35);

            styleButton(restartButton);
            styleButton(pauseButton);
            styleButton(backButton);

            add(restartButton);
            add(pauseButton);
            add(backButton);

            restartButton.addActionListener(e -> restartGame());

            pauseButton.addActionListener(e -> {
                if (started && !gameOver) {
                    paused = !paused;
                    pauseButton.setText(paused ? "RESUME" : "PAUSE");
                    requestFocusInWindow();
                    repaint();
                }
            });

            backButton.addActionListener(e -> MainMenu.backFrom(SpaceShooter.this));

            setupKeys();

            // Start timer
            timer.start();
        }

        private void styleButton(JButton button) {
            button.setBackground(new Color(35, 25, 75));
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.setFocusPainted(false);
            button.setFocusable(false);
            button.setBorder(BorderFactory.createLineBorder(
                new Color(0, 220, 255), 2
            ));
        }

        private void setupKeys() {
            InputMap input = getInputMap(WHEN_IN_FOCUSED_WINDOW);
            ActionMap actions = getActionMap();

            input.put(KeyStroke.getKeyStroke("LEFT"), "leftOn");
            input.put(KeyStroke.getKeyStroke("released LEFT"), "leftOff");

            input.put(KeyStroke.getKeyStroke("RIGHT"), "rightOn");
            input.put(KeyStroke.getKeyStroke("released RIGHT"), "rightOff");

            input.put(KeyStroke.getKeyStroke("A"), "leftOn");
            input.put(KeyStroke.getKeyStroke("released A"), "leftOff");

            input.put(KeyStroke.getKeyStroke("D"), "rightOn");
            input.put(KeyStroke.getKeyStroke("released D"), "rightOff");

            input.put(KeyStroke.getKeyStroke("SPACE"), "shootOn");
            input.put(KeyStroke.getKeyStroke("released SPACE"), "shootOff");

            input.put(KeyStroke.getKeyStroke("ENTER"), "start");

            actions.put("leftOn", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    movingLeft = true;
                }
            });

            actions.put("leftOff", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    movingLeft = false;
                }
            });

            actions.put("rightOn", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    movingRight = true;
                }
            });

            actions.put("rightOff", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    movingRight = false;
                }
            });

            actions.put("shootOn", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    shooting = true;
                }
            });

            actions.put("shootOff", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    shooting = false;
                }
            });

            actions.put("start", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (!started || gameOver) {
                        restartGame();
                    } else if (paused) {
                        paused = false;
                        pauseButton.setText("PAUSE");
                    }
                }
            });
        }

        private void restartGame() {
            playerX = 425;
            score = 0;
            lives = 3;
            level = 1;

            bullets.clear();
            enemies.clear();

            started = true;
            paused = false;
            gameOver = false;

            movingLeft = false;
            movingRight = false;
            shooting = false;

            shootCooldown = 0;
            enemySpawnCounter = 0;

            pauseButton.setText("PAUSE");

            requestFocusInWindow();
            repaint();
        }

        private void updateGame() {

            // Animate stars
            for (Point star : stars) {
                star.y += 2;

                if (star.y > 700) {
                    star.y = 0;
                    star.x = random.nextInt(900);
                }
            }

            if (!started || paused || gameOver) {
                repaint();
                return;
            }

            // Player movement
            if (movingLeft && playerX > 15) {
                playerX -= 7;
            }

            if (movingRight && playerX < 815) {
                playerX += 7;
            }

            // Shooting cooldown
            if (shootCooldown > 0) {
                shootCooldown--;
            }

            // Shoot bullets
            if (shooting && shootCooldown == 0) {
                bullets.add(new Rectangle(
                    playerX + 27, playerY - 10, 6, 18
                ));

                shootCooldown = 12;
            }

            // Move bullets
            for (int i = bullets.size() - 1; i >= 0; i--) {
                Rectangle bullet = bullets.get(i);
                bullet.y -= 12;

                if (bullet.y < 0) {
                    bullets.remove(i);
                }
            }

            // Spawn enemies
            enemySpawnCounter++;

            if (enemySpawnCounter >= Math.max(18, 55 - level * 5)) {
                int x = random.nextInt(820);
                enemies.add(new Rectangle(x, -40, 40, 35));
                enemySpawnCounter = 0;
            }

            Rectangle player = new Rectangle(
                playerX, playerY, 60, 55
            );

            // Move enemies and check collisions
            for (int i = enemies.size() - 1; i >= 0; i--) {

                Rectangle enemy = enemies.get(i);
                enemy.y += 3 + level;

                if (enemy.intersects(player) || enemy.y > getHeight()) {
                    enemies.remove(i);
                    lives--;
                    checkGameOver();
                    if (gameOver) {
                        break;
                    }
                    continue;
                }

                // Bullet collision
                for (int j = bullets.size() - 1; j >= 0; j--) {

                    if (enemy.intersects(bullets.get(j))) {
                        enemies.remove(i);
                        bullets.remove(j);

                        score += 10;
                        level = 1 + score / 100;

                        break;
                    }
                }
            }

            repaint();
        }

        private void checkGameOver() {
            if (lives <= 0) {
                lives = 0;
                gameOver = true;
                shooting = false;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            // Background stars
            g2.setColor(Color.WHITE);

            for (Point star : stars) {
                g2.fillOval(star.x, star.y, 2, 2);
            }

            // Score
            g2.setFont(new Font("Arial", Font.BOLD, 20));

            g2.setColor(Color.CYAN);
            g2.drawString("SCORE: " + score, 25, 40);

            g2.setColor(Color.PINK);
            g2.drawString("LIVES: " + lives, 25, 75);

            g2.setColor(Color.YELLOW);
            g2.drawString("LEVEL: " + level, 25, 110);

            if (!started) {
                drawMessage(
                    g2,
                    "SPACE SHOOTER",
                    "PRESS ENTER TO START"
                );
                return;
            }

            if (paused) {
                drawMessage(
                    g2,
                    "GAME PAUSED",
                    "PRESS RESUME TO CONTINUE"
                );
                return;
            }

            // Player spaceship
            g2.setColor(new Color(0, 220, 255));

            int[] shipX = {
                playerX + 30,
                playerX,
                playerX + 10,
                playerX + 50,
                playerX + 60
            };

            int[] shipY = {
                playerY,
                playerY + 50,
                playerY + 42,
                playerY + 42,
                playerY + 50
            };

            g2.fillPolygon(shipX, shipY, 5);

            // Cockpit
            g2.setColor(Color.WHITE);
            g2.fillOval(playerX + 22, playerY + 15, 16, 18);

            // Bullets
            g2.setColor(Color.YELLOW);

            for (Rectangle bullet : bullets) {
                g2.fillRoundRect(
                    bullet.x,
                    bullet.y,
                    bullet.width,
                    bullet.height,
                    5,
                    5
                );
            }

            // Enemies
            for (Rectangle enemy : enemies) {

                g2.setColor(new Color(255, 55, 100));

                g2.fillOval(
                    enemy.x,
                    enemy.y,
                    enemy.width,
                    enemy.height
                );

                g2.setColor(Color.WHITE);

                g2.fillOval(
                    enemy.x + 9,
                    enemy.y + 10,
                    7,
                    7
                );

                g2.fillOval(
                    enemy.x + 24,
                    enemy.y + 10,
                    7,
                    7
                );
            }

            // Game over
            if (gameOver) {
                drawMessage(
                    g2,
                    "GAME OVER",
                    "CLICK RESTART TO PLAY AGAIN"
                );
            }
        }

        private void drawMessage(
            Graphics2D g2,
            String title,
            String subtitle
        ) {

            g2.setColor(new Color(0, 0, 0, 190));
            g2.fillRoundRect(180, 250, 540, 160, 25, 25);

            g2.setColor(Color.CYAN);
            g2.setFont(new Font("Arial", Font.BOLD, 42));

            FontMetrics fm = g2.getFontMetrics();

            g2.drawString(
                title,
                (getWidth() - fm.stringWidth(title)) / 2,
                315
            );

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 18));

            fm = g2.getFontMetrics();

            g2.drawString(
                subtitle,
                (getWidth() - fm.stringWidth(subtitle)) / 2,
                365
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SpaceShooter::new);
    }
}
