import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

public class CatchGame extends JPanel {
    private static final int WIDTH = 500, HEIGHT = 600, BALL_SIZE = 30;
    private static final int PADDLE_WIDTH = 100, PADDLE_HEIGHT = 15, PADDLE_Y = HEIGHT - 40;
    private final Timer timer = new Timer(20, e -> tick());
    private int ballX, ballY, paddleX, score;
    public CatchGame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        enableEvents(AWTEvent.KEY_EVENT_MASK);
        restart();
        addHierarchyListener(e -> { if (isShowing()) timer.start(); else timer.stop(); });
    }
    private void restart() {
        score = 0;
        paddleX = (WIDTH - PADDLE_WIDTH) / 2;
        dropBall();
    }
    private void dropBall() { ballX = (int) (Math.random() * (WIDTH - BALL_SIZE)); ballY = 0; }
    private void tick() {
        if (ballY > HEIGHT) return;
        int nextY = ballY + 4 + score;
        if (nextY + BALL_SIZE >= PADDLE_Y && ballY <= PADDLE_Y + PADDLE_HEIGHT
                && ballX + BALL_SIZE >= paddleX && ballX <= paddleX + PADDLE_WIDTH) {
            score++;
            dropBall();
        } else ballY = nextY;
        repaint();
    }
    @Override protected void processKeyEvent(KeyEvent e) {
        super.processKeyEvent(e);
        if (e.getID() != KeyEvent.KEY_PRESSED) return;
        if (e.getKeyCode() == KeyEvent.VK_LEFT) paddleX = Math.max(0, paddleX - 25);
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) paddleX = Math.min(WIDTH - PADDLE_WIDTH, paddleX + 25);
        if (e.getKeyCode() == KeyEvent.VK_R && ballY > HEIGHT) restart();
        repaint();
    }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.ORANGE); g.fillOval(ballX, ballY, BALL_SIZE, BALL_SIZE);
        g.setColor(Color.CYAN); g.fillRect(paddleX, PADDLE_Y, PADDLE_WIDTH, PADDLE_HEIGHT);
        g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, 10, 25);
        if (ballY > HEIGHT) {
            g.setFont(g.getFont().deriveFont(40f)); g.drawString("GAME OVER", 130, 300);
            g.setFont(g.getFont().deriveFont(Font.PLAIN, 20f)); g.drawString("Score: " + score + "   Press R to restart", 120, 340);
        }
    }
    public static void main(String[] args) {
        JFrame frame = new JFrame("Catch the Ball");
        frame.add(new CatchGame());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false); frame.pack();
        frame.setLocationRelativeTo(null); frame.setVisible(true);
    }
}
