package sb.com.rmendes.repositories;

import com.redis.om.spring.repository.RedisEnhancedRepository;

import sb.com.rmendes.model.Movie;

public interface MovieRepository extends RedisEnhancedRepository<Movie, String> {

}
