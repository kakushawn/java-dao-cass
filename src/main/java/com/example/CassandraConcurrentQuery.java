package com.example;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.PreparedStatement;
import com.datastax.oss.driver.api.core.cql.Statement;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class CassandraConcurrentQuery {

    // --- Cassandra Configuration ---
    private static final String CONTACT_POINT = "127.0.0.1";
    private static final String KEYSPACE = "test";
    private static final String TABLE = "test_table";

    // A class to represent the structure of the JSON keys
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class QueryKey {
        public String eqp_model;
        public String strtgy_name;
        public String job_id;
    }

    public static void main(String[] args) {
        System.out.println("Starting concurrent Cassandra query test...");

        if (args.length < 3) {
            System.err.println("Usage: java -jar <your-jar-name>.jar <max-in-flight-requests> <number-of-requests> <key-file-path>");
            return;
        }

        int maxInFlightRequests;
        try {
            maxInFlightRequests = Integer.parseInt(args[0]);
            if (maxInFlightRequests <= 0) {
                System.err.println("Error: Maximum in-flight requests must be a positive integer.");
                return;
            }
        } catch (NumberFormatException e) {
            System.err.println("Error: Invalid number format for max-in-flight-requests.");
            return;
        }
        int numberOfRequests;
        try {
            numberOfRequests = Integer.parseInt(args[1]);
            if (numberOfRequests <= 0) {
                System.err.println("Error: Number of requests must be a positive integer.");
                return;
            }
        } catch (NumberFormatException e) {
            System.err.println("Error: Invalid number format for number-of-requests.");
            return;
        }
        
        String keysFilePath = args[2];
        List<QueryKey> allKeys;
        try {
            System.out.println("Reading query keys from " + keysFilePath + "...");
            ObjectMapper mapper = new ObjectMapper();
            allKeys = mapper.readValue(new File(keysFilePath), new TypeReference<List<QueryKey>>() {});
            if (allKeys.isEmpty()) {
                System.err.println("Error: No keys found in the JSON file. Please run the data inserter first.");
                return;
            }
        } catch (Exception e) {
            System.err.println("Error reading or parsing keys file: " + e.getMessage());
            return;
        }


        // Use a CountDownLatch to wait for all queries to be submitted
        CountDownLatch latch = new CountDownLatch(numberOfRequests);
        
        // Use an AtomicInteger to safely count successful queries
        AtomicInteger successCount = new AtomicInteger(0);

        // A semaphore to limit the number of concurrent in-flight requests.
        Semaphore semaphore = new Semaphore(maxInFlightRequests);

        try (CqlSession session = CqlSession.builder()
                .addContactPoint(new InetSocketAddress(CONTACT_POINT, 9042))
                .withKeyspace(KEYSPACE)
                .build()) {

            System.out.println("Cassandra session established. Preparing statement...");
            
            // Prepare the statement once for performance
            PreparedStatement preparedStatement = session.prepare(
                "SELECT eqp_model FROM " + TABLE + " WHERE eqp_model = ? AND strtgy_name = ? AND job_id = ?"
            );

            System.out.println("Executing " + numberOfRequests + " concurrent queries with a max of " + maxInFlightRequests + " in-flight requests...");
            
            long startTime = System.currentTimeMillis();

            // Submit 10,000 asynchronous tasks
            for (int i = 0; i < numberOfRequests; i++) {
                semaphore.acquire(); // Acquire a permit to limit in-flight requests

                // Use a key from the pre-generated list.
                QueryKey key = allKeys.get(i % allKeys.size());
                
                // Bind the values to the prepared statement
                Statement<?> boundStatement = preparedStatement.bind(key.eqp_model, key.strtgy_name, key.job_id);

                // Execute the query asynchronously and process the result in a callback
                session.executeAsync(boundStatement)
                    .whenComplete((rs, e) -> {
                        try {
                            if (e == null) {
                                // Check if any rows were returned
                                if (rs.one() != null) {
                                    successCount.incrementAndGet();
                                }
                            } else {
                                System.err.println("Query failed: " + e.getMessage());
                            }
                        } finally {
                            semaphore.release(); // Release the permit, allowing the next query to start
                            latch.countDown();
                        }
                    });
            }

            // Wait for all tasks to complete or timeout
            latch.await(30, TimeUnit.SECONDS);

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            
            System.out.println("\nAll queries completed or timed out.");
            System.out.println("Total successful queries: " + successCount.get());
            System.out.printf("Total time taken: %.2f seconds%n", duration / 1000.0);

        } catch (Exception e) {
            System.err.println("Failed to connect to Cassandra or an unexpected error occurred: " + e.getMessage());
        }
    }
}
