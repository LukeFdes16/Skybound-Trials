package PlayerGame;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import javax.imageio.ImageIO;

public class Player {

    double x, y;
    int width = 32, height = 48;

    double velX = 0;
    double velY = 0;

    boolean left, right;
    boolean onGround = false;
    boolean canDoubleJump = false;
    public boolean jumpKeyHeld = false;

    // ---------------- MOVEMENT ----------------
    final double MAX_SPEED = 5;
    final double ACCELERATION = 0.6;
    final double FRICTION = 0.8;

    final double GRAVITY = 0.8;
    final double MAX_FALL_SPEED = 15;

    final double JUMP_FORCE = -14;
    final double SHORT_JUMP_MULTIPLIER = 0.5;

    // ---------------- DASH ----------------
    boolean dashing = false;
    int dashTimer = 0;

    final int DASH_DURATION = 20;
    final double DASH_SPEED = 15;

    // ---------------- STAMINA ----------------
    double stamina = 100;
    final double MAX_STAMINA = 100;

    final double DASH_COST = 50;
    final double WALL_SLIDE_COST = 0.6;
    final double WALL_JUMP_COST = 15;

    final double STAMINA_REGEN = 1.2;

    int staminaRegenDelay = 0;
    final int STAMINA_REGEN_DELAY_TIME = 60;

    // ---------------- WALL ----------------
    boolean touchingWall = false;
    boolean wallSliding = false;

    final double WALL_SLIDE_SPEED = 2;
    final double WALL_JUMP_FORCE_X = 10;
    final double WALL_JUMP_FORCE_Y = -14;

    int facing = 1;

    // -------- SPRITE SHEET --------
    private BufferedImage spriteSheet;
    private int frameWidth, frameHeight;

    private static final int ROW_IDLE = 0;
    private static final int ROW_WALK = 1;
    private static final int ROW_DASH = 2;
    private static final int ROW_JUMP = 3;

    private static final int FRAMES_PER_ROW = 5; 
    private static final int ANIM_SPEED = 6;     

    private int currentFrame = 0;
    private int animTick = 0;
    private int lastRow = ROW_IDLE;

    public Player(int x, int y) {
        this.x = x;
        this.y = y;

        try {
            java.net.URL url = getClass().getResource("/spritesheet.png");
            if (url != null) {
                spriteSheet = ImageIO.read(url);
                frameWidth  = spriteSheet.getWidth()  / FRAMES_PER_ROW;
                frameHeight = spriteSheet.getHeight() / 4; 
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int getAnimRow() {
        if (!onGround)             return ROW_JUMP;  
        if (dashing)               return ROW_DASH;   
        if (Math.abs(velX) > 0.5)  return ROW_WALK;  
        return ROW_IDLE;                              
    }

    public void update(ArrayList<Platform> platforms) {

        if (staminaRegenDelay > 0) {
            staminaRegenDelay--;
        } else if (onGround && stamina < MAX_STAMINA) {
            stamina += STAMINA_REGEN;
            if (stamina > MAX_STAMINA) stamina = MAX_STAMINA;
        }

        if (dashing) {
            velX = DASH_SPEED * facing;
            velY = 0;
            dashTimer--;
            if (dashTimer <= 0) dashing = false;
        }

        if (!dashing) {
            if (left)  { velX -= ACCELERATION; facing = -1; }
            if (right) { velX += ACCELERATION; facing =  1; }
            
            if (!left && !right) {
                velX *= FRICTION;
                if (Math.abs(velX) < 0.2) velX = 0; // Fixes horizontal sliding glitch
            }

            if (velX >  MAX_SPEED) velX =  MAX_SPEED;
            if (velX < -MAX_SPEED) velX = -MAX_SPEED;

            velY += GRAVITY;
            if (velY > MAX_FALL_SPEED) velY = MAX_FALL_SPEED;
        }

        x += velX;
        touchingWall = false;
        Rectangle playerBounds = getBounds();

        for (Platform p : platforms) {
            if (playerBounds.intersects(p.getBounds())) {
                if (velX > 0)      x = p.x - width;
                else if (velX < 0) x = p.x + p.width;
                velX = 0;
                touchingWall = true;
                playerBounds = getBounds();
            }
        }

        y += velY;
        onGround = false;
        playerBounds = getBounds();

        for (Platform p : platforms) {
            if (playerBounds.intersects(p.getBounds())) {
                if (velY > 0) {
                    // -------- MODIFIED: FIXED VERTICAL JITTER --------
                    // Forces the player perfectly onto a whole pixel when landing
                    y = Math.round(p.y - height);
                    velY = 0;
                    onGround = true;
                    canDoubleJump = true;
                } else if (velY < 0) {
                    // Forces the player perfectly onto a whole pixel when hitting their head
                    y = Math.round(p.y + p.height);
                    velY = 0;
                }
                playerBounds = getBounds();
            }
        }

        if (touchingWall && !onGround && velY > 0 && stamina > 0) {
            wallSliding = true;
            velY = WALL_SLIDE_SPEED;
            stamina -= WALL_SLIDE_COST;
            if (stamina < 0) stamina = 0;
        } else {
            wallSliding = false;
        }

        if (x < 0) x = 0;
        if (x + width > 800) x = 800 - width;

        // -------- ANIMATION LOGIC --------
        int row = getAnimRow();
        if (row != lastRow) {
            currentFrame = 0; 
            animTick = 0;
            lastRow = row;
        }

        // Only cycle frames for Dash row (row 2) and Jump row (row 3)
        if (row == ROW_DASH || row == ROW_JUMP) {
            animTick++;
            if (animTick >= ANIM_SPEED) {
                animTick = 0;
                currentFrame = (currentFrame + 1) % FRAMES_PER_ROW;
            }
        } else {
            currentFrame = 0; // Freeze Idle and Walk perfectly still on frame 0
        }
    }

    public void draw(Graphics g) {
        int drawX = (int) Math.round(x);
        int drawY = (int) Math.round(y);

        if (spriteSheet != null) {
            int row = getAnimRow();
            
            BufferedImage frame = spriteSheet.getSubimage(
                currentFrame * frameWidth,
                row * frameHeight,
                frameWidth,
                frameHeight
            );

            // --- MODIFIED: VISUAL Y-OFFSET ---
            // This moves the sprite DOWN by a certain amount of pixels.
            // Change this number until the feet perfectly touch the floor!
            int visualOffsetY = 6; // Try 4, 6, or 8 depending on the empty space in your image

            if (facing == -1) {
                // Flipped horizontally, drawn slightly lower
                g.drawImage(frame,
                    drawX + width, drawY + visualOffsetY,
                    drawX,         drawY + height + visualOffsetY,
                    0, 0, frameWidth, frameHeight,
                    null);
            } else {
                // Normal direction, drawn slightly lower
                g.drawImage(frame, drawX, drawY + visualOffsetY, width, height, null);
            }

        } else {
            g.setColor(Color.GREEN);
            g.fillRect(drawX, drawY, width, height);
        }

        // Draw Stamina Bar
        g.setColor(Color.DARK_GRAY);
        g.fillRect(drawX, drawY - 10, width, 6);
        g.setColor(stamina < DASH_COST ? Color.RED : Color.CYAN);
        g.fillRect(drawX, drawY - 10, (int)(width * (stamina / MAX_STAMINA)), 6);
    }


    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_A) left  = true;
        if (key == KeyEvent.VK_D) right = true;

        if (key == KeyEvent.VK_SPACE) {
            if (!jumpKeyHeld) {
                jumpKeyHeld = true;
                if (wallSliding && stamina >= WALL_JUMP_COST) {
                    velY = WALL_JUMP_FORCE_Y;
                    velX = -facing * WALL_JUMP_FORCE_X;
                    stamina -= WALL_JUMP_COST;
                } else if (onGround) {
                    velY = JUMP_FORCE;
                    onGround = false;
                } else if (canDoubleJump) {
                    velY = JUMP_FORCE;
                    canDoubleJump = false;
                }
            }
        }

        if (key == KeyEvent.VK_SHIFT) {
            if (!dashing && stamina >= DASH_COST) {
                dashing = true;
                dashTimer = DASH_DURATION;
                stamina -= DASH_COST;
                staminaRegenDelay = STAMINA_REGEN_DELAY_TIME;
            }
        }

        if (key == KeyEvent.VK_S) {
            if (dashing) {
                dashing = false;
                dashTimer = 0;
                velX = 0;
            }
        }
    }

    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_A) left  = false;
        if (key == KeyEvent.VK_D) right = false;
        if (key == KeyEvent.VK_SPACE) {
            jumpKeyHeld = false;
            if (velY < 0) velY *= SHORT_JUMP_MULTIPLIER;
        }
    }
    public Rectangle getBounds() {
        // MODIFIED: Round the hitbox coordinates so visuals and physics perfectly match
        return new Rectangle((int) Math.round(x), (int) Math.round(y), width, height);
    }
}
