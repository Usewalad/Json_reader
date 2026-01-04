package example.com;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.builder.fluent.Configurations;
import org.apache.commons.configuration2.ex.ConfigurationException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) {

        String version = Main.class.getPackage().getImplementationVersion();
        if (version == null) {
            version = "1.0.0-SNAPSHOT"; // Fallback для локального запуска
        }

        System.out.println("===========================================");
        System.out.println("Aplikacja do zamowien, wersja: " + version);
        System.out.println("===========================================");


        ObjectMapper mapper = new ObjectMapper();
        Configurations configs = new Configurations();
        String ordersDirectoryPath = null;

        // Task 1: Try to get the path from an environment variable first
        String envPath = System.getenv("ORDER_DIRECTORY");

        if (envPath != null && !envPath.isEmpty()) {
            // Priority 1: Environment variable
            ordersDirectoryPath = envPath;
            System.out.println("Using path from environment variable: " + ordersDirectoryPath);
        } else {
            // Priority 2: Properties file (fallback)
            try {
                // Locate the properties file
                File configFile = new File("src/main/resources/appsettings.properties");
                if (configFile.exists()) {
                    Configuration config = configs.properties(configFile);
                    ordersDirectoryPath = config.getString("order.directory");
                    System.out.println("Using path from properties file: " + ordersDirectoryPath);
                }
            } catch (ConfigurationException e) {
                System.err.println("Error reading configuration file: " + e.getMessage());
            }
        }

        // Validate if we have any path to work with
        if (ordersDirectoryPath == null) {
            System.err.println("Order directory path is not defined (check environment variable or properties file)!");
            return;
        }

        Path dirPath = Paths.get(ordersDirectoryPath);
        System.out.println("Scanning directory: " + dirPath.toAbsolutePath());

        try {
            // Task 4 (List 1): Check if directory exists
            if (!Files.exists(dirPath)) {
                System.out.println("Directory does not exist: " + dirPath.toAbsolutePath());
                return;
            }

            // Task 4 & 5 (List 1): Process JSON files
            try (Stream<Path> paths = Files.list(dirPath)) {
                paths.filter(Files::isRegularFile)
                        .filter(p -> p.toString().endsWith(".json"))
                        .forEach(p -> {
                            try {
                                // Deserialize JSON to OrderList object
                                OrderList order = mapper.readValue(p.toFile(), OrderList.class);

                                // Generate and display unique Order ID
                                String generatedId = generateComplexId(order);

                                System.out.println("Order processed successfully!");
                                System.out.println("Order ID: " + generatedId);
                                System.out.println("-----------------------------------");

                            } catch (IOException e) {
                                System.err.println("Error processing file: " + p.getFileName());
                                e.printStackTrace();
                            }
                        });
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

<<<<<<< HEAD

    static String generateComplexId(OrderList order) {
=======
    /**
     * Generates a unique ID using customer and product data
     */
    public static String generateComplexId(OrderList order) {
>>>>>>> test/order-number-generation
        StringBuilder sb = new StringBuilder();

        // Use customer data
        if (order.getCustomer() != null) {
            order.getCustomer().forEach(c -> sb.append(c.getAllData()));
        }

        // Use product data
        if (order.getProducts() != null) {
            order.getProducts().forEach(p -> {
                sb.append(p.getCode()).append(p.getQuantity());
            });
        }

        // Generate hash using the collected data and current time
        return "ORD-" + Math.abs(Objects.hash(sb.toString(), System.nanoTime()));
    }
}