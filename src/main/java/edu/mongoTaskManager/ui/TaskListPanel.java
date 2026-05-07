package edu.mongoTaskManager.ui;

import edu.mongoTaskManager.models.Task;
import edu.mongoTaskManager.repository.MongoTaskRepository;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TaskListPanel extends JPanel {
    private JTable taskTable;
    private TaskTableModel tableModel;
    private MongoTaskRepository repository;
    private List<Task> currentTasks = new ArrayList<>();

    public TaskListPanel(MongoTaskRepository repository) {
        this.repository = repository;
        setLayout(new BorderLayout(10, 10));

        tableModel = new TaskTableModel();
        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(taskTable), BorderLayout.CENTER);
        refreshAllTasks();
    }

    public void refreshAllTasks() {
        new SwingWorker<List<Task>, Void>() {
            @Override
            protected List<Task> doInBackground() {
                return repository.findAll();
            }

            @Override
            protected void done() {
                try {
                    currentTasks = get();
                    tableModel.setTasks(currentTasks);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    public void refreshWithSearch(String search){
        new SwingWorker<List<Task>, Void>() {
            @Override
            protected List<Task> doInBackground() throws Exception {
                return parseSearchAndFindTasks(search);
            }

            @Override
            protected void done() {
                try {
                    currentTasks = get();
                    tableModel.setTasks(currentTasks);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    private List<Task> parseSearchAndFindTasks(String search){
        if(search==null || search.trim().isEmpty()){
            repository.findAll();
        }
        if(search.equalsIgnoreCase("true")){
            return repository.findByCompleted(true);
        }
        if(search.equalsIgnoreCase("false")){
            return repository.findByCompleted(false);
        }

        try{
            int priority = Integer.parseInt(search);
            return repository.findByPriority(priority);
        } catch (NumberFormatException e){
            return repository.findByTitle(search);
        }
    }

    public Task getSelectedTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow >= 0) {
            return tableModel.getTaskAt(selectedRow);
        }
        return null;
    }
    
}
