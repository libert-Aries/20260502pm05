import java.awt.Graphics;
import java.awt.Image;
import java.util.Random;
import javax.swing.ImageIcon;

public class Enemy {
    private int x;
    private int y;
    private int width;
    private int height;
    private int speed;
    private int hp = 1;
    private Image image;
    private Random random = new Random();
    private int type;
    private long lastShootTime = 0;
    private int shootInterval = 2000;

    public Enemy(int type) {
        this.type = type;
        this.image = null;
        if (type == 1) {
            this.hp = 3;
            this.speed = 2;
            this.width = 40;
            this.height = 40;
            java.net.URL imgUrl = getClass().getResource("/images/enemy1.png");
            if (imgUrl != null) {
                ImageIcon icon = new ImageIcon(imgUrl);
                if (icon.getImage() != null && icon.getImage().getWidth(null) > 0) {
                    this.image = icon.getImage();
                    this.width = image.getWidth(null);
                    this.height = image.getHeight(null);
                }
            }
        } else {
            this.hp = 1;
            this.speed = random.nextInt(3) + 2;
            this.width = 30;
            this.height = 30;
            java.net.URL imgUrl = getClass().getResource("/images/enemy0.png");
            if (imgUrl != null) {
                ImageIcon icon = new ImageIcon(imgUrl);
                if (icon.getImage() != null && icon.getImage().getWidth(null) > 0) {
                    this.image = icon.getImage();
                    this.width = image.getWidth(null);
                    this.height = image.getHeight(null);
                }
            }
        }
        this.x = random.nextInt(GameFrame.WIDTH - width);
        this.y = -height;
        this.lastShootTime = System.currentTimeMillis();
    }

    public void move() {
        y += speed;
    }

    public void draw(Graphics g) {
        if (image != null) {
            g.drawImage(image, x, y, null);
        } else {
            if (type == 1) {
                g.setColor(java.awt.Color.MAGENTA);
            } else {
                g.setColor(java.awt.Color.RED);
            }
            g.fillRect(x, y, width, height);
            g.setColor(java.awt.Color.GRAY);
            g.fillRect(x + width / 2 - 3, y + height, 6, 8);
        }
    }

    public Bullet shoot() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastShootTime > shootInterval) {
            lastShootTime = currentTime;
            return new Bullet(x + width / 2 - 3, y + height, true);
        }
        return null;
    }

    public boolean isOutOfBound() {
        return y > GameFrame.HEIGHT;
    }

    public void hit() {
        hp--;
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getType() {
        return type;
    }
}
