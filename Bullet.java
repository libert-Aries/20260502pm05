import java.awt.Graphics;
import java.awt.Image;
import javax.swing.ImageIcon;

public class Bullet {
    private int x;
    private int y;
    private int width = 6;
    private int height = 15;
    private int speed = 12;
    private Image image;
    private boolean isEnemyBullet = false;

    public Bullet(int x, int y) {
        this.x = x;
        this.y = y;
        this.image = null;
        java.net.URL imgUrl = getClass().getResource("/images/bullet.png");
        if (imgUrl != null) {
            ImageIcon icon = new ImageIcon(imgUrl);
            if (icon.getImage() != null && icon.getImage().getWidth(null) > 0) {
                this.image = icon.getImage();
                this.width = image.getWidth(null);
                this.height = image.getHeight(null);
            }
        }
    }

    public Bullet(int x, int y, boolean isEnemy) {
        this(x, y);
        this.isEnemyBullet = isEnemy;
        this.speed = 6;
    }

    public void move() {
        if (isEnemyBullet) {
            y += speed;
        } else {
            y -= speed;
        }
    }

    public void draw(Graphics g) {
        if (image != null) {
            g.drawImage(image, x, y, null);
        } else {
            if (isEnemyBullet) {
                g.setColor(java.awt.Color.RED);
            } else {
                g.setColor(java.awt.Color.YELLOW);
            }
            g.fillRect(x, y, width, height);
        }
    }

    public boolean isOutOfBound() {
        return y < -height || y > GameFrame.HEIGHT;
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

    public boolean isEnemyBullet() {
        return isEnemyBullet;
    }
}
