
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class WhackAMole extends JFrame {

    private final Color BG = new Color(16, 12, 40);
   
    private final Color GOLD = new Color(255, 190, 55);
    private final Color CYAN = new Color(0, 225, 255);

    private final JLabel scoreLabel = new JLabel("SCORE: 0");
    private final JLabel timeLabel = new JLabel("TIME: 30");
    private final JLabel bestLabel = new JLabel("BEST: 0");

    private final JButton startButton = new JButton("START GAME");
    private final JButton restartButton = new JButton("RESTART");
    private final JButton backButton = new JButton("BACK TO ARCADE");

    private final Random random = new Random();

    private final GameCanvas gameCanvas = new GameCanvas();

    private Timer gameTimer;
    private Timer moleTimer;
    private Timer animationTimer;

    private int score = 0;
    private int bestScore = 0;
    private int timeLeft = 30;
    private int activeHole = -1;

    private boolean running = false;
  

    private int hammerX = 450;
    private int hammerY = 250;
    private int hammerSwing = 0;

    private final int[] holeX = {170, 450, 730};
    private final int[] holeY = {125, 285, 445};

    @Override
    public void dispose() {
        stopGameTimers();
        animationTimer.stop();
        super.dispose();
    }

    public WhackAMole() {

        setTitle("Whack-a-Mole | Mini Game Arcade");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(950, 820);
        setMinimumSize(new Dimension(850, 760));
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(BG);
        mainPanel.setBorder(new EmptyBorder(12, 18, 12, 18));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG);

        JLabel title = new JLabel(
                "WHACK-A-MOLE",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 36));
        title.setForeground(CYAN);

        JLabel subtitle = new JLabel(
                "Hit the mole with your hammer!",
                SwingConstants.CENTER
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitle.setForeground(Color.WHITE);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 3, 3));
        titlePanel.setBackground(BG);
        titlePanel.add(title);
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.CENTER);

        // SCOREBOARD
        JPanel stats = new JPanel(new GridLayout(1, 3, 15, 0));
        stats.setBackground(BG);
        stats.setBorder(new EmptyBorder(12, 35, 8, 35));

        styleLabel(scoreLabel, CYAN);
        styleLabel(timeLabel, GOLD);
        styleLabel(bestLabel, new Color(100, 255, 130));

        stats.add(scoreLabel);
        stats.add(timeLabel);
        stats.add(bestLabel);

        header.add(stats, BorderLayout.SOUTH);

        mainPanel.add(header, BorderLayout.NORTH);

        // GAME AREA
        gameCanvas.setPreferredSize(new Dimension(900, 570));
        mainPanel.add(gameCanvas, BorderLayout.CENTER);

        // ACTUAL BUTTON PANEL
        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 18, 8)
        );

        controls.setBackground(BG);
        controls.setBorder(new EmptyBorder(5, 0, 5, 0));

        styleButton(startButton, new Color(0, 145, 185));
        styleButton(restartButton, new Color(180, 115, 25));
        styleButton(backButton, new Color(145, 45, 105));

        startButton.setPreferredSize(new Dimension(155, 48));
        restartButton.setPreferredSize(new Dimension(135, 48));
        backButton.setPreferredSize(new Dimension(180, 48));

        controls.add(startButton);
        controls.add(restartButton);
        controls.add(backButton);

        mainPanel.add(controls, BorderLayout.SOUTH);

        setContentPane(mainPanel);

        // MOLE TIMER
        moleTimer = new Timer(900, e -> showMole());

        // GAME TIMER
        gameTimer = new Timer(1000, e -> {

            if (!running) {
                return;
            }

            timeLeft--;
            timeLabel.setText("TIME: " + timeLeft);

            if (timeLeft <= 0) {
                endGame();
            }
        });

        // HAMMER ANIMATION TIMER
        animationTimer = new Timer(16, e -> {

            if (hammerSwing > 0) {
                hammerSwing--;
                gameCanvas.repaint();
            }
        });

        animationTimer.start();

        // BUTTON ACTIONS
        startButton.addActionListener(e -> startGame());

        restartButton.addActionListener(e -> startGame());

        backButton.addActionListener(e -> MainMenu.backFrom(this));

        setVisible(true);
    }

    // LABEL STYLE
    private void styleLabel(JLabel label, Color color) {

        label.setFont(new Font("Arial", Font.BOLD, 20));
        label.setForeground(color);
        label.setHorizontalAlignment(SwingConstants.CENTER);
    }

    // BUTTON STYLE
    private void styleButton(JButton button, Color color) {

        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFocusable(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                color.brighter(), 2
                        ),
                        BorderFactory.createEmptyBorder(5, 8, 5, 8)
                )
        );
    }

    // START GAME
    private void startGame() {

        score = 0;
        timeLeft = 30;
        activeHole = -1;

        running = true;
       

        scoreLabel.setText("SCORE: 0");
        timeLabel.setText("TIME: 30");

        startButton.setEnabled(false);
        startButton.setText("GAME RUNNING");

        moleTimer.stop();
        gameTimer.stop();

        showMole();

        moleTimer.start();
        gameTimer.start();

        gameCanvas.repaint();
    }

    // SHOW RANDOM MOLE
    private void showMole() {

        if (!running) {
            return;
        }

        int previousHole = activeHole;

        do {
            activeHole = random.nextInt(9);
        } while (activeHole == previousHole);

        gameCanvas.repaint();
    }

    // HIT TEST
    private void hitMole(int mouseX, int mouseY) {

        if (!running || activeHole == -1) {
            return;
        }

        int column = activeHole % 3;
        int row = activeHole / 3;

        int centerX = holeX[column];
        int centerY = holeY[row];

        double distance = Math.sqrt(
                Math.pow(mouseX - centerX, 2) +
                Math.pow(mouseY - (centerY - 25), 2)
        );

        if (distance <= 85) {

            score += 10;

            if (score > bestScore) {
                bestScore = score;
                bestLabel.setText("BEST: " + bestScore);
            }

            scoreLabel.setText("SCORE: " + score);

            activeHole = -1;

            gameCanvas.setMessage("+10 POINTS!");

        } else {

            gameCanvas.setMessage("MISS! TRY AGAIN!");
        }

        gameCanvas.repaint();
    }

    // GAME OVER
    private void endGame() {

        running = false;
   
        activeHole = -1;

        stopGameTimers();

        startButton.setEnabled(true);
        startButton.setText("PLAY AGAIN");

        gameCanvas.setMessage("GAME OVER! SCORE: " + score);
        gameCanvas.repaint();
    }

    private void stopGameTimers() {

        if (gameTimer != null) {
            gameTimer.stop();
        }

        if (moleTimer != null) {
            moleTimer.stop();
        }

        running = false;
    }

    // ======================================
    // GAME CANVAS
    // ======================================

    class GameCanvas extends JPanel {

        private String message = "CLICK START GAME TO PLAY";

        GameCanvas() {

            setBackground(BG);
            setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));

            MouseAdapter mouse = new MouseAdapter() {

                @Override
                public void mouseMoved(MouseEvent e) {

                    hammerX = e.getX();
                    hammerY = e.getY();

                    repaint();
                }

                @Override
                public void mouseDragged(MouseEvent e) {

                    mouseMoved(e);
                }

                @Override
                public void mousePressed(MouseEvent e) {

                    hammerX = e.getX();
                    hammerY = e.getY();

                    if (running) {
                        hammerSwing = 12;
                        hitMole(hammerX, hammerY);
                    }

                    repaint();
                }
            };

            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        void setMessage(String newMessage) {
            message = newMessage;
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            drawBoard(g2);
            drawHoles(g2);
            drawMole(g2);
            drawMessage(g2);
            drawHammer(g2);

            g2.dispose();
        }

        // WOODEN BOARD
        private void drawBoard(Graphics2D g) {

            g.setColor(new Color(0, 0, 0, 100));
            g.fillRoundRect(65, 30, 770, 520, 35, 35);

            g.setPaint(new GradientPaint(
                    0, 25, new Color(205, 140, 75),
                    0, 550, new Color(95, 45, 22)
            ));

            g.fillRoundRect(60, 20, 770, 520, 35, 35);

            g.setStroke(new BasicStroke(7));
            g.setColor(new Color(235, 175, 105));
            g.drawRoundRect(65, 25, 760, 510, 30, 30);

            // WOOD GRAIN
            g.setStroke(new BasicStroke(2));
            g.setColor(new Color(70, 35, 20, 75));

            for (int i = 0; i < 9; i++) {
                int y = 55 + i * 55;
                g.drawLine(90, y, 800, y + 5);
            }
        }

        // HOLES
        private void drawHoles(Graphics2D g) {

            for (int i = 0; i < 9; i++) {

                int x = holeX[i % 3];
                int y = holeY[i / 3];

                // HOLE SHADOW
                g.setColor(new Color(30, 12, 8));
                g.fillOval(x - 75, y - 40, 150, 85);

                // DARK CENTER
                g.setPaint(new GradientPaint(
                        x, y - 40, new Color(12, 6, 6),
                        x, y + 40, new Color(75, 35, 20)
                ));

                g.fillOval(x - 68, y - 35, 136, 72);

                // WOODEN RIM
                g.setStroke(new BasicStroke(11));

                g.setPaint(new GradientPaint(
                        x - 70, y - 40, new Color(240, 180, 105),
                        x + 70, y + 40, new Color(95, 45, 20)
                ));

                g.drawOval(x - 70, y - 38, 140, 76);
            }
        }

        // MOLE
        private void drawMole(Graphics2D g) {

            if (activeHole == -1) {
                return;
            }

            int x = holeX[activeHole % 3];
            int y = holeY[activeHole / 3];

            // BODY
            g.setPaint(new GradientPaint(
                    x - 35, y - 100, new Color(220, 150, 100),
                    x + 35, y - 20, new Color(95, 45, 30)
            ));

            g.fillOval(x - 42, y - 105, 84, 100);

            // EARS
            g.setColor(new Color(115, 55, 40));
            g.fillOval(x - 40, y - 112, 32, 32);
            g.fillOval(x + 8, y - 112, 32, 32);

            g.setColor(new Color(245, 150, 155));
            g.fillOval(x - 31, y - 105, 15, 17);
            g.fillOval(x + 17, y - 105, 15, 17);

            // HEAD
            g.setPaint(new GradientPaint(
                    x - 35, y - 115, new Color(240, 175, 125),
                    x + 35, y - 35, new Color(125, 65, 40)
            ));

            g.fillOval(x - 47, y - 120, 94, 90);

            // FACE
            g.setColor(new Color(255, 210, 165));
            g.fillOval(x - 31, y - 78, 62, 38);

            // EYES
            g.setColor(Color.WHITE);
            g.fillOval(x - 23, y - 96, 17, 20);
            g.fillOval(x + 7, y - 96, 17, 20);

            g.setColor(Color.BLACK);
            g.fillOval(x - 17, y - 89, 7, 10);
            g.fillOval(x + 13, y - 89, 7, 10);

            // NOSE
            g.setColor(new Color(245, 90, 120));
            g.fillOval(x - 10, y - 64, 20, 14);

            // MOUTH
            g.setColor(new Color(75, 25, 20));
            g.setStroke(new BasicStroke(2));
            g.drawArc(x - 12, y - 58, 24, 16, 190, 160);

            // TEETH
            g.setColor(Color.WHITE);
            g.fillRoundRect(x - 5, y - 51, 10, 10, 3, 3);

            // FACE HIGHLIGHT
            g.setColor(new Color(255, 240, 205, 150));
            g.fillOval(x - 26, y - 107, 28, 10);
        }

        // HAMMER
        private void drawHammer(Graphics2D g) {

            Graphics2D h = (Graphics2D) g.create();

            h.translate(hammerX, hammerY);

            if (hammerSwing > 0) {
                h.rotate(Math.toRadians(65));
            } else {
                h.rotate(Math.toRadians(-25));
            }

            // HANDLE
            h.setColor(new Color(80, 35, 15));
            h.fillRoundRect(-8, -5, 18, 105, 8, 8);

            h.setPaint(new GradientPaint(
                    -8, 0, new Color(245, 190, 105),
                    10, 0, new Color(120, 55, 25)
            ));

            h.fillRoundRect(-7, -8, 13, 95, 7, 7);

            // HAMMER HEAD
            h.setColor(new Color(50, 50, 70));
            h.fillRoundRect(-45, -48, 90, 45, 13, 13);

            h.setPaint(new GradientPaint(
                    -40, -45, new Color(245, 245, 255),
                    40, 0, new Color(90, 100, 130)
            ));

            h.fillRoundRect(-43, -50, 86, 40, 13, 13);

            // HEAD HIGHLIGHT
            h.setColor(new Color(255, 255, 255, 180));
            h.fillRoundRect(-32, -45, 48, 7, 5, 5);

            h.setColor(new Color(45, 45, 65));
            h.setStroke(new BasicStroke(2));
            h.drawRoundRect(-43, -50, 86, 40, 13, 13);

            h.dispose();
        }

        // MESSAGE
        private void drawMessage(Graphics2D g) {

            g.setFont(new Font("Arial", Font.BOLD, 18));
            g.setColor(Color.WHITE);

            FontMetrics fm = g.getFontMetrics();

            g.drawString(
                    message,
                    (getWidth() - fm.stringWidth(message)) / 2,
                    575
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(WhackAMole::new);
    }
}
