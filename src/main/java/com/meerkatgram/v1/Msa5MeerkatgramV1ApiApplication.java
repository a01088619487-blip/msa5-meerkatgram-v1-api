package com.meerkatgram.v1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class Msa5MeerkatgramV1ApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(Msa5MeerkatgramV1ApiApplication.class, args);
    }

}
