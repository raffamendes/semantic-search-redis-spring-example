package sb.com.rmendes.services;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.redis.om.spring.search.stream.EntityStream;
import com.redis.om.spring.search.stream.SearchStream;
import com.redis.om.spring.tuple.Fields;
import com.redis.om.spring.tuple.Pair;
import com.redis.om.spring.vectorize.Embedder;

import sb.com.rmendes.model.Movie;
import sb.com.rmendes.model.Movie$;

@Service
public class SearchService {

	private static final Logger logger = LoggerFactory.getLogger(SearchService.class);
	private final EntityStream entityStream;
	
	//@Qualifier("embeddingModel") 
	private final Embedder embedder;

	public SearchService(EntityStream entityStream,  Embedder embedder) {
		this.entityStream = entityStream;
		this.embedder = embedder;
	}

	public List<Pair<Movie, Double>> searchSimilarMovies(String query, Integer yearMin, Integer yearMax,
			List<String> genres, List<String> cast, Integer nnn) {
		logger.info("Received text: {}", query);
		logger.info("Received yearMin: {} yearMax: {}", yearMin, yearMax);
		logger.info("Received cast: {}", cast);
		logger.info("Received genres: {}", genres);
		if (nnn == null || nnn <= 0) {
			nnn = 3;
		}
		if (yearMin == null) {
			yearMin = 1900;
		}
		if (yearMax == null) {
			yearMax = 2100;
		}
 
		//byte[] embeddedQuery = convertFloatByteArrayToByteArray(query);

		byte[] embeddedQuery = embedder.getTextEmbeddingsAsBytes(List.of(query), Movie$.EXTRACT).getFirst();
		
		SearchStream<Movie> searchStream = entityStream.of(Movie.class);

		return searchStream.filter(Movie$.EMBEDDED_EXTRACT.knn(nnn, embeddedQuery)).sorted(Movie$._EMBEDDED_EXTRACT_SCORE).map(Fields.of(Movie$._THIS, Movie$._EMBEDDED_EXTRACT_SCORE))
				.collect(Collectors.toList());
	}

//	private byte[] convertFloatByteArrayToByteArray(String query) {
//		float[] floats = embedder.embed(query);
//		ByteBuffer bb = ByteBuffer.allocate(floats.length * 4);
//		bb.order(ByteOrder.LITTLE_ENDIAN);
//		for(float f : floats) {
//			bb.putFloat(f); 
//			}
//		return bb.array();
//	}

}
