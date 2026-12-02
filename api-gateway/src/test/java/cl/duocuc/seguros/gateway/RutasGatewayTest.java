package cl.duocuc.seguros.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {"eureka.client.enabled=false"})
class RutasGatewayTest {

    @Autowired
    private Environment env;

    @Test
    void rutasConfiguradasCorrectamente() {
        assertEquals("lb://auth-service", env.getProperty("spring.cloud.gateway.server.webmvc.routes[0].uri"));
        assertEquals("Path=/auth/**,/asegurado/**", env.getProperty("spring.cloud.gateway.server.webmvc.routes[0].predicates[0]"));
        assertEquals("lb://liquidador-service", env.getProperty("spring.cloud.gateway.server.webmvc.routes[1].uri"));
        assertEquals("lb://analista-service", env.getProperty("spring.cloud.gateway.server.webmvc.routes[2].uri"));
    }
}
