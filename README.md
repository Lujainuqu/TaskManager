# Smart Task Manager

## Overview

Smart Task Manager is a Java application that allows users to manage tasks through a graphical interface.
Users can add, search, edit, and remove tasks easily using the GUI.
The system also integrates with a weather API to display weather-based recommendations for tasks, especially those marked as weather-sensitive.

---

## How to Run the App

1. Open the project in your IDE.
2. Navigate to:

   ```
   taskmanager.api.Main.MainApp
   ```
3. Run the `MainApp` class.
4. The GUI window will open.

---

## Where to Put the API Key

The API key is set in the `MainApp` class using the builder pattern:

```java
TaskManager tm = TaskManager.builder()
    .withWeatherApiKey("YOUR_API_KEY")
    .build();
```

Replace `"YOUR_API_KEY"` with your API key

---

## Example Usage of TaskManager

```java
TaskManager tm = TaskManager.builder()
    .withWeatherApiKey("your_api_key")
    .build();

// Create a task
Task task = new Task(
    "task-1",
    "Studing indoor",
    LocalDateTime.now().plusHours(3),
    true
);

// Add task
tm.addTask(task);

// Get tasks
List<Task> tasks = tm.getTasks();

// Remove task
tm.removeTask("task-1");
```

---

## Notes

* The application runs using **Jeddah** as the default location for weather data.
* Tasks can be marked as weather-sensitive.
* Weather recommendations are shown directly in the GUI.
* Users can add, edit, search, and remove tasks through the interface.
