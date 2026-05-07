package edu.mongoTaskManager.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.DeleteOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import edu.mongoTaskManager.models.Task;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static edu.mongoTaskManager.models.Task.fromDocument;

@Repository
public class MongoTaskRepository{
    MongoCollection<Document> tasksDocumentCollection;

    @Autowired
    public MongoTaskRepository(MongoCollection<Document> tasksDocumentCollection) {
        this.tasksDocumentCollection = tasksDocumentCollection;
    }

    public List<Task> findAll() {
        List<Task> tasks = new ArrayList<>();
        for (Document doc : tasksDocumentCollection.find()) {
            tasks.add(fromDocument(doc));
        }
        return tasks;
    }

    public List<Task> findByCompleted(boolean isCompleted){
        List<Task> tasks = new ArrayList<>();
        for (Document doc : tasksDocumentCollection.find(Filters.eq("completed", isCompleted))) {
            tasks.add(fromDocument(doc));
        }
        return tasks;
    }

    public List<Task> findByPriority(int priority){
        List<Task> tasks = new ArrayList<>();
        for (Document doc : tasksDocumentCollection.find(Filters.eq("priority", priority))) {
            tasks.add(fromDocument(doc));
        }
        return tasks;
    }

    public List<Task> findByTitle(String title){
        List<Task> tasks = new ArrayList<>();
        for (Document doc : tasksDocumentCollection.find(Filters.regex("title", Pattern.quote(title)))) {
            tasks.add(fromDocument(doc));
        }
        return tasks;
    }

    public int addTask(Task task) {
        InsertOneResult result = tasksDocumentCollection.insertOne(task.toDocument());
        if (!result.wasAcknowledged()) return 0;
        task.setObjectId(result.getInsertedId().asObjectId().getValue());
        return 1;
    }

    public int updateCompleted(Task task, boolean isCompleted) {
                                                                //Filters.eq("_id", task.getObjectId()
        UpdateResult result = tasksDocumentCollection.updateOne(task.toDocument(), Updates.set("completed", isCompleted));
        if (!result.wasAcknowledged()) return 0;
        return (int) result.getModifiedCount();
    }

    public int updatePriority(Task task, int newPriority) {
        UpdateResult result = tasksDocumentCollection.updateOne(task.toDocument(), Updates.set("priority", newPriority));
        if (!result.wasAcknowledged()) return 0;
        return (int) result.getModifiedCount();
    }

    public int addTag(Task task, String tag) {
        UpdateResult result = tasksDocumentCollection.updateOne(task.toDocument(), Updates.addToSet("tags", tag));
        if (!result.wasAcknowledged()) return 0;
        return (int) result.getModifiedCount();
    }

    public int deleteTag(Task task, String tag) {
        UpdateResult result = tasksDocumentCollection.updateOne(task.toDocument(), Updates.pull("tags", tag));
        if (!result.wasAcknowledged()) return 0;
        return (int) result.getModifiedCount();
    }

    public int deleteTask(Task task) {
        DeleteResult result = tasksDocumentCollection.deleteOne(task.toDocument());
        if (!result.wasAcknowledged()) return 0;
        task.setObjectId(null);
        return (int) result.getDeletedCount();
    }
}
