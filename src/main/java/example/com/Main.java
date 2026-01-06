package example.com;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.builder.fluent.Configurations;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.stream.Stream;

public class Main {

    private static final Logger logger = LogManager.getLogger(Main.class);


    public static void main(String[] args) {

        String version = Main.class.getPackage().getImplementationVersion();
        if (version == null) {
            version = "1.0.0-SNAPSHOT"; // Fallback для локального запуска
        }

        logger.info("=".repeat(20));
        logger.info("Aplikacja do zamowien, wersja: " + version);
        logger.info("=".repeat(20));


        ObjectMapper mapper = new ObjectMapper();
        Configurations configs = new Configurations();
        String ordersDirectoryPath = null;

        // Task 1: Try to get the path from an environment variable first
        String envPath = System.getenv("ORDER_DIRECTORY");

        if (envPath != null && !envPath.isEmpty()) {
            // Priority 1: Environment variable
            ordersDirectoryPath = envPath;
            logger.info("Using path from environment variable: " + ordersDirectoryPath);
        } else {
            // Priority 2: Properties file (fallback)
            try {
                // Locate the properties file
                File configFile = new File("src/main/resources/appsettings.properties");
                if (configFile.exists()) {
                    Configuration config = configs.properties(configFile);
                    ordersDirectoryPath = config.getString("order.directory");
                    logger.info("Using path from properties file: " + ordersDirectoryPath);
                }
            } catch (ConfigurationException e) {
                logger.error("Error reading configuration file: " + e.getMessage());
            }
        }

        // Validate if we have any path to work with
        if (ordersDirectoryPath == null) {
            logger.info("Order directory path is not defined (check environment variable or properties file)!");
            return;
        }

        Path dirPath = Paths.get(ordersDirectoryPath);
        logger.info("Scanning directory: " + dirPath.toAbsolutePath());

        try {
            // Task 4 (List 1): Check if directory exists
            if (!Files.exists(dirPath)) {
                logger.warn("Directory does not exist: " + dirPath.toAbsolutePath());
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

                                logger.info("Order processed successfully!");
                                logger.info("Order ID: " + generatedId);
                                order.getCustomer().forEach(c -> logger.info("Klient: {}", c.getAllData()));

                                order.getProducts().forEach(m -> {
                                    double randomPrice = Math.random() * 100; // Losowa cena
                                    logger.info("Produkt: {}, Ilość: {}, Cena: {} zł", m.getCode(), m.getQuantity(), String.format("%.2f", randomPrice));
                                });
                                logger.info("-".repeat(20));

                            } catch (IOException e) {
                                logger.error("Error processing file: " + p.getFileName());
                                e.printStackTrace();
                            }
                        });
            }
        } catch (IOException e) {
            logger.error("Błąd: ", e);
        }

    }



    public static String generateComplexId(OrderList order) {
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