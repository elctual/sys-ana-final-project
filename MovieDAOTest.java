import Model.DatabaseManager;
import Model.Movie;
import Model.MovieDAO;
import Model.MovieFilter;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Integration tests for MovieDAO. They need the database from
 * database/schema_and_seed.sql; without a MySQL server they are skipped.
 */
public class MovieDAOTest {

    private final MovieDAO dao = new MovieDAO();

    @BeforeEach
    public void requireDatabase() {
        boolean available;
        try (Connection c = DatabaseManager.getInstance().getConnection()) {
            available = c != null && !c.isClosed();
        } catch (SQLException e) {
            available = false;
        }
        assumeTrue(available, "MySQL not available, skipping");
        assumeTrue(!dao.getUnrestrictedMovies().isEmpty(), "No sample data, skipping");
    }

    @Test
    public void updateMovieSavesParentalRestriction() {
        Movie movie = dao.getUnrestrictedMovies().get(0);
        movie.setParentalRestriction(true);
        try {
            assertTrue(dao.updateMovie(movie));
            assertTrue(dao.getMovieById(movie.getMovieID()).isParentalRestriction());
            assertFalse(dao.getUnrestrictedMovies().stream()
                    .anyMatch(m -> m.getMovieID() == movie.getMovieID()), "Children must not see it");
        } finally {
            movie.setParentalRestriction(false);
            dao.updateMovie(movie);
        }
    }

    @Test
    public void keywordSearchMatchesTitleAndDirector() {
        Movie movie = dao.getUnrestrictedMovies().get(0);
        assertEquals(1, countMatches(movie.getTitle(), movie.getMovieID()));
        assertEquals(1, countMatches(movie.getDirector().getLastName(), movie.getMovieID()));
    }

    private long countMatches(String keyword, int movieId) {
        MovieFilter filter = new MovieFilter();
        filter.setKeyword(keyword);
        List<Movie> results = dao.searchMovies(filter);
        return results.stream().filter(m -> m.getMovieID() == movieId).count();
    }
}
