package pacman.entity;


import java.util.Random;
import java.awt.*;
import javax.swing.*;

public abstract class Ghost {
    public int x, y;
    public int dx, dy;
    protected final int tileSize;
    protected final Image ghostImg;

    public Ghost(int startX, int startY, int tileSize, String imagePath) {
        this.x = startX;
        this.y = startY;
        this.tileSize = tileSize;
        this.ghostImg = new ImageIcon(getClass().getResource(imagePath)).getImage();
        this.dx = 0;
        this.dy = 0;
    }

    public void update(String[] map, Random random, int pacX, int pacY, boolean isScared, String ghostBias) {
        if (isAlignedToGrid()) {
            if (isScared) {
                Point fleeTarget = fleeFrom(map, pacX, pacY);
                chaseSimple(map, fleeTarget.x, fleeTarget.y, ghostBias);
            } else {
                chaseSimple(map, pacX, pacY, ghostBias);
            }
        }
        move(map);

    }


    public void chaseSimple(String[] map, int targetX, int targetY, String ghostBias) {
        int bestDx = 0, bestDy = 0;
        double minDist = Double.MAX_VALUE;

        int[][] dirs = switch (ghostBias) {
            case "upFirst" -> new int[][]{{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
            case "leftFirst" -> new int[][]{{-1, 0}, {0, -1}, {1, 0}, {0, 1}};
            case "rightFirst" -> new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
            case "downFirst" -> new int[][]{{0, 1}, {-1, 0}, {0, -1}, {1, 0}};
            default -> new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        };

        for (int[] d : dirs) {
            int newCol = (x + d[0] * tileSize) / tileSize;
            int newRow = (y + d[1] * tileSize) / tileSize;

            if (canMove(map, newRow, newCol)) {
                int newX = newCol * tileSize;
                int newY = newRow * tileSize;
                double dist = Math.hypot(newX - targetX, newY - targetY);
                if (dist < minDist) {
                    minDist = dist;
                    bestDx = d[0];
                    bestDy = d[1];
                }
            }
        }

        int ghostSpeed = (tileSize == 16) ? tileSize / 7 : tileSize / 10;
        dx = bestDx * ghostSpeed;
        dy = bestDy * ghostSpeed;
    }

    public void move(String[] map) {
        int futureX = x + dx;
        int futureY = y + dy;
        int checkCol = (futureX + tileSize / 2) / tileSize;
        int checkRow = (futureY + tileSize / 2) / tileSize;

        if (canMove(map, checkRow, checkCol)) {
            x = futureX;
            y = futureY;
        } else {
            dx = dy = 0;
        }

        if (y / tileSize == 14) {
            if (x < -tileSize) {
                x = (map[0].length() - 1) * tileSize;
            } else if (x > (map[0].length() - 1) * tileSize) {
                x = 0;
            }
        }
    }

    public boolean isAlignedToGrid() {
        return x % tileSize == 0 && y % tileSize == 0;
    }

    protected Point fleeFrom(String[] map, int pacX, int pacY) {
        int ghostCol = x / tileSize;
        int ghostRow = y / tileSize;
        int pacCol = pacX / tileSize;
        int pacRow = pacY / tileSize;

        int dx = ghostCol - pacCol;
        int dy = ghostRow - pacRow;

        if (dx != 0) dx /= Math.abs(dx);
        if (dy != 0) dy /= Math.abs(dy);

        int fleeCol = ghostCol + dx * 4;
        int fleeRow = ghostRow + dy * 4;


        fleeCol = Math.max(0, Math.min(map[0].length() - 1, fleeCol));
        fleeRow = Math.max(0, Math.min(map.length - 1, fleeRow));


        if (map[fleeRow].charAt(fleeCol) == 'X') {
            fleeCol = map[0].length() / 2;
            fleeRow = map.length / 2;
        }

        return new Point(fleeCol * tileSize, fleeRow * tileSize);
    }


    protected static boolean canMove(String[] map, int row, int col) {
        if (row < 0 || row >= map.length) return false;
        if (col < 0 || col >= map[0].length()) return true;
        return map[row].charAt(col) == ' ' || map[row].charAt(col) == 'P';
    }

    public void draw(Graphics g, Image overrideImg) {
        g.drawImage(overrideImg != null ? overrideImg : ghostImg, x, y, tileSize, tileSize, null);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, tileSize, tileSize);
    }

}
