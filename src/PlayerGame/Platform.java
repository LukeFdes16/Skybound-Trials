package PlayerGame;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

public class Platform {

    int x, y, width, height;
    private static BufferedImage image; // load once only

    public Platform(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        // Load image only once
        if (image == null) {
            try {
                image = ImageIO.read(
                        getClass().getResource("/PlayerGame/platform.png")
                );
            } catch (IOException | IllegalArgumentException e) {
                System.out.println("ERROR: platform.png not found!");
            }
        }
    }

    public void draw(Graphics g) {

        if (image != null) {

            int tileWidth = image.getWidth();
            int tileHeight = image.getHeight();

            // Loop across platform width
            for (int i = 0; i < width; i += tileWidth) {

                g.drawImage(
                    image,
                    x + i,
                    y,
                    tileWidth,
                    height,   // keep platform height same
                    null
                );
            }

        } else {
            g.setColor(Color.BLACK);
            g.fillRect(x, y, width, height);
        }
    }


    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }
}
