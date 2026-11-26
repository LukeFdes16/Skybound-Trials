package PlayerGame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.InputStream;

public class VictoryPanel extends JPanel {

    private JButton startButton;
    private JButton menuButton;
    
    private Font customFont; 
    private Image backgroundImg; 

    private int finalScore;

    public VictoryPanel(GameFrame frame, int finalScore) {
        this.finalScore = finalScore;

        setLayout(null);
        setBackground(Color.BLACK);

        loadCustomFont();

        // Load background image
        try {
            java.net.URL bgUrl = getClass().getResource("/background_4.png");
            if (bgUrl != null) {
                backgroundImg = new ImageIcon(bgUrl).getImage();
            } else {
                System.out.println("VictoryPanel: background_4.png not found!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        Font scoreFont = (customFont != null) ? customFont : new Font("Arial", Font.BOLD, 30);

        // --- RESTART GAME BUTTON ---
        startButton = new JButton("START NEW GAME");
        startButton.setFont(scoreFont); 
        startButton.setForeground(Color.WHITE);
        startButton.setOpaque(false);
        startButton.setContentAreaFilled(false); 
        startButton.setBorderPainted(false);     
        startButton.setFocusPainted(false);      
        startButton.setCursor(new Cursor(Cursor.HAND_CURSOR)); 
        
        startButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                startButton.setForeground(Color.GREEN); // Turns green on hover
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                startButton.setForeground(Color.WHITE);
            }
        });
        startButton.addActionListener(e -> frame.showGame());

        // --- MAIN MENU BUTTON ---
        menuButton = new JButton("MAIN MENU");
        menuButton.setFont(scoreFont); 
        menuButton.setForeground(Color.WHITE);
        menuButton.setOpaque(false);
        menuButton.setContentAreaFilled(false); 
        menuButton.setBorderPainted(false);     
        menuButton.setFocusPainted(false);      
        menuButton.setCursor(new Cursor(Cursor.HAND_CURSOR)); 
        
        menuButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                menuButton.setForeground(Color.LIGHT_GRAY); 
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                menuButton.setForeground(Color.WHITE);
            }
        });
        menuButton.addActionListener(e -> frame.showMainMenu());

        add(startButton);
        add(menuButton);

        // --- DYNAMIC POSITIONING ---
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int width = getWidth();
                int height = getHeight();

                int buttonFontSize = (int) (height * 0.05); 

                startButton.setFont(scoreFont.deriveFont(Font.PLAIN, (float) buttonFontSize));
                menuButton.setFont(scoreFont.deriveFont(Font.PLAIN, (float) buttonFontSize));

                // Position Buttons (Lower down to leave room for the drawn text)
                int buttonWidth = (int) (width * 0.50); 
                int buttonHeight = buttonFontSize + 20; 
                int buttonX = (width - buttonWidth) / 2;
                
                startButton.setBounds(buttonX, (int)(height * 0.60), buttonWidth, buttonHeight);
                menuButton.setBounds(buttonX, (int)(height * 0.70), buttonWidth, buttonHeight);
                
                // Repaint to recalculate text positions
                repaint();
            }
        });
    }

    // Custom method to draw text with a thick black outline
    private void drawOutlinedTextCentered(Graphics2D g2, String text, int y, Color mainColor, Font font) {
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;

        g2.setColor(Color.BLACK);
        // Draw the black shadow slightly offset in every direction
        g2.drawString(text, x - 2, y - 2);
        g2.drawString(text, x + 2, y - 2);
        g2.drawString(text, x - 2, y + 2);
        g2.drawString(text, x + 2, y + 2);
        
        // Draw the actual colored text on top
        g2.setColor(mainColor);
        g2.drawString(text, x, y);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2 = (Graphics2D) g;
        
        // Anti-aliasing makes the text look smooth
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (backgroundImg != null) {
            g2.drawImage(backgroundImg, 0, 0, getWidth(), getHeight(), this);
        }

        int height = getHeight();
        
        // --- DRAW "VICTORY!" ---
        int titleFontSize = (int) (height * 0.15);  
        Font titleFont = (customFont != null) ? customFont.deriveFont(Font.BOLD, (float) titleFontSize) : new Font("Arial", Font.BOLD, titleFontSize);
        int titleY = (int)(height * 0.20) + titleFontSize; // Calculate Y position
        
        Color brightGold = new Color(255, 215, 0); // #FFD700
        drawOutlinedTextCentered(g2, "VICTORY!", titleY, brightGold, titleFont);

        // --- DRAW SCORE ---
        int scoreFontSize = (int) (height * 0.06);  
        Font scoreFont = (customFont != null) ? customFont.deriveFont(Font.PLAIN, (float) scoreFontSize) : new Font("Arial", Font.PLAIN, scoreFontSize);
        int scoreY = titleY + scoreFontSize + 30; // Place it just below the title
        
        drawOutlinedTextCentered(g2, "Final Score: " + finalScore, scoreY, Color.WHITE, scoreFont);
    }

    private void loadCustomFont() { 
        try {
            InputStream is = getClass().getResourceAsStream("/Pixel_Musketeer.otf");
            if (is != null) {
                customFont = Font.createFont(Font.TRUETYPE_FONT, is);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(customFont);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
