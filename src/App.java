import javax.swing.*;

public class App {
    public static void main(String[] args) throws Exception {
        // Define game window dimmensions
        int windowWidth = 960;
        int windowHeight = 480;

        //Create instance of BallGame class
        BallGame ballGame = new BallGame();

        // Create and display window
        JFrame gameWindow = new JFrame("Bouncing Ball Game");
        gameWindow.setSize(windowWidth, windowHeight);
        gameWindow.setLocationRelativeTo(null);
        gameWindow.setResizable(false);

        gameWindow.add(ballGame);
        gameWindow.pack();

        // PS: ALWAYS ADD THE BELOW LINE AFTER ADDING KEYLISTENER IN YOUR GAME CLASS!!
        ballGame.requestFocus();

        gameWindow.setVisible(true);  //add this after setting and adding everything to JFrame oject
        gameWindow.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
    }
}
