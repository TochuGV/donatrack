package ar.edu.utn.frba.ddsi.apigateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "eureka.client.enabled=false",
    "jwt.secret=test-secret-key-for-api-gateway-at-least-32-bytes"
})
public class ApiGatewayApplicationTests {
  @Test
  void contextLoads() {}
}
