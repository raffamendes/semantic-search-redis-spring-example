package sb.com.rmendes;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.redis.om.spring.annotations.EnableRedisEnhancedRepositories;

import sb.com.rmendes.services.MovieService;

@SpringBootApplication
@EnableRedisEnhancedRepositories(basePackages = "sb.com.rmendes*")
public class SbSsRedisApplication {

	public static void main(String[] args) {
		SpringApplication.run(SbSsRedisApplication.class, args);
	}
	
	@Bean
	CommandLineRunner loadData(MovieService movieService) {
		return args -> {
			if (!movieService.isDataLoaded()) {
				movieService.loadAndSaveMovies("movies.json");
			}
		};
	}

}
