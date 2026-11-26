package PlayerGame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.InputStream;

public class GameOverPanel extends JPanel {

    private JLabel imageLabel;
    private JButton retryButton;
    private JLabel scoreLabel;
    private Font customFont; 
    private ImageIcon originalIcon; // Store the original icon to scale it properly

    public GameOverPanel(GameFrame frame, int finalScore) {
        setLayout(null);
        setBackground(Color.BLACK);

        loadCustomFont(); 

        // Use the custom font if loaded, otherwise fallback
        Font defaultBaseFont = (customFont != null) ? customFont : new Font("Arial", Font.BOLD, 20);
        Font titleBaseFont = (customFont != null) ? customFont : new Font("Pixel Emulator", Font.BOLD, 50);

        // Load the Game Over image
        java.net.URL url = getClass().getResource("/PlayerGame/GAMEOVER.png");
        if (url != null) {
            originalIcon = new ImageIcon(url);
        } else {
            System.out.println("GameoVer.png not found!");
        }

        imageLabel = new JLabel();
        if (originalIcon != null) {
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            // We don't set the icon here, we scale and set it dynamically in componentResized
        } else {
            imageLabel.setText("GAME OVER");
            imageLabel.setForeground(Color.RED);
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            imageLabel.setFont(titleBaseFont); 
        }

        // Score Text - Colored yellow to match your Checkpoint font
        scoreLabel = new JLabel("Score: " + finalScore, SwingConstants.CENTER);
        scoreLabel.setForeground(Color.YELLOW); 
        scoreLabel.setFont(defaultBaseFont); 

        // Try Again Button
        retryButton = new JButton("Press 'R' to Try Again");
        retryButton.setFont(defaultBaseFont); 
        retryButton.setFocusPainted(false);
        retryButton.setBackground(Color.DARK_GRAY);
        retryButton.setForeground(Color.WHITE);
        retryButton.addActionListener(e -> frame.showGame()); 

        // Bind the 'R' key to restart the game automatically without clicking
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("R"), "retryAction");
        this.getActionMap().put("retryAction", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                frame.showGame();
            }
        });

        add(imageLabel);
        add(scoreLabel);
        add(retryButton);

        // Dynamically scale and center elements when the window resizes/opens
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int width = getWidth();
                int height = getHeight();

                // --- FONTS ---
                int scoreFontSize = (int) (height * 0.06); // Big enough to look good, not massive
                int buttonFontSize = (int) (height * 0.04); 
                
                scoreLabel.setFont(defaultBaseFont.deriveFont(Font.BOLD, (float) scoreFontSize));
                retryButton.setFont(defaultBaseFont.deriveFont(Font.BOLD, (float) buttonFontSize));

                // --- IMAGE SIZE (REDUCED TO PREVENT PIXELATION) ---
                int imgHeight = (int) (height * 0.20); // 45% of screen height
                int imgWidth = (int) (width * 0.2);    // 60% of screen width
                
                if (originalIcon != null && imgWidth > 0 && imgHeight > 0) {
                    Image scaledImage = originalIcon.getImage().getScaledInstance(imgWidth, imgHeight, Image.SCALE_SMOOTH);
                    imageLabel.setIcon(new ImageIcon(scaledImage));
                } else if (originalIcon == null) {
                    imageLabel.setFont(titleBaseFont.deriveFont(Font.BOLD, (float)(height * 0.1)));
                }

                // Center the image horizontally and push it down a bit from the top edge
                int imgX = (width - imgWidth) / 2;
                int imgY = height / 8;
                imageLabel.setBounds(imgX, imgY, imgWidth, imgHeight);

                // --- SCORE (PERFECTLY CENTERED AND SPACED) ---
                int scoreHeight = scoreFontSize + 20;
                // Place the score 30 pixels directly below the bottom edge of the image
                int scoreY = imgY + imgHeight + 30; 
                // Using 0 for X and full 'width' perfectly centers SwingConstants.CENTER text
                scoreLabel.setBounds(0, scoreY, width, scoreHeight);

                // --- BUTTON (PERFECTLY CENTERED AND SPACED) ---
                int btnWidth = (int) (width * 0.4); // Made button wider to fit new text
                int btnHeight = (int) (height * 0.08);
                // Center the button horizontally
                int btnX = (width - btnWidth) / 2;
                // Place the button 40 pixels directly below the bottom edge of the score
                int btnY = scoreY + scoreHeight + 40; 
                
                retryButton.setBounds(btnX, btnY, btnWidth, btnHeight);
            }
        });
    }

    private void loadCustomFont() { 
        try {
            InputStream is = getClass().getResourceAsStream("/Pixel_Musketeer.otf");
            if (is != null) {
                customFont = Font.createFont(Font.TRUETYPE_FONT, is);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(customFont);
            } else {
                System.out.println("GameOverPanel: Font file not found!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
