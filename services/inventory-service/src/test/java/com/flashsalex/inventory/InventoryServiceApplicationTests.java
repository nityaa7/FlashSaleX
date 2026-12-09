package com.flashsalex.inventory;

import com.flashsalex.inventory.config.InventoryDataInitializer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:inventorytest;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
class InventoryServiceApplicationTests {

    // The initializer connects to Redis and is exercised by the Docker integration run,
    // not by this isolated application-context test.
    @MockBean
    InventoryDataInitializer initializer;

    @Test
    void contextLoads() {
    }
}
