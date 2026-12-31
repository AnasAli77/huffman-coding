import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Minimal JavaFX UI for compressing and decompressing files using Huffman coding.
 */
public class HuffmanUI extends Application {

    private TextField filePathField;
    private Spinner<Integer> groupSizeSpinner;
    private Button browseButton;
    private Button compressButton;
    private Button decompressButton;
    private ProgressIndicator progressIndicator;
    private TextArea statusArea;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Huffman Coding");

        Label fileLabel = new Label("File:");
        filePathField = new TextField();
        filePathField.setEditable(false);
        filePathField.setPromptText("Choose a file to compress or a .hc file to decompress...");
        HBox.setHgrow(filePathField, Priority.ALWAYS);

        browseButton = new Button("Browse...");
        browseButton.setOnAction(e -> chooseFile(stage));

        HBox fileRow = new HBox(8, fileLabel, filePathField, browseButton);
        fileRow.setAlignment(Pos.CENTER_LEFT);

        Label groupLabel = new Label("Byte Group Size (n):");
        groupSizeSpinner = new Spinner<>(1, 8, 1);
        groupSizeSpinner.setEditable(true);
        groupSizeSpinner.setPrefWidth(80);

        HBox optionsRow = new HBox(8, groupLabel, groupSizeSpinner);
        optionsRow.setAlignment(Pos.CENTER_LEFT);

        compressButton = new Button("Compress");
        compressButton.setOnAction(e -> runOperation(true));

        decompressButton = new Button("Decompress");
        decompressButton.setOnAction(e -> runOperation(false));

        progressIndicator = new ProgressIndicator();
        progressIndicator.setPrefSize(20, 20);
        progressIndicator.setVisible(false);

        HBox actionRow = new HBox(10, compressButton, decompressButton, progressIndicator);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        statusArea = new TextArea();
        statusArea.setEditable(false);
        statusArea.setWrapText(true);
        statusArea.setPrefRowCount(6);
        statusArea.setPromptText("Status and compression statistics will appear here.");
        VBox.setVgrow(statusArea, Priority.ALWAYS);

        VBox root = new VBox(12, fileRow, optionsRow, actionRow, statusArea);
        root.setPadding(new Insets(16));

        stage.setScene(new Scene(root, 520, 280));
        stage.show();
    }

    private void chooseFile(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select File");
        if (!filePathField.getText().isBlank()) {
            File current = new File(filePathField.getText()).getParentFile();
            if (current != null && current.isDirectory()) {
                chooser.setInitialDirectory(current);
            }
        }
        File selected = chooser.showOpenDialog(stage);
        if (selected != null) {
            filePathField.setText(selected.getAbsolutePath());
        }
    }

    private void runOperation(boolean compress) {
        String pathText = filePathField.getText().trim();
        if (pathText.isEmpty()) {
            statusArea.setText("Please select a file first.");
            return;
        }

        Path inPath = Paths.get(pathText);
        int n = groupSizeSpinner.getValue();

        setBusy(true);
        statusArea.setText(compress ? "Compressing..." : "Decompressing...");

        Task<String> task = new Task<>() {
            @Override
            protected String call() throws Exception {
                return compress ? Main.compress(inPath, n) : Main.decompress(inPath);
            }
        };

        task.setOnSucceeded(e -> {
            statusArea.setText(task.getValue());
            setBusy(false);
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            String message = (ex != null && ex.getMessage() != null) ? ex.getMessage() : String.valueOf(ex);
            statusArea.setText("Error: " + message);
            setBusy(false);
        });

        Thread worker = new Thread(task, "huffman-worker");
        worker.setDaemon(true);
        worker.start();
    }

    private void setBusy(boolean busy) {
        browseButton.setDisable(busy);
        compressButton.setDisable(busy);
        decompressButton.setDisable(busy);
        groupSizeSpinner.setDisable(busy);
        progressIndicator.setVisible(busy);
    }
}
