package taskmanager.api.Service;

/**
 * Builder class used to construct a TaskManager instance.
 */
public class DefaultTaskManagerBuilder implements TaskManager.TaskManagerBuilder {

    private String apiKey;
    private String storagePath;

    /**
     * Sets the weather API key.
     * <p>
     * <b>Precondition:</b> apiKey is not null.
     * </p>
     * <p>
     * <b>Postcondition:</b> API key is stored for building the TaskManager.
     * </p>
     * 
     * @param apiKey the API key used to fetch weather data
     * @return the builder instance for chaining
     */
    @Override
    public TaskManager.TaskManagerBuilder withWeatherApiKey(String apiKey) {
        this.apiKey = apiKey;
        return this;
    }

    /**
     * Sets the storage path.
     * <p>
     * <b>Precondition:</b> path is valid.
     * </p>
     * <p>
     * <b>Postcondition:</b> Storage path is stored for building the TaskManager.
     * </p>
     * 
     * @param path the file path used for storage
     * @return the builder instance for chaining
     */
    @Override
    public TaskManager.TaskManagerBuilder withStoragePath(String path) {
        this.storagePath = path;
        return this;
    }

    /**
     * Builds the TaskManager instance.
     * <p>
     * <b>Precondition:</b> Required fields (apiKey, storagePath) are set.
     * </p>
     * <p>
     * <b>Postcondition:</b> A new TaskManager instance is created.
     * </p>
     * 
     * @return a new TaskManager object
     */
    @Override
    public TaskManager build() {
        return new DefaultTaskManager(apiKey, storagePath);
    }
}