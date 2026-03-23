package org.example.assignment_demo1.config;

import org.springframework.boot.web.server.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class StartupUrlPrinter implements ApplicationListener<WebServerInitializedEvent> {

    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        int port = event.getWebServer().getPort();
        System.out.println();
        System.out.println("Library Management System started");
        System.out.println("Local URL: http://localhost:" + port + "/");
        System.out.println("Login URL: http://localhost:" + port + "/login");
        System.out.println();
    }
}
