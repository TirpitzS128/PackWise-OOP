package com.packwise.web;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

/**
 * Application entry point. For now it only serves the placeholder page in /public;
 * the JSON API and the composition root are added once the domain is ready.
 */
public class Main {
    public static final int PORT = 8080;

    public static void main(String[] args) {
        Javalin app = Javalin.create(config -> config.staticFiles.add("/public", Location.CLASSPATH));
        app.start(PORT);
        System.out.println("PackWise is running! Open http://localhost:" + PORT + " in your browser.");
    }
}
