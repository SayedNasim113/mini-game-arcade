
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.List;

public class ToiletRush extends JFrame {

    private static final int TOTAL_LEVELS = 20;

    private int level = 1;
    private boolean started = false;
    private boolean changingLevel = false;
    private boolean restartRequired = false;

    private long levelCompleteAt;
    private long startTime;

    private JLabel levelLabel;
    private JLabel timeLabel;
    private JLabel messageLabel;

    private GameBoard board;
    private Timer timer;

    private Player boy;
    private Player girl;

    private final List<Rectangle> walls = new ArrayList<>();
    private final List<Hazard> hazards = new ArrayList<>();

    private final Color dark = new Color(29, 34, 47);
    private final Color boyColor = new Color(45, 135, 245);
    private final Color girlColor = new Color(245, 95, 155);

    @Override
    public void dispose() {
        timer.stop();
        super.dispose();
    }

    public ToiletRush() {
        setTitle("Toilet Rush - 20 Levels");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 780);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        getContentPane().setBackground(dark);

        createHeader();

        board = new GameBoard();
        board.setPreferredSize(new Dimension(740, 570));
        add(board, BorderLayout.CENTER);

        createFooter();

        loadLevel();

        timer = new Timer(16, e -> updateGame());

        setVisible(true);
    }

    private void createHeader() {
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(dark);
        header.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 5));

        JPanel info = new JPanel(new FlowLayout());
        info.setBackground(dark);

        levelLabel = makeLabel("LEVEL 1 / 20", 20, Color.WHITE);
        timeLabel = makeLabel("TIME: 0s", 17, Color.WHITE);

        info.add(levelLabel);
        info.add(Box.createHorizontalStrut(40));
        info.add(timeLabel);

        messageLabel = makeLabel(
                "Guide the Boy and Girl to their destinations!",
                14,
                new Color(255, 220, 100)
        );

        header.add(info);
        header.add(messageLabel);

        add(header, BorderLayout.NORTH);
    }

    private void createFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        footer.setBackground(dark);

        JButton startButton = makeButton("START GAME");
        JButton restartButton = makeButton("RESTART LEVEL");
        JButton backButton = makeButton("BACK TO ARCADE");

        startButton.addActionListener(e -> startGame());
        restartButton.addActionListener(e -> restartLevel());

        backButton.addActionListener(e -> MainMenu.backFrom(this));

        footer.add(startButton);
        footer.add(restartButton);
        footer.add(backButton);

        add(footer, BorderLayout.SOUTH);
    }

    private JLabel makeLabel(String text, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, size));
        label.setForeground(color);
        return label;
    }

    private JButton makeButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(30, 155, 135));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(11, 15, 11, 15));
        return button;
    }

    private void startGame() {
        if (started || restartRequired) return;

        started = true;
        startTime = System.currentTimeMillis();

        messageLabel.setText("Draw both paths carefully!");
        timer.start();
        board.repaint();
    }

    private void restartLevel() {
        if (timer != null) timer.stop();

        started = false;
        changingLevel = false;

        loadLevel();

        timeLabel.setText("TIME: 0s");
        messageLabel.setText("Level " + level + " restarted. Press START GAME!");

        board.repaint();
    }

    private void loadLevel() {
        restartRequired = false;
        board.selectedPlayer = null;
        walls.clear();
        hazards.clear();

        boy = new Player(
                new Point(75, 510),
                new Point(75, 55),
                boyColor,
                true
        );

        girl = new Player(
                new Point(665, 510),
                new Point(665, 55),
                girlColor,
                false
        );

        // Horizontal walls with alternating openings.
        // Each opening creates a zigzag route.
        int rows = Math.min(3 + level / 2, 10);

        int wallTop = 105;
        int wallGap = 43;
        int wallHeight = 20;

        int leftStart = 25;
        int laneWidth = 320;

        for (int i = 0; i < rows; i++) {
            int y = wallTop + i * wallGap;

            int gapWidth = Math.max(75, 155 - level * 3);

            int boyGapX;
            int girlGapX;

            if (i % 2 == 0) {
                boyGapX = 220 - (level % 3) * 20;
                girlGapX = 470 + (level % 3) * 20;
            } else {
                boyGapX = 65 + (level % 3) * 20;
                girlGapX = 520 - (level % 3) * 20;
            }

            addWallWithGap(
                    leftStart, y, laneWidth,
                    boyGapX, gapWidth, wallHeight
            );

            addWallWithGap(
                    395, y, laneWidth,
                    girlGapX, gapWidth, wallHeight
            );
        }

        // Additional vertical walls for higher levels.
        if (level >= 5) {
            for (int i = 0; i < level / 3; i++) {
                int x = 130 + i * 35;
                int y = 180 + (i % 3) * 95;

                walls.add(new Rectangle(x, y, 18, 55));

                int gx = 500 - i * 25;
                walls.add(new Rectangle(gx, y + 30, 18, 55));
            }
        }

        // Moving hazards are introduced gradually.
        if (level >= 4) {
            int count = Math.min(1 + level / 4, 5);

            for (int i = 0; i < count; i++) {
                int y = 160 + i * 75;

                hazards.add(new Hazard(
                        160,
                        y,
                        40,
                        22,
                        1.5 + level * 0.12,
                        i % 2 == 0 ? 1 : -1,
                        25,
                        330
                ));

                hazards.add(new Hazard(
                        480,
                        y + 25,
                        40,
                        22,
                        1.5 + level * 0.12,
                        i % 2 == 0 ? -1 : 1,
                        395,
                        700
                ));
            }
        }

        levelLabel.setText("LEVEL " + level + " / " + TOTAL_LEVELS);

        board.repaint();
    }

    private void addWallWithGap(
            int x,
            int y,
            int width,
            int gapX,
            int gapWidth,
            int height
    ) {
        int firstWidth = gapX - x;
        int secondX = gapX + gapWidth;
        int secondWidth = x + width - secondX;

        if (firstWidth > 0) {
            walls.add(new Rectangle(x, y, firstWidth, height));
        }

        if (secondWidth > 0) {
            walls.add(new Rectangle(secondX, y, secondWidth, height));
        }
    }

    private void updateGame() {
        if (!started) return;

        long seconds = (System.currentTimeMillis() - startTime) / 1000;
        timeLabel.setText("TIME: " + seconds + "s");

        if (!changingLevel) {
            for (Hazard hazard : hazards) {
                hazard.move();
            }

            boy.move();
            girl.move();

            if (hitHazard(boy) || hitHazard(girl)) {
                started = false;
                restartRequired = true;
                board.selectedPlayer = null;
                timer.stop();

                messageLabel.setText("A character hit a moving obstacle! Restart the level.");

                JOptionPane.showMessageDialog(
                        this,
                        "A moving obstacle hit a character!\nTry the level again.",
                        "Level Failed",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (boy.arrived && girl.arrived) {
                changingLevel = true;
                levelCompleteAt = System.currentTimeMillis();
                messageLabel.setText("LEVEL " + level + " COMPLETED!");
            }
        }

        if (changingLevel &&
                System.currentTimeMillis() - levelCompleteAt >= 1400) {

            if (level < TOTAL_LEVELS) {
                level++;
                loadLevel();

                changingLevel = false;
                startTime = System.currentTimeMillis();

                messageLabel.setText("New challenge! Level " + level);
            } else {
                timer.stop();
                started = false;
                restartRequired = true;

                messageLabel.setText("YOU COMPLETED ALL 20 LEVELS!");

                JOptionPane.showMessageDialog(
                        this,
                        "Congratulations!\nYou completed all 20 levels!",
                        "Game Completed",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        }

        board.repaint();
    }

    private boolean hitHazard(Player player) {
        Rectangle character = new Rectangle(
                (int) player.x - 13,
                (int) player.y - 13,
                26,
                26
        );

        for (Hazard hazard : hazards) {
            if (character.intersects(hazard.getBounds())) {
                return true;
            }
        }

        return false;
    }

    private boolean hitsWall(List<Point> path) {
        for (int i = 1; i < path.size(); i++) {
            Point a = path.get(i - 1);
            Point b = path.get(i);

            for (Rectangle wall : walls) {
                if (wall.intersectsLine(a.x, a.y, b.x, b.y)) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean pathsCross(List<Point> first, List<Point> second) {
        for (int i = 1; i < first.size(); i++) {
            for (int j = 1; j < second.size(); j++) {
                Point a = first.get(i - 1);
                Point b = first.get(i);
                Point c = second.get(j - 1);
                Point d = second.get(j);

                if (Line2D.linesIntersect(
                        a.x, a.y, b.x, b.y,
                        c.x, c.y, d.x, d.y
                )) {
                    return true;
                }
            }
        }

        return false;
    }

    private class Player {
        Point start;
        Point target;
        Color color;
        boolean isBoy;

        List<Point> path = new ArrayList<>();

        double x;
        double y;

        int segment = 1;

        boolean pathReady = false;
        boolean arrived = false;

        Player(Point start, Point target, Color color, boolean isBoy) {
            this.start = start;
            this.target = target;
            this.color = color;
            this.isBoy = isBoy;
            reset();
        }

        void reset() {
            path.clear();
            path.add(new Point(start));

            x = start.x;
            y = start.y;

            segment = 1;
            pathReady = false;
            arrived = false;
        }

        void move() {
            if (!pathReady || arrived || changingLevel) return;

            if (segment >= path.size()) {
                arrived = true;
                return;
            }

            Point next = path.get(segment);

            double dx = next.x - x;
            double dy = next.y - y;
            double distance = Math.sqrt(dx * dx + dy * dy);

            double speed = 2.5 + level * 0.07;

            if (distance <= speed) {
                x = next.x;
                y = next.y;
                segment++;

                if (segment >= path.size()) {
                    arrived = true;
                }
            } else {
                x += dx / distance * speed;
                y += dy / distance * speed;
            }
        }

        void draw(Graphics2D g) {
            g.setStroke(new BasicStroke(
                    5,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));

            if (path.size() > 1) {
                g.setColor(color);

                for (int i = 1; i < path.size(); i++) {
                    Point a = path.get(i - 1);
                    Point b = path.get(i);

                    g.drawLine(a.x, a.y, b.x, b.y);
                }
            }

            drawCharacter(g, (int) x, (int) y, isBoy, color);
        }
    }

    private void drawCharacter(
            Graphics2D g,
            int x,
            int y,
            boolean isBoy,
            Color color
    ) {
        // Body
        g.setColor(color);
        g.fillRoundRect(x - 11, y - 2, 22, 27, 9, 9);

        // Head
        g.setColor(new Color(255, 210, 170));
        g.fillOval(x - 12, y - 28, 24, 24);

        // Hair
        g.setColor(isBoy
                ? new Color(65, 40, 25)
                : new Color(70, 35, 25));

        if (isBoy) {
            g.fillArc(x - 13, y - 31, 26, 18, 0, 180);
        } else {
            g.fillOval(x - 15, y - 32, 30, 25);
            g.setColor(new Color(255, 210, 170));
            g.fillOval(x - 10, y - 26, 20, 20);
            g.setColor(new Color(70, 35, 25));
            g.fillArc(x - 12, y - 32, 24, 16, 0, 180);
        }

        // Eyes
        g.setColor(Color.BLACK);
        g.fillOval(x - 6, y - 19, 3, 4);
        g.fillOval(x + 3, y - 19, 3, 4);

        // Smile
        g.drawArc(x - 5, y - 15, 10, 7, 190, 160);

        // Arms
        g.setStroke(new BasicStroke(3));
        g.drawLine(x - 10, y + 5, x - 18, y + 15);
        g.drawLine(x + 10, y + 5, x + 18, y + 15);

        // Legs
        g.drawLine(x - 5, y + 24, x - 9, y + 35);
        g.drawLine(x + 5, y + 24, x + 9, y + 35);
    }

    private class Hazard {
        double x;
        int y;
        int width;
        int height;

        double speed;
        int direction;

        int minX;
        int maxX;

        Hazard(
                double x,
                int y,
                int width,
                int height,
                double speed,
                int direction,
                int minX,
                int maxX
        ) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.speed = speed;
            this.direction = direction;
            this.minX = minX;
            this.maxX = maxX;
        }

        void move() {
            x += speed * direction;

            if (x <= minX || x + width >= maxX) {
                direction *= -1;
            }
        }

        Rectangle getBounds() {
            return new Rectangle(
                    (int) x,
                    y,
                    width,
                    height
            );
        }

        void draw(Graphics2D g) {
            g.setColor(new Color(210, 65, 55));
            g.fillRoundRect(
                    (int) x,
                    y,
                    width,
                    height,
                    10,
                    10
            );

            g.setColor(Color.WHITE);
            g.fillOval((int) x + 8, y + 6, 5, 5);
            g.fillOval((int) x + 26, y + 6, 5, 5);
        }
    }

    private class GameBoard extends JPanel {

        private Player selectedPlayer;

        GameBoard() {
            setBackground(new Color(235, 237, 222));

            MouseAdapter mouse = new MouseAdapter() {

                @Override
                public void mousePressed(MouseEvent e) {
                    if (!started || changingLevel) return;

                    Point p = e.getPoint();

                    if (!boy.pathReady &&
                            p.distance(boy.start) < 35) {
                        selectedPlayer = boy;
                    } else if (!girl.pathReady &&
                            p.distance(girl.start) < 35) {
                        selectedPlayer = girl;
                    } else {
                        selectedPlayer = null;
                    }

                    if (selectedPlayer != null) {
                        selectedPlayer.reset();
                    }
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (selectedPlayer == null || !started) return;

                    Point p = e.getPoint();

                    p.x = Math.max(5, Math.min(getWidth() - 5, p.x));
                    p.y = Math.max(5, Math.min(getHeight() - 5, p.y));

                    List<Point> path = selectedPlayer.path;
                    Point last = path.get(path.size() - 1);

                    if (last.distance(p) >= 5) {
                        path.add(p);
                        repaint();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (selectedPlayer == null) return;

                    Player player = selectedPlayer;
                    selectedPlayer = null;

                    Point p = e.getPoint();

                    if (p.distance(player.target) > 45) {
                        player.reset();
                        messageLabel.setText("Connect the path to the correct destination.");
                        repaint();
                        return;
                    }

                    player.path.add(new Point(player.target));

                    if (hitsWall(player.path)) {
                        player.reset();
                        messageLabel.setText("You hit a wall! Try another route.");
                        repaint();
                        return;
                    }

                    Player other = player == boy ? girl : boy;

                    if (other.pathReady &&
                            pathsCross(player.path, other.path)) {
                        player.reset();
                        messageLabel.setText("Paths cannot cross!");
                        repaint();
                        return;
                    }

                    player.pathReady = true;
                    player.segment = 1;

                    messageLabel.setText(
                            other.pathReady
                                    ? "Both paths are ready!"
                                    : "Path ready. Now draw the other character's path."
                    );

                    repaint();
                }
            };

            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            drawDestinations(g);
            drawWalls(g);
            drawHazards(g);
            drawStartingPoints(g);

            boy.draw(g);
            girl.draw(g);

            g.dispose();
        }

        private void drawDestinations(Graphics2D g) {
            drawToilet(g, boy.target, boyColor);
            drawToilet(g, girl.target, girlColor);
        }

        private void drawToilet(Graphics2D g, Point p, Color color) {
            int x = p.x - 21;
            int y = p.y - 24;

            g.setColor(color);
            g.fillRoundRect(x, y, 42, 45, 10, 10);

            g.setColor(Color.WHITE);
            g.fillRoundRect(x + 7, y + 5, 28, 15, 8, 8);
            g.fillRoundRect(x + 7, y + 23, 28, 14, 8, 8);

            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 9));
            g.drawString("WC", x + 13, y + 43);
        }

        private void drawWalls(Graphics2D g) {
            for (Rectangle wall : walls) {
                g.setColor(new Color(90, 95, 108));
                g.fillRoundRect(
                        wall.x,
                        wall.y,
                        wall.width,
                        wall.height,
                        6,
                        6
                );

                g.setColor(new Color(55, 60, 70));
                g.drawRoundRect(
                        wall.x,
                        wall.y,
                        wall.width,
                        wall.height,
                        6,
                        6
                );
            }
        }

        private void drawHazards(Graphics2D g) {
            for (Hazard hazard : hazards) {
                hazard.draw(g);
            }
        }

        private void drawStartingPoints(Graphics2D g) {
            g.setColor(boyColor);
            g.fillOval(boy.start.x - 18, boy.start.y - 18, 36, 36);

            g.setColor(girlColor);
            g.fillOval(girl.start.x - 18, girl.start.y - 18, 36, 36);

            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 12));

            g.drawString("BOY", boy.start.x - 13, boy.start.y + 34);
            g.drawString("GIRL", girl.start.x - 15, girl.start.y + 34);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ToiletRush::new);
    }
}
