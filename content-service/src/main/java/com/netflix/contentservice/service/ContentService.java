package com.netflix.contentservice.service;

import com.netflix.contentservice.dto.MovieRequest;
import com.netflix.contentservice.dto.MovieResponse;
import com.netflix.contentservice.model.Genre;
import com.netflix.contentservice.model.Movie;
import com.netflix.contentservice.model.VideoStatus;
import com.netflix.contentservice.repository.MovieRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ContentService {

    private final MovieRepository movieRepository;

    /**
     * adds a movie to the catalog Video is not uploaded to S3 yet
     */
    public MovieResponse addMovie(MovieRequest movieRequest) {
        log.info("Adding new  movie: {}", movieRequest.getTitle());

        Movie movie = Movie.builder()
            .title(movieRequest.getTitle())
            .description(movieRequest.getDescription())
            .genre(movieRequest.getGenre())
            .director(movieRequest.getDirector())
            .cast(movieRequest.getCast())
            .releaseYear(movieRequest.getReleaseYear())
            .rating(movieRequest.getRating())
            .thumbnailUrl(movieRequest.getThumbnailUrl())
            .durationMinutes(movieRequest.getDurationMinutes())
            .videoStatus(VideoStatus.PENDING)
            .build();

        Movie savedMovie = movieRepository.save(movie);
        log.info("Movie added with ID: {}", savedMovie.getId());

        return mapToResponse(savedMovie);
    }

    /**
     * Get All movies in the catalog
     */
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream().map(this::mapToResponse).toList();
    }


    /**
     * Get movies by ID
     */
    public MovieResponse getMovieById(String movieId) {
        return movieRepository.findById(movieId).map(this::mapToResponse).orElseThrow(
            () -> new RuntimeException("Movie not found with ID: " + movieId));
    }

    /**
     * Search movies by genre
     */
    public List<MovieResponse> getMoviesByGenre(Genre genre) {
        return movieRepository.findByGenre(genre)
            .stream()
            .map(this::mapToResponse)
            .toList();

    }

    /**
     * Search movies by title
     */
    public List<MovieResponse> searchMovies(String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title)
            .stream()
            .map(this::mapToResponse)
            .toList();
    }

    public void updateVideoKey(String movieId, String videoKey) {
        log.info("Updating video key for movie: {}", movieId);
        Movie movie = movieRepository.findById(movieId).orElseThrow(
            () -> new RuntimeException("Movie not found with ID: " + movieId)
        );

        movie.setVideoKey(videoKey);
        movie.setVideoStatus(VideoStatus.UPLOADED);
        movieRepository.save(movie);
    }

    public void updateHlsUrl(String movieId, String hlsUrl) {
        log.info("Updating HLS URL for movie: {}", movieId);
        Movie movie = movieRepository.findById(movieId).orElseThrow(
            () -> new RuntimeException("Movie not found with ID: " + movieId)
        );
        movie.setHlsUrl(hlsUrl);
        movie.setVideoStatus(VideoStatus.READY);
        movieRepository.save(movie);

        log.info("Movie {} is now ready for streaming", movieId);
    }

    private MovieResponse mapToResponse(Movie savedMovie) {
        MovieResponse movieResponse = new MovieResponse();
        movieResponse.setId(savedMovie.getId());
        movieResponse.setTitle(savedMovie.getTitle());
        movieResponse.setDescription(savedMovie.getDescription());
        movieResponse.setGenre(savedMovie.getGenre());
        movieResponse.setDirector(savedMovie.getDirector());
        movieResponse.setCast(savedMovie.getCast());
        movieResponse.setReleaseYear(savedMovie.getReleaseYear());
        movieResponse.setRating(savedMovie.getRating());
        movieResponse.setThumbnailUrl(savedMovie.getThumbnailUrl());
        movieResponse.setDurationMinutes(savedMovie.getDurationMinutes());
        movieResponse.setVideoKey(savedMovie.getVideoKey());
        movieResponse.setVideoStatus(savedMovie.getVideoStatus());
        movieResponse.setHlsUrl(savedMovie.getHlsUrl());
        movieResponse.setCreatedAt(savedMovie.getCreatedAt());
        return movieResponse;
    }

}
