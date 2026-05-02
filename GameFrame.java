import javax.swing.JFrame;

public class GameFrame extends JFrame {
    public static final int WIDTH = 500;
    public static final int HEIGHT = 700;

    public GameFrame() {
        setTitle("飞机大战");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        GamePanel panel = new GamePanel();
        add(panel);
        addKeyListener(panel);
        setFocusable(true);

        setVisible(true);
    }

    public static void main(String[] args) {
        new GameFrame();
    }
}
