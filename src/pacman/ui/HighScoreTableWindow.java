package pacman.ui;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.util.*;
import java.util.List;

public class HighScoreTableWindow extends JFrame {
    private final DefaultTableModel model;
    private final List<String> originalScores;
    private final File scoreFile = new File("highscores.txt");

    public HighScoreTableWindow(List<String> scores) {
        this.originalScores = new ArrayList<>(scores);

        setTitle("High Score Table");
        setSize(500, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.BLACK);

        JLabel title = new JLabel("High Scores", SwingConstants.CENTER);
        title.setForeground(Color.YELLOW);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"Name", "Score", "Time (s)", "Date"};
        model = new DefaultTableModel(columns, 0);

        for (String score : scores) {
            String[] parts = score.split(",");
            if (parts.length == 4) {
                model.addRow(parts);
            }
        }

        JTable table = new JTable(model);
        table.setEnabled(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.setBackground(Color.DARK_GRAY);
        table.setForeground(Color.WHITE);
        table.setFont(new Font("Monospaced", Font.PLAIN, 14));
        table.setRowHeight(24);
        table.getTableHeader().setForeground(Color.YELLOW);
        table.getTableHeader().setBackground(Color.BLACK);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));


        TableRowSorter<TableModel> sorter = new TableRowSorter<>(model);
        sorter.setComparator(1, Comparator.comparingInt(o -> Integer.parseInt(o.toString())).reversed());

        table.setRowSorter(sorter);
        sorter.toggleSortOrder(1);

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);


        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.setFont(new Font("Arial", Font.BOLD, 14));
        deleteBtn.setBackground(Color.RED);
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFocusPainted(false);

        deleteBtn.addActionListener((ActionEvent e) -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int modelIndex = table.convertRowIndexToModel(selectedRow);
                model.removeRow(modelIndex);

                saveScoresToFile();
            } else {
                JOptionPane.showMessageDialog(this, "Please select a row to delete.");
            }
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(Color.BLACK);
        bottomPanel.add(deleteBtn);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        add(panel);
        setVisible(true);
    }

    private void saveScoresToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(scoreFile))) {
            for (int i = 0; i < model.getRowCount(); i++) {
                String name = model.getValueAt(i, 0).toString();
                String score = model.getValueAt(i, 1).toString();
                String time = model.getValueAt(i, 2).toString();
                String date = model.getValueAt(i, 3).toString();
                writer.write(name + "," + score + "," + time + "," + date);
                writer.newLine();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
