package com.example.client;

import com.example.client.entities.Client;
import com.example.client.repositories.ClientRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class ClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClientApplication.class, args);
    }

    @Bean
    CommandLineRunner initializeDemoDatabase(ClientRepository clientRepository) {
        return args -> {
            if (clientRepository.count() > 0) return;
            clientRepository.save(new Client(null, "Amine SAFI", Float.parseFloat("23")));
            clientRepository.save(new Client(null, "Amal ALAOUI", Float.parseFloat("22")));
            clientRepository.save(new Client(null, "Samir RAMI", Float.parseFloat("22")));
        };
    }
}
