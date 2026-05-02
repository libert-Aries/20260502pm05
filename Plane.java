import java.awt.Graphics;
import java.awt.Image;
import javax.swing.ImageIcon;

public class Plane {
    private int x;
    private int y;
    private int width;
    private int height;
    private int speed = 8;
    private int hp = 5;
    private Image image;
    private boolean isHit = false;
    private long hitTime = 0;

    public Plane() {
        this.width = 50;
        this.height = 60;
        java.net.URL imgUrl = getClass().getResource("/images/plane.png");
        if (imgUrl != null) {
            ImageIcon icon = new ImageIcon(imgUrl);
            if (icon.getImage() != null && icon.getImage().getWidth(null) > 0) {
                this.image = icon.getImage();
                this.width = image.getWidth(null);
                this.height = image.getHeight(null);
            }
        }
        this.x = (GameFrame.WIDTH - width) / 2;
        this.y = GameFrame.HEIGHT - 150;
    }

    public void moveUp() {
        if (y > 0) {
            y -= speed;
        }
    }

    public void moveDown() {
        if (y < GameFrame.HEIGHT - height - 30) {
            y += speed;
        }
    }

    public void moveLeft() {
        if (x > 0) {
            x -= speed;
        }
    }

    public void moveRight() {
        if (x < GameFrame.WIDTH - width) {
            x += speed;
        }
    }

    public void draw(Graphics g) {
        if (isHit) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - hitTime < 500) {
                if ((currentTime / 100) % 2 == 0) {
                    return;
                }
            } else {
                isHit = false;
            }
        }
        if (image != null) {
            g.drawImage(image, x, y, null);
        } else {
            g.setColor(java.awt.Color.BLUE);
            g.fillRect(x, y, width, height);
            g.setColor(java.awt.Color.YELLOW);
            g.fillRect(x + width / 2 - 5, y - 10, 10, 15);
        }
    }

    public Bullet shoot() {
        return new Bullet(x + width / 2 - 3, y);
    }

    public void hit() {
        hp--;
        isHit = true;
        hitTime = System.currentTimeMillis();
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

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }
}
