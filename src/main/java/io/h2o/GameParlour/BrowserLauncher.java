package io.h2o.GameParlour;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// import java.awt.*;
import java.io.IOException;
// import java.net.URI;

@Component
public class BrowserLauncher {

    @EventListener(ApplicationReadyEvent.class)
    public void openBrowser() throws InterruptedException, IOException {

        Thread.sleep(1500);
        Runtime.getRuntime().exec(new String[]{"cmd", "/c", "start", "msedge", "http://localhost:8080"});
//        Runtime.getRuntime().exec(new String[]{"cmd", "/c", "start", "chrome", "http://localhost:8080"});


//        String url = "http://localhost:8080";
//        try {
//            Desktop.getDesktop().browse(new URI(url)); // Cross-platform!
//        } catch (Exception e) {
//            System.err.println("Failed to open browser: " + e.getMessage());
//        }

    }
}
