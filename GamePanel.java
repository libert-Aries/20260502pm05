import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GamePanel extends JPanel implements KeyListener, Runnable {
    private Plane player;
    private List<Bullet> bullets;
    private List<Enemy> enemies;
    private List<Bullet> enemyBullets;
    private boolean isRunning;
    private boolean isPaused;
    private boolean isGameOver;
    private boolean isGameStart;
    private int score;
    private Thread gameThread;
    private Random random;
    private long lastEnemySpawnTime;
    private int spawnInterval = 800;
    private boolean[] keys;
    private Sound shootSound;
    private Sound hitSound;
    private Sound explosionSound;

    public GamePanel() {
        setBackground(Color.BLACK);
        setFocusable(true);
        player = new Plane();
        bullets = new ArrayList<>();
        enemies = new ArrayList<>();
        enemyBullets = new ArrayList<>();
        keys = new boolean[256];
        random = new Random();
        isRunning = true;
        isPaused = false;
        isGameOver = false;
        isGameStart = false;
        score = 0;
        lastEnemySpawnTime = 0;

        shootSound = new Sound("/sounds/shoot.wav");
        hitSound = new Sound("/sounds/hit.wav");
        explosionSound = new Sound("/sounds/explosion.wav");

        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (!isGameStart) {
            drawStartScreen(g);
            return;
        }

        if (isGameOver) {
            drawGameOver(g);
            return;
        }

        if (isPaused) {
            drawPauseScreen(g);
        }

        player.draw(g);

        for (Bullet bullet : bullets) {
            bullet.draw(g);
        }

        for (Enemy enemy : enemies) {
            enemy.draw(g);
        }

        for (Bullet bullet : enemyBullets) {
            bullet.draw(g);
        }

        drawUI(g);
    }

    private void drawStartScreen(Graphics g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, GameFrame.WIDTH, GameFrame.HEIGHT);

        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 40));
        String title = "飞机大战";
        int titleWidth = g.getFontMetrics().stringWidth(title);
        g.drawString(title, (GameFrame.WIDTH - titleWidth) / 2, 200);

        g.setFont(new Font("微软雅黑", Font.PLAIN, 20));
        g.setColor(Color.YELLOW);
        String startMsg = "按 空格键 开始游戏";
        int startWidth = g.getFontMetrics().stringWidth(startMsg);
        g.drawString(startMsg, (GameFrame.WIDTH - startWidth) / 2, 350);

        drawKeyHints(g);
    }

    private void drawGameOver(Graphics g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, GameFrame.WIDTH, GameFrame.HEIGHT);

        g.setColor(Color.RED);
        g.setFont(new Font("微软雅黑", Font.BOLD, 48));
        String gameOver = "游戏结束";
        int width = g.getFontMetrics().stringWidth(gameOver);
        g.drawString(gameOver, (GameFrame.WIDTH - width) / 2, 250);

        g.setColor(Color.YELLOW);
        g.setFont(new Font("微软雅黑", Font.BOLD, 28));
        String scoreStr = "最终得分: " + score;
        int scoreWidth = g.getFontMetrics().stringWidth(scoreStr);
        g.drawString(scoreStr, (GameFrame.WIDTH - scoreWidth) / 2, 320);

        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.PLAIN, 20));
        String restart = "按 R 键重新开始";
        int restartWidth = g.getFontMetrics().stringWidth(restart);
        g.drawString(restart, (GameFrame.WIDTH - restartWidth) / 2, 400);
    }

    private void drawPauseScreen(Graphics g) {
        g.setColor(new Color(0, 0, 0, 100));
        g.fillRect(0, 0, GameFrame.WIDTH, GameFrame.HEIGHT);

        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 36));
        String pause = "游戏暂停";
        int width = g.getFontMetrics().stringWidth(pause);
        g.drawString(pause, (GameFrame.WIDTH - width) / 2, GameFrame.HEIGHT / 2 - 60);

        g.setFont(new Font("微软雅黑", Font.BOLD, 22));
        g.setColor(Color.YELLOW);
        String scoreStr = "当前得分: " + score;
        int scoreWidth = g.getFontMetrics().stringWidth(scoreStr);
        g.drawString(scoreStr, (GameFrame.WIDTH - scoreWidth) / 2, GameFrame.HEIGHT / 2);

        g.setColor(Color.RED);
        String hpStr = "剩余血量: " + player.getHp();
        int hpWidth = g.getFontMetrics().stringWidth(hpStr);
        g.drawString(hpStr, (GameFrame.WIDTH - hpWidth) / 2, GameFrame.HEIGHT / 2 + 35);

        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        String hint = "按 P 键继续游戏";
        int hintWidth = g.getFontMetrics().stringWidth(hint);
        g.drawString(hint, (GameFrame.WIDTH - hintWidth) / 2, GameFrame.HEIGHT / 2 + 85);
    }

    private void drawUI(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 18));

        g.drawString("得分: " + score, 20, 30);

        g.drawString("血量: ", 20, 55);
        int hpX = 80;
        int hpY = 42;
        for (int i = 0; i < player.getHp(); i++) {
            g.setColor(Color.RED);
            g.fillRect(hpX + i * 30, hpY, 25, 18);
            g.setColor(Color.WHITE);
            g.drawRect(hpX + i * 30, hpY, 25, 18);
        }
    }

    private void drawKeyHints(Graphics g) {
        g.setColor(Color.LIGHT_GRAY);
        g.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        int y = GameFrame.HEIGHT - 100;
        g.drawString("操作提示:", 20, y);
        y += 20;
        g.drawString("↑ ↓ ← → : 移动飞机", 20, y);
        y += 20;
        g.drawString("空格键 : 发射子弹", 20, y);
        y += 20;
        g.drawString("P : 暂停/继续游戏", 20, y);

        g.setColor(Color.DARK_GRAY);
        g.drawRect(10, GameFrame.HEIGHT - 110, 220, 105);
    }

    @Override
    public void run() {
        while (isRunning) {
            if (isGameStart && !isGameOver && !isPaused) {
                update();
            }
            repaint();
            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private void update() {
        if (keys[KeyEvent.VK_UP]) {
            player.moveUp();
        }
        if (keys[KeyEvent.VK_DOWN]) {
            player.moveDown();
        }
        if (keys[KeyEvent.VK_LEFT]) {
            player.moveLeft();
        }
        if (keys[KeyEvent.VK_RIGHT]) {
            player.moveRight();
        }

        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);
            bullet.move();
            if (bullet.isOutOfBound()) {
                bullets.remove(i);
            }
        }

        for (int i = enemyBullets.size() - 1; i >= 0; i--) {
            Bullet bullet = enemyBullets.get(i);
            bullet.move();
            if (bullet.isOutOfBound()) {
                enemyBullets.remove(i);
            }
        }

        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);
            enemy.move();
            if (enemy.isOutOfBound()) {
                enemies.remove(i);
            }
            Bullet enemyBullet = enemy.shoot();
            if (enemyBullet != null) {
                enemyBullets.add(enemyBullet);
            }
        }

        long currentTime = System.currentTimeMillis();
        if (currentTime - lastEnemySpawnTime > spawnInterval) {
            spawnEnemy();
            lastEnemySpawnTime = currentTime;
        }

        checkCollisions();

        if (player.getHp() <= 0) {
            isGameOver = true;
        }
    }

    private void spawnEnemy() {
        int type = random.nextInt(5) == 0 ? 1 : 0;
        enemies.add(new Enemy(type));
    }

    private void checkCollisions() {
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);
            for (int j = enemies.size() - 1; j >= 0; j--) {
                Enemy enemy = enemies.get(j);
                if (isColliding(bullet, enemy)) {
                    bullets.remove(i);
                    enemy.hit();
                    hitSound.play();
                    if (enemy.isDead()) {
                        enemies.remove(j);
                        explosionSound.play();
                        if (enemy.getType() == 1) {
                            score += 100;
                        } else {
                            score += 50;
                        }
                    }
                    break;
                }
            }
        }

        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);
            if (isColliding(enemy, player)) {
                enemies.remove(i);
                player.hit();
                explosionSound.play();
            }
        }

        for (int i = enemyBullets.size() - 1; i >= 0; i--) {
            Bullet bullet = enemyBullets.get(i);
            if (isColliding(bullet, player)) {
                enemyBullets.remove(i);
                player.hit();
                hitSound.play();
            }
        }
    }

    private boolean isColliding(Bullet a, Object b) {
        int ax = a.getX();
        int ay = a.getY();
        int aw = a.getWidth();
        int ah = a.getHeight();

        int bx, by, bw, bh;
        if (b instanceof Enemy) {
            Enemy e = (Enemy) b;
            bx = e.getX();
            by = e.getY();
            bw = e.getWidth();
            bh = e.getHeight();
        } else if (b instanceof Plane) {
            Plane p = (Plane) b;
            bx = p.getX();
            by = p.getY();
            bw = p.getWidth();
            bh = p.getHeight();
        } else {
            return false;
        }

        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by;
    }

    private boolean isColliding(Enemy a, Plane b) {
        return a.getX() < b.getX() + b.getWidth() &&
               a.getX() + a.getWidth() > b.getX() &&
               a.getY() < b.getY() + b.getHeight() &&
               a.getY() + a.getHeight() > b.getY();
    }

    private long lastShootTime = 0;
    private int shootCooldown = 200;

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        keys[key] = true;

        if (!isGameStart && key == KeyEvent.VK_SPACE) {
            isGameStart = true;
            resetGame();
        }

        if (isGameStart && !isGameOver) {
            if (key == KeyEvent.VK_SPACE) {
                long currentTime = System.currentTimeMillis();
                if (currentTime - lastShootTime > shootCooldown) {
                    bullets.add(player.shoot());
                    shootSound.play();
                    lastShootTime = currentTime;
                }
            }

            if (key == KeyEvent.VK_P) {
                isPaused = !isPaused;
            }
        }

        if (isGameOver && key == KeyEvent.VK_R) {
            resetGame();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        keys[e.getKeyCode()] = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    private void resetGame() {
        player = new Plane();
        bullets.clear();
        enemies.clear();
        enemyBullets.clear();
        score = 0;
        isGameOver = false;
        isPaused = false;
        lastEnemySpawnTime = System.currentTimeMillis();
        lastShootTime = 0;
    }
}
