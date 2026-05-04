package taskmanager.api.Service;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import taskmanager.api.Exception.InvalidTaskException;
import taskmanager.api.Exception.TaskNotFoundException;
import taskmanager.api.Exception.WeatherAPIException;
import taskmanager.api.Model.Task;
import taskmanager.api.Model.WeatherForecast;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads tasks from a file.
 * <p>
 * <b>Precondition:</b> storagePath is valid.
 * </p>
 * <p>
 * <b>Postcondition:</b> tasks are loaded into memory if file exists.
 * </p>
 * 
 * @throws RuntimeException if loading fails
 */
public class DefaultTaskManager implements TaskManager {

    private final List<Task> tasks = new ArrayList<>();
    private final Map<String, WeatherForecast> weatherCache = new HashMap<>();

    private final String apiKey;
    private final String storagePath;
    private final SchedulePlanner planner;

    /**
     * Creates a DefaultTaskManager object.
     * <p>
     * <b>Precondition:</b> apiKey is provided.
     * </p>
     * <p>
     * <b>Postcondition:</b> Task manager and schedule planner are initialized.
     * </p>
     * 
     * @param apiKey      the weather API key
     * @param storagePath the path used for storage
     */
    public DefaultTaskManager(String apiKey, String storagePath) {
        this.apiKey = apiKey;
        this.storagePath = storagePath;
        this.planner = new SimpleSchedulePlanner(this);
        loadTasks();
    }

    /**
     * Adds a new task.
     *
     * <p>
     * <b>Precondition:</b> task is not null and task ID is not empty.
     * </p>
     * <p>
     * <b>Postcondition:</b> task is added to the task list.
     * </p>
     *
     * @param task the task to be added
     * @throws InvalidTaskException if task is null or task ID is missing
     */
    @Override
    public synchronized void addTask(Task task) {
        if (task == null) {
            throw new InvalidTaskException("Task cannot be null");
        }

        if (task.getId() == null || task.getId().isEmpty()) {
            throw new InvalidTaskException("Task ID is required");
        }

        tasks.add(task);
        saveTasks();
    }

    /**
     * Edits an existing task.
     *
     * <p>
     * <b>Precondition:</b> taskId is not null and newTask is valid.
     * </p>
     * <p>
     * <b>Postcondition:</b> existing task is replaced with the new task.
     * </p>
     *
     * @param taskId  the ID of the task to edit
     * @param newTask the updated task information
     * @throws TaskNotFoundException if task is not found
     */
    @Override
    public synchronized void editTask(String taskId, Task newTask) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId().equals(taskId)) {
                tasks.set(i, newTask);
                saveTasks();
                return;
            }
        }

        throw new TaskNotFoundException(taskId);
    }

    /**
     * Removes a task by ID.
     *
     * <p>
     * <b>Precondition:</b> taskId is not null.
     * </p>
     * <p>
     * <b>Postcondition:</b> task is removed from the task list.
     * </p>
     *
     * @param taskId the ID of the task to remove
     * @throws TaskNotFoundException if task is not found
     */
    @Override
    public synchronized void removeTask(String taskId) {
        boolean removed = tasks.removeIf(task -> task.getId().equals(taskId));

        if (!removed) {
            throw new TaskNotFoundException(taskId);
        }
        saveTasks();
    }

    /**
     * Saves all tasks to a file.
     * <p>
     * <b>Precondition:</b> storagePath is valid.
     * </p>
     * <p>
     * <b>Postcondition:</b> all tasks are written to the file.
     * </p>
     * 
     * @throws RuntimeException if saving fails
     */
    private void saveTasks() {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(storagePath)) {
            for (Task t : tasks) {
                writer.println(
                        t.getId() + "," +
                                t.getTitle() + "," +
                                t.getDueDateTime() + "," +
                                t.isWeatherSensitive());
            }
        } catch (Exception e) {
            System.out.println("Error saving tasks");
        }
    }

    /**
     * Saves all tasks to a file.
     * <p>
     * <b>Precondition:</b> storagePath is valid.
     * </p>
     * <p>
     * <b>Postcondition:</b> all tasks are written to the file.
     * </p>
     * 
     * @throws RuntimeException if saving fails
     */
    private void loadTasks() {
        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(storagePath))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                Task task = new Task(
                        parts[0],
                        parts[1],
                        LocalDateTime.parse(parts[2]),
                        Boolean.parseBoolean(parts[3]));

                tasks.add(task);
            }
        } catch (Exception e) {
            System.out.println("No previous tasks found");
        }
    }

    /**
     * Retrieves all tasks.
     *
     * <p>
     * <b>Precondition:</b> none.
     * </p>
     * <p>
     * <b>Postcondition:</b> returns a copy of the task list.
     * </p>
     *
     * @return a list containing all tasks
     */
    @Override
    public synchronized List<Task> getTasks() {
        return new ArrayList<>(tasks);
    }

    /**
     * Fetches weather data for a location using the current time.
     *
     * <p>
     * <b>Precondition:</b> location is not null or empty.
     * </p>
     * <p>
     * <b>Postcondition:</b> weather forecast is returned for the location.
     * </p>
     *
     * @param location the city or location name
     * @return Mono containing the weather forecast
     * @throws WeatherAPIException if weather data cannot be fetched
     */
    @Override
    public Mono<WeatherForecast> fetchWeather(String location) {
        return fetchWeather(location, LocalDateTime.now());
    }

    /**
     * Fetches weather data for a location and task time.
     *
     * <p>
     * <b>Precondition:</b> location is not null and taskTime is not null.
     * </p>
     * <p>
     * <b>Postcondition:</b> closest weather forecast is returned and stored in
     * cache.
     * </p>
     *
     * @param location the city or location name
     * @param taskTime the task date and time
     * @return Mono containing the closest weather forecast
     * @throws WeatherAPIException if weather data cannot be fetched or processed
     */
    @Override
    public Mono<WeatherForecast> fetchWeather(String location, LocalDateTime taskTime) {

        String cacheKey = location + "-" + taskTime.toLocalDate() + "-" + taskTime.getHour();

        synchronized (weatherCache) {
            if (weatherCache.containsKey(cacheKey)) {
                return Mono.just(weatherCache.get(cacheKey));
            }
        }

        return Mono.fromCallable(() -> {

            try {
                String url = "https://api.openweathermap.org/data/2.5/forecast?q="
                        + location
                        + "&appid=" + apiKey
                        + "&units=metric";

                java.net.URL website = new java.net.URL(url);

                java.io.BufferedReader reader = new java.io.BufferedReader(
                        new java.io.InputStreamReader(website.openStream()));

                String response = "";
                String line;

                while ((line = reader.readLine()) != null) {
                    response += line;
                }

                reader.close();

                String[] parts = response.split("\"dt_txt\":\"");

                double closestTemp = 0.0;
                String closestCondition = "Unknown";
                long closestDifference = Long.MAX_VALUE;

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                for (int i = 1; i < parts.length; i++) {

                    String dateText = parts[i].split("\"")[0];
                    LocalDateTime forecastTime = LocalDateTime.parse(dateText, formatter);

                    long difference = Math.abs(Duration.between(taskTime, forecastTime).toMinutes());

                    if (difference < closestDifference) {

                        String beforeDate = parts[i - 1];

                        String tempText = beforeDate
                                .substring(beforeDate.lastIndexOf("\"temp\":") + 7)
                                .split(",")[0];

                        closestTemp = Double.parseDouble(tempText);

                        closestCondition = beforeDate
                                .substring(beforeDate.lastIndexOf("\"description\":\"") + 15)
                                .split("\"")[0];

                        closestDifference = difference;
                    }
                }

                WeatherForecast forecast = new WeatherForecast(
                        location,
                        taskTime,
                        closestTemp,
                        closestCondition,
                        0.0);

                synchronized (weatherCache) {
                    weatherCache.put(cacheKey, forecast);
                }

                return forecast;

            } catch (Exception e) {
                throw new WeatherAPIException("Weather API failed", e);
            }

        }).subscribeOn(Schedulers.boundedElastic());
    }

    /**
     * Retrieves the schedule planner.
     *
     * <p>
     * <b>Precondition:</b> planner is initialized.
     * </p>
     * <p>
     * <b>Postcondition:</b> returns the schedule planner object.
     * </p>
     *
     * @return the schedule planner
     */
    @Override
    public SchedulePlanner getPlanner() {
        return planner;
    }
}