package PlayerGame;

import java.awt.*;

public class Checkpoint {

    int x, y;
    int width = 30;
    int height = 50;

    boolean activated = false;
    private boolean wasActivated = false; // Detects the first frame of activation

    public static long messageEndTime = 0; // Shared screen-message timestamp

    public Checkpoint(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;

        // On the very first frame activated becomes true, start the 2-second timer
        if (activated && !wasActivated) {
            wasActivated = true;
            messageEndTime = System.currentTimeMillis() + 2000;
        }

        // --- UPGRADED FLAG GRAPHICS ---
        int poleWidth = 4;
        int poleHeight = 60; 
        
        // Ensure the base of the pole sits exactly on the platform
        int drawX = x + (width / 2); // Centered in the old hitbox
        int drawY = y - poleHeight;

        // 1. Draw Flagpole Base (Dark Gray stand at the bottom)
        g2.setColor(Color.DARK_GRAY);
        g2.fillRoundRect(drawX - 4, y - 4, poleWidth + 8, 4, 2, 2);

        // 2. Draw Flagpole (Silver/Metallic)
        g2.setColor(new Color(192, 192, 192));
        g2.fillRect(drawX, drawY, poleWidth, poleHeight);
        
        // Add 3D Highlight to the pole
        g2.setColor(Color.WHITE);
        g2.drawLine(drawX, drawY, drawX, drawY + poleHeight);
        g2.setColor(Color.GRAY);
        g2.drawLine(drawX + poleWidth - 1, drawY, drawX + poleWidth - 1, drawY + poleHeight);

        // 3. Draw Gold Ball (Finial) on top of the pole
        g2.setColor(new Color(255, 215, 0)); // Gold color
        g2.fillOval(drawX - 2, drawY - 4, poleWidth + 4, 8);

        // 4. Draw the Flag Cloth (Cool notched "Pennant" shape)
        int flagWidth = 35;
        int flagHeight = 24;
        int flagTopY = drawY + 4; // Hangs slightly below the gold ball

        Polygon flagShape = new Polygon();
        flagShape.addPoint(drawX + poleWidth, flagTopY); // Top-left attached to pole
        flagShape.addPoint(drawX + poleWidth + flagWidth, flagTopY); // Top-right tip
        flagShape.addPoint(drawX + poleWidth + flagWidth - 10, flagTopY + (flagHeight / 2)); // Inner notch
        flagShape.addPoint(drawX + poleWidth + flagWidth, flagTopY + flagHeight); // Bottom-right tip
        flagShape.addPoint(drawX + poleWidth, flagTopY + flagHeight); // Bottom-left attached to pole

        // 5. Fill the flag with a beautiful Gradient Color based on activation
        if (activated) {
            // Shiny Green Gradient when saved
            GradientPaint greenGrad = new GradientPaint(
                drawX, flagTopY, new Color(50, 205, 50), 
                drawX + flagWidth, flagTopY + flagHeight, new Color(0, 100, 0)
            );
            g2.setPaint(greenGrad);
        } else {
            // Shiny Red Gradient when not saved yet
            GradientPaint redGrad = new GradientPaint(
                drawX, flagTopY, new Color(255, 69, 0), 
                drawX + flagWidth, flagTopY + flagHeight, new Color(139, 0, 0)
            );
            g2.setPaint(redGrad);
        }

        g2.fillPolygon(flagShape);

        // 6. Draw a crisp black border around the flag cloth to make it pop
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1));
        g2.drawPolygon(flagShape);
    }

    public Rectangle getBounds() {
        // Keeps the exact same invisible physics box for the player to touch
        return new Rectangle(x, y - height, width, height);
    }
}
