package pacman.ui;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ScoreCheck {
    private static final String FILE_NAME = "highscores.txt";

    public static void saveScore(String name, int score, int timeInSeconds) {
        try (FileWriter fw = new FileWriter(FILE_NAME, true);
             BufferedWriter bw = new BufferedWriter(fw)) {

            String date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            bw.write(name + "," + score + "," + timeInSeconds + "," + date);
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<String> loadScores() {
        List<String> scores = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                scores.add(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return scores;
    }
}
