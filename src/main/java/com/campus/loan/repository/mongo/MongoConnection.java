package com.campus.loan.repository.mongo;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

/**
 * Opens the MongoDB connection from configuration kept OUT of Git:
 * environment variable MONGODB_URI (required) and MONGODB_DATABASE (optional).
 */
public final class MongoConnection implements AutoCloseable {
    public static final String DEFAULT_DATABASE = "campus_equipment_loans";

    private final MongoClient client;
    private final MongoDatabase database;

    private MongoConnection(MongoClient client, MongoDatabase database) {
        this.client = client;
        this.database = database;
    }

    public static MongoConnection fromEnvironment() {
        String dbName = System.getenv("MONGODB_DATABASE");
        return fromEnvironment(dbName == null || dbName.isBlank() ? DEFAULT_DATABASE : dbName);
    }

    /** Same as {@link #fromEnvironment()} but with an explicit database name (used by integration tests). */
    public static MongoConnection fromEnvironment(String dbName) {
        String uri = System.getenv("MONGODB_URI");
        if (uri == null || uri.isBlank()) {
            throw new IllegalStateException(
                    "MONGODB_URI is not set. See README.md (MongoDB configuration) or run with --memory.");
        }
        MongoClient client = MongoClients.create(uri);
        return new MongoConnection(client, client.getDatabase(dbName));
    }

    public MongoDatabase getDatabase() { return database; }

    @Override public void close() { client.close(); }
}
