import Model.DatabaseManager;
import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Integration tests for DatabaseManager. They need a running MySQL server
 * configured as described in the README; without one, the connection tests are skipped.
 */
public class DatabaseManagerTest {

    @AfterAll
    public static void tearDownClass() {
        DatabaseManager.getInstance().closeConnection();
    }

    private static boolean databaseAvailable() {
        try {
            Connection c = DatabaseManager.getInstance().getConnection();
            return c != null && !c.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    @Test
    public void getInstanceReturnsTheSameObject() {
        DatabaseManager first = DatabaseManager.getInstance();
        DatabaseManager second = DatabaseManager.getInstance();

        assertNotNull(first);
        assertSame(first, second, "Singleton must always return the same instance");
    }

    @Test
    public void getConnectionReturnsAnOpenConnection() throws SQLException {
        assumeTrue(databaseAvailable(), "MySQL not available, skipping");

        Connection connection = DatabaseManager.getInstance().getConnection();
        assertNotNull(connection);
        assertFalse(connection.isClosed(), "Connection should be open");
    }

    @Test
    public void closeConnectionClosesTheCurrentConnection() throws SQLException {
        assumeTrue(databaseAvailable(), "MySQL not available, skipping");

        DatabaseManager manager = DatabaseManager.getInstance();
        Connection connection = manager.getConnection();
        manager.closeConnection();

        assertTrue(connection.isClosed(), "Connection should be closed");
        assertFalse(manager.getConnection().isClosed(), "A new connection should open on demand");
    }
}
