import com.github.dockerjava.api.model.Ports;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class ProductIntegrationTest {

    @Container
    public static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:latest")
            .withDatabaseName("testdb")
           .withUsername("testuser")
           .withPassword("testpass")
            .withExposedPorts(5432);

    @Autowired
    private MockMvc mockMvc;

    @BeforeAll
    static void setUp() {
        postgresContainer.start();
    }

    @AfterAll
    static void tearDown() {
        postgresContainer.stop();
    }

    @Test
    void testCreateProduct() throws Exception {
        String productJson = "{ \"name\": \"Test Product\", \"price\": 100.0 }";
        mockMvc.perform(post("/products")
                       .contentType("application/json")
                        .content(productJson))
                .andExpect(status().isCreated());
    }

    @Test
    void testGetProducts() throws Exception {
        mockMvc.perform(get("/products"))
               .andExpect(status().isOk());
    }

    @Test
    void testSearchProducts() throws Exception {
        mockMvc.perform(get("/products/search?name=Test%20Product"))
                .andExpect(status().isOk());
    }

    // Additional tests for database persistence can be added here
}