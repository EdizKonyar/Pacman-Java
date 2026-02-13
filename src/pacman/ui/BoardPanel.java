package pacman.ui;

import pacman.entity.RedGhost;
import pacman.entity.BlueGhost;
import pacman.entity.PinkGhost;
import pacman.entity.OrangeGhost;
import pacman.entity.Ghost;


import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import java.util.ArrayList;


import pacman.game.HighScoreCheck;
import pacman.game.Score;

public class BoardPanel extends JPanel implements KeyListener, Runnable {
    private final String[] tileMap;
    private final int tileSize;

    private final String boardSize;

    private int baseSpeed;
    private boolean isPaused = false;

    private long pauseStartTime = 0;
    private long totalPausedDuration = 0;

    private int pacX, pacY, dx = 0, dy = 0, desiredDx = 0, desiredDy = 0;
    private Image pacmanOpenImg, pacmanCloseImg, pacmanImg;
    private Image pacmanUpImg, pacmanDownImg, pacmanLeftImg, pacmanRightImg;
    private boolean mouthOpen = true;
    private int frameCounter = 0;
    private Thread movementThread;

    private boolean[][] dots;
    private boolean[][] powerFood;
    private int score = 0;
    private int lives = 3;
    private long startTime;

    private final RedGhost redGhost;
    private final BlueGhost blueGhost;
    private final PinkGhost pinkGhost;
    private final OrangeGhost orangeGhost;

    private final Random random = new Random();

    private boolean isInvisible = false;
    private long invisibleStartTime = 0;

    private boolean isGhostScared = false;
    private long ghostScaredStartTime = 0;

    private final java.util.List<Upgrade> upgrades = new ArrayList<>();
    private long lastUpgradeTime = 0;

    private boolean speedBoost = false;
    private long speedBoostStart = 0;

    private boolean ghostFrozen = false;
    private long freezeStart = 0;

    private boolean invisiblePower = false;
    private long invisiblePowerStart = 0;
    private long invisibleGraceEnd = 0;

    private final Image powerFoodImg;
    private final Image scaredGhostImg = new ImageIcon(getClass().getResource("/assets/scaredGhost.png")).getImage();

    private final Image speedImg = new ImageIcon(getClass().getResource("/assets/speed.png")).getImage();
    private final Image freezeImg = new ImageIcon(getClass().getResource("/assets/freeze.png")).getImage();
    private final Image invisibleImg = new ImageIcon(getClass().getResource("/assets/invisible.png")).getImage();


    private class Upgrade {
        int x, y;
        String type;
        long spawnTime;

        public Upgrade(int x, int y, String type) {
            this.x = x;
            this.y = y;
            this.type = type;
            this.spawnTime = System.currentTimeMillis();
        }

        public Rectangle getBounds() {
            return new Rectangle(x, y, tileSize, tileSize);
        }
    }

    public BoardPanel(String boardSize) {
        this.tileSize = switch (boardSize.toLowerCase()) {
            case "tiny" -> 16;
            case "huge" -> 24;
            default -> 20;
        };

        this.baseSpeed = switch (tileSize) {
            case 16 -> 2;
            case 24 -> 3;
            default -> 2;
        };

        this.boardSize = boardSize;

        this.tileMap = new String[]{
                "XXXXXXXXXXXXXXXXXXXXXXXXXXXX",
                "X            XX            X",
                "X XXXX XX XX XX XX XX XXXX X",
                "Xo     XX XX XX XX XX     oX",
                "X XXXX XX XX XX XX XX XXXX X",
                "X                          X",
                "X XXXX XX XXXXXXXX XX XXXX X",
                "X XXXX XX XXXXXXXX XX XXXX X",
                "X      XX    XX    XX      X",
                "XXXXXX XXXXX XX XXXXX XXXXXX",
                "X    X XXXXX XX XXXXX X    X",
                "X      XX          XX      X",
                "X    X XX XXX  XXX XX X    X",
                "XXXXXX XX X      X XX XXXXXX",
                "                            ",
                "XXXXXX XX X      X XX XXXXXX",
                "X    X XX XXX  XXX XX X    X",
                "X      XX          XX      X",
                "X    X XX XXXXXXXX XX X    X",
                "XXXXXX XX XXXXXXXX XX XXXXXX",
                "X            XX            X",
                "X XXXX XXXXX XX XXXXX XXXX X",
                "X XXXX XXXXX XX XXXXX XXXX X",
                "X   XX        P       XX   X",
                "XXX XX XX XXXXXXXX XX XX XXX",
                "XXX XX XX XXXXXXXX XX XX XXX",
                "X      XX    XX    XX      X",
                "XoXXXX XX XX XX XX XX XXXXoX",
                "X XXXX XX XX XX XX XX XXXX X",
                "X                          X",
                "XXXXXXXXXXXXXXXXXXXXXXXXXXXX"
        };

        setPreferredSize(new Dimension(tileMap[0].length() * tileSize, tileMap.length * tileSize));
        setFocusable(true);
        addKeyListener(this);

        pacmanRightImg = new ImageIcon(getClass().getResource("/assets/pacmanRight.png")).getImage();
        pacmanLeftImg = new ImageIcon(getClass().getResource("/assets/pacmanLeft.png")).getImage();
        pacmanUpImg = new ImageIcon(getClass().getResource("/assets/pacmanUp.png")).getImage();
        pacmanDownImg = new ImageIcon(getClass().getResource("/assets/pacmanDown.png")).getImage();
        pacmanCloseImg = new ImageIcon(getClass().getResource("/assets/pacmanClose.png")).getImage();
        pacmanOpenImg = pacmanRightImg;
        pacmanImg = pacmanOpenImg;

        powerFoodImg = new ImageIcon(getClass().getResource("/assets/powerFood.png")).getImage();

        dots = new boolean[tileMap.length][tileMap[0].length()];
        powerFood = new boolean[tileMap.length][tileMap[0].length()];
        loadDots();

        locatePacmanStart();
        startTime = System.currentTimeMillis();

        redGhost = new RedGhost(13 * tileSize, 11 * tileSize, tileSize);
        blueGhost = new BlueGhost(14 * tileSize, 11 * tileSize, tileSize);
        pinkGhost = new PinkGhost(12 * tileSize, 11 * tileSize, tileSize);
        orangeGhost = new OrangeGhost(13 * tileSize, 12 * tileSize, tileSize);

        startMovementThread();
    }

    private void loadDots() {
        for (int r = 0; r < tileMap.length; r++) {
            for (int c = 0; c < tileMap[r].length(); c++) {
                char ch = tileMap[r].charAt(c);
                if (ch == ' ') dots[r][c] = true;
                else if (ch == 'o') powerFood[r][c] = true;
            }
        }
    }

    private void locatePacmanStart() {
        pacX = 14 * tileSize;
        pacY = 23 * tileSize;
    }

    private void startMovementThread() {
        movementThread = new Thread(this);
        movementThread.start();
    }

    @Override
    public void run() {
        while (lives > 0) {
            if (isPaused) {
                try { Thread.sleep(100); } catch (InterruptedException ignored) {}
                continue;
            }

            updatePacman();
            spawnUpgradeIfNeeded();
            handleUpgradeTimers();
            checkUpgradePickup();

            if (!ghostFrozen) {
                redGhost.update(tileMap, random, pacX, pacY, isGhostScared,  "leftFirst");
                pinkGhost.update(tileMap, random, pacX + dx * tileSize * 4, pacY + dy * tileSize * 4, isGhostScared, "rightFirst");
                blueGhost.update(tileMap, random, pacX - dx * tileSize * 4, pacY,           isGhostScared, "downFirst");
                orangeGhost.update(tileMap, random, pacX + tileSize * 2,     pacY + tileSize * 2, isGhostScared, "upFirst");
            }


            int offset = tileSize / 4;
            Rectangle pacBounds = new Rectangle(pacX + offset, pacY + offset, tileSize / 2, tileSize / 2);

            long now = System.currentTimeMillis();
            boolean inGhostGrace = now < invisibleGraceEnd;

            if (!invisiblePower && !inGhostGrace) {
                if (pacBounds.intersects(redGhost.getBounds())) handleCollision(redGhost);
                else if (pacBounds.intersects(blueGhost.getBounds())) handleCollision(blueGhost);
                else if (pacBounds.intersects(pinkGhost.getBounds())) handleCollision(pinkGhost);
                else if (pacBounds.intersects(orangeGhost.getBounds())) handleCollision(orangeGhost);
            }

            if (isInvisible && System.currentTimeMillis() - invisibleStartTime >= 3000) isInvisible = false;
            if (isGhostScared && System.currentTimeMillis() - ghostScaredStartTime >= 7000) isGhostScared = false;

            frameCounter++;
            if (frameCounter % 10 == 0) {
                mouthOpen = !mouthOpen;
                pacmanImg = mouthOpen ? pacmanOpenImg : pacmanCloseImg;
            }

            repaint();
            try { Thread.sleep(25); } catch (InterruptedException ignored) {}
        }
        boolean won = lives > 0;

        SwingUtilities.invokeLater(() -> {
            new GameOverWindow(score, getElapsedTime(), HighScoreCheck.loadScores(), won);
            JFrame gameWindow = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (gameWindow != null) {
                gameWindow.dispose();
            }
        });
    }

    private void handleCollision(Ghost ghost) {
        if (invisiblePower) {
            return;
        }

        if (isGhostScared) {
            score += 200;
            ghost.x = 13 * tileSize;
            ghost.y = 11 * tileSize;
        } else {
            lives--;
            isInvisible = true;
            invisibleStartTime = System.currentTimeMillis();
            dx = dy = 0;
            desiredDx = desiredDy = 0;
            try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
            pacX = 14 * tileSize;
            pacY = 23 * tileSize;
        }
    }


    private void updatePacman() {
        int centerCol = (pacX + tileSize / 2) / tileSize;
        int centerRow = (pacY + tileSize / 2) / tileSize;
        boolean alignedX = (pacX % tileSize) == 0;
        boolean alignedY = (pacY % tileSize) == 0;

        if (alignedX && alignedY) {
            int targetRow = centerRow + Integer.signum(desiredDy);
            int targetCol = centerCol + Integer.signum(desiredDx);
            boolean wrapLeft = (centerRow == 14 && centerCol == 0 && desiredDx < 0);
            boolean wrapRight = (centerRow == 14 && centerCol == tileMap[0].length() - 1 && desiredDx > 0);

            if (wrapLeft || wrapRight || canMove(targetRow, targetCol)) {
                dx = desiredDx;
                dy = desiredDy;
                if (dx > 0)      pacmanOpenImg = pacmanRightImg;
                else if (dx < 0) pacmanOpenImg = pacmanLeftImg;
                else if (dy < 0) pacmanOpenImg = pacmanUpImg;
                else if (dy > 0) pacmanOpenImg = pacmanDownImg;
            }
        }

        if (pacY / tileSize == 14) {
            if (pacX < -tileSize) pacX = (tileMap[0].length() - 1) * tileSize;
            else if (pacX > (tileMap[0].length() - 1) * tileSize) pacX = 0;
        }

        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        for (int step = 0; step < steps; step++) {
            int tempX = pacX + Integer.signum(dx);
            int tempY = pacY + Integer.signum(dy);

            Rectangle nextBounds = new Rectangle(tempX, tempY, tileSize, tileSize);
            boolean collision = false;

            for (int row = 0; row < tileMap.length; row++) {
                for (int col = 0; col < tileMap[0].length(); col++) {
                    if (tileMap[row].charAt(col) == 'X') {
                        Rectangle wallRect = new Rectangle(col * tileSize, row * tileSize, tileSize, tileSize);
                        if (nextBounds.intersects(wallRect)) {
                            collision = true;
                            break;
                        }
                    }
                }
                if (collision) break;
            }

            if (collision) {
                dx = dy = 0;
                break;
            }

            pacX = tempX;
            pacY = tempY;

            int r = (pacY + tileSize / 2) / tileSize;
            int c = (pacX + tileSize / 2) / tileSize;

            if (dots[r][c]) {
                dots[r][c] = false;
                score += 10;
            }
            if (powerFood[r][c]) {
                powerFood[r][c] = false;
                score += 200;
                isGhostScared = true;
                ghostScaredStartTime = System.currentTimeMillis();
            }
        }
    }




    private boolean canMove(int row, int col) {
        return row >= 0 && col >= 0 && row < tileMap.length && col < tileMap[0].length() && tileMap[row].charAt(col) != 'X';
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        for (int r = 0; r < tileMap.length; r++) {
            for (int c = 0; c < tileMap[r].length(); c++) {
                int x = c * tileSize, y = r * tileSize;
                g.setColor(tileMap[r].charAt(c) == 'X' ? Color.BLUE : Color.BLACK);
                g.fillRect(x, y, tileSize, tileSize);

                if (dots[r][c]) {
                    g.setColor(Color.WHITE);
                    g.fillOval(x + tileSize / 2 - 2, y + tileSize / 2 - 2, 4, 4);
                }

                if (powerFood[r][c]) {
                    int size = tileSize / 2;
                    g.drawImage(powerFoodImg, x + tileSize / 4, y + tileSize / 4, size, size, null);
                }
            }
        }

        redGhost.draw(g, isGhostScared ? scaredGhostImg : null);
        blueGhost.draw(g, isGhostScared ? scaredGhostImg : null);
        pinkGhost.draw(g, isGhostScared ? scaredGhostImg : null);
        orangeGhost.draw(g, isGhostScared ? scaredGhostImg : null);


        for (Upgrade u : upgrades) {
            Image upgradeImg = switch (u.type) {
                case "speed" -> speedImg;
                case "freeze" -> freezeImg;
                case "invisible" -> invisibleImg;
                default -> null;
            };

            if (upgradeImg != null) {
                int size = (int)(tileSize * 0.75);
                int offset = (tileSize - size) / 2;
                g.drawImage(upgradeImg, u.x + offset, u.y + offset, size, size, null);

            }
        }

        if (invisiblePower) {
            g.setColor(new Color(255, 255, 255, 100));
            g.fillOval(pacX - 4, pacY - 4, tileSize + 8, tileSize + 8);
        }

        g.drawImage(pacmanImg, pacX, pacY, tileSize, tileSize, this);
    }



    public int getScore() { return score; }
    public int getElapsedTime() {
        long now = System.currentTimeMillis();
        if (isPaused && pauseStartTime != 0) {
            return (int)((pauseStartTime - startTime - totalPausedDuration) / 1000);
        } else {
            return (int)((now - startTime - totalPausedDuration) / 1000);
        }
    }
    public int getLives() { return lives; }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            if (!isPaused) {
                isPaused = true;
                showPauseMenu();
            }
            return;
        }
        int speed = speedBoost ? baseSpeed + 1 : baseSpeed;
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP -> { desiredDx = 0; desiredDy = -speed; pacmanOpenImg = pacmanUpImg; }
            case KeyEvent.VK_DOWN -> { desiredDx = 0; desiredDy = speed; pacmanOpenImg = pacmanDownImg; }
            case KeyEvent.VK_LEFT -> { desiredDx = -speed; desiredDy = 0; pacmanOpenImg = pacmanLeftImg; }
            case KeyEvent.VK_RIGHT -> { desiredDx = speed; desiredDy = 0; pacmanOpenImg = pacmanRightImg; }
        }
        pacmanImg = mouthOpen ? pacmanOpenImg : pacmanCloseImg;
    }

    private void spawnUpgradeIfNeeded() {
        if (System.currentTimeMillis() - lastUpgradeTime >= 20000) {
            int r, c;
            do {
                r = random.nextInt(tileMap.length);
                c = random.nextInt(tileMap[0].length());
            } while (tileMap[r].charAt(c) != ' ');

            String[] types = {"speed", "freeze", "invisible"};
            String chosen = types[random.nextInt(types.length)];
            upgrades.add(new Upgrade(c * tileSize, r * tileSize, chosen));
            lastUpgradeTime = System.currentTimeMillis();
        }
    }

    private void handleUpgradeTimers() {
        long now = System.currentTimeMillis();

        if (speedBoost && now - speedBoostStart >= 5000) speedBoost = false;
        if (ghostFrozen && now - freezeStart >= 5000) ghostFrozen = false;
        if (invisiblePower && now - invisiblePowerStart >= 5000) invisiblePower = false;
    }

    private void checkUpgradePickup() {
        Rectangle pacRect = new Rectangle(pacX, pacY, tileSize, tileSize);
        upgrades.removeIf(upgrade -> {
            if (System.currentTimeMillis() - upgrade.spawnTime > 10000) return true;
            if (pacRect.intersects(upgrade.getBounds())) {
                switch (upgrade.type) {
                    case "speed" -> {
                        speedBoost = true;
                        speedBoostStart = System.currentTimeMillis();
                    }
                    case "freeze" -> {
                        ghostFrozen = true;
                        freezeStart = System.currentTimeMillis();
                    }
                    case "invisible" -> {
                        invisiblePower = true;
                        invisiblePowerStart = System.currentTimeMillis();
                    }
                }
                return true;
            }
            return false;
        });
    }

    private void showPauseMenu() {
        pauseStartTime = System.currentTimeMillis();
        isPaused = true;

        JDialog pauseDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Paused", true);
        pauseDialog.setSize(300, 200);
        pauseDialog.setLayout(new GridLayout(3, 1, 10, 10));
        pauseDialog.setLocationRelativeTo(this);

        pauseDialog.getContentPane().setBackground(Color.BLACK);
        UIManager.put("Button.background", Color.YELLOW);
        UIManager.put("Button.foreground", Color.BLACK);

        JButton resumeBtn = new JButton("Resume");
        resumeBtn.setFont(new Font("Arial", Font.BOLD, 16));
        resumeBtn.setFocusPainted(false);

        JButton restartBtn = new JButton("Restart");
        restartBtn.setFont(new Font("Arial", Font.BOLD, 16));
        restartBtn.setFocusPainted(false);

        JButton exitBtn = new JButton("Exit to Menu");
        exitBtn.setFont(new Font("Arial", Font.BOLD, 16));
        exitBtn.setFocusPainted(false);

        resumeBtn.addActionListener(e -> {
            long resumeTime = System.currentTimeMillis();
            totalPausedDuration += resumeTime - pauseStartTime;
            isPaused = false;
            pauseDialog.dispose();
        });

        restartBtn.addActionListener(e -> {
            pauseDialog.dispose();
            JFrame gameWindow = (JFrame) SwingUtilities.getWindowAncestor(this);
            gameWindow.dispose();
            new GameWindow(boardSize);
        });

        exitBtn.addActionListener(e -> {
            pauseDialog.dispose();
            JFrame gameWindow = (JFrame) SwingUtilities.getWindowAncestor(this);
            gameWindow.dispose();
            new MainMenu();
        });

        pauseDialog.add(resumeBtn);
        pauseDialog.add(restartBtn);
        pauseDialog.add(exitBtn);

        pauseDialog.setVisible(true);
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}

}
