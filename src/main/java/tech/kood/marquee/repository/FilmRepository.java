package tech.kood.marquee.repository;

import tech.kood.marquee.domain.Film;
import tech.kood.marquee.domain.Genre;
import tech.kood.marquee.infrastructure.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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

    // Adds a new film card and returns the finished film.
    // created_at is passed in by the service, not made up here.
    public Film create(String title, int year, String description, String createdAt) throws SQLException {
        String sql = "INSERT INTO films (title, year, description, created_at) VALUES (?, ?, ?, ?)";
        long newId;
        try (Connection conn = db.getConnection();
             // RETURN_GENERATED_KEYS lets us ask which number the database gave the card
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.setInt(2, year);
            ps.setString(3, description); // can be null, since description is optional
            ps.setString(4, createdAt);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                newId = keys.getLong(1);
            }
        }
        // Read the finished card back, so the answer is complete (genres is an empty list)
        return findById(newId).orElseThrow();
    }

    // Deletes one film. Its screenings and genre links go with it,
    // because the tables use ON DELETE CASCADE.
    // Returns true if a film was deleted, false if the id did not exist.
    public boolean deleteById(long id) throws SQLException {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM films WHERE film_id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0; // number of rows deleted: 0 means nothing was found
        }
    }

    // Changes the title, year and description of an existing film.
    // The id and created_at stay as they were.
    // Returns the updated film, or Optional.empty() if no film has this id.
    public Optional<Film> update(long id, String title, int year, String description) throws SQLException {
        String sql = "UPDATE films SET title = ?, year = ?, description = ? WHERE film_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setInt(2, year);
            ps.setString(3, description); // can be null, since description is optional
            ps.setLong(4, id);
            if (ps.executeUpdate() == 0) {
                return Optional.empty(); // no film had this id
            }
        }
        // Read the updated card back so the answer includes its genres
        return findById(id);
    }
}