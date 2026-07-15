import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import java.io.File;
import java.util.*;
import java.util.Scanner;
import java.io.FileNotFoundException;

public class GameEngine extends Application {
    private Player player;
    private final List<GameObject> terrains = new ArrayList<>();
    private final List<GameObject> blocks = new ArrayList<>();
    private final List<GameObject> spikes = new ArrayList<>();
    private final List<GameObject> apples = new ArrayList<>();
    private final List<GameObject> platforms = new ArrayList<>();
    private final Pane gameRoot = new Pane();
    private final StackPane mainRoot = new StackPane();
    private static final int GAME_WIDTH = 960, GAME_HEIGHT = 480;
    private static final int VIEWPORT_WIDTH = 480, VIEWPORT_HEIGHT = 480;
    private Label scoreLabel;
    private Label spikesLabel;
    private Label applesLabel;
    private int score = 0;
    private int appleCount = 0;
    private int spikeCount = 0;
    private double velocity=0;
    private boolean leftPressed;
    private boolean rightPressed;
    private boolean jumpPressed;
    private boolean spacePressed;
    private int eatenApples = 0;
    private long lastSpawnTime = 0;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        // Uses a StackPane to overlay the UI components atop the game world.
        mainRoot.getChildren().add(gameRoot);
        reset();

        // Initializes the background image for the game environment.
        mainRoot.setBackground(new Background(new BackgroundImage(
                new Image(new File("assets/Background(960x480x1).png").toURI().toString()),
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.DEFAULT,
                new BackgroundSize(VIEWPORT_WIDTH, VIEWPORT_HEIGHT, false, false, false, false))));

        Scene scene = new Scene(mainRoot, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.A || e.getCode() == KeyCode.LEFT) leftPressed = true;
            if (e.getCode() == KeyCode.D || e.getCode() == KeyCode.RIGHT) rightPressed = true;
            if (e.getCode() == KeyCode.W || e.getCode() == KeyCode.UP) jumpPressed = true;
            if (e.getCode() == KeyCode.SPACE) spacePressed = true;
        });

        scene.setOnKeyReleased(e -> {
            if (e.getCode() == KeyCode.A || e.getCode() == KeyCode.LEFT) leftPressed = false;
            if (e.getCode() == KeyCode.D || e.getCode() == KeyCode.RIGHT) rightPressed = false;
            if (e.getCode() == KeyCode.W || e.getCode() == KeyCode.UP) jumpPressed = false;
            if (e.getCode() == KeyCode.SPACE) spacePressed = false;
        });

        // Configures stage properties and displays the primary scene.
        stage.setTitle("BBM104 Assignment 3 Platform Game");
        stage.setScene(scene);
        stage.show();
        stage.setResizable(false);
        gameRoot.requestFocus();

        // Initializes and starts the primary game loop.
        new GameLoop().start();

    }

    private void reset() {
        // Resets the game world state and reinitializes UI labels.
        gameRoot.getChildren().clear();
        gameRoot.setTranslateX(0);
        gameRoot.setTranslateY(0);

        if (scoreLabel == null) {
            scoreLabel = new Label("Score: 0");
            scoreLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
            StackPane.setAlignment(scoreLabel, Pos.BOTTOM_LEFT);
            StackPane.setMargin(scoreLabel, new Insets(0, 0, 5, 10));
            mainRoot.getChildren().add(scoreLabel);

            spikesLabel = new Label("Spikes: 0");
            spikesLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
            StackPane.setAlignment(spikesLabel, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(spikesLabel, new Insets(0, 10, 5, 0));
            mainRoot.getChildren().add(spikesLabel);

            applesLabel = new Label("Apples: 0");
            applesLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
            StackPane.setAlignment(applesLabel, Pos.BOTTOM_CENTER);
            StackPane.setMargin(applesLabel, new Insets(0, 0, 5, 0));
            mainRoot.getChildren().add(applesLabel);
        } else {
            scoreLabel.setText("Score: 0");
            spikesLabel.setText("Spikes: 0");
            applesLabel.setText("Apples: 0");
        }

        scoreLabel.toFront();
        spikesLabel.toFront();
        applesLabel.toFront();
        score = 0;
        appleCount = 0;
        spikeCount = 0;
        eatenApples=0;
        velocity=0;
        lastSpawnTime = System.currentTimeMillis();
        terrains.clear();
        blocks.clear();
        spikes.clear();
        apples.clear();
        platforms.clear();
        gameRoot.getChildren().clear();//clear the previous images.
        try{
            File file=new File("level.txt");
            Scanner scanner=new Scanner(file);
            while(scanner.hasNextLine()){
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",");
                String type = p[0];
                double x = Double.parseDouble(p[1]);
                double y = Double.parseDouble(p[2]);
                if(type.equals("Player")){
                    player = new Player("player.png", 22, 26);
                    player.setLayoutX(x);
                    player.setLayoutY(y);
                    gameRoot.getChildren().add(player);
                }
                else if (type.equals("Terrain")) {
                    Terrain t = new Terrain("Terrain(48x48).png", 48, 48);
                    t.setLayoutX(x);
                    t.setLayoutY(y);
                    terrains.add(t);
                    platforms.add(t);
                    gameRoot.getChildren().add(t);
                }
                else if (type.equals("Block")) {
                    Block b = new Block("Block(48x48).png", 48, 48);
                    b.setLayoutX(x);
                    b.setLayoutY(y);
                    blocks.add(b);
                    platforms.add(b);
                    gameRoot.getChildren().add(b);
                }
                else if (type.equals("Spike")) {
                    Spike s = new Spike("Spike.png", 14, 7);
                    s.setLayoutX(x);
                    s.setLayoutY(y);
                    spikes.add(s);
                    spikeCount++;
                    gameRoot.getChildren().add(s);
                }
                else if (type.equals("Apple")) {
                    Apple a = new Apple("Apple.png", 15, 13);
                    a.setLayoutX(x);
                    a.setLayoutY(y);
                    apples.add(a);
                    appleCount++;
                    gameRoot.getChildren().add(a);
                }
            }
            scanner.close();
            applesLabel.setText("Apples: " + appleCount);
            spikesLabel.setText("Spikes: " + spikeCount);
            scoreLabel.setText("Score: " + score);
        }
        catch (FileNotFoundException e) {
            System.out.println("level.txt can not found!");
        }
    }

    private boolean isInvalid(GameObject obj) {
        if(obj.getLayoutX() < 0 || obj.getLayoutX() + obj.getObjectWidth()> GAME_WIDTH) return true;//controlling if character goes out of the map.
        if(obj.getLayoutY() < 0 || obj.getLayoutY() + obj.getObjectHeight() > GAME_HEIGHT) return true;
        for(GameObject platform:platforms){
            if(obj == platform) continue;
            if(obj.getBoundsInParent().intersects(platform.getBoundsInParent())) return true;
        }
        return false; // or true;
    }

    private void spawn() {
        Random random=new Random();
        GameObject newSpike = new Spike("Spike.png", 14, 7);
        boolean spikeSpawned = false;
        int attempts = 0;
        while (!spikeSpawned && attempts < 25) {//For avoiding the infinite loop,I randomly wrote 25 to prevent it.
            int randomIndex = random.nextInt(platforms.size());
            GameObject selectedPlatform = platforms.get(randomIndex);
            double availableWidth = selectedPlatform.getObjectWidth() - newSpike.getObjectWidth();
            double randomX = selectedPlatform.getLayoutX() + (random.nextDouble() * availableWidth);
            double randomY = selectedPlatform.getLayoutY() - newSpike.getObjectHeight()-0.1;
            newSpike.setLayoutX(randomX);
            newSpike.setLayoutY(randomY);
            if (!isInvalid(newSpike)) {
                gameRoot.getChildren().add(newSpike);
                spikes.add(newSpike);
                spikeCount++;
                spikesLabel.setText("Spikes: " + spikeCount);
                spikeSpawned = true;
            }
            attempts++;
        }
        for (int i = 0; i < 2; i++) {
            GameObject newApple = new Apple("Apple.png", 15, 13);
            boolean appleSpawned = false;
            int appleAttempts = 0;
            while (!appleSpawned && appleAttempts < 25) {
                double randomX = random.nextDouble() * (GAME_WIDTH - newApple.getObjectWidth());
                double randomY = random.nextDouble() * (GAME_HEIGHT - 60 - newApple.getObjectHeight());
                newApple.setLayoutX(randomX);
                newApple.setLayoutY(randomY);
                boolean intersects = false;
                if (newApple.getBoundsInParent().intersects(player.getBoundsInParent())) {
                    intersects = true;
                }
                for (GameObject platform : platforms) {
                    if (newApple.getBoundsInParent().intersects(platform.getBoundsInParent())) {
                        intersects = true;
                        break;
                    }
                }
                if (!intersects) {
                    gameRoot.getChildren().add(newApple);
                    apples.add(newApple);
                    appleCount++;
                    applesLabel.setText("Apples: " + appleCount);
                    appleSpawned = true;
                }
                appleAttempts++;
            }
        }
    }






    // --------------------------------------------------------------------
    // This update method is called automatically in every animation frame.
    // --------------------------------------------------------------------
    private void update() {
        // Updates the state of all active game entities.
        for (javafx.scene.Node node : gameRoot.getChildren()) {
            if (node instanceof GameObject) {
                ((GameObject) node).update();
            }
        }

        if(leftPressed){
            player.setLayoutX(player.getLayoutX()-1);
            player.setScaleX(-1);//character will look left.
            if(isInvalid(player)){
                player.setLayoutX(player.getLayoutX()+1);
            }
        }

        if(rightPressed){
            player.setLayoutX(player.getLayoutX()+1);
            player.setScaleX(1);//character will look right.
            if(isInvalid(player)){
                player.setLayoutX(player.getLayoutX()-1);
            }
        }
        if(jumpPressed&&velocity==0) {
            velocity -= 3.4;
        }
        velocity += 0.1;
        player.setLayoutY(player.getLayoutY() + velocity);//The gravity.
            if (isInvalid(player)) {//If character goes to an invalid place we return to the previous situation.
                if(velocity<0){
                    player.setLayoutY(player.getLayoutY() - velocity);
                    velocity=0;
                    velocity += 0.1;
                }
                else{
                player.setLayoutY(player.getLayoutY() - velocity);
                velocity=0;
                }
            }
        



        

        for(GameObject spike:spikes){
            if(player.getBoundsInParent().intersects(spike.getBoundsInParent())){
                reset();
                return;
            }
        }
        List<GameObject> applesEaten = new ArrayList<>();
        for(GameObject apple : apples) {
            if (player.getBoundsInParent().intersects(apple.getBoundsInParent())) {
                applesEaten.add(apple);
            }
        }
        for(GameObject apple : applesEaten) {
            gameRoot.getChildren().remove(apple);
            apples.remove(apple);
            appleCount--;
            eatenApples++;
            applesLabel.setText("Apples: " + appleCount);
            if (eatenApples % 2 == 0) {
                score++;
                scoreLabel.setText("Score: " + score);
                if (!spikes.isEmpty()) {
                    int randomIndex = new Random().nextInt(spikes.size());
                    GameObject targetSpike = spikes.get(randomIndex);
                    gameRoot.getChildren().remove(targetSpike);
                    spikes.remove(targetSpike);
                    spikeCount--;
                    spikesLabel.setText("Spikes: " + spikeCount);
                }
            }
        }
        long currentTime=System.currentTimeMillis();//calculating the time.
        if(currentTime-lastSpawnTime>=3000){
            spawn();
            lastSpawnTime=currentTime;
        }
        if(spacePressed&&score>=5){
            GameObject targetSpike=null;
            double minDistance=Double.MAX_VALUE;//Firstly,we define the distance as max.If we found that the real distance is smaller than minDistance,we will assign minDistance to the distance.
            for(GameObject spike:spikes){
                double diffX = player.getLayoutX() - spike.getLayoutX();
                double diffY = player.getLayoutY() - spike.getLayoutY();
                double distance = Math.sqrt(diffX * diffX + diffY * diffY);
                if(distance<minDistance){
                    minDistance=distance;//assigning minimum distance to the distance.
                    targetSpike=spike;
                }
            }
            if(targetSpike!=null){
                gameRoot.getChildren().remove(targetSpike);
                spikes.remove(targetSpike);
                score -= 5;
                spikeCount--;
                scoreLabel.setText("Score: " + score);
                spikesLabel.setText("Spikes: " + spikeCount);
            }
            spacePressed=false;
        }
        


        double targetX = (VIEWPORT_WIDTH / 2.0) - player.getLayoutX();
        double minTranslateX = VIEWPORT_WIDTH - GAME_WIDTH;
        double maxTranslateX = 0;
        double finalCameraX = Math.max(minTranslateX, Math.min(maxTranslateX, targetX));


        gameRoot.setTranslateX(finalCameraX);



    }

    private class GameLoop extends AnimationTimer {
        @Override
        public void handle(long now) {
            update();
        }
    }
}
