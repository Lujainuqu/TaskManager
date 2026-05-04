package taskmanager.api.Main;

import java.time.LocalDateTime;
import java.util.List;

import taskmanager.api.GUI.SmartTaskManagerFrame;
import taskmanager.api.Model.Task;
import taskmanager.api.Service.TaskManager;

public class MainApp {

        public static void main(String[] args) {
                // Build the TaskManager (students will implement DefaultTaskManager)
                TaskManager tm = TaskManager.builder()
                                .withWeatherApiKey("YOUR_API_KEY")
                                .withStoragePath("tasks.txt")
                                .build();

                // Wire this to the Swing UI
                SmartTaskManagerFrame frame = new SmartTaskManagerFrame(tm);
                javax.swing.SwingUtilities.invokeLater(() -> frame.setVisible(true));
        }
}