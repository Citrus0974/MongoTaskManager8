package edu.mongoTaskManager.services;

import edu.mongoTaskManager.repository.MongoTaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TaskService {
    MongoTaskRepository repository;

    @Autowired
    public TaskService(MongoTaskRepository repository) {
        this.repository = repository;
    }

}
