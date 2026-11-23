package tech.kood.marquee.repository;

import tech.kood.marquee.domain.Film;
import tech.kood.marquee.domain.Genre;
import tech.kood.marquee.infrastructure.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class FilmRepository {
    private final Database db;

    // The database "door" is handed in when this class is created
    public FilmRepository(Database db) {
        this.db = db;
    }

    // Trip one: fetch the film's own card.
    // Returns Optional.empty() when no film has this id.
    public Optional<Film> findById(long id) throws SQLException {
        String sql = "SELECT film_id, title, year, description, created_at FROM films WHERE film_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id); // fill the ? slot with the id we were asked for
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty(); // nothing found
                }
                // Trip two: fetch the genres that belong to this film
                List<Genre> genres = findGenresForFilm(conn, id);
                return Optional.of(new Film(
                        rs.getLong("film_id"),
                        rs.getString("title"),
                        rs.getInt("year"),
                        rs.getString("description"),
                        rs.getString("created_at"),
                        genres));
            }
        }
    }

    // Trip two: look up the genres linked to one film.
    // The JOIN follows the notes in film_genres over to the genre cards.
    // It reuses the connection from trip one, so no new connection is opened.
    private List<Genre> findGenresForFilm(Connection conn, long filmId) throws SQLException {
        String sql = "SELECT g.genre_id, g.name FROM genres g "
                + "JOIN film_genres fg ON g.genre_id = fg.genre_id "
                + "WHERE fg.film_id = ? ORDER BY g.genre_id ASC";
        List<Genre> genres = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, filmId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    genres.add(new Genre(rs.getLong("genre_id"), rs.getString("name")));
                }
            }
        }
        return genres;
    }
}