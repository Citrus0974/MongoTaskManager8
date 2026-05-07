package edu.mongoTaskManager.models;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Task {
    ObjectId objectId;
    private String title;
    private String description;
    private Integer priority;
    private Boolean completed;
    private List<String> tags = new ArrayList<>();
    private LocalDate createdAt;

    public Task(ObjectId objectId, String title, String description, int priority, boolean completed, List<String> tags) {
        this.objectId= objectId;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.completed = completed;
        this.tags = tags;
        this.createdAt = LocalDate.now();
    }

    public ObjectId getObjectId() {
        return objectId;
    }

    public void setObjectId(ObjectId objectId) {
        this.objectId = objectId;
    }

    public Task() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Task{" +
                "title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", priority=" + priority +
                ", completed=" + completed +
                ", tags=" + tags +
                ", createdAt=" + createdAt +
                '}';
    }

    public Document toDocument(){
        Document taskDoc = new Document("title", title);
        taskDoc.append("description", description);
        taskDoc.append("priority", priority);
        taskDoc.append("completed", completed);
        taskDoc.append("tags", tags);
        taskDoc.append("createdAt", createdAt);
        return taskDoc;
    }

    public static Task fromDocument(Document doc){
        Task task = new Task();
        task.setObjectId(doc.get("_id", ObjectId.class));
        task.setTitle(doc.getString("title"));
        task.setDescription(doc.getString("description"));
        task.setPriority(doc.getInteger("priority"));
        task.setCompleted(doc.getBoolean("completed"));
        task.setTags(doc.getList("tags", String.class));
//        task.setCreatedAt(doc.get("createdAt", LocalDate.class));
        task.setCreatedAt(LocalDate.ofInstant(doc.get("createdAt", Date.class).toInstant(), ZoneId.systemDefault()));
        return task;
    }
}


