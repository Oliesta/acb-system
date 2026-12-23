package io.github.oliesta.acb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Each direct sub-package is a domain module. Only its top-level public types may be used by others (STK-001). */
@SpringBootApplication
public class AcbApplication {

    public static void main(String[] args) {
        SpringApplication.run(AcbApplication.class, args);
    }
}
