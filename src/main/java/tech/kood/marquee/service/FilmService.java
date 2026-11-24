package tech.kood.marquee.service;

import tech.kood.marquee.domain.Film;
import tech.kood.marquee.repository.FilmRepository;

import java.sql.SQLException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public final class FilmService {
    // Same page-size rules as ScreeningService, so the two endpoints behave alike
    public static final int DEFAULT_PER_PAGE = 20;
    public static final int MAX_PER_PAGE = 100;

    private final FilmRepository repo;

    // The pantry keeper is handed in when the chef is created
    public FilmService(FilmRepository repo) {
        this.repo = repo;
    }

    // Create a film: check the order, stamp the time, pass it to the pantry
    public Film create(String title, Integer year, String description) throws SQLException {
        validateFields(title, year);
        // created_at is made here by the server. The client can never set it.
        String createdAt = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString();
        String cleanDescription = (description == null) ? null : description.trim();
        return repo.create(title.trim(), year, cleanDescription, createdAt);
    }

    // Get one film, or throw a 404 if there is none with this id
    public Film getById(long id) throws SQLException {
        return repo.findById(id).orElseThrow(() -> ApiException.notFound("Film not found"));
    }

    // Delete one film (its screenings and genre links go too), or 404 if it is not there
    public void delete(long id) throws SQLException {
        if (!repo.deleteById(id)) {
            throw ApiException.notFound("Film not found");
        }
    }

    // Collects EVERY problem into one list, so the client sees them all at once.
    // This produces the "details" array of the error envelope.
    private void validateFields(String title, Integer year) {
        List<String> errors = new ArrayList<>();
        if (title == null || title.isBlank()) {
            errors.add("title is required");
        }
        if (year == null || year <= 0) {
            errors.add("year must be a positive integer");
        }
        if (!errors.isEmpty()) {
            throw ApiException.badRequest("Validation failed", errors);
        }
    }
}