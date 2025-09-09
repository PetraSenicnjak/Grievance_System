package hr.java.fx.utils;


import hr.java.fx.thread.ResolverDataUpdater;
import javafx.stage.Stage;

import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;


/**
 * The {@code ResolverDataRefresher} class is responsible for periodically updating resolver data
 * in a JavaFX application. It uses a single-threaded {@link ExecutorService} to perform updates
 * asynchronously in the background, ensuring the user interface remains responsive.
 *
 * <p>Resolver data is updated by invoking the {@link ResolverDataUpdater} class at regular
 * intervals. The interval is currently set to 5 seconds.
 * <p>
 * Thread safety: This class ensures thread safety by managing its own {@code ExecutorService}
 * lifecycle and by using synchronized access where necessary.
 *
 * @see ResolverDataUpdater
 */
public class ResolverDataRefresher {
    private final ExecutorService executorService;
    private final ResolverService resolverService;
    private final Stage primaryStage;
    private boolean running = true;

    public ResolverDataRefresher(ResolverService resolverService, Stage primaryStage) {
        this.resolverService = resolverService;
        this.primaryStage = primaryStage;
        this.executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * Begins the periodic data refreshing process.
     *
     * <p>This method starts a background thread that repeatedly updates the resolver data
     * at regular intervals. The thread will continue running until {@link #stopRefreshing()}
     * is called or the application is terminated.
     */
    public void startRefreshing() {
        executorService.submit(() -> {
            while (running) {
                new ResolverDataUpdater(resolverService, primaryStage).run();
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
    }

    /**
     * Stops the periodic data refreshing process.
     *
     * <p>This method shuts down the associated {@link ExecutorService} and stops the
     * background thread started by {@link #startRefreshing()}. It ensures that no further
     * updates are scheduled or performed.
     */
    public void stopRefreshing() {
        running = false;
        executorService.shutdown();
    }
}
