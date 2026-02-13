package pacman.game;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Score implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final int points;
    private final int timeSeconds;
    private final String date;

    public Score(String name, int points, int timeSeconds) {
        this.name = name;
        this.points = points;
        this.timeSeconds = timeSeconds;
        this.date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
    }

    @Override
    public String toString() {
        return name + "," + points + "," + timeSeconds + "," + date;
    }
}
