package br.com.flyrpg;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de partida da API. O Spring procura as classes a partir deste pacote
 * (br.com.flyrpg) e liga tudo sozinho: controllers, services, repositórios.
 */
@SpringBootApplication
public class FlyRpgApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlyRpgApplication.class, args);
    }
}
