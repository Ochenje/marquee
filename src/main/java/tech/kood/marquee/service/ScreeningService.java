package tech.kood.marquee.service;

import tech.kood.marquee.domain.Screening;
import tech.kood.marquee.repository.ScreeningRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ScreeningService {
    public static final int DEFAULT_PER_PAGE = 20;
    private final ScreeningRepository screeningRepo;

    public ScreeningService(ScreeningRepository screeningRepo) {
        this.screeningRepo = screeningRepo;
    }

    public Screening create(Long filmId, String venue, String screeningTime) throws SQLException {
        List<String> errors = new ArrayList<>();
        if (filmId == null || filmId <= 0) errors.add("film_id must be a positive integer");
        if (venue == null || venue.isBlank()) errors.add("venue is required");
        if (screeningTime == null || screeningTime.isBlank()) errors.add("screening_time is required");
        if (!errors.isEmpty()) throw ApiException.badRequest("Validation failed", errors);

        if (!screeningRepo.filmExists(filmId)) {
            throw ApiException.notFound("Film not found");
        }
        return screeningRepo.create(filmId, venue.trim(), screeningTime.trim());
    }

    public Screening getById(long id) throws SQLException {
        return screeningRepo.findById(id).orElseThrow(() -> ApiException.notFound("Screening not found"));
    }

    public Map<String, Object> list(Long filmId, String venue, String date, int page, int perPage) throws SQLException {
        long total = screeningRepo.countFiltered(filmId, venue, date);
        List<Screening> screenings = screeningRepo.findFiltered(filmId, venue, date, page, perPage);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("page", page);
        result.put("per_page", perPage);
        result.put("total", total);
        result.put("screenings", screenings);
        return result;
    }

    public Screening update(long id, Long filmId, String venue, String screeningTime) throws SQLException {
        List<String> errors = new ArrayList<>();
        if (filmId == null || filmId <= 0) errors.add("film_id must be a positive integer");
        if (venue == null || venue.isBlank()) errors.add("venue is required");
        if (screeningTime == null || screeningTime.isBlank()) errors.add("screening_time is required");
        if (!errors.isEmpty()) throw ApiException.badRequest("Validation failed", errors);

        if (!screeningRepo.filmExists(filmId)) {
            throw ApiException.notFound("Film not found");
        }
        return screeningRepo.update(id, filmId, venue.trim(), screeningTime.trim())
                .orElseThrow(() -> ApiException.notFound("Screening not found"));
    }

    public void delete(long id) throws SQLException {
        if (!screeningRepo.deleteById(id)) {
            throw ApiException.notFound("Screening not found");
        }
    }
}
