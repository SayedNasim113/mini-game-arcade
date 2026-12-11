
import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class RockPaperScissors extends JFrame {

    private final Random random = new Random();

    private final Color background = new Color(13, 18, 35);
    private final Color panelColor = new Color(25, 33, 57);

    private String playerChoice = "";
    private String computerChoice = "";

    private int playerScore = 0;
    private int computerScore = 0;
    private int draws = 0;
    private int roundsPlayed = 0;

    private boolean revealing = false;
    private boolean roundFinished = false;
    private boolean matchFinished = false;

    private int animationTick = 0;

    private final JLabel playerScoreLabel = new JLabel("0");
    private final JLabel computerScoreLabel = new JLabel("0");
    private final JLabel drawLabel = new JLabel("0");
    private final JLabel roundLabel = new JLabel("ROUND 1 / 5");

    private final JLabel resultLabel =
            new JLabel("CHOOSE YOUR MOVE!", SwingConstants.CENTER);

    private final JLabel statusLabel =
            new JLabel("Make your choice below", SwingConstants.CENTER);

    private final HandPanel playerHand = new HandPanel(true);
    private final HandPanel computerHand = new HandPanel(false);

    private final JButton rockButton = new JButton("ROCK");
    private final JButton paperButton = new JButton("PAPER");
    private final JButton scissorsButton = new JButton("SCISSORS");
    private final JButton resetButton = new JButton("NEW MATCH");
    private final JButton backButton = new JButton("BACK TO MENU");

    private final Timer animationTimer;
    private Timer revealTimer;

    public RockPaperScissors() {

        setTitle("Rock Paper Scissors");
        setSize(900, 720);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 12));
        mainPanel.setBackground(background);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 22, 15, 22)
        );

        mainPanel.add(createHeader(), BorderLayout.NORTH);
        mainPanel.add(createGameArea(), BorderLayout.CENTER);
        mainPanel.add(createBottomArea(), BorderLayout.SOUTH);

        add(mainPanel);

        setupButtons();
        updateHands();
        updateRoundLabel();

        animationTimer = new Timer(35, e -> {
            animationTick++;
            playerHand.repaint();
            computerHand.repaint();
        });

        animationTimer.start();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                stopTimers();
            }
        });

        setVisible(true);
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(background);

        JLabel title = new JLabel(
                "ROCK PAPER SCISSORS",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 29));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "BEST OF 5  |  YOU VS COMPUTER",
                SwingConstants.CENTER
        );

        subtitle.setFont(new Font("Arial", Font.BOLD, 13));
        subtitle.setForeground(new Color(65, 190, 255));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        titlePanel.setBackground(background);

        titlePanel.add(title);
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.CENTER);
        header.add(createScoreboard(), BorderLayout.SOUTH);

        return header;
    }

    private JPanel createScoreboard() {

        JPanel board = new JPanel(new GridLayout(1, 3, 12, 0));
        board.setBackground(background);

        board.setBorder(
                BorderFactory.createEmptyBorder(15, 50, 5, 50)
        );

        board.add(createScoreCard("YOUR SCORE", playerScoreLabel));
        board.add(createScoreCard("DRAWS", drawLabel));
        board.add(createScoreCard("COMPUTER", computerScoreLabel));

        return board;
    }

    private JPanel createScoreCard(String title, JLabel score) {

        JPanel card = new JPanel(new GridLayout(2, 1, 0, 4));
        card.setBackground(panelColor);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(55, 75, 110), 1
                        ),
                        BorderFactory.createEmptyBorder(8, 5, 8, 5)
                )
        );

        JLabel heading = new JLabel(title, SwingConstants.CENTER);
        heading.setForeground(new Color(180, 195, 220));
        heading.setFont(new Font("Arial", Font.BOLD, 12));

        score.setForeground(Color.WHITE);
        score.setFont(new Font("Arial", Font.BOLD, 25));
        score.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(heading);
        card.add(score);

        return card;
    }

    private JPanel createGameArea() {

        JPanel area = new JPanel(new BorderLayout(0, 10));
        area.setBackground(background);

        roundLabel.setForeground(new Color(255, 205, 75));
        roundLabel.setFont(new Font("Arial", Font.BOLD, 16));
        roundLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel hands = new JPanel(new GridLayout(1, 2, 20, 0));
        hands.setBackground(background);

        hands.add(createPlayerCard(
                "YOU",
                new Color(35, 150, 240),
                playerHand
        ));

        hands.add(createPlayerCard(
                "COMPUTER",
                new Color(235, 85, 105),
                computerHand
        ));

        area.add(roundLabel, BorderLayout.NORTH);
        area.add(hands, BorderLayout.CENTER);

        return area;
    }

    private JPanel createPlayerCard(
            String name,
            Color color,
            HandPanel hand
    ) {

        JPanel card = new JPanel(new BorderLayout(5, 8));
        card.setBackground(panelColor);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(55, 75, 110), 1
                        ),
                        BorderFactory.createEmptyBorder(12, 12, 12, 12)
                )
        );

        JLabel nameLabel = new JLabel(name, SwingConstants.CENTER);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 19));
        nameLabel.setForeground(color);

        card.add(nameLabel, BorderLayout.NORTH);
        card.add(hand, BorderLayout.CENTER);

        return card;
    }

    private JPanel createBottomArea() {

        JPanel bottom = new JPanel(new BorderLayout(8, 10));
        bottom.setBackground(background);

        resultLabel.setForeground(Color.WHITE);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 23));

        statusLabel.setForeground(new Color(175, 190, 215));
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel messagePanel = new JPanel(new GridLayout(2, 1, 0, 4));
        messagePanel.setBackground(background);

        messagePanel.add(resultLabel);
        messagePanel.add(statusLabel);

        JPanel choices = new JPanel(new GridLayout(1, 3, 12, 0));
        choices.setBackground(background);

        styleChoiceButton(rockButton);
        styleChoiceButton(paperButton);
        styleChoiceButton(scissorsButton);

        choices.add(rockButton);
        choices.add(paperButton);
        choices.add(scissorsButton);

        JPanel footer = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 5)
        );

        footer.setBackground(background);

        styleSmallButton(resetButton);
        styleSmallButton(backButton);

        footer.add(resetButton);
        footer.add(backButton);

        bottom.add(messagePanel, BorderLayout.NORTH);
        bottom.add(choices, BorderLayout.CENTER);
        bottom.add(footer, BorderLayout.SOUTH);

        return bottom;
    }

    private void styleChoiceButton(JButton button) {

        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(35, 95, 155));
        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(14, 10, 14, 10)
        );

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void styleSmallButton(JButton button) {

        button.setFont(new Font("Arial", Font.BOLD, 11));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(55, 65, 90));
        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(9, 18, 9, 18)
        );

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void setupButtons() {

        rockButton.addActionListener(e -> playRound("ROCK"));
        paperButton.addActionListener(e -> playRound("PAPER"));
        scissorsButton.addActionListener(e -> playRound("SCISSORS"));

        resetButton.addActionListener(e -> resetGame());

        backButton.addActionListener(e -> MainMenu.backFrom(this));
    }

    private void playRound(String choice) {

        if (revealing || matchFinished) {
            return;
        }

        playerChoice = choice;

        String[] choices = {
                "ROCK",
                "PAPER",
                "SCISSORS"
        };

        // Computer independently selects a random move.
        computerChoice = choices[random.nextInt(3)];

        revealing = true;
        roundFinished = false;

        resultLabel.setText("READY!");
        resultLabel.setForeground(Color.WHITE);

        statusLabel.setText("Both players are making their move...");

        setChoiceButtonsEnabled(false);
        updateHands();

        if (revealTimer != null) {
            revealTimer.stop();
        }

        // Both hands move together, then reveal together.
        revealTimer = new Timer(1100, e -> {

            revealTimer.stop();

            revealing = false;
            roundFinished = true;

            roundsPlayed++;

            calculateResult();

            updateHands();
            updateScoreboard();
            updateRoundLabel();

            if (roundsPlayed == 5) {
                finishMatch();
            } else {
                setChoiceButtonsEnabled(true);
            }
        });

        revealTimer.setRepeats(false);
        revealTimer.start();
    }

    private void calculateResult() {

        if (playerChoice.equals(computerChoice)) {

            draws++;

            resultLabel.setText("ROUND DRAW!");
            resultLabel.setForeground(
                    new Color(255, 205, 75)
            );

            statusLabel.setText(
                    "Both selected " + playerChoice
            );

        } else if (
                (playerChoice.equals("ROCK")
                        && computerChoice.equals("SCISSORS"))
                ||
                (playerChoice.equals("PAPER")
                        && computerChoice.equals("ROCK"))
                ||
                (playerChoice.equals("SCISSORS")
                        && computerChoice.equals("PAPER"))
        ) {

            playerScore++;

            resultLabel.setText("YOU WIN THIS ROUND!");
            resultLabel.setForeground(
                    new Color(70, 225, 145)
            );

            statusLabel.setText(
                    playerChoice + " beats " + computerChoice
            );

        } else {

            computerScore++;

            resultLabel.setText("COMPUTER WINS THIS ROUND!");
            resultLabel.setForeground(
                    new Color(255, 90, 105)
            );

            statusLabel.setText(
                    computerChoice + " beats " + playerChoice
            );
        }
    }

    private void finishMatch() {

        matchFinished = true;
        setChoiceButtonsEnabled(false);

        if (playerScore > computerScore) {

            resultLabel.setText("YOU WIN THE MATCH!");
            resultLabel.setForeground(
                    new Color(70, 225, 145)
            );

            statusLabel.setText(
                    "Congratulations! You won " +
                    playerScore + " - " + computerScore
            );

        } else if (computerScore > playerScore) {

            resultLabel.setText("COMPUTER WINS THE MATCH!");
            resultLabel.setForeground(
                    new Color(255, 90, 105)
            );

            statusLabel.setText(
                    "Final score: " +
                    playerScore + " - " + computerScore
            );

        } else {

            resultLabel.setText("MATCH DRAW!");
            resultLabel.setForeground(
                    new Color(255, 205, 75)
            );

            statusLabel.setText(
                    "Both players finished with " +
                    playerScore + " points"
            );
        }

        roundLabel.setText("MATCH COMPLETED | 5 / 5");
    }

    private void updateScoreboard() {

        playerScoreLabel.setText(String.valueOf(playerScore));
        computerScoreLabel.setText(String.valueOf(computerScore));
        drawLabel.setText(String.valueOf(draws));
    }

    private void updateRoundLabel() {

        if (!matchFinished) {
            roundLabel.setText(
                    "ROUND " + (roundsPlayed + 1) + " / 5"
            );
        }
    }

    private void updateHands() {

        playerHand.setChoice(
                revealing || roundFinished ? playerChoice : ""
        );

        computerHand.setChoice(
                revealing || roundFinished ? computerChoice : ""
        );

        playerHand.repaint();
        computerHand.repaint();
    }

    private void setChoiceButtonsEnabled(boolean enabled) {

        rockButton.setEnabled(enabled);
        paperButton.setEnabled(enabled);
        scissorsButton.setEnabled(enabled);
    }

    private void resetGame() {

        if (revealTimer != null) {
            revealTimer.stop();
        }

        playerScore = 0;
        computerScore = 0;
        draws = 0;
        roundsPlayed = 0;

        playerChoice = "";
        computerChoice = "";

        revealing = false;
        roundFinished = false;
        matchFinished = false;

        resultLabel.setText("CHOOSE YOUR MOVE!");
        resultLabel.setForeground(Color.WHITE);

        statusLabel.setText("Make your choice below");

        setChoiceButtonsEnabled(true);

        updateScoreboard();
        updateRoundLabel();
        updateHands();
    }

    private void stopTimers() {

        animationTimer.stop();

        if (revealTimer != null) {
            revealTimer.stop();
        }
    }

    private class HandPanel extends JPanel {

        private String choice = "";
        private final boolean isPlayer;

        HandPanel(boolean isPlayer) {
            this.isPlayer = isPlayer;
            setOpaque(false);
        }

        void setChoice(String choice) {
            this.choice = choice;
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int cx = getWidth() / 2;
            int cy = getHeight() / 2;

            g2.setColor(new Color(35, 48, 75));
            g2.fillOval(cx - 105, cy - 105, 210, 210);

            g2.setColor(new Color(75, 100, 145));
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(cx - 105, cy - 105, 210, 210);

            if (choice.isEmpty()) {

                g2.setColor(new Color(145, 160, 190));
                g2.setFont(new Font("Arial", Font.BOLD, 22));

                drawCentered(g2, "?", cx, cy + 8);

                g2.setFont(new Font("Arial", Font.PLAIN, 13));
                drawCentered(g2, "WAITING", cx, cy + 45);

            } else {

                double movement = 0;

                if (revealing) {
                    movement = Math.sin(animationTick * 0.65) * 13;
                } else {
                    movement = Math.sin(animationTick * 0.12) * 2;
                }

                if (roundFinished) {

                    boolean winner = isPlayer
                            ? resultLabel.getText().equals(
                                    "YOU WIN THIS ROUND!"
                            ) || resultLabel.getText().equals(
                                    "YOU WIN THE MATCH!"
                            )
                            : resultLabel.getText().equals(
                                    "COMPUTER WINS THIS ROUND!"
                            ) || resultLabel.getText().equals(
                                    "COMPUTER WINS THE MATCH!"
                            );

                    movement += winner
                            ? -Math.abs(Math.sin(animationTick * 0.20)) * 8
                            : 0;
                }

                g2.translate(0, movement);

                drawHand(g2, cx, cy, choice);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 16));

                drawCentered(g2, choice, cx, cy + 125);
            }

            g2.dispose();
        }

        private void drawHand(
                Graphics2D g2,
                int cx,
                int cy,
                String type
        ) {

            Graphics2D hand = (Graphics2D) g2.create();

            hand.translate(cx, cy - 15);

            hand.setColor(new Color(255, 194, 145));
            hand.setStroke(new BasicStroke(
                    2,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));

            if (type.equals("ROCK")) {
                drawRock(hand);
            } else if (type.equals("PAPER")) {
                drawPaper(hand);
            } else {
                drawScissors(hand);
            }

            hand.dispose();
        }

        private void drawRock(Graphics2D g2) {

            g2.fillRoundRect(-25, 35, 50, 48, 15, 15);
            g2.fillRoundRect(-52, -25, 104, 78, 30, 30);

            for (int i = 0; i < 4; i++) {

                g2.fillRoundRect(
                        -45 + i * 23,
                        -34,
                        23,
                        38,
                        12,
                        12
                );
            }

            g2.fillRoundRect(30, -4, 32, 38, 15, 15);

            g2.setColor(new Color(215, 145, 105));
            g2.drawRoundRect(-52, -25, 104, 78, 30, 30);
        }

        private void drawPaper(Graphics2D g2) {

            g2.fillRoundRect(-25, 35, 50, 55, 12, 12);
            g2.fillRoundRect(-48, -10, 96, 85, 30, 25);

            for (int i = 0; i < 4; i++) {

                int x = -45 + i * 23;

                double wave = Math.sin(
                        animationTick * 0.18 + i * 0.6
                ) * 4;

                g2.fillRoundRect(
                        x,
                        (int) (-92 + wave),
                        22,
                        100,
                        12,
                        12
                );
            }

            g2.fillRoundRect(30, 12, 43, 25, 15, 15);

            g2.setColor(new Color(215, 145, 105));
            g2.drawRoundRect(-48, -10, 96, 85, 30, 25);
        }

        private void drawScissors(Graphics2D g2) {

            double movement = Math.sin(
                    animationTick * 0.20
            ) * 12;

            g2.fillRoundRect(-25, 40, 50, 48, 15, 15);
            g2.fillRoundRect(-45, 0, 90, 65, 25, 25);

            Graphics2D fingers = (Graphics2D) g2.create();

            fingers.rotate(
                    Math.toRadians(movement),
                    -20,
                    5
            );

            fingers.fillRoundRect(
                    -32, -100, 24, 115, 12, 12
            );

            fingers.dispose();

            fingers = (Graphics2D) g2.create();

            fingers.rotate(
                    Math.toRadians(-movement),
                    22,
                    5
            );

            fingers.fillRoundRect(
                    10, -100, 24, 115, 12, 12
            );

            fingers.dispose();

            g2.fillRoundRect(-25, 30, 55, 23, 12, 12);
            g2.fillRoundRect(27, 5, 38, 24, 14, 14);

            g2.setColor(new Color(215, 145, 105));
            g2.drawRoundRect(-45, 0, 90, 65, 25, 25);
        }

        private void drawCentered(
                Graphics2D g2,
                String text,
                int x,
                int y
        ) {

            FontMetrics fm = g2.getFontMetrics();

            g2.drawString(
                    text,
                    x - fm.stringWidth(text) / 2,
                    y
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(RockPaperScissors::new);
    }
}
