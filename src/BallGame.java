import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.ArrayList;
import java.util.Random;

public class BallGame extends JPanel implements ActionListener, KeyListener {
    // Define frame dimensions
    int frameWidth = 960;
    int frameHeight = 480;

    // Ball
    int ballX = frameWidth / 8;
    int ballY = (frameHeight * 4) / 5;
    int ballWidth = 50;
    int ballHeight = 50;
    Image ballImage;

    class Ball {
        int x = ballX;
        int y = ballY;
        int width = ballWidth;
        int height = ballHeight;
        Image image;

        Ball(Image image) {
            this.image = image;
        }
    }

    
    // Obstacle
    int obstacleWidth = 70;
    int obstacleHeight = 70;
    int obstacleX = frameWidth;
    int obstacleY = ballY - (obstacleHeight - ballHeight);
    boolean isPassed = false;
    Image obstacleImage;

    class Obstacle {
        int x = obstacleX;
        int y = obstacleY;
        int width = obstacleWidth;
        int height = obstacleHeight;
        boolean passed = isPassed;
        Image image;

        Obstacle(Image image) {
            this.image = image;
        }
    }

    // Game variables
    int score = 0;
    boolean gameOver = false;

    Ball ball;
    Obstacle obstacle;

    int gravity = 0;
    int velocityX = -4;
    int velocityY = 0;

    Timer gameLoop;
    Timer addObstaclesTimer;

    ArrayList<Obstacle> obstacles;
    Random randomNumber;



    BallGame() {
        setPreferredSize(new Dimension(frameWidth, frameHeight));
        setBackground(Color.white);

        // PS: ALWAYS HAVE THESE TWO LINES AFTER ADDING KEYLISTENER!!
        setFocusable(true);
        addKeyListener(this);
        // PS: ALWAYS HAVE THE ABOVE TWO LINES AFTER ADDING KEYLISTENER!!

        // Load images
        ballImage = new ImageIcon(getClass().getResource("./assets/blackballImg.png")).getImage();
        obstacleImage = new ImageIcon(getClass().getResource("./assets/spikyObstacleImg.png")).getImage();

        ball = new Ball(ballImage);
        obstacles = new ArrayList<Obstacle>();

        // Random interval obstacles timer
        startObstaclesTimer();

        // Game loop timer
        gameLoop = new Timer(1000/50, this);
        gameLoop.start();
    }


    // Random interval obstacles timer function
    public void startObstaclesTimer() {
        randomNumber = new Random();
        int timerDelay = 2000 + randomNumber.nextInt(5000); // random delay between 1s and 7s
        // Timer
        addObstaclesTimer = new Timer(timerDelay, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addObstacles();
                addObstaclesTimer.stop(); //stop current timer
                startObstaclesTimer(); //create new timer with new delay
            }
        });
        addObstaclesTimer.setRepeats(false); //only runs once
        addObstaclesTimer.start();
    }

    public void addObstacles() {
        obstacle = new Obstacle(obstacleImage);
        obstacles.add(obstacle);
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawItems(g);
    }

    public void drawItems(Graphics g) {
        //ball
        g.drawImage(ball.image, ball.x, ball.y, ball.width, ball.height, null);

        //obstacles
        for (int x = 0; x < obstacles.size(); x++) {
            Obstacle obstacle = obstacles.get(x);
            g.drawImage(obstacleImage, obstacle.x, obstacle.y, obstacle.width, obstacle.height, null);
        }

        //score and Game Over
        g.setColor(Color.black);
        if (gameOver) {
            g.setFont(new Font("Calibri", Font.BOLD, 100));
            g.drawString("Game Over: " + String.valueOf(score), 200, 240);
        }
        else {
            g.setFont(new Font("Calibri", Font.BOLD, 32));
            g.drawString("Score: " + String.valueOf(score), 20, 45);
        }
    }

    public void move() {
        if (gameOver) {
            gameLoop.stop();
            addObstaclesTimer.stop();
            return;
        }

        velocityY += gravity;

        //ball
        ball.y += velocityY;
        ball.y = Math.max(ball.y, 0);

        if (ball.y > ballY) {   //ball stop falling when it reaches bottom
            ball.y = ballY;
            gravity = 0;
            velocityY = 0;
        }

        //obstacles
        for (int x = 0; x < obstacles.size(); x++) {
            Obstacle obstacle = obstacles.get(x);
            obstacle.x += velocityX;
            if (collision(ball, obstacle)) {
                gameOver = true;
            }
            if (!obstacle.passed && ball.x > obstacle.x + obstacle.width) {
                obstacle.passed = true;
                score += 1;
            }
        }
    }

    // Collision detection function
    public boolean collision(Ball a, Obstacle b) {
        return  a.x < b.x + b.width &&   //a's top left corner doesn't reach b's top right corner
                a.x + a.width > b.x &&   //a's top right corner passes b's top left corner
                a.y < b.y + b.height &&  //a's top left corner doesn't reach b's bottom left corner
                a.y + a.height > b.y;    //a's bottom left corner passes b's top left corner
    }



    // This function is called every frame
    @Override
    public void actionPerformed(ActionEvent e) {
        //System.out.println("I'm drawing");
        move();
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            // only bounce if at bottom
            if (ball.y == ballY) {
                velocityY = -25;
                gravity = 1;
            }

            //reset game when space bar is pressed after game over
            if (gameOver) {
                gameOver = false;
                velocityY = 0;
                score = 0;
                
                obstacles.clear();
                gameLoop.start();
                addObstaclesTimer.start();
            }
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}

}
