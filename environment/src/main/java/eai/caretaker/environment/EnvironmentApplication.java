package eai.caretaker.environment;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.SpringApplication;

@SpringBootApplication
@EnableScheduling
public class EnvironmentApplication {
    static void main(String[] args) {
        SpringApplication.run(EnvironmentApplication.class, args);
    }
}
