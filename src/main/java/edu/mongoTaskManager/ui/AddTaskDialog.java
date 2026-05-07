package edu.mongoTaskManager.ui;

import edu.mongoTaskManager.models.Task;
import edu.mongoTaskManager.repository.MongoTaskRepository;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Arrays;

public class AddTaskDialog extends JDialog {
    private JTextField titleField;
    private JTextArea descriptionArea;
//    private JComboBox<Integer> priorityCombo;
    JFormattedTextField priorityNumericField;
    private JTextField tagsField;
    private MongoTaskRepository repository;
    private Runnable onTaskAdded;

    public AddTaskDialog(JFrame parent, MongoTaskRepository repository, Runnable onTaskAdded) {
        super(parent, "Добавление задачи", true);
        this.repository = repository;
        this.onTaskAdded = onTaskAdded;
        initUI();
    }

    private void initUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);



        //заголовок
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        titleField = new JTextField(20);
        add(titleField, gbc);
        //описание
        gbc.gridx=0;
        gbc.gridy=1;
        gbc.anchor = GridBagConstraints.EAST;
        add(new JLabel("Description"), gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        descriptionArea = new JTextArea(3, 20);
        add(descriptionArea, gbc);
        //приоритет
        gbc.gridx=0;
        gbc.gridy=2;
        gbc.anchor = GridBagConstraints.EAST;
        add(new JLabel("Priority"), gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
//        priorityCombo = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        priorityNumericField = new JFormattedTextField(NumberFormat.getIntegerInstance());
        priorityNumericField.setColumns(20);
        priorityNumericField.setValue(1);
        add(priorityNumericField, gbc);
        //теги
        gbc.gridx=0;
        gbc.gridy=3;
        gbc.anchor = GridBagConstraints.EAST;
        add(new JLabel("Tags"), gbc);
        gbc.gridx=1;
        gbc.anchor = GridBagConstraints.WEST;
        tagsField = new JTextField(20);
        add(tagsField, gbc);
        //кнопка сохранить
        gbc.gridx=0;
        gbc.gridy=4;
        gbc.gridwidth=3;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> saveTask());
        add(saveButton, gbc);



        pack();
        setLocationRelativeTo(getParent());
    }

    private void saveTask() {
        Task task = new Task();
        task.setTitle(titleField.getText());
        task.setDescription(descriptionArea.getText());
//        task.setPriority((Integer) priorityCombo.getSelectedItem());
        task.setPriority(Integer.parseInt(priorityNumericField.getText()));
        String tagsText = tagsField.getText();
        if (!tagsText.isEmpty()) {
            task.setTags(Arrays.asList(tagsText.split(",")));
        }
        task.setCompleted(false);
        task.setCreatedAt(LocalDate.now());

        new SwingWorker<Integer, Void>(){
            @Override
            protected void done() {
                try{
                    int result = get();
                    JOptionPane.showMessageDialog(AddTaskDialog.this, "Документов изменено: " + result);
                    if(result>0){
                        onTaskAdded.run();
                        dispose();
                    }
                } catch (Exception e){
                    JOptionPane.showMessageDialog(AddTaskDialog.this, "Error " + e.getLocalizedMessage());
                }
            }

            @Override
            protected Integer doInBackground() throws Exception {
                return repository.addTask(task);
            }
        }.execute();
    }


}
