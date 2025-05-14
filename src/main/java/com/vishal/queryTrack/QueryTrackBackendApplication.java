package com.vishal.queryTrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.github.cdimascio.dotenv.Dotenv;
@SpringBootApplication
public class QueryTrackBackendApplication {
	
	static{
		Dotenv dotenv = Dotenv.configure()
							.filename(".env.local")
							.ignoreIfMissing()
							.load();

		dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
	}
	public static void main(String[] args) {
		SpringApplication.run(QueryTrackBackendApplication.class, args);
	}

}
