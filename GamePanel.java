package GameSnake;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    private static final int TILE_SIZE = 25;
    private static final int WIDTH = 28;
    private static final int HEIGHT = 28;

    // Game states constants
    private static final int MENU = 0;
    private static final int PLAYING = 1;
    private static final int PAUSED = 2;
    private static final int GAME_OVER = 3;

    private int gameState = MENU;

    private Timer timer;
    private GameControl game;

    // Difficulty settings
    private int selectedDifficultySpeed = 120; // Default medium
    private String selectedDifficultyName = "Medium";
    private Color selectedDifficultyColor = new Color(255, 184, 0);

    // Colors
    private final Color BG_COLOR = new Color(15, 23, 42);
    private final Color GRID_COLOR = new Color(30, 41, 59, 80);
    private final Color[] SNAKE_GRADIENT = {
            new Color(16, 185, 129),
            new Color(5, 150, 105),
            new Color(4, 120, 87)
    };
    private final Color[] FOOD_GRADIENT = {
            new Color(239, 68, 68),
            new Color(220, 38, 38)
    };
    private final Color TEXT_COLOR = new Color(226, 232, 240);
    private final Color ACCENT_COLOR = new Color(14, 165, 233);

    private float animationOffset = 0;
    private int pulseFrame = 0;

    // Menu buttons
    private Rectangle easyButton, mediumButton, hardButton, startButton, resumeButton;
    private boolean easySelected = false;
    private boolean mediumSelected = true;
    private boolean hardSelected = false;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH * TILE_SIZE, HEIGHT * TILE_SIZE));
        setBackground(BG_COLOR);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });

        game = new GameControl(WIDTH, HEIGHT);
        timer = new Timer(selectedDifficultySpeed, this);
        timer.start();

        updateButtonBounds();
    }

    private void updateButtonBounds() {
        int centerX = WIDTH * TILE_SIZE / 2;
        int centerY = HEIGHT * TILE_SIZE / 2;

        int buttonWidth = 180;
        int buttonHeight = 60;
        int spacing = 20;

        easyButton = new Rectangle(centerX - buttonWidth - spacing, centerY - 80, buttonWidth, buttonHeight);
        mediumButton = new Rectangle(centerX + spacing, centerY - 80, buttonWidth, buttonHeight);
        hardButton = new Rectangle(centerX - buttonWidth/2, centerY + 10, buttonWidth, buttonHeight);
        startButton = new Rectangle(centerX - buttonWidth/2, centerY + 120, buttonWidth, buttonHeight);
        resumeButton = new Rectangle(centerX - buttonWidth/2, centerY - 30, buttonWidth, buttonHeight);
    }

    private void handleMouseClick(int x, int y) {
        if (gameState == MENU) {
            if (easyButton.contains(x, y)) {
                easySelected = true;
                mediumSelected = false;
                hardSelected = false;
                selectedDifficultySpeed = 200;
                selectedDifficultyName = "Easy";
                selectedDifficultyColor = new Color(46, 213, 115);
                repaint();
            } else if (mediumButton.contains(x, y)) {
                easySelected = false;
                mediumSelected = true;
                hardSelected = false;
                selectedDifficultySpeed = 120;
                selectedDifficultyName = "Medium";
                selectedDifficultyColor = new Color(255, 184, 0);
                repaint();
            } else if (hardButton.contains(x, y)) {
                easySelected = false;
                mediumSelected = false;
                hardSelected = true;
                selectedDifficultySpeed = 20;
                selectedDifficultyName = "Hard";
                selectedDifficultyColor = new Color(255, 71, 87);
                repaint();
            } else if (startButton.contains(x, y)) {
                startGame();
            }
        } else if (gameState == PAUSED) {
            if (resumeButton.contains(x, y)) {
                resumeGame();
            }
        } else if (gameState == GAME_OVER) {
            returnToMenu();
        }
    }

    private void startGame() {
        game = new GameControl(WIDTH, HEIGHT);
        timer.setDelay(selectedDifficultySpeed);
        gameState = PLAYING;
        repaint();
    }

    private void pauseGame() {
        if (gameState == PLAYING) {
            gameState = PAUSED;
            repaint();
        }
    }

    private void resumeGame() {
        if (gameState == PAUSED) {
            gameState = PLAYING;
            repaint();
        }
    }

    private void returnToMenu() {
        gameState = MENU;
        mediumSelected = true;
        easySelected = false;
        hardSelected = false;
        selectedDifficultySpeed = 120;
        selectedDifficultyName = "Medium";
        selectedDifficultyColor = new Color(255, 184, 0);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        drawBackground(g2d);

        if (gameState == MENU) {
            drawMenu(g2d);
        } else if (gameState == PLAYING) {
            drawGrid(g2d);
            drawFood(g2d);
            drawSnake(g2d);
            drawScore(g2d);
            drawGameInfo(g2d);
        } else if (gameState == PAUSED) {
            drawGrid(g2d);
            drawFood(g2d);
            drawSnake(g2d);
            drawScore(g2d);
            drawGameInfo(g2d);
            drawPauseOverlay(g2d);
        } else if (gameState == GAME_OVER) {
            drawGrid(g2d);
            drawFood(g2d);
            drawSnake(g2d);
            drawGameOverOverlay(g2d);
        }

        animationOffset += 0.1f;
        pulseFrame++;
    }

    private void drawMenu(Graphics2D g2d) {
        // Title
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 72));
        String title = "SNAKE GAME";
        FontMetrics fm = g2d.getFontMetrics();
        int titleX = (getWidth() - fm.stringWidth(title)) / 2;

        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.drawString(title, titleX + 3, 153);

        GradientPaint titleGradient = new GradientPaint(
                titleX, 120, new Color(16, 185, 129),
                titleX + fm.stringWidth(title), 150, new Color(14, 165, 233)
        );
        g2d.setPaint(titleGradient);
        g2d.drawString(title, titleX, 150);

        // Subtitle
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        g2d.setColor(new Color(148, 163, 184));
        String subtitle = "Select Difficulty";
        int subtitleX = (getWidth() - g2d.getFontMetrics().stringWidth(subtitle)) / 2;
        g2d.drawString(subtitle, subtitleX, 220);

        // Difficulty buttons
        drawDifficultyButton(g2d, easyButton, "Easy", new Color(46, 213, 115), easySelected, 10);
        drawDifficultyButton(g2d, mediumButton, "Medium", new Color(255, 184, 0), mediumSelected, 18);
        drawDifficultyButton(g2d, hardButton, "Hard", new Color(255, 71, 87), hardSelected, 24);

        // Start button
        drawButton(g2d, startButton, "START", ACCENT_COLOR, selectedDifficultyColor);

        // Controls info
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        g2d.setColor(new Color(148, 163, 184));
        String controls = "Arrow Keys or WASD to move | SPACE to Pause";
        int controlsX = (getWidth() - g2d.getFontMetrics().stringWidth(controls)) / 2;
        g2d.drawString(controls, controlsX, getHeight() - 40);
    }

    private void drawDifficultyButton(Graphics2D g2d, Rectangle bounds, String name, Color color, boolean isSelected, int speedDisplay) {
        if (isSelected) {
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 50));
            g2d.fillRoundRect(bounds.x - 4, bounds.y - 4, bounds.width + 8, bounds.height + 8, 20, 20);
        }

        GradientPaint buttonGradient = new GradientPaint(
                bounds.x, bounds.y, new Color(51, 65, 85),
                bounds.x, bounds.y + bounds.height, new Color(30, 41, 59)
        );
        g2d.setPaint(buttonGradient);
        g2d.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 15, 15);

        g2d.setStroke(new BasicStroke(isSelected ? 3 : 2));
        g2d.setColor(isSelected ? color : new Color(71, 85, 105));
        g2d.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 15, 15);

        g2d.setFont(new Font("Segoe UI", Font.BOLD, 24));
        FontMetrics fm = g2d.getFontMetrics();
        int textX = bounds.x + (bounds.width - fm.stringWidth(name)) / 2;
        int textY = bounds.y + ((bounds.height - fm.getHeight()) / 2) + fm.getAscent() - 5;

        g2d.setColor(isSelected ? color : TEXT_COLOR);
        g2d.drawString(name, textX, textY);

        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        String speed = "Speed: " + speedDisplay;
        int speedX = bounds.x + (bounds.width - g2d.getFontMetrics().stringWidth(speed)) / 2;
        g2d.setColor(new Color(148, 163, 184));
        g2d.drawString(speed, speedX, textY + 25);
    }

    private void drawButton(Graphics2D g2d, Rectangle bounds, String text, Color color1, Color color2) {
        g2d.setColor(new Color(color1.getRed(), color1.getGreen(), color1.getBlue(), 50));
        g2d.fillRoundRect(bounds.x - 3, bounds.y - 3, bounds.width + 6, bounds.height + 6, 18, 18);

        GradientPaint buttonGradient = new GradientPaint(
                bounds.x, bounds.y, color1,
                bounds.x + bounds.width, bounds.y + bounds.height, color2
        );
        g2d.setPaint(buttonGradient);
        g2d.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 15, 15);

        g2d.setStroke(new BasicStroke(2));
        g2d.setColor(Color.WHITE);
        g2d.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 15, 15);

        g2d.setFont(new Font("Segoe UI", Font.BOLD, 28));
        FontMetrics fm = g2d.getFontMetrics();
        int textX = bounds.x + (bounds.width - fm.stringWidth(text)) / 2;
        int textY = bounds.y + ((bounds.height - fm.getHeight()) / 2) + fm.getAscent();

        g2d.setColor(Color.WHITE);
        g2d.drawString(text, textX, textY);
    }

    private void drawPauseOverlay(Graphics2D g2d) {
        g2d.setColor(new Color(15, 23, 42, 200));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setFont(new Font("Segoe UI", Font.BOLD, 64));
        String pauseText = "PAUSED";
        FontMetrics fm = g2d.getFontMetrics();
        int textX = (getWidth() - fm.stringWidth(pauseText)) / 2;

        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.drawString(pauseText, textX + 3, 253);

        g2d.setColor(ACCENT_COLOR);
        g2d.drawString(pauseText, textX, 250);

        drawButton(g2d, resumeButton, "RESUME", new Color(46, 213, 115), new Color(16, 185, 129));

        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        g2d.setColor(TEXT_COLOR);
        String instruction = "Press SPACE or click RESUME to continue";
        int instructionX = (getWidth() - g2d.getFontMetrics().stringWidth(instruction)) / 2;
        g2d.drawString(instruction, instructionX, getHeight() - 100);

        String menuText = "Press ESC to return to menu";
        int menuX = (getWidth() - g2d.getFontMetrics().stringWidth(menuText)) / 2;
        g2d.drawString(menuText, menuX, getHeight() - 70);
    }

    private void drawGameOverOverlay(Graphics2D g2d) {
        g2d.setColor(new Color(15, 23, 42, 220));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setFont(new Font("Segoe UI", Font.BOLD, 64));
        String gameOverText = "GAME OVER";
        FontMetrics fm = g2d.getFontMetrics();
        int textX = (getWidth() - fm.stringWidth(gameOverText)) / 2;

        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.drawString(gameOverText, textX + 3, 253);

        g2d.setColor(new Color(239, 68, 68));
        g2d.drawString(gameOverText, textX, 250);

        g2d.setFont(new Font("Segoe UI", Font.BOLD, 48));
        String scoreText = "Score: " + game.getScore();
        fm = g2d.getFontMetrics();
        int scoreX = (getWidth() - fm.stringWidth(scoreText)) / 2;

        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.drawString(scoreText, scoreX + 2, 352);

        GradientPaint scoreGradient = new GradientPaint(
                scoreX, 320, new Color(16, 185, 129),
                scoreX + fm.stringWidth(scoreText), 350, new Color(14, 165, 233)
        );
        g2d.setPaint(scoreGradient);
        g2d.drawString(scoreText, scoreX, 350);

        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        String diffText = "Difficulty: " + selectedDifficultyName;
        int diffX = (getWidth() - g2d.getFontMetrics().stringWidth(diffText)) / 2;
        g2d.setColor(selectedDifficultyColor);
        g2d.drawString(diffText, diffX, 400);

        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        g2d.setColor(TEXT_COLOR);
        String instruction = "Click anywhere or press SPACE to return to menu";
        int instructionX = (getWidth() - g2d.getFontMetrics().stringWidth(instruction)) / 2;
        g2d.drawString(instruction, instructionX, getHeight() - 80);
    }

    private void drawBackground(Graphics2D g2d) {
        GradientPaint gradient = new GradientPaint(
                0, 0, new Color(15, 23, 42),
                getWidth(), getHeight(), new Color(30, 41, 59)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        if (gameState != MENU) {
            g2d.setColor(new Color(148, 163, 184, 20));
            for (int x = 0; x < WIDTH; x += 4) {
                for (int y = 0; y < HEIGHT; y += 4) {
                    g2d.fillOval(x * TILE_SIZE + TILE_SIZE/2 - 1,
                            y * TILE_SIZE + TILE_SIZE/2 - 1, 2, 2);
                }
            }
        }
    }

    private void drawScore(Graphics2D g2d) {
        GradientPaint headerGradient = new GradientPaint(
                0, 0, new Color(30, 41, 59, 230),
                getWidth(), 60, new Color(51, 65, 85, 230)
        );
        g2d.setPaint(headerGradient);
        g2d.fillRoundRect(15, 15, getWidth() - 30, 70, 20, 20);

        g2d.setColor(new Color(14, 165, 233, 100));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(15, 15, getWidth() - 30, 70, 20, 20);

        g2d.setFont(new Font("Segoe UI", Font.BOLD, 28));
        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.drawString("SCORE", 32, 46);

        g2d.setColor(ACCENT_COLOR);
        g2d.drawString("SCORE", 30, 44);

        String scoreText = String.valueOf(game.getScore());
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 36));
        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.drawString(scoreText, 32, 77);

        GradientPaint textGradient = new GradientPaint(
                30, 50, new Color(16, 185, 129),
                30, 80, new Color(5, 150, 105)
        );
        g2d.setPaint(textGradient);
        g2d.drawString(scoreText, 30, 75);
    }

    private void drawGameInfo(Graphics2D g2d) {
        int panelWidth = 200;
        int panelX = getWidth() - panelWidth - 15;

        GradientPaint panelGradient = new GradientPaint(
                panelX, 15, new Color(30, 41, 59, 200),
                panelX + panelWidth, 85, new Color(51, 65, 85, 200)
        );
        g2d.setPaint(panelGradient);
        g2d.fillRoundRect(panelX, 15, panelWidth, 70, 20, 20);

        g2d.setColor(new Color(14, 165, 233, 100));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(panelX, 15, panelWidth, 70, 20, 20);

        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        g2d.setColor(TEXT_COLOR);
        g2d.drawString("Controls:", panelX + 15, 40);

        g2d.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2d.setColor(ACCENT_COLOR);
        g2d.drawString("Arrows / WASD", panelX + 15, 60);
        g2d.setColor(new Color(148, 163, 184));
        g2d.drawString("SPACE: Pause", panelX + 15, 77);
    }

    private void drawGrid(Graphics2D g2d) {
        g2d.setColor(GRID_COLOR);
        g2d.setStroke(new BasicStroke(1));

        for (int x = 0; x <= WIDTH; x++) {
            g2d.drawLine(x * TILE_SIZE, 0, x * TILE_SIZE, HEIGHT * TILE_SIZE);
        }
        for (int y = 0; y <= HEIGHT; y++) {
            g2d.drawLine(0, y * TILE_SIZE, WIDTH * TILE_SIZE, y * TILE_SIZE);
        }
    }

    private void drawSnake(Graphics2D g2d) {
        java.util.List<SnakePosition> body = game.getSnake().getBody();

        for (int i = body.size() - 1; i > 0; i--) {
            SnakePosition pos = body.get(i);
            float ratio = (float) i / body.size();
            Color segmentColor = blendColors(SNAKE_GRADIENT[2], SNAKE_GRADIENT[0], ratio);

            int x = pos.getX() * TILE_SIZE;
            int y = pos.getY() * TILE_SIZE;
            int padding = 3;
            int size = TILE_SIZE - padding * 2;

            g2d.setColor(new Color(16, 185, 129, 30));
            g2d.fillRoundRect(x + padding - 2, y + padding - 2, size + 4, size + 4, 12, 12);

            GradientPaint segmentGradient = new GradientPaint(
                    x, y, segmentColor,
                    x + TILE_SIZE, y + TILE_SIZE,
                    new Color(segmentColor.getRed(), segmentColor.getGreen(), segmentColor.getBlue(), 200)
            );
            g2d.setPaint(segmentGradient);
            g2d.fillRoundRect(x + padding, y + padding, size, size, 10, 10);

            g2d.setColor(new Color(255, 255, 255, 60));
            g2d.fillRoundRect(x + padding + 2, y + padding + 2, size/3, size/3, 5, 5);
        }

        SnakePosition head = game.getSnake().getHead();
        int headX = head.getX() * TILE_SIZE;
        int headY = head.getY() * TILE_SIZE;
        int padding = 2;
        int size = TILE_SIZE - padding * 2;

        float pulse = (float) Math.sin(pulseFrame * 0.1) * 0.3f + 0.7f;
        g2d.setColor(new Color(16, 185, 129, (int)(80 * pulse)));
        for (int i = 3; i > 0; i--) {
            g2d.fillRoundRect(headX + padding - i*2, headY + padding - i*2,
                    size + i*4, size + i*4, 14, 14);
        }

        GradientPaint headGradient = new GradientPaint(
                headX, headY, SNAKE_GRADIENT[0],
                headX + TILE_SIZE, headY + TILE_SIZE, SNAKE_GRADIENT[1]
        );
        g2d.setPaint(headGradient);
        g2d.fillRoundRect(headX + padding, headY + padding, size, size, 12, 12);

        g2d.setColor(new Color(255, 255, 255, 120));
        g2d.fillRoundRect(headX + padding + 3, headY + padding + 3, size/2, size/2, 8, 8);

        g2d.setColor(new Color(5, 150, 105));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(headX + padding, headY + padding, size, size, 12, 12);

        g2d.setColor(new Color(15, 23, 42));
        int eyeSize = 4;
        g2d.fillOval(headX + 8, headY + 8, eyeSize, eyeSize);
        g2d.fillOval(headX + 14, headY + 8, eyeSize, eyeSize);

        g2d.setColor(new Color(255, 255, 255, 200));
        g2d.fillOval(headX + 9, headY + 9, 2, 2);
        g2d.fillOval(headX + 15, headY + 9, 2, 2);
    }

    private void drawFood(Graphics2D g2d) {
        SnakePosition f = game.getFood().getPosition();
        if (f == null) return;

        int x = f.getX() * TILE_SIZE;
        int y = f.getY() * TILE_SIZE;
        int centerX = x + TILE_SIZE / 2;
        int centerY = y + TILE_SIZE / 2;

        float pulse = (float) Math.sin(pulseFrame * 0.15) * 0.4f + 0.6f;

        for (int i = 4; i > 0; i--) {
            int glowSize = TILE_SIZE + i * 6;
            g2d.setColor(new Color(239, 68, 68, (int)(20 * pulse / i)));
            g2d.fillOval(centerX - glowSize/2, centerY - glowSize/2, glowSize, glowSize);
        }

        Point2D center = new Point2D.Float(centerX, centerY);
        float radius = TILE_SIZE / 2 + 2;
        float[] dist = {0.0f, 0.7f, 1.0f};
        Color[] colors = {
                new Color(252, 165, 165),
                FOOD_GRADIENT[0],
                FOOD_GRADIENT[1]
        };
        RadialGradientPaint rgp = new RadialGradientPaint(center, radius, dist, colors);

        g2d.setPaint(rgp);
        g2d.fillOval(x + 4, y + 4, TILE_SIZE - 8, TILE_SIZE - 8);

        g2d.setColor(new Color(255, 255, 255, 180));
        g2d.fillOval(centerX - 5, centerY - 5, 6, 6);

        g2d.setColor(new Color(0, 0, 0, 60));
        g2d.fillArc(x + 6, y + TILE_SIZE/2 + 2, TILE_SIZE - 12, TILE_SIZE/2 - 8, 0, 180);

        g2d.setColor(new Color(239, 68, 68, 150));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(x + 4, y + 4, TILE_SIZE - 8, TILE_SIZE - 8);

        float sparklePhase = (pulseFrame * 0.2f) % (float)(Math.PI * 2);
        for (int i = 0; i < 4; i++) {
            float angle = sparklePhase + (float)(Math.PI * 2 * i / 4);
            int sparkleX = centerX + (int)(Math.cos(angle) * 14);
            int sparkleY = centerY + (int)(Math.sin(angle) * 14);

            float sparkleAlpha = (float)Math.sin(pulseFrame * 0.2 + i) * 0.5f + 0.5f;
            g2d.setColor(new Color(255, 255, 255, (int)(200 * sparkleAlpha)));
            g2d.fillOval(sparkleX - 1, sparkleY - 1, 3, 3);
        }
    }

    private Color blendColors(Color c1, Color c2, float ratio) {
        ratio = Math.max(0, Math.min(1, ratio));
        int red = (int)(c1.getRed() * (1 - ratio) + c2.getRed() * ratio);
        int green = (int)(c1.getGreen() * (1 - ratio) + c2.getGreen() * ratio);
        int blue = (int)(c1.getBlue() * (1 - ratio) + c2.getBlue() * ratio);
        return new Color(red, green, blue);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameState == PLAYING) {
            if (!game.isGameOver()) {
                game.tick();
                repaint();
            } else {
                gameState = GAME_OVER;
                repaint();
            }
        } else {
            repaint();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (gameState == PLAYING) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_UP:
                case KeyEvent.VK_W:
                    game.changeDirection(DirectionOfMovement.UP);
                    break;
                case KeyEvent.VK_DOWN:
                case KeyEvent.VK_S:
                    game.changeDirection(DirectionOfMovement.DOWN);
                    break;
                case KeyEvent.VK_LEFT:
                case KeyEvent.VK_A:
                    game.changeDirection(DirectionOfMovement.LEFT);
                    break;
                case KeyEvent.VK_RIGHT:
                case KeyEvent.VK_D:
                    game.changeDirection(DirectionOfMovement.RIGHT);
                    break;
                case KeyEvent.VK_SPACE:
                    pauseGame();
                    break;
                case KeyEvent.VK_ESCAPE:
                    returnToMenu();
                    break;
            }
        } else if (gameState == PAUSED) {
            if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                resumeGame();
            } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                returnToMenu();
            }
        } else if (gameState == GAME_OVER) {
            if (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                returnToMenu();
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}
}