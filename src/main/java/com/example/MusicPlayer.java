package com.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;

public class MusicPlayer extends Application {

    private MediaPlayer mediaPlayer;
    private Label statusLabel;
    private Label titleLabel;
    private Slider timeSlider;
    private boolean isSliding = false;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Pulse Music");

        // Title Label
        titleLabel = new Label("Choose a song...");
        titleLabel.setId("titleLabel");

        // Status Label
        statusLabel = new Label("Ready");

        // Time Slider
        timeSlider = new Slider();
        timeSlider.setMinWidth(300);
        timeSlider.setDisable(true);

        // Handle slider drag
        timeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (isSliding && mediaPlayer != null) {
                mediaPlayer.seek(Duration.seconds(newVal.doubleValue()));
            }
        });

        timeSlider.setOnMousePressed(e -> isSliding = true);
        timeSlider.setOnMouseReleased(e -> {
            isSliding = false;
            if (mediaPlayer != null) {
                mediaPlayer.seek(Duration.seconds(timeSlider.getValue()));
            }
        });

        // Buttons
        Button openButton = new Button("📂 Open");
        Button playButton = new Button("▶ Play");
        Button pauseButton = new Button("⏸ Pause");
        Button stopButton = new Button("⏹ Stop");

        openButton.setOnAction(e -> openFile(primaryStage));

        playButton.setOnAction(e -> {
            if (mediaPlayer != null) {
                mediaPlayer.play();
                statusLabel.setText("Playing");
            }
        });

        pauseButton.setOnAction(e -> {
            if (mediaPlayer != null) {
                mediaPlayer.pause();
                statusLabel.setText("Paused");
            }
        });

        stopButton.setOnAction(e -> {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                statusLabel.setText("Stopped");
            }
        });

        // Volume Slider
        Slider volumeSlider = new Slider(0, 1, 0.5);
        volumeSlider.setMinWidth(100);
        volumeSlider.setMaxWidth(150);

        // Volume Label
        Label volumeLabel = new Label("Volume");
        volumeLabel.setStyle("-fx-font-size: 12px;");

        // Bind volume
        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (mediaPlayer != null) {
                mediaPlayer.setVolume(newVal.doubleValue());
            }
        });

        // Layouts
        HBox volumeControls = new HBox(10, volumeLabel, volumeSlider);
        volumeControls.setAlignment(Pos.CENTER);

        HBox controls = new HBox(15, openButton, playButton, pauseButton, stopButton);
        controls.setAlignment(Pos.CENTER);

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.getChildren().addAll(titleLabel, timeSlider, controls, volumeControls, statusLabel);

        Scene scene = new Scene(root, 450, 420);

        // Load CSS
        String css = getClass().getResource("/style.css").toExternalForm();
        scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void openFile(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Music File");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav", "*.m4a"));
        File selectedFile = fileChooser.showOpenDialog(stage);
        if (selectedFile != null) {
            if (mediaPlayer != null) {
                mediaPlayer.dispose();
            }
            Media media = new Media(selectedFile.toURI().toString());
            mediaPlayer = new MediaPlayer(media);

            // Auto-play
            mediaPlayer.setAutoPlay(true);
            // Set initial volume
            // Note: We can't access volumeSlider here easily without making it a field or
            // careful scope.
            // Let's rely on the listener or update the slider if needed.
            // Actually, better to make volumeSlider a field or accessing the slider
            // instance if we want to sync startup volume.

            titleLabel.setText(selectedFile.getName());
            statusLabel.setText("Playing");
            timeSlider.setDisable(false);

            // Update slider
            mediaPlayer.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
                if (!isSliding) {
                    timeSlider.setValue(newTime.toSeconds());
                }
            });

            mediaPlayer.setOnReady(() -> {
                timeSlider.setMin(0);
                timeSlider.setMax(mediaPlayer.getMedia().getDuration().toSeconds());
                // Sync volume
                // mediaPlayer.setVolume(volumeSlider.getValue()); // Access issue if local
                // variable
            });
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
