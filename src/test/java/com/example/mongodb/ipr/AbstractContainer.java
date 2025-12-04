package com.example.mongodb.ipr;

import lombok.extern.slf4j.Slf4j;
import org.testcontainers.containers.GenericContainer;

@Slf4j
public class AbstractContainer {

    static GenericContainer mongoDBContainer;

    static {
        mongoDBContainer = new GenericContainer<>("mongo:latest")
                .withCommand("mongod --replSet rs0 --bind_ip_all")
                .withEnv("MONGO_INITDB_DATABASE", "test")
                .withExposedPorts(27017);
        mongoDBContainer.start();


        try {
            mongoDBContainer.execInContainer(
                    "mongosh",
                    "--eval",
                    "rs.initiate({_id: 'rs0', members: [{_id: 0, host: 'localhost:27017'}]})"
            );
        } catch (Exception exception) {
            log.error("Failed to initiate replica set (MongoDB): {}",
                    exception.getMessage(), exception);
        }

        updateProperties();
    }

    private static void updateProperties() {
        System.setProperty("spring.data.mongodb.uri", getConnectionString());
    }

    public static String getConnectionString() {
        return String.format(
                "mongodb://%s:%d/test",
                mongoDBContainer.getHost(),
                mongoDBContainer.getMappedPort(27017)
        );
    }

}
