package edu.mongoTaskManager.main;

import edu.mongoTaskManager.repository.MongoTaskRepository;
import edu.mongoTaskManager.ui.MainFrame;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("Mongo Task Manager (8)");
        ApplicationContext ctx = new AnnotationConfigApplicationContext("edu.mongoTaskManager");
        MongoTaskRepository repository = ctx.getBean(MongoTaskRepository.class);
        SwingUtilities.invokeLater(()-> {
            MainFrame frame = new MainFrame(repository);
            frame.setVisible(true);
        });
    }
}
