package com.smartcampus.api;

import java.io.IOException;
import java.net.URI;
import java.util.logging.LogManager;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;

public class Main {

    private static final String BASE_URI = "http://0.0.0.0:8080/api/v1/";

    public static HttpServer startServer() {
        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), new SmartCampusApplication());
    }

    public static void main(String[] args) throws IOException {
        try {
            LogManager.getLogManager().readConfiguration(
                    Main.class.getClassLoader().getResourceAsStream("logging.properties")
            );
        } catch (Exception ignored) {
            System.out.println("Using default logging configuration.");
        }

        HttpServer server = startServer();
        System.out.println("Smart Campus API is running.");
        System.out.println("Base URL: " + BASE_URI);
        System.out.println("Press ENTER to stop the server...");
        System.in.read();
        server.shutdownNow();
    }
}