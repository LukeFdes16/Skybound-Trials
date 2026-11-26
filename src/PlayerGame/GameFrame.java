package PlayerGame;

import javax.swing.JFrame;
import java.awt.Toolkit;
import java.awt.Dimension;

public class GameFrame extends JFrame {

    public GameFrame() {
        this.add(new MainMenuPanel(this)); 
        this.setTitle("2D Player Mechanics");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        this.setUndecorated(true); 
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        this.setSize(screenSize.width, screenSize.height); 
        this.setExtendedState(JFrame.MAXIMIZED_BOTH); 
        
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    public void showGame() {
        this.getContentPane().removeAll(); 
        GamePanel gamePanel = new GamePanel(this); 
        this.add(gamePanel);
        this.revalidate();
        this.repaint();
        gamePanel.requestFocusInWindow(); 
    }

    // <-- ADDED: Method to switch to the Game Over screen -->
    public void showGameOver(int finalScore) {
        this.getContentPane().removeAll(); 
        GameOverPanel gameOverPanel = new GameOverPanel(this, finalScore);
        this.add(gameOverPanel);
        this.revalidate();
        this.repaint();
    }
    public void showVictory(int finalScore) {
        getContentPane().removeAll();
        // Creates the new victory panel and passes the score
        VictoryPanel victoryPanel = new VictoryPanel(this, finalScore);
        add(victoryPanel);
        revalidate();
        repaint();
        victoryPanel.requestFocusInWindow();
    }
    public void showMainMenu() {
        getContentPane().removeAll();
        // Creates the main menu panel
        MainMenuPanel menuPanel = new MainMenuPanel(this);
        add(menuPanel);
        revalidate();
        repaint();
        menuPanel.requestFocusInWindow();
    }



    public static void main(String[] args) {
        new GameFrame();
    }
}
