package edu.mongoTaskManager.ui;

import edu.mongoTaskManager.models.Task;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class TaskTableModel extends AbstractTableModel {

    private List<Task> tasks = new ArrayList<>();
    private final String[] columns = {"ID", "Title", "Description", "Priority", "Is Completed", "Tags", "Created At"};

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return tasks.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Task task = tasks.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> task.getObjectId().toHexString();
            case 1 -> task.getTitle();
            case 2 -> task.getDescription();
            case 3 -> task.getPriority();
            case 4 -> task.isCompleted() ? "+" : "-";
            case 5 -> String.join(", ", task.getTags());
            case 6 -> task.getCreatedAt().toString();
            default -> null;
        };
    }

    public Task getTaskAt(int selectedRow) {
        return tasks.get(selectedRow);
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }
}
