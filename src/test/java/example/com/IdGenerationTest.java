package example.com;

import com.github.nylle.javafixture.Fixture;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IdGenerationTest {
    @Test
    void shouldGenerateConsistentId() {
        Fixture fixture = new Fixture();
        OrderList order = fixture.create(OrderList.class);
<<<<<<< HEAD
=======

>>>>>>> test/order-number-generation
         String id = Main.generateComplexId(order);
         assertNotNull(id);
         assertTrue(id.startsWith("ORD-"));
    }
}