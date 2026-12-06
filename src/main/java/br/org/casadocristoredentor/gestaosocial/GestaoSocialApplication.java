package br.org.casadocristoredentor.gestaosocial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GestaoSocialApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestaoSocialApplication.class, args);
    }
}
