package example.com;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.*;
import jakarta.mail.internet.*;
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
import java.util.Properties;
import java.util.stream.Stream;

public class Main {

    private static final Logger logger = LogManager.getLogger(Main.class);


    public static void main(String[] args) throws MessagingException {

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

            final String finalOrdersPath = ordersDirectoryPath;
            try (Stream<Path> paths = Files.list(dirPath)) {
                // Jedna zmienna wystarczy do użycia w lambdzie
                String currentPath = ordersDirectoryPath;

                paths.filter(Files::isRegularFile)
                        .filter(p -> p.toString().endsWith(".json"))
                        .forEach(p -> {
                            try {
                                OrderList order = mapper.readValue(p.toFile(), OrderList.class);
                                String generatedId = generateComplexId(order);

                                // Zadanie 3.1: Logowanie szczegółów
                                order.getCustomer().forEach(c -> logger.info("Klient: {}", c.getAllData()));
                                order.getProducts().forEach(prod -> {
                                    double randomPrice = Math.random() * 100;
                                    logger.info("Produkt: {}, Ilość: {}, Cena: {} zł",
                                            prod.getCode(), prod.getQuantity(), String.format("%.2f", randomPrice));
                                });

                                logger.info("Order processed successfully! ID: {}", generatedId);

                                // Zadanie 3.2: Wywołanie wydzielonej metody
                                sendEmail(generatedId, currentPath);

                            } catch (IOException | MessagingException e) {
                                logger.error("Błąd podczas przetwarzania zamówienia z pliku {}: ", p.getFileName(), e);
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

    private static void sendEmail(String orderId, String path) throws MessagingException {
        Properties prop = new Properties();
        // Logika wyboru hosta SMTP zależnie od środowiska (Docker vs Local)
        String host = path.contains("data") ? "host.docker.internal" : "localhost";

        prop.put("mail.smtp.host", host);
        prop.put("mail.smtp.port", "1025");

        Session session = Session.getInstance(prop);
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress("system@orderapp.com"));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse("klient@example.com"));
        message.setSubject("Podsumowanie zamówienia " + orderId);

        String content = "Twoje zamówienie " + orderId + " zostało przekazane do realizacji.";
        message.setText(content);

        Transport.send(message);
        logger.info("E-mail z potwierdzeniem zamówienia {} wysłany do klienta.", orderId);
    }
}