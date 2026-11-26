package PlayerGame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.InputStream;

public class MainMenuPanel extends JPanel {

    private JLabel title;
    private JButton startButton;
    private JLabel versionLabel;
    private JLabel ageLabel;

    private Font menuFont;
    private Image backgroundImg;

    public MainMenuPanel(GameFrame frame) {

        setLayout(null);
        setBackground(Color.BLACK);

        loadMenuFont();

        // Load background image
        try {
            java.net.URL bgUrl = getClass().getResource("/menu_background.jpg");
            if (bgUrl != null) {
                backgroundImg = new ImageIcon(bgUrl).getImage();
            } else {
                System.out.println("MainMenuPanel: menu_background.jpg not found!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        Font baseFont = (menuFont != null) ? menuFont : new Font("Times New Roman", Font.PLAIN, 50);

        // Separate safe font for numbers (if menu font doesn't contain digits)
        Font numberFont = new Font("Times New Roman", Font.BOLD, 20);

        // --- TITLE ---
        title = new JLabel("SKYBOUND TRIALS", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setOpaque(false);
        title.setFont(baseFont);

        // --- START BUTTON (Styled as plain text) ---
        startButton = new JButton("START GAME");
        startButton.setFont(baseFont);
        startButton.setForeground(Color.WHITE);
        startButton.setOpaque(false);
        startButton.setContentAreaFilled(false);
        startButton.setBorderPainted(false);
        startButton.setFocusPainted(false);
        startButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        startButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                startButton.setForeground(Color.LIGHT_GRAY);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                startButton.setForeground(Color.WHITE);
            }
        });
        startButton.addActionListener(e -> frame.showGame());

        // --- BOTTOM LEFT: VERSION ---
        versionLabel = new JLabel("Version: 4.5");
        versionLabel.setForeground(new Color(200, 200, 200));
        versionLabel.setOpaque(false);
        versionLabel.setFont(numberFont);

        // --- BOTTOM RIGHT: AGE LIMIT ---
        ageLabel = new JLabel("Age: 10+", SwingConstants.RIGHT);
        ageLabel.setForeground(new Color(200, 200, 200));
        ageLabel.setOpaque(false);
        ageLabel.setFont(numberFont);

        add(title);
        add(startButton);
        add(versionLabel);
        add(ageLabel);

        // --- DYNAMIC POSITIONING ---
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int width = getWidth();
                int height = getHeight();

                int titleFontSize = (int) (height * 0.12);
                int buttonFontSize = (int) (height * 0.04);
                int cornerFontSize = (int) (height * 0.025);

                title.setFont(baseFont.deriveFont(Font.PLAIN, (float) titleFontSize));
                startButton.setFont(baseFont.deriveFont(Font.PLAIN, (float) buttonFontSize));

                versionLabel.setFont(numberFont.deriveFont(Font.BOLD, (float) cornerFontSize));
                ageLabel.setFont(numberFont.deriveFont(Font.BOLD, (float) cornerFontSize));

                // Center Title
                int titleHeight = titleFontSize + 20;
                title.setBounds(0, (int)(height * 0.25), width, titleHeight);

                // Center Start Button
                int buttonWidth = (int) (width * 0.40);
                int buttonHeight = buttonFontSize + 20;
                int buttonX = (width - buttonWidth) / 2;
                startButton.setBounds(buttonX, (int)(height * 0.60), buttonWidth, buttonHeight);

                // Bottom Labels
                int cornerHeight = cornerFontSize + 10;

                // MODIFIED: Put Version back towards the centre (same margin style as before)
                int inwardXLeft = (int)(width * 0.15);   // was 0.05
                int inwardXRight = (int)(width * 0.15);

                int inwardY = (int)(height * 0.06);
                int labelWidth = 250;

                versionLabel.setBounds(inwardXLeft, height - cornerHeight - inwardY, labelWidth, cornerHeight);
                ageLabel.setBounds(width - inwardXRight - labelWidth, height - cornerHeight - inwardY, labelWidth, cornerHeight);
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImg != null) {
            g.drawImage(backgroundImg, 0, 0, getWidth(), getHeight(), this);
        }
    }

    private void loadMenuFont() {
        try {
            InputStream is = getClass().getResourceAsStream("/Menu_Font.ttf");
            if (is != null) {
                menuFont = Font.createFont(Font.TRUETYPE_FONT, is);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(menuFont);
            } else {
                System.out.println("MainMenuPanel: /Menu_Font.ttf not found! Using default serif.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
