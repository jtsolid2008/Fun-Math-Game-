import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.Random;
public class MathGame extends Application {
    int correctCount = 0;
    int incorrectCount = 0;
    int timeRemaining = 120; // 2 minutes
    Random random = new Random();
    Timeline timer;
    public static void main(String[] args) {
        launch(args);
    }
    @Override
    public void start(Stage primaryStage) {
        // Main layout
        VBox mainLayout = new VBox(10);
        mainLayout.setPadding(new Insets(15));
        mainLayout.setAlignment(Pos.CENTER);
        // Title and Timer
        Label titleLabel = new Label("Math Game");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label timerLabel = new Label("Time Remaining: 2:00");
        // Question and Answer
        Label questionLabel = new Label("Choose a category to start.");
        TextField answerField = new TextField();
        answerField.setPromptText("Enter your answer here");
        answerField.setDisable(true);
        // Feedback
        Label feedbackLabel = new Label();
        // Category Buttons
        Label categoryLabel = new Label("Choose a category:");
        Button easyButton = new Button("Easy");
        Button mediumButton = new Button("Medium");
        Button hardButton = new Button("Hard");
        HBox categoryBox = new HBox(10, easyButton, mediumButton, hardButton);
        categoryBox.setAlignment(Pos.CENTER);
        // Submit Button
        Button submitButton = new Button("Submit");
        submitButton.setDisable(true);
        // Add components to layout
        mainLayout.getChildren().addAll(titleLabel, timerLabel, categoryLabel, categoryBox,
        questionLabel, answerField, submitButton, feedbackLabel);
        // Event Handlers
        easyButton.setOnAction(e -> startCategory("Easy", questionLabel, answerField,
        submitButton, timerLabel));
        mediumButton.setOnAction(e -> startCategory("Medium", questionLabel, answerField,
        submitButton, timerLabel));
        hardButton.setOnAction(e -> startCategory("Hard", questionLabel, answerField,
        submitButton, timerLabel));
        submitButton.setOnAction(e -> {
            String userAnswer = answerField.getText().trim();
            if (userAnswer.matches("\\d+")) { // Check if input is a number
                checkAnswer(Integer.parseInt(userAnswer), questionLabel, feedbackLabel);
                answerField.clear();
            } else {
                feedbackLabel.setText("Please enter a valid number.");
            }
        });
        // Set up the stage
        Scene scene = new Scene(mainLayout, 400, 300);
        primaryStage.setTitle("Math Game");
        primaryStage.setScene(scene);
        primaryStage.show();
        // Timer Setup
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            timeRemaining--;
            int minutes = timeRemaining / 60;
            int seconds = timeRemaining % 60;
            timerLabel.setText(String.format("Time Remaining: %d:%02d", minutes, seconds));
            if (timeRemaining <= 0) {
                timer.stop();
                feedbackLabel.setText("Time's up! Correct: " + correctCount + ", Incorrect: " +
                incorrectCount);
                answerField.setDisable(true);
                submitButton.setDisable(true);
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
    }
    public void startCategory(String category, Label questionLabel, TextField answerField, Button
    submitButton, Label timerLabel) {
        questionLabel.setText(generateQuestion(category));
        answerField.setDisable(false);
        submitButton.setDisable(false);
        timeRemaining = 120; // Reset timer
        timer.stop(); // Restart timer
        timer.play();
    }
    public String generateQuestion(String category) {
        int num1, num2;
        switch (category) {
            case "Easy":
            num1 = random.nextInt(10) + 1;
            num2 = random.nextInt(10) + 1;
            break;
            case "Medium":
            num1 = random.nextInt(50) + 1;
            num2 = random.nextInt(50) + 1;
            break;
            case "Hard":
            num1 = random.nextInt(100) + 1;
            num2 = random.nextInt(100) + 1;
            break;
            default:
            return "Invalid category!";
        }
        int operation = random.nextInt(3); // 0: +, 1: -, 2: x
        switch (operation) {
            case 0: return "What is " + num1 + " + " + num2 + "?";
            case 1: return "What is " + num1 + " - " + num2 + "?";
            case 2: return "What is " + num1 + " x " + num2 + "?";
            default: return "Invalid operation!";
        }
    }
    public void checkAnswer(int userAnswer, Label questionLabel, Label feedbackLabel) {
        String question = questionLabel.getText();
        int correctAnswer = calculateAnswer(question);
        if (userAnswer == correctAnswer) {
            correctCount++;
            feedbackLabel.setText("Correct!");
        } else {
            incorrectCount++;
            feedbackLabel.setText("Incorrect. The correct answer was " + correctAnswer);
        }
    }
    public int calculateAnswer(String question) {
        String[] parts = question.split(" ");
        int num1 = Integer.parseInt(parts[2]);
        int num2 = Integer.parseInt(parts[4]);
        switch (parts[3]) {
            case "+": return num1 + num2;
            case "-": return num1 - num2;
            case "x": return num1 * num2;
            default: return 0;
        }
    }
}
