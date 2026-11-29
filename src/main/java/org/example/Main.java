package org.example;

import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Main {

    public static void main(String[] args) {
        AppConfig config = new AppConfig();
        LinkService service = new LinkService(config);

        ScheduledExecutorService scheduler =
                Executors.newSingleThreadScheduledExecutor();

        try {
            scheduler.scheduleAtFixedRate(
                    service::removeExpiredLinks,
                    0,
                    config.getCleanupIntervalSeconds(),
                    TimeUnit.SECONDS
            );

            UserManager userManager = new UserManager();
            UUID userId = userManager.selectUser();

            ConsoleMenu menu = new ConsoleMenu(service, userId);
            menu.start();

        } finally {
            scheduler.shutdownNow();
        }
    }

}
