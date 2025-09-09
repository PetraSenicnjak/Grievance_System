package hr.java.fx.thread;

import hr.java.fx.company.model.Resolver;
import hr.java.fx.utils.ResolverService;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.util.List;
import java.util.stream.Collectors;


/**
 * The {@code ResolverDataUpdater} class is responsible for updating resolver data in a JavaFX application.
 * It encapsulates the logic required to refresh and display resolver-related data.
 *
 * <p>This class works alongside {@link ResolverService} to fetch updated data and update
 * the stage of the application on the JavaFX Application Thread using {@link Platform#runLater(Runnable)}.
 * This ensures that UI-related updates are handled safely on the main thread.
 *
 */
public class ResolverDataUpdater implements Runnable {
    private final ResolverService resolverService;
    private final Stage primaryStage;

    /**
     * Constructs a new {@code ResolverDataUpdater} with the specified resolver service and JavaFX stage.
     *
     * @param resolverService the {@link ResolverService} responsible for providing resolver data
     * @param primaryStage the primary {@link Stage} used to update the JavaFX user interface
     */
    public ResolverDataUpdater(ResolverService resolverService, Stage primaryStage) {
        this.resolverService = resolverService;
        this.primaryStage = primaryStage;
    }

    /**
     * Performs the resolver data update.
     *
     * <p>This method fetches the latest data using the {@link ResolverService} and ensures
     * that any updates to the JavaFX user interface happen on the main thread via {@link Platform#runLater(Runnable)}.
     *
     * <p>If any exceptions are thrown during data retrieval or update, they should
     * be handled appropriately to ensure the application remains stable.
     */
    @Override
    public void run() {
        List<Resolver> resolvers = resolverService.getResolversWhoResolvedToday();

        Platform.runLater(() -> {
            if (resolvers.isEmpty()) {
                primaryStage.setTitle("No resolved grievances today.");
            } else {
                String resolvedBy = resolvers.stream()
                        .map(resolver -> resolver.getFirstName() + " " + resolver.getLastName())
                        .collect(Collectors.joining(", "));
                primaryStage.setTitle("Today resolved: " + resolvedBy);
            }
        });
    }
}