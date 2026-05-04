package taskmanager.api.GUI;

import taskmanager.api.Model.ScheduleRecommendation;
import taskmanager.api.Model.Task;
import taskmanager.api.Service.TaskManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Graphical user interface for the Smart Task Manager system.
 */
public class SmartTaskManagerFrame extends JFrame {

    private final TaskManager taskManager;

    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private final String LOCATION = "Jeddah";

    /**
     * Creates the main application window.
     * <p>
     * <b>Precondition:</b> taskManager is not null.
     * </p>
     * <p>
     * <b>Postcondition:</b> GUI components are created and displayed.
     * </p>
     * 
     * @param taskManager the task manager used to manage tasks
     */
    public SmartTaskManagerFrame(TaskManager taskManager) {
        this.taskManager = taskManager;

        setTitle("Smart Task Manager");
        setSize(950, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columns = {
                "ID", "Title", "Due Time", "Weather Sensitive", "Status", "Suggested Schedule"
        };

        tableModel = new DefaultTableModel(columns, 0);
        taskTable = new JTable(tableModel);

        JButton addButton = new JButton("Add Task");
        JButton editButton = new JButton("Edit Task");
        JButton weatherButton = new JButton("Update Weather");
        JButton searchButton = new JButton("Search Task");
        JButton removeButton = new JButton("Remove Task");

        searchField = new JTextField();

        JPanel bottomPanel = new JPanel(new GridLayout(1, 6, 8, 8));
        bottomPanel.add(addButton);
        bottomPanel.add(editButton);
        bottomPanel.add(weatherButton);
        bottomPanel.add(searchField);
        bottomPanel.add(searchButton);
        bottomPanel.add(removeButton);

        add(new JScrollPane(taskTable), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> showAddTaskDialog());
        editButton.addActionListener(e -> editTask());
        weatherButton.addActionListener(e -> updateWeatherForSelectedTask());
        searchButton.addActionListener(e -> searchTask());
        removeButton.addActionListener(e -> removeSelectedTask());

        refreshTable();
    }

    /**
     * Displays a dialog to add a new task.
     * <p>
     * <b>Precondition:</b> the main frame is opened.
     * </p>
     * <p>
     * <b>Postcondition:</b> a new task is added if the user enters valid data.
     * </p>
     */
    private void showAddTaskDialog() {
        JDialog dialog = new JDialog(this, "Add New Task", true);
        dialog.setSize(350, 230);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));

        JTextField titleField = new JTextField();

        JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));

        JSpinner timeSpinner = new JSpinner(new SpinnerDateModel());
        timeSpinner.setEditor(new JSpinner.DateEditor(timeSpinner, "HH:mm"));

        JCheckBox weatherBox = new JCheckBox("Weather Sensitive");

        JButton cancelButton = new JButton("Cancel");
        JButton okButton = new JButton("OK");

        dialog.add(new JLabel("Title:"));
        dialog.add(titleField);

        dialog.add(new JLabel("Select Due Date:"));
        dialog.add(dateSpinner);

        dialog.add(new JLabel("Time:"));
        dialog.add(timeSpinner);

        dialog.add(new JLabel(""));
        dialog.add(weatherBox);

        dialog.add(cancelButton);
        dialog.add(okButton);

        cancelButton.addActionListener(e -> dialog.dispose());

        okButton.addActionListener(e -> {
            String title = titleField.getText();

            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter task title");
                return;
            }

            Date selectedDate = (Date) dateSpinner.getValue();
            Date selectedTime = (Date) timeSpinner.getValue();

            LocalDateTime date = selectedDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            LocalDateTime time = selectedTime.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            LocalDateTime finalDateTime = LocalDateTime.of(
                    date.toLocalDate(),
                    time.toLocalTime());

            String id = "task-" + System.currentTimeMillis();

            Task task = new Task(
                    id,
                    title,
                    finalDateTime,
                    weatherBox.isSelected());

            taskManager.addTask(task);

            dialog.dispose();
            refreshTable();
        });

        dialog.setVisible(true);
    }

    /**
     * Opens a dialog to edit the selected task.
     * <p>
     * <b>Precondition:</b> a task is selected from the table.
     * </p>
     * <p>
     * <b>Postcondition:</b> selected task is updated if valid data is entered.
     * </p>
     */
    private void editTask() {
        int row = taskTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a task first");
            return;
        }

        String id = tableModel.getValueAt(row, 0).toString();
        Task oldTask = null;

        for (Task task : taskManager.getTasks()) {
            if (task.getId().equals(id)) {
                oldTask = task;
                break;
            }
        }

        if (oldTask == null) {
            JOptionPane.showMessageDialog(this, "Task not found");
            return;
        }

        JDialog dialog = new JDialog(this, "Edit Task", true);
        dialog.setSize(350, 230);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));

        JTextField titleField = new JTextField();
        titleField.setText(oldTask.getTitle());

        JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));

        JSpinner timeSpinner = new JSpinner(new SpinnerDateModel());
        timeSpinner.setEditor(new JSpinner.DateEditor(timeSpinner, "HH:mm"));

        Date oldDate = Date.from(oldTask.getDueDateTime()
                .atZone(ZoneId.systemDefault())
                .toInstant());

        dateSpinner.setValue(oldDate);
        timeSpinner.setValue(oldDate);

        JCheckBox weatherBox = new JCheckBox("Weather Sensitive");

        weatherBox.setSelected(oldTask.isWeatherSensitive());

        JButton cancelButton = new JButton("Cancel");
        JButton saveButton = new JButton("Save");

        dialog.add(new JLabel("Title:"));
        dialog.add(titleField);

        dialog.add(new JLabel("Select Due Date:"));
        dialog.add(dateSpinner);

        dialog.add(new JLabel("Time:"));
        dialog.add(timeSpinner);

        dialog.add(new JLabel(""));
        dialog.add(weatherBox);

        dialog.add(cancelButton);
        dialog.add(saveButton);

        cancelButton.addActionListener(e -> dialog.dispose());

        saveButton.addActionListener(e -> {
            String title = titleField.getText();

            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter task title");
                return;
            }

            Date selectedDate = (Date) dateSpinner.getValue();
            Date selectedTime = (Date) timeSpinner.getValue();

            LocalDateTime date = selectedDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            LocalDateTime time = selectedTime.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            LocalDateTime finalDateTime = LocalDateTime.of(
                    date.toLocalDate(),
                    time.toLocalTime());

            Task newTask = new Task(
                    id,
                    title,
                    finalDateTime,
                    weatherBox.isSelected());

            taskManager.editTask(id, newTask);

            dialog.dispose();
            refreshTable();

            JOptionPane.showMessageDialog(this, "Task saved");
        });

        dialog.setVisible(true);
    }

    /**
     * Refreshes the table with the current task list.
     * <p>
     * <b>Precondition:</b> table model is initialized.
     * </p>
     * <p>
     * <b>Postcondition:</b> table displays the latest tasks.
     * </p>
     */
    private void refreshTable() {
        tableModel.setRowCount(0);

        for (Task task : taskManager.getTasks()) {
            tableModel.addRow(new Object[] {
                    task.getId(),
                    task.getTitle(),
                    task.getDueDateTime(),
                    task.isWeatherSensitive(),
                    "Pending",
                    "-"
            });
        }
    }

    /**
     * Removes the selected task from the list.
     * <p>
     * <b>Precondition:</b> a task is selected from the table.
     * </p>
     * <p>
     * <b>Postcondition:</b> selected task is removed if it exists.
     * </p>
     */
    private void removeSelectedTask() {
        int row = taskTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a task first");
            return;
        }

        String id = tableModel.getValueAt(row, 0).toString();

        try {
            taskManager.removeTask(id);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Task removed");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Task not found");
        }
    }

    /**
     * Searches for tasks by ID or title.
     * <p>
     * <b>Precondition:</b> search field contains a keyword.
     * </p>
     * <p>
     * <b>Postcondition:</b> matching tasks are displayed in the table.
     * </p>
     */
    private void searchTask() {
        String keyword = searchField.getText().toLowerCase();

        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter task ID or title");
            return;
        }

        tableModel.setRowCount(0);

        boolean found = false;

        for (Task task : taskManager.getTasks()) {
            if (task.getId().toLowerCase().contains(keyword)
                    || task.getTitle().toLowerCase().contains(keyword)) {

                tableModel.addRow(new Object[] {
                        task.getId(),
                        task.getTitle(),
                        task.getDueDateTime(),
                        task.isWeatherSensitive(),
                        "Pending",
                        "-"
                });

                found = true;
            }
        }

        if (!found) {
            JOptionPane.showMessageDialog(this, "Task not found");
            refreshTable();
        }
    }

    /**
     * Updates the weather information for the selected task.
     * <p>
     * <b>Precondition:</b> a task is selected from the table.
     * </p>
     * <p>
     * <b>Postcondition:</b> weather information is updated for the selected task.
     * </p>
     */
    private void updateWeatherForSelectedTask() {
        int row = taskTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a task first");
            return;
        }

        String selectedId = tableModel.getValueAt(row, 0).toString();

        taskManager.getPlanner()
                .suggestScheduleForLocation(taskManager.getTasks(), LOCATION)
                .subscribe(list -> {

                    SwingUtilities.invokeLater(() -> {

                        for (ScheduleRecommendation r : list) {

                            if (r.task().getId().equals(selectedId)) {

                                String suggestion = r.recommendation();

                                tableModel.setValueAt(suggestion, row, 5);

                                if (suggestion.toLowerCase().contains("warning")) {
                                    tableModel.setValueAt("Warning", row, 4);
                                } else {
                                    tableModel.setValueAt("Good", row, 4);
                                }

                                JOptionPane.showMessageDialog(this,
                                        "Weather updated for " + LOCATION);
                                return;
                            }
                        }

                        JOptionPane.showMessageDialog(this, "Task not found");
                    });

                }, error -> {

                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, "Weather update failed");
                    });

                });
    }
}