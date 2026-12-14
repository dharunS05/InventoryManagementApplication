package com.Ekart.EMart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;

import io.github.cdimascio.dotenv.Dotenv;

@SpringBootApplication(exclude = {
    SecurityAutoConfiguration.class,
    UserDetailsServiceAutoConfiguration.class,
    ServletWebSecurityAutoConfiguration.class
})
public class EMartApplication {
    public static void main(String[] args) {
    	Dotenv dotenv = Dotenv.configure().directory("./").ignoreIfMalformed().ignoreIfMissing().load();
    	
    	if(dotenv.get("DB_URL") != null) {
    		System.setProperty("DB_URL", dotenv.get("DB_URL"));
    	}
    	if(dotenv.get("DB_USER") != null) {
    		System.setProperty("DB_USER", dotenv.get("DB_USER"));
    	}
    	if(dotenv.get("DB_PASS") != null) {
    		System.setProperty("DB_PASS", dotenv.get("DB_PASS"));
    	}
    	
        SpringApplication.run(EMartApplication.class, args);
    }
}
