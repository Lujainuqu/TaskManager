package taskmanager.api.Service;

import reactor.core.publisher.Mono;
import taskmanager.api.Model.Task;
import taskmanager.api.Model.WeatherForecast;

import java.time.LocalDateTime;
import java.util.List;

public interface TaskManager {

    void addTask(Task task);

    void editTask(String taskId, Task newTask);

    void removeTask(String taskId);

    List<Task> getTasks();

    Mono<WeatherForecast> fetchWeather(String location);

    Mono<WeatherForecast> fetchWeather(String location, LocalDateTime taskTime);

    SchedulePlanner getPlanner();

    static TaskManagerBuilder builder() {
        return new DefaultTaskManagerBuilder();
    }

    interface TaskManagerBuilder {
        TaskManagerBuilder withWeatherApiKey(String apiKey);

        TaskManagerBuilder withStoragePath(String path);

        TaskManager build();
    }
}