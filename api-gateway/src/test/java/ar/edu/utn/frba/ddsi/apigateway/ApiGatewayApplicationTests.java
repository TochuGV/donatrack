package ar.edu.utn.frba.ddsi.apigateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "eureka.client.enabled=false")
public class ApiGatewayApplicationTests {
  @Test
  void contextLoads() {}
}
