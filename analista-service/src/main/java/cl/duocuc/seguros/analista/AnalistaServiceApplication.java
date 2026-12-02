package cl.duocuc.seguros.analista;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class AnalistaServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AnalistaServiceApplication.class, args);
    }
}
