package com.smartcampus.api;

import javax.ws.rs.ApplicationPath;

import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

@ApplicationPath("/api/v1")
public class SmartCampusApplication extends ResourceConfig {

    public SmartCampusApplication() {
        packages("com.smartcampus.api.resource");
        packages("com.smartcampus.api.mapper");
        packages("com.smartcampus.api.filter");
        register(JacksonFeature.class);
    }
}