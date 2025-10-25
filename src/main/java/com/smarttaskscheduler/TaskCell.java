package com.smarttaskscheduler;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;

public class TaskCell extends ListCell<Task> {
    private HBox root = new HBox(8);
    private VBox textBox = new VBox(2);
    private Label lblTitle = new Label();
    private Label lblMeta = new Label();
    private CheckBox chkDone = new CheckBox();
    private Button btnEdit = new Button("Edit");
    private Button btnDelete = new Button("Delete");

    public TaskCell(java.util.function.Consumer<Task> onEdit, java.util.function.Consumer<Task> onDelete, java.util.function.Consumer<Task> onToggleComplete) {
        super();
        root.setPadding(new Insets(6));
        textBox.getChildren().addAll(lblTitle, lblMeta);
        HBox.setHgrow(textBox, Priority.ALWAYS);

        btnEdit.setMinWidth(60);
        btnDelete.setMinWidth(60);

        root.getChildren().addAll(chkDone, textBox, btnEdit, btnDelete);

        btnEdit.setOnAction(e -> {
            Task t = getItem();
            if (t != null) onEdit.accept(t);
        });

        btnDelete.setOnAction(e -> {
            Task t = getItem();
            if (t != null) onDelete.accept(t);
        });

        chkDone.setOnAction(e -> {
            Task t = getItem();
            if (t != null) {
                onToggleComplete.accept(t);
            }
        });
    }

    @Override
    protected void updateItem(Task item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setGraphic(null);
            setText(null);
        } else {
            lblTitle.setText(item.getTitle());
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            String dl = item.getDeadline() == null ? "No deadline" : item.getDeadline().format(fmt);
            lblMeta.setText(item.getPriority().toString() + " • " + dl);
            chkDone.setSelected(item.isCompleted());

            // style based on priority
            switch (item.getPriority()) {
                case CRITICAL -> lblTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: darkred;");
                case HIGH -> lblTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: darkorange;");
                default -> lblTitle.setStyle("-fx-font-weight: normal; -fx-text-fill: black;");
            }

            setGraphic(root);
        }
    }
}
