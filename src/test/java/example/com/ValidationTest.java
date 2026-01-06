package example.com;

import com.github.nylle.javafixture.Fixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class OrderValidationTest {
    private final Fixture fixture = new Fixture();

    @Test
    @DisplayName("Should return false when total weight exceeds 2 tons")
    void shouldInvalidateOverweight() {
        // Arrange: create an order with 3 tons
        OrderList order = fixture.create(OrderList.class);
        order.getProducts().get(0).setUnits_of_measure("tona");
        order.getProducts().get(0).setQuantity(3); // 3000 kg > 2000 kg

        // Act & Assert
        assertFalse(order.isValid(), "Order with 3 tons should be invalid");
    }

    @Test
    @DisplayName("Should return false when product list is empty")
    void shouldInvalidateEmptyProducts() {
        // Arrange
        OrderList order = fixture.create(OrderList.class);
        order.setProducts(List.of()); // 0 products is invalid

        // Act & Assert
        assertFalse(order.isValid(), "Order with no products should be invalid");
    }

    @Test
    @DisplayName("Should return true for valid data")
    void shouldValidateCorrectOrder() {
        // Arrange
        OrderList order = fixture.create(OrderList.class);
        order.getCustomer().get(0).setName("Jan");
        order.getCustomer().get(0).setLast_name("Kowalska");
        order.getProducts().get(0).setUnits_of_measure("kilogram");
        order.getProducts().get(0).setQuantity(10);

        // Ensure size is within 1-9
        if(order.getProducts().size() == 0) {
            order.setProducts(order.getProducts().subList(0, 1));
        }

        // Act & Assert
        assertTrue(order.isValid(), "Correct order should be valid");
    }
}