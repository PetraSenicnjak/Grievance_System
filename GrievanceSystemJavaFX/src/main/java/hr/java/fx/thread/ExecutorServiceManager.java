package hr.java.fx.thread;

import java.util.concurrent.*;

/**
 * A singleton class for managing an instance of {@link ExecutorService}, enabling
 * task execution in background threads.
 * <p>
 * This class follows the Singleton design pattern to ensure only one instance
 * of the thread manager exists in the application.
 */
public class ExecutorServiceManager {

    private final ExecutorService executorService;

    /**
     * Private constructor that initializes the {@link ExecutorService} instance
     * using {@link Executors#newCachedThreadPool()}, which provides a thread pool
     * with dynamically growing and shrinking threads.
     */
    private ExecutorServiceManager() {
        this.executorService = Executors.newCachedThreadPool();
    }

    /**
     * A static inner class for implementing the Lazy Loading Singleton design
     * pattern. The JVM ensures thread safety during initialization.
     */
    private static class Holder {
        private static final ExecutorServiceManager INSTANCE = new ExecutorServiceManager();
    }

    /**
     * Retrieves the single instance of the {@link ExecutorServiceManager} class.
     *
     * @return The instance of {@link ExecutorServiceManager}.
     */
    public static ExecutorServiceManager getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * Retrieves the instance of the {@link ExecutorService} used for task execution.
     *
     * @return The {@link ExecutorService} instance.
     */
    public ExecutorService getExecutorService() {
        return executorService;
    }

    /**
     * Submits a task for execution in the Executor Service and returns its future result.
     *
     * @param task The task to execute, implementing the {@link Callable} interface.
     * @param <T> The generic type of the result returned by the task.
     * @return A {@link Future} representing the result of the asynchronous task.
     */
    public <T> Future<T> submitTask(Callable<T> task) {
        return executorService.submit(task);
    }

    /**
     * Shuts down the Executor Service. All ongoing tasks will complete, but
     * no new tasks will be accepted for execution.
     */
    public void shutdown() {
        executorService.shutdown();
    }
}
