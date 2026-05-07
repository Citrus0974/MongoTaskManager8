package edu.mongoTaskManager.ui;

import edu.mongoTaskManager.models.Task;
import edu.mongoTaskManager.repository.MongoTaskRepository;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private MongoTaskRepository repository;
    private TaskListPanel taskListPanel;
    private JTextField searchField;

    public MainFrame(MongoTaskRepository repository) {
        this.repository = repository;
        setTitle("Task Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);
        taskListPanel = new TaskListPanel(repository);
        add(taskListPanel, BorderLayout.CENTER);
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);
    }


    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel searchLabel = new JLabel("Search:");
        searchField = new JTextField(20);

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> taskListPanel.refreshWithSearch(searchField.getText()));

        JButton allButton = new JButton("Display All");
        allButton.addActionListener(e -> {
            taskListPanel.refreshAllTasks();
            searchField.setText("");
        });

        JButton addButton = new JButton("Add Task");
        addButton.addActionListener(e -> showAddTaskDialog());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(allButton);

        panel.add(searchPanel, BorderLayout.WEST);
        panel.add(addButton, BorderLayout.EAST);
        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton completeButton = new JButton("Check Completed");
        completeButton.addActionListener(e -> toggleCompleted());

        JButton priorityButton = new JButton("Change priority");
        priorityButton.addActionListener(e -> changePriority());

        JButton addTagButton = new JButton("Add Tag");
        addTagButton.addActionListener(e -> addTag());

        JButton removeTagButton = new JButton("Remove Tag");
        removeTagButton.addActionListener(e -> removeTag());

        JButton deleteButton = new JButton("Delete Task");
        deleteButton.addActionListener(e -> deleteTask());

        panel.add(completeButton);
        panel.add(priorityButton);
        panel.add(addTagButton);
        panel.add(removeTagButton);
        panel.add(deleteButton);
        return panel;
    }

    private void showAddTaskDialog() {
        new AddTaskDialog(this, repository, () -> taskListPanel.refreshAllTasks()).setVisible(true);
    }

    private void toggleCompleted() {
        Task task = taskListPanel.getSelectedTask();
        if (task == null) {
            JOptionPane.showMessageDialog(this, "Task not selected");
            return;
        }
        boolean newStatus = !task.isCompleted();
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                int res = repository.updateCompleted(task, newStatus);
                MainFrame.this.taskListPanel.refreshAllTasks();
                return res;
            }

            @Override
            protected void done() {
                try {
                    int result = get();
                    JOptionPane.showMessageDialog(MainFrame.this, "Документов изменено: " + result);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MainFrame.this, "Error " + e.getLocalizedMessage());
                }
            }
        }.execute();
    }

    private void changePriority() {
        Task task = taskListPanel.getSelectedTask();
        if (task == null) {
            JOptionPane.showMessageDialog(this, "Task not selected");
            return;
        }
        String input = JOptionPane.showInputDialog(this, "Enter new priority: ", task.getPriority());
        if (input != null) {
            try {
                int newPriority = Integer.parseInt(input);
                new SwingWorker<Integer, Void>() {
                    @Override
                    protected Integer doInBackground() throws Exception {
                        int res = repository.updatePriority(task, newPriority);
                        MainFrame.this.taskListPanel.refreshAllTasks();
                        return res;
                    }

                    @Override
                    protected void done() {
                        try {
                            int result = get();
                            JOptionPane.showMessageDialog(MainFrame.this, "Документов изменено: " + result);
                        } catch (Exception e) {
                            JOptionPane.showMessageDialog(MainFrame.this, "Error " + e.getLocalizedMessage());
                        }
                    }
                }.execute();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "invalid format");
            }
        }
    }

    private void addTag() {
        Task task = taskListPanel.getSelectedTask();
        if (task == null) {
            JOptionPane.showMessageDialog(this, "Task not selected");
            return;
        }

        String tag = JOptionPane.showInputDialog(this, "Enter new tag");
        if (tag != null && !tag.trim().isEmpty()) {
            new SwingWorker<Integer, Void>() {
                @Override
                protected Integer doInBackground() throws Exception {
                    int res = repository.addTag(task, tag);
                    MainFrame.this.taskListPanel.refreshAllTasks();
                    return res;
                }

                @Override
                protected void done() {
                    try {
                        int result = get();
                        JOptionPane.showMessageDialog(MainFrame.this, "Документов изменено: " + result);
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(MainFrame.this, "Error " + e.getLocalizedMessage());
                    }
                }
            }.execute();
        }
    }

    private void removeTag() {
        Task task = taskListPanel.getSelectedTask();
        if (task == null) {
            JOptionPane.showMessageDialog(this, "Task not selected");
            return;
        }

        String tag = JOptionPane.showInputDialog(this, "Enter old tag");
        if (tag != null && !tag.trim().isEmpty()) {
            new SwingWorker<Integer, Void>() {
                @Override
                protected Integer doInBackground() throws Exception {
                    int res = repository.deleteTag(task, tag);
                    MainFrame.this.taskListPanel.refreshAllTasks();
                    return res;
                }

                @Override
                protected void done() {
                    try {
                        int result = get();
                        JOptionPane.showMessageDialog(MainFrame.this, "Документов изменено: " + result);
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(MainFrame.this, "Error " + e.getLocalizedMessage());
                    }
                }
            }.execute();
        }
    }

    private void deleteTask(){
        Task task = taskListPanel.getSelectedTask();
        if (task == null) {
            JOptionPane.showMessageDialog(this, "Task not selected");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete " + task.getTitle() + " ?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new SwingWorker<Integer, Void>(){
                @Override
                protected Integer doInBackground() throws Exception {
                    int res = repository.deleteTask(task);
                    MainFrame.this.taskListPanel.refreshAllTasks();
                    return res;
                }

                @Override
                protected void done() {
                    try {
                        int result = get();
                        JOptionPane.showMessageDialog(MainFrame.this, "Deleted: " + result);
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(MainFrame.this, "Error " + e.getLocalizedMessage());
                    }
                }
            }.execute();
        }
    }
}
