package com.kaggle.capstone;

import com.google.adk.sessions.InMemorySessionService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

    @Bean
    public InMemorySessionService sessionService(){
        return new InMemorySessionService();
    }

}
