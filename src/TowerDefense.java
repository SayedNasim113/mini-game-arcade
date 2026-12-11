
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class TowerDefense extends JFrame {

    private static final int W = 900;
    private static final int H = 540;

    private final Random random = new Random();

    private int coins = 250;
    private int health = 25;
    private int wave = 0;
    private int score = 0;
    private int enemiesToSpawn = 0;
    private int spawnDelay = 0;
    private int frame = 0;

    private boolean waveRunning = false;
    private boolean gameOver = false;
    private boolean victory = false;

    private String selectedType = "Archer";

    private Tower selectedTower;

    private final ArrayList<Enemy> enemies = new ArrayList<>();
    private final ArrayList<Tower> towers = new ArrayList<>();
    private final ArrayList<Projectile> projectiles = new ArrayList<>();
    private final ArrayList<Particle> particles = new ArrayList<>();
    private final ArrayList<Decoration> decorations = new ArrayList<>();

    private final int[][] path = {
        {-30, 265},
        {160, 265},
        {160, 110},
        {370, 110},
        {370, 420},
        {610, 420},
        {610, 245},
        {930, 245}
    };

    private JLabel coinsLabel;
    private JLabel healthLabel;
    private JLabel waveLabel;
    private JLabel scoreLabel;
    private JLabel messageLabel;

    private JButton startButton;
    private GamePanel gamePanel;

    private Timer timer;

    @Override
    public void dispose() {
        timer.stop();
        super.dispose();
    }

    public TowerDefense() {

        setTitle("Tower Defense - Realistic 2D");
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createDecorations();
        createInterface();
        pack();
        setLocationRelativeTo(null);

        timer = new Timer(16, e -> updateGame());
        timer.start();

        setVisible(true);
    }

    private void createDecorations() {

        for (int i = 0; i < 180; i++) {

            int x = random.nextInt(W);
            int y = random.nextInt(H);

            if (!isOnPath(x, y)) {
                decorations.add(new Decoration(x, y));
            }
        }
    }

    private void createInterface() {

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(20, 27, 32));

        JPanel top = new JPanel(new GridLayout(1, 4, 12, 0));
        top.setBackground(new Color(26, 34, 39));
        top.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        coinsLabel = createLabel("GOLD: " + coins);
        healthLabel = createLabel("BASE HP: " + health);
        waveLabel = createLabel("WAVE: 0 / 10");
        scoreLabel = createLabel("SCORE: " + score);

        top.add(coinsLabel);
        top.add(healthLabel);
        top.add(waveLabel);
        top.add(scoreLabel);

        root.add(top, BorderLayout.NORTH);

        gamePanel = new GamePanel();
        root.add(gamePanel, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(new Color(26, 34, 39));
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JPanel controls = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 5)
        );

        controls.setBackground(new Color(26, 34, 39));

        JButton archer = createButton("ARCHER | 50");
        JButton cannon = createButton("CANNON | 90");
        JButton sniper = createButton("SNIPER | 120");
        JButton upgrade = createButton("UPGRADE | 60");

        startButton = createButton("START WAVE");

        JButton restart = createButton("RESTART");
        JButton back = createButton("BACK TO MENU");

        archer.addActionListener(e -> selectType("Archer"));
        cannon.addActionListener(e -> selectType("Cannon"));
        sniper.addActionListener(e -> selectType("Sniper"));

        upgrade.addActionListener(e -> upgradeTower());
        startButton.addActionListener(e -> startWave());
        restart.addActionListener(e -> restartGame());

        back.addActionListener(e -> MainMenu.backFrom(this));

        controls.add(archer);
        controls.add(cannon);
        controls.add(sniper);
        controls.add(upgrade);
        controls.add(startButton);
        controls.add(restart);
        controls.add(back);

        messageLabel = new JLabel(
            "Select a tower, then click an empty area to build.",
            SwingConstants.CENTER
        );

        messageLabel.setForeground(new Color(205, 218, 205));
        messageLabel.setFont(new Font("Arial", Font.BOLD, 13));

        bottom.add(messageLabel, BorderLayout.NORTH);
        bottom.add(controls, BorderLayout.CENTER);

        root.add(bottom, BorderLayout.SOUTH);

        add(root);
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(new Color(235, 224, 185));
        label.setFont(new Font("Arial", Font.BOLD, 16));

        return label;
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 11));
        button.setForeground(new Color(245, 240, 220));
        button.setBackground(new Color(65, 79, 67));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(105, 125, 91)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(90, 115, 76));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(65, 79, 67));
            }
        });

        return button;
    }

    private void selectType(String type) {

        selectedType = type;
        selectedTower = null;

        messageLabel.setText(
            type + " selected. Click an empty area to build."
        );

        gamePanel.repaint();
    }

    private int towerCost(String type) {

        switch (type) {
            case "Cannon": return 90;
            case "Sniper": return 120;
            default: return 50;
        }
    }

    private void startWave() {

        if (gameOver || victory || waveRunning || wave >= 10) {
            return;
        }

        wave++;
        enemiesToSpawn = 5 + wave * 2;
        spawnDelay = 0;
        waveRunning = true;

        startButton.setEnabled(false);
        messageLabel.setText("Wave " + wave + " incoming!");

        updateLabels();
    }

    private void spawnEnemy() {

        int typeRoll = random.nextInt(100);
        String enemyType;

        if (wave >= 7 && typeRoll < 20) {
            enemyType = "Brute";
        } else if (wave >= 4 && typeRoll < 40) {
            enemyType = "Orc";
        } else if (typeRoll < 60) {
            enemyType = "Runner";
        } else {
            enemyType = "Goblin";
        }

        int hp;
        double speed;

        switch (enemyType) {

            case "Orc":
                hp = 120 + wave * 18;
                speed = 0.85 + wave * 0.025;
                break;

            case "Brute":
                hp = 230 + wave * 25;
                speed = 0.55 + wave * 0.015;
                break;

            case "Runner":
                hp = 40 + wave * 10;
                speed = 1.65 + wave * 0.04;
                break;

            default:
                hp = 65 + wave * 13;
                speed = 1.0 + wave * 0.035;
                break;
        }

        enemies.add(new Enemy(
            path[0][0], path[0][1], hp, speed, enemyType
        ));

        enemiesToSpawn--;
    }

    private void updateGame() {

        frame++;

        updateParticles();

        if (!gameOver && !victory && waveRunning) {

            if (enemiesToSpawn > 0) {

                spawnDelay++;

                if (spawnDelay >= 65) {
                    spawnEnemy();
                    spawnDelay = 0;
                }
            }

            updateEnemies();
            if (gameOver) {
                gamePanel.repaint();
                return;
            }
            updateTowers();
            updateProjectiles();

            if (enemiesToSpawn == 0 && enemies.isEmpty()) {

                waveRunning = false;
                startButton.setEnabled(wave < 10);

                int bonus = 50 + wave * 15;
                coins += bonus;

                messageLabel.setText(
                    "Wave completed! Bonus: " + bonus + " gold."
                );

                if (wave == 10) {
                    victory = true;
                    messageLabel.setText(
                        "VICTORY! You defended the kingdom!"
                    );
                }

                updateLabels();
            }
        }

        gamePanel.repaint();
    }

    private void updateEnemies() {

        Iterator<Enemy> iterator = enemies.iterator();

        while (iterator.hasNext()) {

            Enemy enemy = iterator.next();

            enemy.animation += 0.18;

            if (enemy.segment >= path.length - 1) {

                health--;

                createParticles(
                    enemy.x, enemy.y,
                    new Color(230, 65, 55), 15
                );

                iterator.remove();

                if (health <= 0) {

                    health = 0;
                    gameOver = true;
                    waveRunning = false;

                    timer.stop();

                    messageLabel.setText(
                        "Your base has fallen! Game over."
                    );
                    updateLabels();
                    return;
                }

                updateLabels();
                continue;
            }

            int tx = path[enemy.segment + 1][0];
            int ty = path[enemy.segment + 1][1];

            double dx = tx - enemy.x;
            double dy = ty - enemy.y;
            double distance = Math.hypot(dx, dy);

            if (distance <= enemy.speed) {

                enemy.x = tx;
                enemy.y = ty;
                enemy.segment++;

            } else {

                enemy.x += dx / distance * enemy.speed;
                enemy.y += dy / distance * enemy.speed;

                enemy.direction = Math.atan2(dy, dx);
            }
        }
    }

    private void updateTowers() {

        for (Tower tower : towers) {

            tower.cooldown--;

            if (tower.recoil > 0) {
                tower.recoil--;
            }

            Enemy target = findTarget(tower);

            if (target != null) {

                tower.angle = Math.atan2(
                    target.y - tower.y,
                    target.x - tower.x
                );

                if (tower.cooldown <= 0) {

                    double muzzleX =
                        tower.x + Math.cos(tower.angle) * 15;

                    double muzzleY =
                        tower.y + Math.sin(tower.angle) * 15;

                    projectiles.add(new Projectile(
                        muzzleX, muzzleY, target,
                        tower.damage, tower.type
                    ));

                    tower.cooldown = tower.fireRate;
                    tower.recoil = 7;

                    if (tower.type.equals("Cannon")) {
                        createParticles(
                            muzzleX, muzzleY,
                            new Color(255, 170, 70), 5
                        );
                    }
                }
            }
        }
    }

    private Enemy findTarget(Tower tower) {

        Enemy best = null;
        double bestDistance = Double.MAX_VALUE;

        for (Enemy enemy : enemies) {

            double distance = Math.hypot(
                enemy.x - tower.x,
                enemy.y - tower.y
            );

            if (distance <= tower.range && distance < bestDistance) {
                best = enemy;
                bestDistance = distance;
            }
        }

        return best;
    }

    private void updateProjectiles() {

        Iterator<Projectile> iterator = projectiles.iterator();

        while (iterator.hasNext()) {

            Projectile p = iterator.next();

            if (!enemies.contains(p.target)) {
                iterator.remove();
                continue;
            }

            double dx = p.target.x - p.x;
            double dy = p.target.y - p.y;
            double distance = Math.hypot(dx, dy);

            if (distance <= p.speed + 4) {

                Enemy target = p.target;
                target.hp -= p.damage;

                if (p.type.equals("Cannon")) {
                    createParticles(
                        target.x, target.y,
                        new Color(255, 135, 50), 20
                    );
                } else {
                    createParticles(
                        target.x, target.y,
                        new Color(235, 205, 110), 7
                    );
                }

                if (target.hp <= 0) {

                    enemies.remove(target);

                    coins += 12;
                    score += 10;

                    createParticles(
                        target.x, target.y,
                        new Color(160, 65, 55), 22
                    );

                    updateLabels();
                }

                iterator.remove();

            } else {

                p.x += dx / distance * p.speed;
                p.y += dy / distance * p.speed;
            }
        }
    }

    private void createParticles(
        double x, double y, Color color, int amount
    ) {

        for (int i = 0; i < amount; i++) {

            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 0.5 + random.nextDouble() * 3.5;

            particles.add(new Particle(
                x, y,
                Math.cos(angle) * speed,
                Math.sin(angle) * speed,
                color,
                18 + random.nextInt(20)
            ));
        }
    }

    private void updateParticles() {

        Iterator<Particle> iterator = particles.iterator();

        while (iterator.hasNext()) {

            Particle p = iterator.next();

            p.x += p.vx;
            p.y += p.vy;

            p.vx *= 0.96;
            p.vy *= 0.96;

            p.life--;

            if (p.life <= 0) {
                iterator.remove();
            }
        }
    }

    private void upgradeTower() {

        if (gameOver || victory) {
            return;
        }
        if (selectedTower == null) {
            messageLabel.setText("Select a tower first.");
            return;
        }

        if (selectedTower.level >= 3) {
            messageLabel.setText("Maximum tower level reached.");
            return;
        }

        if (coins < 60) {
            messageLabel.setText("Not enough gold!");
            return;
        }

        coins -= 60;

        selectedTower.level++;
        selectedTower.damage += 18;
        selectedTower.range += 20;

        messageLabel.setText(
            selectedTower.type + " upgraded to level "
            + selectedTower.level
        );

        updateLabels();
        gamePanel.repaint();
    }

    private void placeTower(int x, int y) {

        if (gameOver || victory || selectedTower != null) {
            return;
        }

        if (isOnPath(x, y)) {
            messageLabel.setText("Cannot build on the road.");
            return;
        }

        for (Tower tower : towers) {

            if (Math.hypot(tower.x - x, tower.y - y) < 58) {
                messageLabel.setText(
                    "Keep more distance between towers."
                );
                return;
            }
        }

        int cost = towerCost(selectedType);

        if (coins < cost) {
            messageLabel.setText("Not enough gold!");
            return;
        }

        coins -= cost;

        Tower tower = new Tower(x, y, selectedType);

        towers.add(tower);
        selectedTower = tower;

        createParticles(
            x, y, new Color(190, 175, 120), 12
        );

        messageLabel.setText(selectedType + " tower built.");

        updateLabels();
    }

    private boolean isOnPath(int x, int y) {

        for (int i = 0; i < path.length - 1; i++) {

            int x1 = path[i][0];
            int y1 = path[i][1];

            int x2 = path[i + 1][0];
            int y2 = path[i + 1][1];

            if (x1 == x2) {

                if (Math.abs(x - x1) < 43
                    && y >= Math.min(y1, y2) - 30
                    && y <= Math.max(y1, y2) + 30) {
                    return true;
                }

            } else if (y1 == y2) {

                if (Math.abs(y - y1) < 43
                    && x >= Math.min(x1, x2) - 30
                    && x <= Math.max(x1, x2) + 30) {
                    return true;
                }
            }
        }

        return false;
    }

    private void restartGame() {

        timer.stop();

        coins = 250;
        health = 25;
        wave = 0;
        score = 0;

        enemiesToSpawn = 0;
        spawnDelay = 0;
        frame = 0;

        waveRunning = false;
        gameOver = false;
        victory = false;

        enemies.clear();
        towers.clear();
        projectiles.clear();
        particles.clear();

        selectedTower = null;
        selectedType = "Archer";

        startButton.setEnabled(true);

        messageLabel.setText(
            "Select a tower, then click an empty area to build."
        );

        updateLabels();

        timer.start();
        gamePanel.repaint();
    }

    private void updateLabels() {

        coinsLabel.setText("GOLD: " + coins);
        healthLabel.setText("BASE HP: " + health);
        waveLabel.setText("WAVE: " + wave + " / 10");
        scoreLabel.setText("SCORE: " + score);
    }

    // =====================================================
    // GAME PANEL
    // =====================================================

    private class GamePanel extends JPanel {

        GamePanel() {

            setPreferredSize(new Dimension(W, H));

            addMouseListener(new MouseAdapter() {

                @Override
                public void mousePressed(MouseEvent e) {

                    if (gameOver || victory) {
                        return;
                    }

                    int x = e.getX();
                    int y = e.getY();

                    Tower clicked = null;

                    for (Tower tower : towers) {

                        if (Math.hypot(
                            tower.x - x,
                            tower.y - y
                        ) < 25) {

                            clicked = tower;
                            break;
                        }
                    }

                    if (clicked != null) {

                        selectedTower = clicked;

                        messageLabel.setText(
                            clicked.type + " Tower | Level "
                            + clicked.level + " | Damage "
                            + clicked.damage
                        );

                    } else {

                        selectedTower = null;
                        placeTower(x, y);
                    }

                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY
            );

            drawGround(g2);
            drawPath(g2);
            drawDecorations(g2);
            drawBase(g2);
            drawTowers(g2);
            drawEnemies(g2);
            drawProjectiles(g2);
            drawParticles(g2);
            drawOverlay(g2);

            g2.dispose();
        }

        private void drawGround(Graphics2D g2) {

            GradientPaint ground = new GradientPaint(
                0, 0, new Color(85, 125, 65),
                0, H, new Color(53, 92, 49)
            );

            g2.setPaint(ground);
            g2.fillRect(0, 0, W, H);

            g2.setStroke(new BasicStroke(1));

            for (int i = 0; i < 280; i++) {

                int x = (i * 73 + 17) % W;
                int y = (i * 47 + 11) % H;

                if (isOnPath(x, y)) {
                    continue;
                }

                g2.setColor(
                    i % 2 == 0
                    ? new Color(110, 150, 75, 110)
                    : new Color(38, 80, 42, 100)
                );

                g2.drawLine(x, y, x + 3, y - 5);
            }
        }

        private void drawPath(Graphics2D g2) {

            g2.setStroke(new BasicStroke(
                68, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND
            ));

            g2.setColor(new Color(42, 44, 32, 100));

            for (int i = 0; i < path.length - 1; i++) {
                g2.drawLine(
                    path[i][0] + 3, path[i][1] + 5,
                    path[i + 1][0] + 3, path[i + 1][1] + 5
                );
            }

            g2.setStroke(new BasicStroke(
                60, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND
            ));

            g2.setColor(new Color(117, 91, 63));

            for (int i = 0; i < path.length - 1; i++) {
                g2.drawLine(
                    path[i][0], path[i][1],
                    path[i + 1][0], path[i + 1][1]
                );
            }

            g2.setStroke(new BasicStroke(
                51, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND
            ));

            g2.setColor(new Color(158, 125, 88));

            for (int i = 0; i < path.length - 1; i++) {
                g2.drawLine(
                    path[i][0], path[i][1],
                    path[i + 1][0], path[i + 1][1]
                );
            }

            for (int i = 0; i < 180; i++) {

                int x = randomRoadX(i);
                int y = randomRoadY(i);

                g2.setColor(
                    i % 2 == 0
                    ? new Color(90, 69, 48, 90)
                    : new Color(218, 182, 131, 75)
                );

                g2.fillOval(x, y, 3, 3);
            }
        }

        private int randomRoadX(int seed) {

            int segment = seed % (path.length - 1);

            return (path[segment][0] + path[segment + 1][0]) / 2
                + (seed * 17 % 43) - 21;
        }

        private int randomRoadY(int seed) {

            int segment = seed % (path.length - 1);

            return (path[segment][1] + path[segment + 1][1]) / 2
                + (seed * 29 % 43) - 21;
        }

        private void drawDecorations(Graphics2D g2) {

            for (Decoration d : decorations) {

                if (d.type == 0) {
                    drawTree(g2, d.x, d.y, d.size);
                } else if (d.type == 1) {
                    drawRock(g2, d.x, d.y, d.size);
                } else {
                    drawBush(g2, d.x, d.y, d.size);
                }
            }
        }

        private void drawTree(Graphics2D g2, int x, int y, int size) {

            int r = size / 2;

            g2.setColor(new Color(20, 40, 22, 100));
            g2.fillOval(x - r + 5, y - r + 9, size + 8, size + 8);

            g2.setColor(new Color(78, 53, 35));
            g2.fillRoundRect(x - 5, y - 2, 10, size / 2 + 10, 5, 5);

            g2.setColor(new Color(29, 75, 35));
            g2.fillOval(x - r, y - r, size, size);

            g2.setColor(new Color(45, 105, 48));
            g2.fillOval(x - r + 4, y - r + 2, size - 9, size - 9);

            g2.setColor(new Color(76, 135, 58));
            g2.fillOval(x - r + 9, y - r + 5, size / 3, size / 3);
        }

        private void drawRock(Graphics2D g2, int x, int y, int size) {

            g2.setColor(new Color(30, 40, 30, 100));
            g2.fillOval(x - 2, y + 4, size + 8, size / 2 + 5);

            g2.setColor(new Color(102, 105, 94));
            g2.fillOval(x, y, size, size / 2 + 5);

            g2.setColor(new Color(155, 157, 139));
            g2.fillOval(x + 4, y + 2, size / 2, size / 4);
        }

        private void drawBush(Graphics2D g2, int x, int y, int size) {

            g2.setColor(new Color(30, 70, 32));
            g2.fillOval(x, y, size, size / 2);

            g2.setColor(new Color(53, 115, 49));
            g2.fillOval(x + 3, y - 2, size / 2, size / 2);

            g2.setColor(new Color(90, 140, 59));
            g2.fillOval(x + size / 2, y + 2, size / 3, size / 3);
        }

        private void drawBase(Graphics2D g2) {

            int x = 812;
            int y = 245;

            g2.setColor(new Color(20, 25, 20, 100));
            g2.fillOval(x - 30, y - 28, 75, 70);

            g2.setColor(new Color(105, 101, 91));
            g2.fillRect(x - 20, y - 20, 52, 45);

            g2.setColor(new Color(155, 146, 121));
            g2.fillRect(x - 15, y - 25, 42, 12);

            g2.setColor(new Color(75, 76, 70));
            g2.fillRect(x - 5, y - 10, 22, 35);

            g2.setColor(new Color(198, 176, 125));
            g2.fillOval(x - 10, y - 37, 33, 22);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 11));
            g2.drawString("BASE", x - 3, y + 42);
        }

        private void drawTowers(Graphics2D g2) {

            for (Tower tower : towers) {

                if (tower == selectedTower) {

                    g2.setColor(new Color(245, 220, 110, 35));

                    g2.fillOval(
                        tower.x - tower.range,
                        tower.y - tower.range,
                        tower.range * 2,
                        tower.range * 2
                    );

                    g2.setColor(new Color(255, 225, 120, 150));
                    g2.setStroke(new BasicStroke(1.5f));

                    g2.drawOval(
                        tower.x - tower.range,
                        tower.y - tower.range,
                        tower.range * 2,
                        tower.range * 2
                    );
                }

                g2.setColor(new Color(15, 20, 15, 110));
                g2.fillOval(tower.x - 23, tower.y - 12, 50, 40);

                g2.setColor(new Color(74, 73, 65));
                g2.fillOval(tower.x - 21, tower.y - 20, 42, 42);

                g2.setColor(new Color(140, 133, 111));
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(tower.x - 21, tower.y - 20, 42, 42);

                drawTowerStructure(g2, tower);

                g2.setColor(new Color(35, 35, 28));
                g2.fillOval(tower.x + 10, tower.y - 24, 19, 19);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 11));
                g2.drawString(
                    String.valueOf(tower.level),
                    tower.x + 16,
                    tower.y - 11
                );

                if (tower == selectedTower) {
                    g2.setColor(Color.YELLOW);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawOval(tower.x - 27, tower.y - 27, 54, 54);
                }
            }
        }

        private void drawTowerStructure(Graphics2D g2, Tower t) {

            Graphics2D g = (Graphics2D) g2.create();

            g.translate(t.x, t.y);
            g.rotate(t.angle);

            int recoil = t.recoil;

            if (t.type.equals("Archer")) {

                g.setColor(new Color(105, 68, 42));
                g.fillRect(-13, -13, 26, 26);

                g.setColor(new Color(160, 112, 62));
                g.fillRect(-9, -10, 18, 20);

                g.setColor(new Color(80, 45, 27));
                g.fillRect(1 - recoil, -4, 26, 8);

                g.setColor(new Color(206, 172, 111));
                g.fillOval(13 - recoil, -5, 10, 10);

            } else if (t.type.equals("Cannon")) {

                g.setColor(new Color(68, 75, 75));
                g.fillOval(-15, -15, 30, 30);

                g.setColor(new Color(115, 123, 119));
                g.fillOval(-11, -11, 22, 22);

                g.setColor(new Color(48, 52, 50));
                g.fillRoundRect(-2 - recoil, -7, 29, 14, 7, 7);

                g.setColor(new Color(170, 170, 155));
                g.fillOval(18 - recoil, -5, 9, 10);

            } else {

                g.setColor(new Color(83, 75, 100));
                g.fillOval(-15, -15, 30, 30);

                g.setColor(new Color(145, 127, 165));
                g.fillOval(-10, -10, 20, 20);

                g.setColor(new Color(40, 45, 53));
                g.fillRect(-recoil, -4, 35, 8);

                g.setColor(new Color(100, 150, 170));
                g.fillRect(24 - recoil, -2, 9, 4);
            }

            g.dispose();
        }

        private void drawEnemies(Graphics2D g2) {

            for (Enemy enemy : enemies) {

                Graphics2D g = (Graphics2D) g2.create();

                g.translate(enemy.x, enemy.y);
                g.rotate(enemy.direction);

                double step = Math.sin(enemy.animation) * 4;

                int size = enemy.type.equals("Brute") ? 22 :
                    enemy.type.equals("Orc") ? 18 : 14;

                Color body;
                Color armor;

                switch (enemy.type) {

                    case "Orc":
                        body = new Color(76, 117, 50);
                        armor = new Color(105, 72, 49);
                        break;

                    case "Brute":
                        body = new Color(112, 75, 59);
                        armor = new Color(75, 68, 60);
                        break;

                    case "Runner":
                        body = new Color(192, 144, 68);
                        armor = new Color(113, 73, 42);
                        break;

                    default:
                        body = new Color(102, 155, 65);
                        armor = new Color(83, 69, 48);
                        break;
                }

                g.setColor(new Color(15, 20, 15, 100));
                g.fillOval(-size, -size / 2 + 8, size * 2, size);

                g.setColor(new Color(65, 48, 35));

                g.fillRoundRect(
                    -size / 2,
                    size / 2 - 1 + (int) step,
                    size / 3, size / 2, 5, 5
                );

                g.fillRoundRect(
                    size / 5,
                    size / 2 - 1 - (int) step,
                    size / 3, size / 2, 5, 5
                );

                g.setColor(armor);
                g.fillOval(-size, -size, size * 2, size * 2);

                g.setColor(body);
                g.fillOval(
                    -size + 3, -size + 3,
                    size * 2 - 6, size * 2 - 6
                );

                g.setColor(body.brighter());
                g.fillOval(size / 4, -size / 2, size, size);

                g.setColor(new Color(255, 220, 130));
                g.fillOval(size / 2, -size / 4, 4, 4);

                g.setColor(Color.BLACK);
                g.fillOval(size / 2 + 1, -size / 4 + 1, 2, 2);

                g.setColor(armor.darker());
                g.drawLine(-size / 2, -size / 2, size / 3, size / 2);

                g.dispose();

                int barWidth = size * 2 + 5;
                int barX = (int) enemy.x - barWidth / 2;
                int barY = (int) enemy.y - size - 13;

                g2.setColor(new Color(35, 25, 20));
                g2.fillRoundRect(
                    barX - 1, barY - 1,
                    barWidth + 2, 6, 4, 4
                );

                g2.setColor(new Color(165, 40, 35));
                g2.fillRect(barX, barY, barWidth, 4);

                int hpWidth = (int) (
                    barWidth * Math.max(0, enemy.hp)
                    / (double) enemy.maxHp
                );

                g2.setColor(new Color(80, 200, 75));
                g2.fillRect(barX, barY, hpWidth, 4);
            }
        }

        private void drawProjectiles(Graphics2D g2) {

            for (Projectile p : projectiles) {

                if (p.type.equals("Cannon")) {

                    g2.setColor(new Color(35, 30, 25));
                    g2.fillOval(
                        (int) p.x - 7, (int) p.y - 7, 14, 14
                    );

                    g2.setColor(new Color(210, 135, 65));
                    g2.fillOval(
                        (int) p.x - 4, (int) p.y - 4, 8, 8
                    );

                } else if (p.type.equals("Sniper")) {

                    g2.setColor(new Color(120, 220, 230));
                    g2.setStroke(new BasicStroke(3));

                    g2.drawLine(
                        (int) p.x - 5, (int) p.y,
                        (int) p.x + 5, (int) p.y
                    );

                } else {

                    g2.setColor(new Color(100, 63, 35));
                    g2.setStroke(new BasicStroke(3));

                    g2.drawLine(
                        (int) p.x - 7, (int) p.y,
                        (int) p.x + 7, (int) p.y
                    );

                    g2.setColor(new Color(210, 190, 140));
                    g2.fillOval((int) p.x + 4, (int) p.y - 2, 4, 4);
                }
            }
        }

        private void drawParticles(Graphics2D g2) {

            for (Particle p : particles) {

                int alpha = Math.max(0, Math.min(255, p.life * 8));

                g2.setColor(new Color(
                    p.color.getRed(),
                    p.color.getGreen(),
                    p.color.getBlue(),
                    alpha
                ));

                int size = Math.max(2, p.life / 5);

                g2.fillOval(
                    (int) p.x - size / 2,
                    (int) p.y - size / 2,
                    size, size
                );
            }
        }

        private void drawOverlay(Graphics2D g2) {

            if (!gameOver && !victory) {
                return;
            }

            g2.setColor(new Color(12, 16, 13, 190));
            g2.fillRect(0, 0, W, H);

            String title = victory
                ? "KINGDOM DEFENDED!"
                : "KINGDOM FALLEN";

            g2.setFont(new Font("Serif", Font.BOLD, 39));

            FontMetrics fm = g2.getFontMetrics();

            g2.setColor(
                victory
                ? new Color(230, 205, 115)
                : new Color(210, 85, 65)
            );

            g2.drawString(
                title,
                (W - fm.stringWidth(title)) / 2,
                H / 2 - 10
            );

            g2.setFont(new Font("Arial", Font.PLAIN, 18));
            g2.setColor(Color.WHITE);

            String subtitle = "Press RESTART to play again";

            g2.drawString(
                subtitle,
                (W - g2.getFontMetrics().stringWidth(subtitle)) / 2,
                H / 2 + 30
            );
        }
    }

    // =====================================================
    // GAME OBJECTS
    // =====================================================

    private class Tower {

        int x, y;
        int damage, range, fireRate, cooldown, recoil;
        int level = 1;

        double angle;
        String type;

        Tower(int x, int y, String type) {

            this.x = x;
            this.y = y;
            this.type = type;

            switch (type) {

                case "Cannon":
                    damage = 38;
                    range = 145;
                    fireRate = 65;
                    break;

                case "Sniper":
                    damage = 75;
                    range = 220;
                    fireRate = 95;
                    break;

                default:
                    damage = 18;
                    range = 155;
                    fireRate = 27;
                    break;
            }
        }
    }

    private class Enemy {

        double x, y;
        double speed, direction, animation;

        int hp, maxHp, segment;
        String type;

        Enemy(
            double x, double y,
            int hp, double speed, String type
        ) {

            this.x = x;
            this.y = y;

            this.hp = hp;
            this.maxHp = hp;

            this.speed = speed;
            this.type = type;
        }
    }

    private class Projectile {

        double x, y;
        double speed = 8;

        int damage;

        Enemy target;
        String type;

        Projectile(
            double x, double y,
            Enemy target, int damage, String type
        ) {

            this.x = x;
            this.y = y;

            this.target = target;
            this.damage = damage;
            this.type = type;

            if (type.equals("Sniper")) {
                speed = 12;
            } else if (type.equals("Cannon")) {
                speed = 6;
            }
        }
    }

    private class Particle {

        double x, y;
        double vx, vy;

        int life;
        Color color;

        Particle(
            double x, double y,
            double vx, double vy,
            Color color, int life
        ) {

            this.x = x;
            this.y = y;

            this.vx = vx;
            this.vy = vy;

            this.color = color;
            this.life = life;
        }
    }

    private class Decoration {

        int x, y, size, type;
        Color color;

        Decoration(int x, int y) {

            this.x = x;
            this.y = y;

            size = 9 + random.nextInt(25);
            type = random.nextInt(3);

            color = new Color(
                60 + random.nextInt(40),
                95 + random.nextInt(40),
                45 + random.nextInt(25),
                100
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(TowerDefense::new);
    }
}
