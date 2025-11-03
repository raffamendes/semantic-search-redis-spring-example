package sb.com.rmendes.services;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import sb.com.rmendes.model.Movie;
import sb.com.rmendes.repositories.MovieRepository;

@Service
public class MovieService {

	private static final Logger log = LoggerFactory.getLogger(MovieService.class);
	private final ObjectMapper objectMapper;
	private final ResourceLoader resourceLoader;
	private final MovieRepository movieRepository;
	@Qualifier("embeddingModel")
	private final EmbeddingModel embedder;

	public MovieService(ObjectMapper objectMapper, ResourceLoader resourceLoader, MovieRepository movieRepository,
			@Qualifier("embeddingModel") EmbeddingModel embedder) {
		this.objectMapper = objectMapper;
		this.resourceLoader = resourceLoader;
		this.movieRepository = movieRepository;
		this.embedder = embedder;
	}

	public void loadAndSaveMovies(String filePath) {
		Resource resource = resourceLoader.getResource("classpath:" + filePath);
		try (InputStream is = resource.getInputStream()) {
			List<Movie> movies = objectMapper.readValue(is, new TypeReference<>() {
			});
			List<Movie> unprocessedMovies = movies.stream()
					.filter(movie -> !movieRepository.existsById(movie.getTitle()) && movie.getYear() > 1980).toList();
			
			long systemMillis = System.currentTimeMillis();
			for(Movie m : unprocessedMovies) {
				movieRepository.save(m);
			}
			//movieRepository.saveAll(unprocessedMovies);
			long elapsedMillis = System.currentTimeMillis() - systemMillis;
			log.info("Saved " + movies.size() + " movies in " + elapsedMillis + " ms");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public boolean isDataLoaded() {
		return movieRepository.count() > 0;
	}

}
