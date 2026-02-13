package pacman.game;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HighScoreCheck {
    private static final String FILE_NAME = "highscores.ser";

    public static void saveScore(Score score) {
        List<Score> scores = loadScoreObjects();
        scores.add(score);
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(scores);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<String> loadScores() {
        List<Score> scoreObjects = loadScoreObjects();
        List<String> lines = new ArrayList<>();
        for (Score s : scoreObjects) {
            lines.add(s.toString());
        }
        return lines;
    }

    public static List<Score> loadScoreObjects() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return new ArrayList<>();

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            Object obj = in.readObject();
            if (obj instanceof List<?> list) {
                List<Score> scores = new ArrayList<>();
                for (Object o : list) {
                    if (o instanceof Score s) scores.add(s);
                }
                return scores;
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }
}
