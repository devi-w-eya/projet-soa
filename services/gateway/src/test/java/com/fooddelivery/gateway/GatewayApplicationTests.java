
package com.fooddelivery.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "JWT_SECRET=test-secret-test-secret-test-secret-123"
})
class GatewayApplicationTests {

    @Test
    void contextLoads() {
    }

}

