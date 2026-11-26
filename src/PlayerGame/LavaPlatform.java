package PlayerGame;
import java.awt.*;
import javax.swing.*;

public class LavaPlatform extends Platform {

    private static Image lavaImage;

    public LavaPlatform(int x, int y, int width, int height) {
        super(x, y, width, height);

        // Only load the image once to save memory
        if (lavaImage == null) {
            // Pick either lava.png OR Lava.gif and stick to it. We will use lava.png here.
            java.net.URL url = getClass().getResource("/PlayerGame/lava.png");
            
            if (url == null) {
                System.out.println("Lava image NOT FOUND! Ensure it is in the PlayerGame folder.");
            } else {
                lavaImage = new ImageIcon(url).getImage();
            }
        }
    }

    @Override
    public void draw(Graphics g) {
        if (lavaImage != null) {
            int tileWidth = lavaImage.getWidth(null);
            int tileHeight = lavaImage.getHeight(null);
            
            // Prevent infinite loop if image fails to load dimensions
            if (tileWidth <= 0 || tileHeight <= 0) return; 

            for (int i = 0; i < width; i += tileWidth) {
                for (int j = 0; j < height; j += tileHeight) {
                    g.drawImage(lavaImage, x + i, y + j, null);
                }
            }
        } else {
            g.setColor(Color.RED);
            g.fillRect(x, y, width, height);
        }
    }
}
