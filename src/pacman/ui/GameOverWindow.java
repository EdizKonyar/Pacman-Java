package pacman.ui;

import pacman.game.HighScoreCheck;
import pacman.game.Score;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class GameOverWindow extends JDialog {

    private final JTextField nameField;
    private String playerName = "";

    public GameOverWindow(int score, int time, List<String> previousScores, boolean won) {
        super((Frame) null, won ? "You Win!" : "Game Over", true);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel(won ? "YOU WIN!" : "GAME OVER", SwingConstants.CENTER);
        title.setFont(new Font("Courier New", Font.BOLD, 24));
        title.setForeground(won ? Color.GREEN : Color.RED);
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 10));
        panel.add(title, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        centerPanel.setBackground(Color.BLACK);

        JLabel scoreLabel = new JLabel("Score: " + score);
        JLabel timeLabel = new JLabel("Time Played: " + time + " seconds");
        JLabel namePrompt = new JLabel("Enter your name:");

        for (JLabel lbl : new JLabel[]{scoreLabel, timeLabel, namePrompt}) {
            lbl.setForeground(Color.YELLOW);
            lbl.setFont(new Font("Courier New", Font.PLAIN, 16));
        }

        nameField = new JTextField();
        nameField.setBackground(Color.BLACK);
        nameField.setForeground(Color.GREEN);
        nameField.setCaretColor(Color.GREEN);
        nameField.setFont(new Font("Courier New", Font.BOLD, 14));

        centerPanel.add(scoreLabel);
        centerPanel.add(timeLabel);
        centerPanel.add(namePrompt);
        centerPanel.add(nameField);
        panel.add(centerPanel, BorderLayout.CENTER);

        JButton okBtn = createStyledButton("Submit", Color.YELLOW);
        JButton menuBtn = createStyledButton("Return to Menu", Color.YELLOW);

        Dimension buttonSize = new Dimension(150, 40);
        okBtn.setPreferredSize(buttonSize);
        menuBtn.setPreferredSize(buttonSize);

        okBtn.addActionListener(e -> {
            playerName = nameField.getText().trim();
            if (playerName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a name.", "Warning", JOptionPane.WARNING_MESSAGE);
            } else {
                HighScoreCheck.saveScore(new Score(playerName, score, time));
                JOptionPane.showMessageDialog(this, "Score saved!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        menuBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(MainMenu::new);
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setBackground(Color.BLACK);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        bottomPanel.add(okBtn);
        bottomPanel.add(menuBtn);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(panel);
        setVisible(true);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

}