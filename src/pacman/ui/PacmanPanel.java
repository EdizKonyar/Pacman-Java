package pacman.ui;

import javax.swing.*;
import java.awt.*;

public class PacmanPanel extends JPanel implements Runnable {
    private final Image pacmanOpen;
    private final Image pacmanClosed;
    private Image currentImage;
    private boolean mouthOpen = true;
    private final int size;

    public PacmanPanel(int size) {
        this.size = size;
        setPreferredSize(new Dimension(size, size));
        setBackground(Color.BLACK);

        pacmanOpen = new ImageIcon(getClass().getResource("/assets/pacmanRight.png")).getImage();
        pacmanClosed = new ImageIcon(getClass().getResource("/assets/pacmanClose.png")).getImage();
        currentImage = pacmanOpen;

        Thread animationThread = new Thread(this);
        animationThread.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(currentImage, 0, 0, size, size, this);
    }

    @Override
    public void run() {
        while (true) {
            mouthOpen = !mouthOpen;
            currentImage = mouthOpen ? pacmanOpen : pacmanClosed;
            repaint();
            try {
                Thread.sleep(300);
            } catch (InterruptedException ignored) {}
        }
    }
}
