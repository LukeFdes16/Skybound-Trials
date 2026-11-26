package PlayerGame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.awt.geom.AffineTransform;
import java.io.InputStream;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    Player player;
    Timer timer;
    int lives = 3;

    // -------- SCORE VARIABLES --------
    int score = 0;
    double highestPlatformY = Double.MAX_VALUE; 

    // -------- CHECKPOINTS & SPAWN --------
    ArrayList<Checkpoint> checkpoints = new ArrayList<>();
    int spawnX;
    int spawnY;

    // -------- CAMERA & PLATFORMS --------
    double cameraY = 0;
    ArrayList<Platform> platforms = new ArrayList<>();

    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;

    private int generatedTopY;
    GameFrame frame;
    
    private LavaPlatform lava; 
    private Font gameFont; 

    // -------- TUTORIAL VARIABLES --------
    private static boolean hasSeenTutorial = false; 
    private boolean showTutorial = false;
    private Image tutImg1;
    private Image tutImg2;

    // -------- IMAGES --------
    private Image heartImg;
    private Image[] backgrounds = new Image[5]; 
    private int currentBgIndex = 0; 

    // ================= CONSTRUCTOR =================
    public GamePanel(GameFrame frame) {
        this.frame = frame;

        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        this.setBackground(Color.decode("#26E0E3")); 

        this.setFocusable(true);
        this.addKeyListener(this);
        this.setFocusTraversalKeysEnabled(false);

        loadCustomFont(); 

        // Load tutorial images
        if (!hasSeenTutorial) {
            showTutorial = true;
            try {
                java.net.URL u1 = getClass().getResource("/tutorial_1.png");
                java.net.URL u2 = getClass().getResource("/tutorial_2.png");
                if (u1 != null) tutImg1 = new ImageIcon(u1).getImage();
                if (u2 != null) tutImg2 = new ImageIcon(u2).getImage();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Load heart image
        try {
            java.net.URL heartUrl = getClass().getResource("/heart.png");
            if (heartUrl != null) {
                heartImg = new ImageIcon(heartUrl).getImage();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Preload all 5 backgrounds into memory to prevent glitching
        for (int i = 0; i < backgrounds.length; i++) {
            try {
                java.net.URL bgUrl = getClass().getResource("/background_" + i + ".png");
                if (bgUrl != null) {
                    backgrounds[i] = new ImageIcon(bgUrl).getImage();
                } else if (i > 0) {
                    backgrounds[i] = backgrounds[i - 1]; 
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        // Safety Fallback
        if (backgrounds[0] == null) {
            try {
                java.net.URL fallbackUrl = getClass().getResource("/background.png");
                if (fallbackUrl != null) {
                    Image fallbackImg = new ImageIcon(fallbackUrl).getImage();
                    for(int i = 0; i < backgrounds.length; i++) {
                        backgrounds[i] = fallbackImg;
                    }
                }
            } catch (Exception e) {}
        }

        setupLevel();

        timer = new Timer(16, this);
        timer.start();

        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    private void loadCustomFont() { 
        try {
            InputStream is = getClass().getResourceAsStream("/Pixel_Musketeer.otf");
            if (is == null) {
                System.out.println("COULD NOT FIND FONT FILE! Using fallback.");
                gameFont = new Font("Arial", Font.BOLD, 20);
                return;
            }
            gameFont = Font.createFont(Font.TRUETYPE_FONT, is).deriveFont(20f);
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(gameFont);
        } catch (Exception e) {
            e.printStackTrace();
            gameFont = new Font("Arial", Font.BOLD, 20); 
        }
    }

    // ================= LEVEL SETUP =================
    private void setupLevel() {
        platforms.clear();
        checkpoints.clear(); 
        
        score = 0;
        currentBgIndex = 0; 
        highestPlatformY = Double.MAX_VALUE;

        lava = new LavaPlatform(0, 550, 800, 50); 
        platforms.add(lava); 
        
        platforms.add(new Platform(100, 480, 200, 20)); 
        platforms.add(new Platform(350, 420, 200, 20));
        platforms.add(new Platform(200, 300, 200, 20));
        platforms.add(new Platform(450, 200, 200, 20));
        platforms.add(new Platform(150, 100, 200, 20)); 

        checkpoints.add(new Checkpoint(450, 200));

        int midY = generateRandomPlatforms(25, 150, 100, false);

        int fixedY = midY - 120;
        platforms.add(new Platform(300, fixedY, 200, 20));
        checkpoints.add(new Checkpoint(400, fixedY));

        int finalY = generateRandomPlatforms(25, 300, fixedY, true);

        platforms.add(new Platform(300, finalY, 150, 20));
        checkpoints.add(new Checkpoint(375, finalY));

        spawnX = 150; 
        spawnY = 432; 

        player = new Player(spawnX, spawnY);
        
        platforms.add(new Platform(550, finalY - 150, 150, 20)); 
        platforms.add(new Platform(100, finalY - 300, 150, 20)); 
        platforms.add(new Platform(480, finalY - 450, 120, 20)); 
        platforms.add(new Platform(50, finalY - 600, 120, 20));  
        platforms.add(new Platform(500, finalY - 750, 100, 20)); 
        platforms.add(new Platform(300, finalY - 900, 150, 20));

        checkpoints.add(new Checkpoint(375, finalY - 900));
        
        generatedTopY = finalY - 900; 
    }

    // ================= GENERATOR =================
    private int generateRandomPlatforms(int count, int startX, int startY, boolean isHardMode) {
        int currentX = startX;
        int currentY = startY;
        int previousPlatWidth = 200; 

        for (int i = 0; i < count; i++) {
            int yGap = isHardMode ? (110 + (int)(Math.random() * 30)) : (80 + (int)(Math.random() * 35));
            currentY -= yGap;

            int platWidth = isHardMode ? (60 + (int)(Math.random() * 40)) : (100 + (int)(Math.random() * 60));
            int xGap = isHardMode ? (80 + (int)(Math.random() * 50)) : (40 + (int)(Math.random() * 60));

            int direction = Math.random() > 0.5 ? 1 : -1;
            
            int nextX;
            if (direction == 1) { 
                nextX = currentX + previousPlatWidth + xGap;
                if (nextX + platWidth > WIDTH - 20) {
                    nextX = currentX - xGap - platWidth;
                }
            } else { 
                nextX = currentX - xGap - platWidth;
                if (nextX < 20) {
                    nextX = currentX + previousPlatWidth + xGap;
                }
            }
            
            if (nextX < 20) nextX = 20;
            if (nextX + platWidth > WIDTH - 20) nextX = WIDTH - 20 - platWidth;

            currentX = nextX;
            previousPlatWidth = platWidth;
            
            platforms.add(new Platform(currentX, currentY, platWidth, 20));
        }
        return currentY; 
    }

    // ================= GAME LOOP =================
    @Override
    public void actionPerformed(ActionEvent e) {
        if (showTutorial) {
            repaint();
            return;
        }

        player.update(platforms);

        if (player.getBounds().intersects(lava.getBounds()) || (int)(player.y + player.height) == lava.y) {
            lives--;
            if (lives > 0) {
                resetLevel();
            } else {
                timer.stop();
                frame.showGameOver(score); 
            }
            repaint();
            return; 
        }

        if (player.onGround) {
            if (player.y < highestPlatformY) {
                highestPlatformY = player.y;
                
                int newScore = -10;
                for (int i = 1; i < platforms.size(); i++) {
                    Platform p = platforms.get(i);
                    if (highestPlatformY + player.height <= p.y) {
                        newScore += 10;
                    }
                }
                if (newScore > score) {
                    score = newScore;
                }
            }
        }

        for (int i = 0; i < checkpoints.size(); i++) {
            Checkpoint cp = checkpoints.get(i);
            if (!cp.activated && player.getBounds().intersects(cp.getBounds())) {
                cp.activated = true;
                spawnX = cp.x;
                spawnY = cp.y - player.height;
                
                currentBgIndex = Math.min(i + 1, backgrounds.length - 1);
                System.out.println("Checkpoint Activated! Changing Background.");
            }
        }

        double targetY = player.y - HEIGHT / 2;
        if (targetY < cameraY) {
            cameraY = targetY;
        }
        if (cameraY > 0) {
            cameraY = 0;
        }

        if (player.y < generatedTopY - 100) {
            timer.stop();
            System.out.println("YOU COMPLETED THE GAME! Final Score: " + score);
            frame.showVictory(score);
            return;
        }

        if (player.y - cameraY > HEIGHT) {
            lives--;
            if (lives > 0) {
                resetLevel();
            } else {
                timer.stop();
                frame.showGameOver(score); 
            }
        }

        repaint();
    }

    // ================= RESET =================
    private void resetLevel() {
        player.x = spawnX;
        player.y = spawnY;
        player.velX = 0;
        player.velY = 0;
        player.stamina = player.MAX_STAMINA;

        cameraY = player.y - HEIGHT / 2; 
        if (cameraY > 0) {
            cameraY = 0;
        }
    }

    // -------- ADDED: CUSTOM METHOD TO DRAW TEXT WITH BLACK BORDER --------
    private void drawOutlinedText(Graphics2D g2, String text, int x, int y, Color mainColor) {
        g2.setColor(Color.BLACK);
        // Draw the black shadow/border slightly offset in every direction
        g2.drawString(text, x - 2, y - 2);
        g2.drawString(text, x + 2, y - 2);
        g2.drawString(text, x - 2, y + 2);
        g2.drawString(text, x + 2, y + 2);
        
        // Draw the actual gold text on top
        g2.setColor(mainColor);
        g2.drawString(text, x, y);
    }

    // ================= RENDER =================
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        
        double scaleX = (double) getWidth() / WIDTH;
        double scaleY = (double) getHeight() / HEIGHT;
        
        g2.scale(scaleX, scaleY);

        if (showTutorial) {
            g2.setColor(Color.decode("#181818")); 
            g2.fillRect(0, 0, WIDTH, HEIGHT);
            
            if (tutImg1 != null) {
                g2.drawImage(tutImg1, 40, 80, 340, 420, null);
            } else {
                g2.setColor(Color.WHITE);
                g2.drawRect(40, 80, 340, 420);
                g2.drawString("Missing /tutorial_1.png", 120, 290);
            }
            
            if (tutImg2 != null) {
                g2.drawImage(tutImg2, 420, 80, 340, 420, null);
            } else {
                g2.setColor(Color.WHITE);
                g2.drawRect(420, 80, 340, 420);
                g2.drawString("Missing /tutorial_2.png", 500, 290);
            }
            
            if (System.currentTimeMillis() % 1000 < 500) {
                g2.setColor(Color.YELLOW);
                g2.setFont(gameFont != null ? gameFont.deriveFont(28f) : new Font("Arial", Font.BOLD, 28));
                String msg = "PRESS ANY KEY TO START";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, (WIDTH - fm.stringWidth(msg)) / 2, 550);
            }
            return; 
        }

        if (backgrounds[currentBgIndex] != null) {
            g2.drawImage(backgrounds[currentBgIndex], 0, 0, WIDTH, HEIGHT, null);
        }

        // MODIFIED: Use Math.round to perfectly snap the camera to the nearest pixel.
        // This completely eliminates sprite vibration when the camera is tracking the player!
        g2.translate(0, -Math.round(cameraY));

        for (Platform p : platforms)
            p.draw(g2);

        for (Checkpoint cp : checkpoints) {
            cp.draw(g2);
        }
        
        player.draw(g2);

        g2.setTransform(new AffineTransform());
        g2.scale(scaleX, scaleY);

        g2.setFont(gameFont != null ? gameFont.deriveFont(24f) : new Font("Arial", Font.BOLD, 24));

        if (heartImg != null) {
            for (int i = 0; i < lives; i++) {
                g2.drawImage(heartImg, 20 + (i * 90), 10, 80, 80, null);
            }
        } else {
            drawOutlinedText(g2, "Lives: " + lives, 20, 30, new Color(255, 215, 0));
        }

        // -------- MODIFIED: Draw Score with Outline --------
        Color brightGold = new Color(255, 215, 0); // #FFD700
        drawOutlinedText(g2, "Score: " + score, 20, 120, brightGold);

        if (System.currentTimeMillis() < Checkpoint.messageEndTime) {
            g2.setFont(gameFont != null ? gameFont.deriveFont(48f) : new Font("Arial", Font.BOLD, 48)); 
            FontMetrics fm = g2.getFontMetrics();
            String msg = "CHECKPOINT SAVED!";
            int msgX = (WIDTH - fm.stringWidth(msg)) / 2;
            
            // -------- MODIFIED: Draw Checkpoint message with Outline --------
            drawOutlinedText(g2, msg, msgX, 100, brightGold);
        }
    }

    // ================= INPUT =================
    @Override
    public void keyPressed(KeyEvent e) {
        if (showTutorial) {
            showTutorial = false;
            hasSeenTutorial = true;
            return; 
        }

        player.keyPressed(e);
        
        if(e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            System.exit(0);
        }

        if(e.getKeyCode() == KeyEvent.VK_S) {
            player.velX = 0;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (showTutorial) return; 
        player.keyReleased(e);
    }

    @Override
    public void keyTyped(KeyEvent e) {}
}
