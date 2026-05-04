package taskmanager.api.Service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import taskmanager.api.Model.ScheduleRecommendation;
import taskmanager.api.Model.Task;
import taskmanager.api.Model.WeatherForecast;

import java.util.ArrayList;
import java.util.List;

public class SimpleSchedulePlanner implements SchedulePlanner {

    private final TaskManager taskManager;

    public SimpleSchedulePlanner(TaskManager taskManager) {
        this.taskManager = taskManager;
    }

    @Override
    public Mono<List<ScheduleRecommendation>> suggestSchedule(List<Task> tasks, WeatherForecast forecast) {

        return Mono.fromCallable(() -> {

            List<ScheduleRecommendation> list = new ArrayList<>();

            for (Task task : tasks) {
                list.add(makeRecommendation(task, forecast));
            }

            return list;
        });
    }

    @Override
    public Mono<List<ScheduleRecommendation>> suggestScheduleForLocation(List<Task> tasks, String location) {

        return Flux.fromIterable(tasks)
                .flatMap(task -> taskManager.fetchWeather(location, task.getDueDateTime())
                        .map(forecast -> makeRecommendation(task, forecast)))
                .collectList();
    }

    private ScheduleRecommendation makeRecommendation(Task task, WeatherForecast forecast) {

        String message = "Do it! Everything looks good.";

        if (task.isWeatherSensitive()) {

            if (forecast.getTemperatureCelsius() >= 30) {
                message = "It's gonna be HOT! Better to stay at home.";
            }

            if (forecast.getPrecipitationProbability() > 0.5) {
                message = "It may RAIN! Could affect this outdoor task.";
            }
        }

        return new ScheduleRecommendation(task, message);
    }
}