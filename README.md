
# Semantic Search Using Spring-Boot and Redis

A small Spring Boot example that demonstrates semantic search using Redis OM and Spring AI (Ollama embeddings).

What it does

-   Loads a  `movies.json`  dataset on first run and stores Movie entities in Redis (Redis OM).
-   Uses Ollama (nomic-embed-text) to produce sentence embeddings for movie extracts and Redis vector fields to perform k-NN semantic search.
-   Exposes a simple REST search endpoint to find similar movies by text and optional filters.

## Prerequisites

-   Java 21
-   Maven (or use the bundled  `./mvnw`)
-   Redis OpenSource 8.2
-   Ollama

## Quick start (local, minimal)

1.  Start Redis Open Source (Podman):

```bash
# run a Redis Open Source container and Redis Insight (exposes port 6379)
podman run -d --name redis -p 6379:6379 --network redisnw --replace redis:8.2
podman run --name redisinsight -d -p 5540:5540 --network redisnw -e RI_REDIS_HOST=redis -e RI_REDIS_PORT=6379  --replace redis/redisinsight:latest
```

1.  Start Ollama and ensure the  `nomic-embed-text`  model is available and Ollama's server is reachable at the base URL used in  `application.properties`.
2.  Start the application from the project root:

```bash
# using the wrapper
./mvnw spring-boot:run
# or using your local Maven
mvn spring-boot:run
```

On first startup the application will load  `movies.json`  into Redis (only if the repository is empty).

API

-   GET /search
-   Parameters (all optional):

-   `text`  — query text used for semantic search
-   `numberOfNearestNeighbors`  — number of nearest neighbors to return (default: 3)

Example request:

```bash
curl "http://localhost:8080/search?text=space+adventure&numberOfNearestNeighbors=5"
```

The endpoint returns JSON with  `matchedMovies`  (list of [Movie, score] pairs) and  `count`.

Notes & troubleshooting

-   If embeddings are not being generated, check that Ollama is reachable and the embedding model name matches the configuration.
-   Ensure Redis Open Source is used, so Redis OM vector indexes are supported.
-   Logs provide helpful debug information; enable additional logging by editing  `application.properties`.

Useful files

-   `src/main/java/sb/com/rmendes/SbSsRedisApplication.java`  — Spring Boot entry and data loader
-   `src/main/java/sb/com/rmendes/model/Movie.java`  — Movie entity with vector field
-   `src/main/java/sb/com/rmendes/services/SearchService.java`  — builds and executes vector search
-   `src/main/resources/application.properties`  — runtime configuration
