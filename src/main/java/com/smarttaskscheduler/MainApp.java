package com.smarttaskscheduler;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public class MainApp extends Application {
    private TaskManager manager = new TaskManager();
    private ReminderManager reminderManager = new ReminderManager();
    private ObservableList<Task> displayed = FXCollections.observableArrayList();
    private ListView<Task> listView = new ListView<>(displayed);
    private File currentFile = new File("tasks.json");

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Smart Task Scheduler");

        // Top: controls
        Button btnAdd = new Button("Add Task");
        ComboBox<String> filterCombo = new ComboBox<>();
        filterCombo.getItems().addAll("All", "Today", "High Priority");
        filterCombo.setValue("All");

        Button btnSave = new Button("Save");
        Button btnLoad = new Button("Load...");
        HBox top = new HBox(8, btnAdd, new Label("Filter:"), filterCombo, btnSave, btnLoad);
        top.setPadding(new Insets(8));

        // center list
        listView.setCellFactory(lv -> new TaskCell(
                this::showEditDialog,
                this::deleteTask,
                this::toggleComplete
        ));

        // bottom: quick actions
        Button btnExport = new Button("Export JSON...");
        HBox bottom = new HBox(8, btnExport);
        bottom.setPadding(new Insets(8));

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(listView);
        root.setBottom(bottom);

        Scene scene = new Scene(root, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();

        // handlers
        btnAdd.setOnAction(e -> showAddDialog());
        filterCombo.setOnAction(e -> applyFilter(filterCombo.getValue()));
        btnSave.setOnAction(e -> {
            try {
                Persistence.save(currentFile, manager.getAllTasksSorted());
                showAlert(Alert.AlertType.INFORMATION, "Saved", "Tasks saved to " + currentFile.getAbsolutePath());
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to save: " + ex.getMessage());
            }
        });
        btnLoad.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Open tasks JSON");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON files", "*.json"));
            File f = chooser.showOpenDialog(primaryStage);
            if (f != null) {
                try {
                    List<Task> loaded = Persistence.load(f);
                    manager.setAll(loaded);
                    currentFile = f;
                    applyFilter(filterCombo.getValue());
                    scheduleAllReminders();
                    showAlert(Alert.AlertType.INFORMATION, "Loaded", "Loaded " + loaded.size() + " tasks.");
                } catch (Exception ex) {
                    ex.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Load error", ex.getMessage());
                }
            }
        });

        btnExport.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Save tasks");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON files", "*.json"));
            File f = chooser.showSaveDialog(primaryStage);
            if (f != null) {
                try {
                    Persistence.save(f, manager.getAllTasksSorted());
                    showAlert(Alert.AlertType.INFORMATION, "Exported", "Exported tasks to " + f.getAbsolutePath());
                } catch (Exception ex) {
                    ex.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Error", ex.getMessage());
                }
            }
        });

        // initial load if exists
        if (currentFile.exists()) {
            try {
                List<Task> loaded = Persistence.load(currentFile);
                manager.setAll(loaded);
            } catch (Exception ex) { /* ignore */ }
        }
        applyFilter("All");
        scheduleAllReminders();
    }

    private void applyFilter(String filter) {
        displayed.clear();
        switch (filter) {
            case "Today" -> displayed.addAll(manager.getTodayTasks());
            case "High Priority" -> displayed.addAll(manager.getHighPriorityTasks());
            default -> displayed.addAll(manager.getAllTasksSorted());
        }
    }

    private void showAddDialog() {
        Dialog<Task> dialog = taskDialog(null);
        Optional<Task> res = dialog.showAndWait();
        res.ifPresent(t -> {
            manager.addTask(t);
            applyFilter("All");
            scheduleReminder(t);
        });
    }

    private void showEditDialog(Task t) {
        Dialog<Task> dialog = taskDialog(t);
        Optional<Task> res = dialog.showAndWait();
        res.ifPresent(updated -> {
            manager.updateTask(updated);
            applyFilter("All");
            scheduleReminder(updated);
        });
    }

    private Dialog<Task> taskDialog(Task existing) {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Task" : "Edit Task");
        ButtonType okBtn = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okBtn, ButtonType.CANCEL);

        TextField txtTitle = new TextField();
        TextArea txtDetails = new TextArea();
        ComboBox<TaskPriority> cmbPriority = new ComboBox<>();
        cmbPriority.getItems().addAll(TaskPriority.values());
        cmbPriority.setValue(TaskPriority.MEDIUM);
        DatePicker dp = new DatePicker();
        Spinner<Integer> hour = new Spinner<>(0, 23, 9);
        Spinner<Integer> minute = new Spinner<>(0, 59, 0);
        CheckBox chkNoDeadline = new CheckBox("No deadline");

        if (existing != null) {
            txtTitle.setText(existing.getTitle());
            txtDetails.setText(existing.getDetails());
            cmbPriority.setValue(existing.getPriority());
            if (existing.getDeadline() != null) {
                dp.setValue(existing.getDeadline().toLocalDate());
                hour.getValueFactory().setValue(existing.getDeadline().getHour());
                minute.getValueFactory().setValue(existing.getDeadline().getMinute());
            } else {
                chkNoDeadline.setSelected(true);
            }
        }

        GridPane gp = new GridPane();
        gp.setVgap(6);
        gp.setHgap(6);
        gp.setPadding(new Insets(8));
        gp.add(new Label("Title:"), 0, 0);
        gp.add(txtTitle, 1, 0);
        gp.add(new Label("Details:"), 0, 1);
        gp.add(txtDetails, 1, 1);
        gp.add(new Label("Priority:"), 0, 2);
        gp.add(cmbPriority, 1, 2);
        gp.add(new Label("Deadline date:"), 0, 3);
        HBox hdl = new HBox(6, dp, new Label("HH:"), hour, new Label("MM:"), minute, chkNoDeadline);
        gp.add(hdl, 1, 3);

        dialog.getDialogPane().setContent(gp);

        dialog.setResultConverter(bt -> {
            if (bt == okBtn) {
                String title = txtTitle.getText().trim();
                if (title.isEmpty()) {
                    showAlert(Alert.AlertType.WARNING, "Validation", "Title cannot be empty");
                    return null;
                }
                String details = txtDetails.getText();
                TaskPriority p = cmbPriority.getValue();
                LocalDateTime dl = null;
                if (!chkNoDeadline.isSelected() && dp.getValue() != null) {
                    LocalDate date = dp.getValue();
                    dl = LocalDateTime.of(date, LocalTime.of(hour.getValue(), minute.getValue()));
                }
                Task t = existing == null ? new Task(title, details, p, dl) : existing;
                t.setTitle(title);
                t.setDetails(details);
                t.setPriority(p);
                t.setDeadline(dl);
                return t;
            }
            return null;
        });

        return dialog;
    }

    private void deleteTask(Task t) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Delete this task?", ButtonType.YES, ButtonType.NO);
        a.setHeaderText(t.getTitle());
        a.showAndWait().ifPresent(b -> {
            if (b == ButtonType.YES) {
                manager.removeTask(t.getId());
                reminderManager.cancelReminder(t.getId());
                applyFilter("All");
            }
        });
    }

    private void toggleComplete(Task t) {
        t.setCompleted(!t.isCompleted());
        manager.updateTask(t);
        applyFilter("All");
    }

    private void scheduleReminder(Task t) {
        reminderManager.cancelReminder(t.getId());
        if (t.getDeadline() == null) return;
        reminderManager.scheduleReminder(t, () -> {
            Platform.runLater(() -> {
                Alert a = new Alert(Alert.AlertType.INFORMATION);
                a.setTitle("Reminder");
                a.setHeaderText("Task due: " + t.getTitle());
                a.setContentText("Deadline: " + t.getDeadline().toString());
                a.show();
            });
        });
    }

    private void scheduleAllReminders() {
        for (Task t : manager.getAllTasksSorted()) {
            scheduleReminder(t);
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }

    @Override
    public void stop() {
        // optionally persist on exit
        try {
            Persistence.save(currentFile, manager.getAllTasksSorted());
        } catch (Exception ignored) {}
        reminderManager.stopAll();
        Platform.exit();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
