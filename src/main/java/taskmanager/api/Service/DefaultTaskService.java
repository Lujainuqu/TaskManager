package taskmanager.api.Service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import taskmanager.api.Exception.InvalidTaskException;
import taskmanager.api.Exception.TaskNotFoundException;
import taskmanager.api.Model.Task;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages tasks in memory and provides basic operations.
 */
public class DefaultTaskService implements TaskService {

    private final List<Task> tasks = new ArrayList<>();

    /**
     * Adds a task to the list.
     * <p>
     * <b>Precondition:</b> Task is not null and has a valid ID.
     * </p>
     * <p>
     * <b>Postcondition:</b> Task is successfully added to the list.
     * </p>
     * 
     * @param task the task to be added
     * @return Mono that completes when the task is added
     * @throws InvalidTaskException if task is null or ID is missing
     */
    @Override
    public Mono<Void> addTask(Task task) {
        return Mono.fromRunnable(() -> {
            if (task == null) {
                throw new InvalidTaskException("Task cannot be null");
            }

            if (task.getId() == null || task.getId().isEmpty()) {
                throw new InvalidTaskException("Task ID is required");
            }

            synchronized (tasks) {
                tasks.add(task);
            }
        });
    }

    /**
     * Removes a task by its ID.
     * <p>
     * <b>Precondition:</b> taskId is valid.
     * </p>
     * <p>
     * <b>Postcondition:</b> Task is removed if it exists.
     * </p>
     * 
     * @param taskId the ID of the task to remove
     * @return Mono that completes when the task is removed
     * @throws TaskNotFoundException if task does not exist
     */
    @Override
    public Mono<Void> removeTask(String taskId) {
        return Mono.fromRunnable(() -> {
            synchronized (tasks) {
                boolean removed = tasks.removeIf(task -> task.getId().equals(taskId));

                if (!removed) {
                    throw new TaskNotFoundException(taskId);
                }
            }
        });
    }

    /**
     * Finds a task using its ID.
     * <p>
     * <b>Precondition:</b> taskId is valid.
     * </p>
     * <p>
     * <b>Postcondition:</b> Returns the matching task.
     * </p>
     * 
     * @param taskId the ID of the task
     * @return Mono containing the found task
     * @throws TaskNotFoundException if task is not found
     */
    @Override
    public Mono<Task> findTaskById(String taskId) {
        return Mono.fromCallable(() -> {
            synchronized (tasks) {
                for (Task task : tasks) {
                    if (task.getId().equals(taskId)) {
                        return task;
                    }
                }
            }

            throw new TaskNotFoundException(taskId);
        });
    }

    /**
     * Retrieves all tasks as a stream.
     * <p>
     * <b>Precondition:</b> None.
     * </p>
     * <p>
     * <b>Postcondition:</b> Returns all stored tasks.
     * </p>
     * 
     * @return Flux containing all tasks
     */
    @Override
    public Flux<Task> findAllTasks() {
        synchronized (tasks) {
            return Flux.fromIterable(new ArrayList<>(tasks));
        }
    }

    /**
     * Retrieves all tasks as a list.
     * <p>
     * <b>Precondition:</b> None.
     * </p>
     * <p>
     * <b>Postcondition:</b> Returns a list containing all tasks.
     * </p>
     * 
     * @return Mono containing a list of all tasks
     */
    @Override
    public Mono<List<Task>> findAllTasksAsList() {
        return Mono.fromCallable(() -> {
            synchronized (tasks) {
                return new ArrayList<>(tasks);
            }
        });
    }
}