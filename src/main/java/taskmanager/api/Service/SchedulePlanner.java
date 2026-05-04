package taskmanager.api.Service;

import reactor.core.publisher.Mono;
import taskmanager.api.Model.ScheduleRecommendation;
import taskmanager.api.Model.Task;
import taskmanager.api.Model.WeatherForecast;

import java.util.List;

public interface SchedulePlanner {

        Mono<List<ScheduleRecommendation>> suggestSchedule(
                        List<Task> tasks,
                        WeatherForecast forecast);

        Mono<List<ScheduleRecommendation>> suggestScheduleForLocation(
                        List<Task> tasks,
                        String location);
}