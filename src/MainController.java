import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class MainController {

    @FXML private TextField title;
    @FXML private TextArea description;
    @FXML private DatePicker dueDate;
    @FXML private ComboBox<Priority> priority;
    @FXML private ListView<Task> taskList;

    private TaskManager taskManager;
    private final ObservableList<Task> tasksObs = FXCollections.observableArrayList();

    private static final String DATA_FILE = "tasks.json";
    private final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML
    private void initialize() {
        try {
            taskManager = new TaskManager(DATA_FILE);   // TaskManager rejestruje LocalDateTypeAdapter
            tasksObs.setAll(taskManager.getTasks());   // używamy publicznego gettera zamiast dostępu do pola
        } catch (IOException e) {
            showAlert("Błąd wczytywania", "Nie udało się załadować danych: " + e.getMessage());
            return;
        }

        taskList.setItems(tasksObs);
        priority.setItems(FXCollections.observableArrayList(Priority.values()));

        taskList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Task t, boolean empty) {
                super.updateItem(t, empty);
                if (empty || t == null) {
                    setText(null);
                    setStyle("");
                } else {
                    String due = t.getDueDate() != null ? DATE_FMT.format(t.getDueDate()) : "brak";
                    setText((t.isCompleted() ? "[✓] " : "[ ] ") + t.getTitle()
                            + " • " + t.getPriority() + " • " + due);
                    setStyle(t.isCompleted() ? "-fx-opacity: 0.6; -fx-strikethrough: true;" : "");
                }
            }
        });
    }

    @FXML
    private void addTask() {
        String t = title.getText().trim();
        if (t.isEmpty()) { showAlert("Błąd","Tytuł nie może być pusty."); return; }
        if (taskManager.exists(t)) { showAlert("Błąd","Zadanie już istnieje."); return; }

        Task task = new Task(t, description.getText().trim(), dueDate.getValue(),
                priority.getValue() == null ? Priority.MEDIUM : priority.getValue());

        taskManager.addTask(task);
        tasksObs.add(task);
        persist();
        title.clear(); description.clear(); dueDate.setValue(null); priority.setValue(null);
    }

    @FXML
    private void removeTask() {
        Task sel = taskList.getSelectionModel().getSelectedItem();
        if (sel == null) { showAlert("Uwaga","Wybierz zadanie."); return; }
        taskManager.removeTask(sel.getTitle());
        tasksObs.remove(sel);
        persist();
    }

    @FXML
    private void toggleCompleted() {
        Task sel = taskList.getSelectionModel().getSelectedItem();
        if (sel == null) { showAlert("Uwaga","Wybierz zadanie."); return; }
        taskManager.toggleCompleted(sel.getTitle());
        sel.setCompleted(!sel.isCompleted()); // Task używa property więc UI zareaguje
        taskList.refresh();
        persist();
    }

    @FXML
    private void showTasks() {
        taskManager.showTasks();
        taskList.refresh();
    }

    private void persist() {
        try { taskManager.save(DATA_FILE);
        } catch (RuntimeException e) { showAlert("Błąd zapisu", e.getMessage()); }
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
}
