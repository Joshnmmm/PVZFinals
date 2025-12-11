package application;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.ArrayList;

public class Adventure {

	private static final double[] LANE_Y = { 110, 220, 320, 420, 520 }; // tweak to match lawn

	// Plants list
	private static ArrayList<Plant> plants = new ArrayList<>();

	// Align zombie feet to lane
	public static double getLaneY(int lane, Zombie zombie) {
		double offset = zombie.getImageView().getBoundsInParent().getHeight() / 2;
		return LANE_Y[lane] - offset;
	}

	public static AnchorPane getScreen() {

		final AnchorPane root = new AnchorPane();

		// Background
		BackgroundImage bg = new BackgroundImage(
				new javafx.scene.image.Image(Adventure.class.getResource("/Assets/Main Battleground.png").toExternalForm()),
				BackgroundRepeat.NO_REPEAT,
				BackgroundRepeat.NO_REPEAT,
				BackgroundPosition.CENTER,
				new BackgroundSize(100, 100, true, true, true, true));
		root.setBackground(new Background(bg));

		// Exit button
		Button exitButton = new Button("EXIT");
		Font font = Font.font("Courier New", FontWeight.BOLD, 18);
		exitButton.setFont(font);
		exitButton.setPrefWidth(90);
		exitButton.setPrefHeight(50);
		exitButton.setLayoutX(880);
		exitButton.setLayoutY(20);
		exitButton.setOnAction(e -> {
			WavPlayer.stop();
			Platform.exit();
		});
		root.getChildren().add(exitButton);

		// Play background music
		WavPlayer.play("src/Assets/LawnMusic.wav", true);

		// ----- Zombie Spawning -----
		Timeline spawnTimeline = new Timeline(new KeyFrame(Duration.seconds(2), e -> {

			int lane = (int) (Math.random() * LANE_Y.length);

			Zombie zombie;
			if (Math.random() < 0.3) {
				zombie = new ConeZombie();
			} else {
				zombie = new Zombie("/Assets/normalzombie.gif");
			}

			zombie.setX(1000);
			zombie.setY(getLaneY(lane, zombie));
			root.getChildren().add(zombie.getImageView());

			Timeline moveTimeline = new Timeline(new KeyFrame(Duration.millis(50), ev -> {
				zombie.setX(zombie.getX() - 2);
				if (zombie.getX() <= 0) {
					root.getChildren().remove(zombie.getImageView());
				}
			}));
			moveTimeline.setCycleCount(Timeline.INDEFINITE);
			moveTimeline.play();

		}));
		spawnTimeline.setCycleCount(Timeline.INDEFINITE);
		spawnTimeline.play();

		// ----- Grid Overlay -----
		int rows = 5;
		int cols = 9;
		double gridWidth = 780;
		double gridHeight = 500;
		double cellWidth = gridWidth / cols;
		double cellHeight = gridHeight / rows;

		double xOffset = 120;
		double yOffset = 80;

		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < cols; c++) {
				Rectangle rect = new Rectangle(xOffset + c * cellWidth, yOffset + r * cellHeight, cellWidth, cellHeight);
				rect.setFill(Color.TRANSPARENT);
				rect.setStroke(Color.RED);
				rect.setStrokeWidth(2);
				root.getChildren().add(rect);
			}
		}

		// ----- Plant Placement -----
		root.setOnMouseClicked((MouseEvent e) -> {
			double mouseX = e.getX();
			double mouseY = e.getY();

			int col = (int) ((mouseX - xOffset) / cellWidth);
			int lane = (int) ((mouseY - yOffset) / cellHeight);

			if (col < 0 || col >= cols || lane < 0 || lane >= rows)
				return; // out of bounds

			double plantX = xOffset + col * cellWidth;
			double plantY = yOffset + lane * cellHeight;

			Peashooter p = new Peashooter(plantX, plantY);
			plants.add(p);
			root.getChildren().add(p.getImageView());
		});

		// ----- Pea Shooting -----
		Timeline peaTimeline = new Timeline(new KeyFrame(Duration.millis(50), e -> {
			ArrayList<Pea> spawnedPeas = new ArrayList<>();
			for (Plant plant : plants) {
				if (plant instanceof Peashooter) {
					Pea pea = ((Peashooter) plant).shoot();
					root.getChildren().add(pea.getNode());
					spawnedPeas.add(pea);

					Timeline moveTimeline = new Timeline(new KeyFrame(Duration.millis(50), ev -> {
						pea.move();
						if (pea.getNode().getLayoutX() > 1000) { // right edge
							root.getChildren().remove(pea.getNode());
						}
					}));
					moveTimeline.setCycleCount(Timeline.INDEFINITE);
					moveTimeline.play();
				}
			}
		}));
		peaTimeline.setCycleCount(Timeline.INDEFINITE);
		peaTimeline.play();

		return root;
	}
}
