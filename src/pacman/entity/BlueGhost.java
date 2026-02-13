package pacman.entity;

import java.awt.*;
import java.util.Random;

public class BlueGhost extends Ghost {
    public BlueGhost(int startX, int startY, int tileSize) {
        super(startX, startY, tileSize, "/assets/blueGhost.png");
    }

    @Override
    public void update(String[] map, Random random, int pacX, int pacY, boolean isScared, String ghostBias)
    {
        if (isAlignedToGrid()) {
            if (isScared) {
                Point flee = fleeFrom(map, pacX, pacY);
                chaseSimple(map, flee.x, flee.y, "random");
            } else {
                chaseSimple(map, pacX, pacY, "downFirst");
            }
        }
        move(map);
    }

}
