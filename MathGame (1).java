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
    private final Random random = new Random();
    private int correct, incorrect, streak, best, expected, limit;
    private long deadline;
    private boolean active;
    private Timeline timer;
    private final Label clock = new Label("2:00"), question = new Label("Choose a difficulty"), feedback = new Label("Ready when you are."), stats = new Label();
    private final TextField answer = new TextField();
    private final ProgressBar progress = new ProgressBar(1);
    private final Button submit = new Button("Submit answer"), restart = new Button("Restart"), easy = new Button("Easy"), medium = new Button("Medium"), hard = new Button("Hard");
    private final String base = "-fx-font-family: 'Segoe UI'; -fx-font-size: 14px;";
    private final String buttonStyle = "-fx-background-color: #334155; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 12 20; -fx-cursor: hand; -fx-font-weight: bold;";
    private final String accent = buttonStyle + "-fx-background-color: #7c3aed;";

    @Override public void start(Stage stage) {
        Label eyebrow = label("BRAIN TRAINING  /  120 SECOND CHALLENGE", 12, "#a78bfa");
        Label title = label("Math Sprint", 36, "#f8fafc");
        Label subtitle = label("Think fast. Build your streak.", 15, "#94a3b8");
        clock.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
        progress.setMaxWidth(Double.MAX_VALUE);
        progress.setStyle("-fx-accent: #a78bfa;");
        for (Button b : new Button[]{easy, medium, hard, restart}) b.setStyle(buttonStyle);
        submit.setStyle(accent);
        easy.setOnAction(e -> begin(10)); medium.setOnAction(e -> begin(50)); hard.setOnAction(e -> begin(100));
        restart.setOnAction(e -> { if (limit > 0) begin(limit); });
        HBox levels = new HBox(10, easy, medium, hard); levels.setAlignment(Pos.CENTER);
        question.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: white;");
        question.setWrapText(true); question.setAlignment(Pos.CENTER);
        answer.setPromptText("Enter your answer"); answer.setMaxWidth(300);
        answer.setStyle("-fx-background-color: #0f172a; -fx-text-fill: white; -fx-prompt-text-fill: #94a3b8; -fx-background-radius: 10; -fx-border-color: #475569; -fx-border-radius: 10; -fx-padding: 12; -fx-font-size: 18px;");
        answer.setOnAction(e -> check()); submit.setOnAction(e -> check());
        feedback.setWrapText(true); feedback.setAlignment(Pos.CENTER); feedback.setMinHeight(45); feedback.setStyle("-fx-text-fill: #cbd5e1;");
        stats.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 14px;"); stats.setWrapText(true); stats.setAlignment(Pos.CENTER);
        VBox panel = new VBox(14, question, answer, submit, feedback); panel.setAlignment(Pos.CENTER); panel.setPadding(new Insets(24));
        panel.setStyle("-fx-background-color: #1e293b; -fx-background-radius: 18;");
        VBox root = new VBox(13, eyebrow, title, subtitle, clock, progress, label("SELECT DIFFICULTY", 12, "#94a3b8"), levels, panel, stats, restart);
        root.setAlignment(Pos.CENTER); root.setPadding(new Insets(26)); root.setStyle(base + "-fx-background-color: #0f172a;");
        timer = new Timeline(new KeyFrame(Duration.millis(100), e -> tick())); timer.setCycleCount(Timeline.INDEFINITE);
        setPlaying(false); restart.setDisable(true); updateStats();
        stage.setTitle("Math Sprint"); stage.setScene(new Scene(root, 560, 650)); stage.setMinWidth(500); stage.setMinHeight(650); stage.setOnHidden(e -> timer.stop()); stage.show();
    }
    private Label label(String text, int size, String color) {
        Label l = new Label(text); l.setStyle("-fx-font-size: " + size + "px; -fx-text-fill: " + color + "; -fx-font-weight: bold;"); return l;
    }
    private void begin(int difficulty) {
        timer.stop(); limit = difficulty; correct = incorrect = streak = best = 0;
        easy.setStyle(limit == 10 ? accent : buttonStyle); medium.setStyle(limit == 50 ? accent : buttonStyle); hard.setStyle(limit == 100 ? accent : buttonStyle);
        deadline = System.nanoTime() + 120_000_000_000L;
        setPlaying(true); restart.setDisable(false); answer.clear(); message("Go!", "#a78bfa"); updateStats(); nextQuestion(); tick(); timer.playFromStart(); answer.requestFocus();
    }
    private void setPlaying(boolean playing) {
        active = playing; answer.setDisable(!playing); submit.setDisable(!playing);
        easy.setDisable(playing); medium.setDisable(playing); hard.setDisable(playing);
    }
    private void nextQuestion() {
        int a = random.nextInt(limit) + 1, b = random.nextInt(limit) + 1;
        switch (random.nextInt(3)) {
            case 0: expected = a + b; question.setText(a + " + " + b + " = ?"); break;
            case 1: expected = a - b; question.setText(a + " − " + b + " = ?"); break;
            default: expected = a * b; question.setText(a + " × " + b + " = ?");
        }
    }
    private void check() {
        if (!active) return;
        tick(); if (!active) return;
        int value;
        try { value = Integer.parseInt(answer.getText().trim()); }
        catch (NumberFormatException ex) { message("Enter a valid whole number.", "#fbbf24"); answer.requestFocus(); return; }
        if (value == expected) { correct++; streak++; best = Math.max(best, streak); message("Correct! Keep it going.", "#4ade80"); }
        else { incorrect++; streak = 0; message("Not quite. The answer was " + expected + ".", "#fb7185"); }
        updateStats(); answer.clear(); nextQuestion(); answer.requestFocus();
    }
    private void tick() {
        if (!active) return;
        long remaining = Math.max(0, deadline - System.nanoTime());
        int seconds = (int)((remaining + 999_999_999L) / 1_000_000_000L);
        clock.setText(String.format("%d:%02d", seconds / 60, seconds % 60)); progress.setProgress(remaining / 120_000_000_000.0);
        if (remaining == 0) { timer.stop(); setPlaying(false); question.setText("Time's up!"); message("Final score: " + correct + " correct  |  Best streak: " + best + "\nChoose a difficulty or restart to play again.", "#a78bfa"); }
    }
    private void message(String text, String color) { feedback.setText(text); feedback.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;"); }
    private void updateStats() {
        int total = correct + incorrect; double accuracy = total == 0 ? 0 : 100.0 * correct / total;
        stats.setText(String.format("Correct: %d    Incorrect: %d    Accuracy: %.0f%%    Streak: %d", correct, incorrect, accuracy, streak));
    }
    public static void main(String[] args) { launch(args); }
}
