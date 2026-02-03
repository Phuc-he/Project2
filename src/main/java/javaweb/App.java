package javaweb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication // Đây là "công tắc" để bật Spring Boot
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}