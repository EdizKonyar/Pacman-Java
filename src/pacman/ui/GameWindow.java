package pacman.ui;

import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame {
    private JLabel scoreLabel;
    private JLabel timeLabel;
    private JLabel livesLabel;

    private BoardPanel board;

    public GameWindow(String boardSize) {
        setTitle("Pacman - " + boardSize + " Board");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());


        JPanel topPanel = new JPanel();
        topPanel.setBackground(Color.BLACK);
        topPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 30, 5));

        scoreLabel = new JLabel("Score: 0");
        timeLabel = new JLabel("Time: 0s");
        livesLabel = new JLabel("Lives: 3");

        Font font = new Font("Arial", Font.BOLD, 16);
        for (JLabel label : new JLabel[]{scoreLabel, timeLabel, livesLabel}) {
            label.setForeground(Color.YELLOW);
            label.setFont(font);
            topPanel.add(label);
        }

        add(topPanel, BorderLayout.NORTH);


        board = new BoardPanel(boardSize);
        add(board, BorderLayout.CENTER);


        Thread hudThread = new Thread(() -> {
            try {
                while (true) {
                    SwingUtilities.invokeLater(() -> updateInfo());
                    Thread.sleep(500);
                }
            } catch (InterruptedException ignored) {}
        });
        hudThread.start();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void updateInfo() {
        scoreLabel.setText("Score: " + board.getScore());
        timeLabel.setText("Time: " + board.getElapsedTime() + "s");
        livesLabel.setText("Lives: " + board.getLives());
    }
}
