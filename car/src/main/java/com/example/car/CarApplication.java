package com.example.car;

import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.CommandLineRunner;
import com.example.car.entities.Car;
import com.example.car.repositories.CarRepository;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@EnableDiscoveryClient
public class CarApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarApplication.class, args);
    }

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(5000);
        requestFactory.setReadTimeout(5000);
        restTemplate.setRequestFactory(requestFactory);

        return restTemplate;
    }

    @Bean
    CommandLineRunner initializeDemoDatabase(CarRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Car(null, "Ford", "Focus", "12 A 2345", 1L));
                repo.save(new Car(null, "Toyota", "Yaris", "45 B 6789", 2L));
                repo.save(new Car(null, "Renault", "Clio", "78 C 9012", 3L));
            }
        };
    }
}
