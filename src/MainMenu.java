
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainMenu extends JFrame {

    private final Color backgroundColor = new Color(13, 18, 35);
    private final Color buttonColor = new Color(30, 45, 75);
    private final Color hoverColor = new Color(25, 125, 145);

    private final String[] gameNames = {
        "TIC TAC TOE",
        "SNAKE GAME",
        "ROCK PAPER SCISSORS",
        "SPACE SHOOTER",
        "WHACK-A-MOLE",
        "FLAPPY BIRD",
        "TOWER DEFENSE",
        "PLATFORM JUMPER",
        "TOILET RUSH",
        "CATCH THE BALL"
    };

    public MainMenu() {

        setTitle("Mini Game Arcade");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 750);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 20));
        mainPanel.setBackground(backgroundColor);

        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );

        // HEADER
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 8));
        header.setBackground(backgroundColor);

        JLabel title = new JLabel(
            "MINI GAME ARCADE",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 34));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "CHOOSE YOUR GAME AND START PLAYING",
            SwingConstants.CENTER
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 190, 220));

        header.add(title);
        header.add(subtitle);

        mainPanel.add(header, BorderLayout.NORTH);

        // GAME BUTTON GRID
        JPanel gamePanel = new JPanel(new GridLayout(5, 2, 18, 18));
        gamePanel.setBackground(backgroundColor);

        for (int i = 0; i < gameNames.length; i++) {

            final int gameIndex = i;

            JButton gameButton = new JButton(gameNames[i]);

            gameButton.setFont(
                new Font("Arial", Font.BOLD, 17)
            );

            gameButton.setForeground(Color.WHITE);
            gameButton.setBackground(buttonColor);

            gameButton.setFocusPainted(false);

            gameButton.setBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                        new Color(65, 100, 140), 2
                    ),
                    BorderFactory.createEmptyBorder(
                        15, 10, 15, 10
                    )
                )
            );

            gameButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
            );

            gameButton.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseEntered(
                        java.awt.event.MouseEvent e
                    ) {
                        gameButton.setBackground(hoverColor);
                    }

                    @Override
                    public void mouseExited(
                        java.awt.event.MouseEvent e
                    ) {
                        gameButton.setBackground(buttonColor);
                    }
                }
            );

            gameButton.addActionListener(e ->
                launchGame(gameIndex)
            );

            gamePanel.add(gameButton);
        }

        mainPanel.add(gamePanel, BorderLayout.CENTER);

        // FOOTER
        JLabel footer = new JLabel(
            "10 GAMES  |  ONE ARCADE  |  ENDLESS FUN",
            SwingConstants.CENTER
        );

        footer.setForeground(new Color(135, 155, 185));
        footer.setFont(new Font("Arial", Font.BOLD, 12));

        mainPanel.add(footer, BorderLayout.SOUTH);

        add(mainPanel);

        setVisible(true);
    }

    private void launchGame(int index) {

        JFrame game;
        switch (index) {

            case 0:
                game = new TicTacToe();
                break;

            case 1:
                game = new SnakeGame();
                break;

            case 2:
                game = new RockPaperScissors();
                break;

            case 3:
                game = new SpaceShooter();
                break;

            case 4:
                game = new WhackAMole();
                break;

            case 5:
                game = new FlappyBird();
                break;

            case 6:
                game = new TowerDefense();
                break;

            case 7:
                game = new PlatformJumper();
                break;

            case 8:
                game = new ToiletRush();
                break;

            case 9:
                openCatchGame();
                return;

            default:
                JOptionPane.showMessageDialog(
                    this,
                    "Game not found!"
                );
                return;
        }

        game.getRootPane().putClientProperty(MainMenu.class, this);
        game.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (isDisplayable()) {
                    setVisible(true);
                }
            }
        });
        setVisible(false);
    }

    private void openCatchGame() {

        JFrame frame = new JFrame("Catch the Ball");
        CatchGame catchGame = new CatchGame();
        frame.add(catchGame);
        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                setVisible(true);
            }
        });

        setVisible(false);
        frame.setVisible(true);
        catchGame.requestFocusInWindow();
    }

    static void backFrom(JFrame game) {
        boolean launchedFromMenu = game.getRootPane().getClientProperty(MainMenu.class) != null;
        game.dispose();
        if (!launchedFromMenu) {
            new MainMenu();
        }
    }
}
