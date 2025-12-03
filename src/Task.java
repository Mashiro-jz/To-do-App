import javafx.beans.property.*;

import java.time.LocalDate;

public class Task {
    private final StringProperty title = new SimpleStringProperty(this, "title", "");
    private final StringProperty description = new SimpleStringProperty(this, "description", "");
    private final ObjectProperty<LocalDate> dueDate = new SimpleObjectProperty<>(this, "dueDate");
    private final BooleanProperty completed = new SimpleBooleanProperty(this, "completed", false);
    private final ObjectProperty<Priority> priority = new SimpleObjectProperty<>(this, "priority", Priority.MEDIUM);

    // Constructors
    public Task() { }

    public Task(String title, String description, LocalDate dueDate, Priority priority) {
        setTitle(title);
        setDescription(description);
        setDueDate(dueDate);
        setPriority(priority);
        setCompleted(false);
    }

    public Task(String title, String description, String dueDateIso, Priority priority) {
        this(title, description,
                dueDateIso == null || dueDateIso.isBlank() ? null : LocalDate.parse(dueDateIso),
                priority);
    }

    // — zwykłe gettery/settery (używane poza bindingiem)
    public String getTitle() { return title.get(); }
    public void setTitle(String value) { title.set(value); }

    public String getDescription() { return description.get(); }
    public void setDescription(String value) { description.set(value); }

    public LocalDate getDueDate() { return dueDate.get(); }
    public void setDueDate(LocalDate value) { dueDate.set(value); }

    public boolean isCompleted() { return completed.get(); }
    public void setCompleted(boolean value) { completed.set(value); }

    public Priority getPriority() { return priority.get(); }
    public void setPriority(Priority p) { priority.set(p); }

    // — property accessors (do bindingu w UI)
    public StringProperty titleProperty() { return title; }
    public StringProperty descriptionProperty() { return description; }
    public ObjectProperty<LocalDate> dueDateProperty() { return dueDate; }
    public BooleanProperty completedProperty() { return completed; }
    public ObjectProperty<Priority> priorityProperty() { return priority; }



    @Override
    public String toString() {
        return """
            TASK
            ------------------------------
            Title      : %s
            Description: %s
            Due date   : %s
            Completed  : %s
            ------------------------------
            """.formatted(
                getTitle(),
                getDescription(),
                getDueDate(),
                isCompleted() ? "Yes" : "No"
        );
    }
}

