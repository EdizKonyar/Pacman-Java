package pacman.ui;

import pacman.game.HighScoreCheck;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class MainMenu extends JFrame {
    public MainMenu() {
        setTitle("Pacman - Main Menu");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.BLACK);


        JPanel pacmanWrapper = new JPanel();
        pacmanWrapper.setBackground(Color.BLACK);
        pacmanWrapper.setPreferredSize(new Dimension(800, 160));
        pacmanWrapper.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 40));

        PacmanPanel animatedPacman = new PacmanPanel(130);
        pacmanWrapper.add(animatedPacman);
        mainPanel.add(pacmanWrapper, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 20, 20));
        buttonPanel.setBackground(Color.BLACK);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(80, 200, 70, 200));

        JButton newGameButton = createArcadeButton("New Game");
        newGameButton.addActionListener(e -> {
            String[] sizes = {"Tiny", "Standart", "Huge"};
            UIManager.put("OptionPane.background", Color.BLACK);
            UIManager.put("Panel.background", Color.BLACK);
            UIManager.put("OptionPane.messageForeground", Color.YELLOW);
            UIManager.put("OptionPane.foreground", Color.YELLOW);
            UIManager.put("OptionPane.messageFont", new Font("Courier New", Font.BOLD, 16));
            UIManager.put("OptionPane.buttonFont", new Font("Arial", Font.BOLD, 14));

            String selectedSize = (String) JOptionPane.showInputDialog(
                    this,
                    "Choose board size:",
                    "Board Selection",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    sizes,
                    sizes[0]
            );

            if (selectedSize != null) {
                new GameWindow(selectedSize);
                dispose();
            }
        });

        JButton highScoresButton = createArcadeButton("High Scores");
        highScoresButton.addActionListener(e -> {
            List<String> scores = HighScoreCheck.loadScores();
            if (scores.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No scores saved yet!", "High Scores", JOptionPane.INFORMATION_MESSAGE);
            } else {
                new HighScoreTableWindow(scores);
            }
        });

        JButton exitButton = createArcadeButton("Exit");
        exitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(newGameButton);
        buttonPanel.add(highScoresButton);
        buttonPanel.add(exitButton);

        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        add(mainPanel);
        setVisible(true);
    }

    private JButton createArcadeButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Courier New", Font.BOLD, 20));
        button.setForeground(Color.YELLOW);
        button.setBackground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));
        button.setOpaque(true);


        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 5));
                button.setBackground(new Color(30, 30, 30));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));
                button.setBackground(Color.BLACK);
            }
        });

        return button;
    }
}
