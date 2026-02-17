import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.Random;

public class SnakeGame extends JFrame implements ActionListener {
    static final int WIDTH = 600;
    static final int HEIGHT = 600;
    static final int UNIT_SIZE = 20;
    static final int INITIAL_DELAY = 150;
    static final int BONUS_DURATION = 80;

    final LinkedList<Point> snake = new LinkedList<>();
    char direction = 'R';
    boolean running = false;
    boolean paused = false;
    boolean gameStarted = false;
    Timer timer;
    Point food;
    Point bonusFood = null;
    Random random = new Random();
    GamePanel panel;
    int score = 0;
    int highScore = 0;
    int delay = INITIAL_DELAY;
    int bonusTimer = 0;

    SnakeGame() {
        this.setTitle("Enhanced Snake Game");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);

        panel = new GamePanel();
        panel.setPreferredSize(new Dimension(WIDTH, HEIGHT)); // Correct panel size
        this.add(panel);
        this.pack(); // Adjust frame to panel
        this.setLocationRelativeTo(null); // Center on screen
        this.setVisible(true);
    }

    public void startGame() {
        snake.clear();
        snake.add(new Point(WIDTH / 2, HEIGHT / 2));
        direction = 'R';
        spawnFood();
        bonusFood = null;
        bonusTimer = 0;
        score = 0;
        delay = INITIAL_DELAY;
        running = true;
        paused = false;

        if (timer != null) timer.stop();
        timer = new Timer(delay, this);
        timer.start();
    }

    public void spawnFood() {
        int x = random.nextInt(WIDTH / UNIT_SIZE);
        int y = random.nextInt(HEIGHT / UNIT_SIZE);
        Point newFood = new Point(x * UNIT_SIZE, y * UNIT_SIZE);
        while (snake.contains(newFood) || (bonusFood != null && bonusFood.equals(newFood))) {
            x = random.nextInt(WIDTH / UNIT_SIZE);
            y = random.nextInt(HEIGHT / UNIT_SIZE);
            newFood = new Point(x * UNIT_SIZE, y * UNIT_SIZE);
        }
        food = newFood;

        
        if (random.nextInt(5) == 0) {
            int bx = random.nextInt(WIDTH / UNIT_SIZE);
            int by = random.nextInt(HEIGHT / UNIT_SIZE);
            Point newBonus = new Point(bx * UNIT_SIZE, by * UNIT_SIZE);
            while (snake.contains(newBonus) || newBonus.equals(food)) {
                bx = random.nextInt(WIDTH / UNIT_SIZE);
                by = random.nextInt(HEIGHT / UNIT_SIZE);
                newBonus = new Point(bx * UNIT_SIZE, by * UNIT_SIZE);
            }
            bonusFood = newBonus;
            bonusTimer = BONUS_DURATION;
        }
    }

    public void move() {
        Point head = new Point(snake.getFirst());

        switch (direction) {
            case 'U': head.y -= UNIT_SIZE; break;
            case 'D': head.y += UNIT_SIZE; break;
            case 'L': head.x -= UNIT_SIZE; break;
            case 'R': head.x += UNIT_SIZE; break;
        }

        if (head.equals(food)) {
            snake.addFirst(head);
            score++;
            spawnFood();
            increaseSpeed();
        } else if (bonusFood != null && head.equals(bonusFood)) {
            snake.addFirst(head);
            score += 5;
            bonusFood = null;
            increaseSpeed();
        } else {
            snake.removeLast();
            if (snake.contains(head)) {
                running = false;
            }
            snake.addFirst(head);
        }

        if (head.x < 0 || head.x >= WIDTH || head.y < 0 || head.y >= HEIGHT) {
            running = false;
        }

        if (bonusFood != null) {
            bonusTimer--;
            if (bonusTimer <= 0) {
                bonusFood = null;
            }
        }
    }

    public void increaseSpeed() {
        if (score % 5 == 0 && delay > 50) {
            delay -= 10;
            timer.setDelay(delay);
        }
    }

    public void gameOver(Graphics g) {
        if (score > highScore) {
            highScore = score;
        }

        g.setColor(Color.red);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        FontMetrics metrics = g.getFontMetrics();
        g.drawString("Game Over", (WIDTH - metrics.stringWidth("Game Over")) / 2, HEIGHT / 2 - 20);

        g.setFont(new Font("Arial", Font.PLAIN, 25));
metrics = g.getFontMetrics();
g.drawString("Score: " + score, (WIDTH - metrics.stringWidth("Score: " + score)) / 2, HEIGHT / 2 + 20);
g.drawString("High Score: " + highScore, (WIDTH - metrics.stringWidth("High Score: " + highScore)) / 2, HEIGHT / 2 + 50);
g.drawString("Press R to Restart", (WIDTH - metrics.stringWidth("Press R to Restart")) / 2, HEIGHT / 2 + 90);
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        if (running && !paused) {
            move();
        }
        panel.repaint();
    }

    class GamePanel extends JPanel implements KeyListener {
        GamePanel() {
            this.setBackground(Color.black);
            this.setFocusable(true);
            this.addKeyListener(this);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (!gameStarted) {
                drawStartScreen(g);
            } else if (running) {
                g.setColor(Color.gray);
                g.drawRect(0, 0, WIDTH, HEIGHT);

                g.setColor(new Color(255, 50, 50));
                g.fillOval(food.x, food.y, UNIT_SIZE, UNIT_SIZE);

                if (bonusFood != null) {
                    g.setColor(new Color(255, 215, 0)); // gold
                    g.fillOval(bonusFood.x, bonusFood.y, UNIT_SIZE, UNIT_SIZE);
                }

                for (int i = 0; i < snake.size(); i++) {
                    if (i == 0) {
                        g.setColor(new Color(0, 255, 0));
                    } else {
                        g.setColor(new Color(180, 255, 180));
                    }
                    Point p = snake.get(i);
                    g.fillRect(p.x, p.y, UNIT_SIZE, UNIT_SIZE);
                }

                g.setColor(Color.white);
                g.setFont(new Font("Arial", Font.BOLD, 20));
                FontMetrics metrics = g.getFontMetrics();
                g.drawString("Score: " + score, 10, 30);
                g.drawString("High: " + highScore, WIDTH - 10 - metrics.stringWidth("High: " + highScore), 30);

                if (paused) {
                    g.setFont(new Font("Arial", Font.BOLD, 30));
                    FontMetrics pauseMetrics = g.getFontMetrics();
                    g.drawString("Paused", (WIDTH - pauseMetrics.stringWidth("Paused")) / 2, HEIGHT / 2);
                }
            } else {
                gameOver(g);
                timer.stop();
            }
        }

       private void drawStartScreen(Graphics g) {
    int panelWidth = getWidth();
    int panelHeight = getHeight();

    g.setColor(Color.white);

    // Title
    g.setFont(new Font("Arial", Font.BOLD, 48));
    FontMetrics titleMetrics = g.getFontMetrics();
    String title = "Snake Game";
    g.drawString(title, (panelWidth - titleMetrics.stringWidth(title)) / 2, panelHeight / 2 - 30);

    // Subtitle
    g.setFont(new Font("Arial", Font.PLAIN, 28));
    FontMetrics subMetrics = g.getFontMetrics();
    String subtitle = "Press any key to Start";
    g.drawString(subtitle, (panelWidth - subMetrics.stringWidth(subtitle)) / 2, panelHeight / 2 + 20);
}


        @Override
        public void keyPressed(KeyEvent e) {
            if (!gameStarted) {
                gameStarted = true;
                startGame();
                repaint();
                return;
            }

            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    if (direction != 'R') direction = 'L';
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direction != 'L') direction = 'R';
                    break;
                case KeyEvent.VK_UP:
                    if (direction != 'D') direction = 'U';
                    break;
                case KeyEvent.VK_DOWN:
                    if (direction != 'U') direction = 'D';
                    break;
                case KeyEvent.VK_R:
                    if (!running) {
                        startGame();
                        repaint();
                    }
                    break;
                case KeyEvent.VK_P:
                    if (running) {
                        paused = !paused;
                        repaint();
                    }
                    break;
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {}

        @Override
        public void keyTyped(KeyEvent e) {}
    }

    public static void main(String[] args) {
        new SnakeGame();
    }
}
