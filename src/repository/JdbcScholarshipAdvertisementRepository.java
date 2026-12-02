package repository;

import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.ScholarshipAdvertisement;

public class JdbcScholarshipAdvertisementRepository
        implements ScholarshipAdvertisementRepository {
    private static final String SELECT_COLUMNS =
        "advertisement_id, title, category, program, description, opening_date, "
            + "application_deadline, is_published";

    @Override
    public List<ScholarshipAdvertisement> findAll() {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM scholarship_advertisements "
            + "ORDER BY advertisement_id";
        List<ScholarshipAdvertisement> advertisements = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                advertisements.add(mapAdvertisement(results));
            }
            return advertisements;
        } catch (SQLException exception) {
            throw new DatabaseAccessException("Could not load scholarship advertisements.", exception);
        }
    }

    @Override
    public boolean contains(ScholarshipAdvertisement advertisement) {
        if (advertisement == null || advertisement.getDatabaseId() == 0) {
            return false;
        }
        String sql = "SELECT 1 FROM scholarship_advertisements WHERE advertisement_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, advertisement.getDatabaseId());
            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        } catch (SQLException exception) {
            throw new DatabaseAccessException("Could not check the scholarship advertisement.", exception);
        }
    }

    @Override
    public void save(ScholarshipAdvertisement advertisement) {
        if (advertisement == null) {
            throw new IllegalArgumentException("Scholarship advertisement is required.");
        }
        if (advertisement.getDatabaseId() == 0) {
            insert(advertisement);
        } else {
            update(advertisement);
        }
    }

    @Override
    public boolean delete(ScholarshipAdvertisement advertisement) {
        if (advertisement == null || advertisement.getDatabaseId() == 0) {
            return false;
        }
        String sql = "DELETE FROM scholarship_advertisements WHERE advertisement_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, advertisement.getDatabaseId());
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new DatabaseAccessException("Could not delete the scholarship advertisement.", exception);
        }
    }

    private void insert(ScholarshipAdvertisement advertisement) {
        String sql = "INSERT INTO scholarship_advertisements "
            + "(title, category, program, description, opening_date, application_deadline, is_published) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindAdvertisement(statement, advertisement);
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new DatabaseAccessException(
                        "The database did not return an ID for the new advertisement."
                    );
                }
                advertisement.assignDatabaseId(generatedKeys.getLong(1));
            }
        } catch (SQLException exception) {
            throw new DatabaseAccessException("Could not save the scholarship advertisement.", exception);
        }
    }

    private void update(ScholarshipAdvertisement advertisement) {
        String sql = "UPDATE scholarship_advertisements SET title = ?, category = ?, program = ?, "
            + "description = ?, opening_date = ?, application_deadline = ?, is_published = ? "
            + "WHERE advertisement_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindAdvertisement(statement, advertisement);
            statement.setLong(8, advertisement.getDatabaseId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseAccessException("Could not update the scholarship advertisement.", exception);
        }
    }

    private void bindAdvertisement(
        PreparedStatement statement,
        ScholarshipAdvertisement advertisement
    ) throws SQLException {
        statement.setString(1, advertisement.getTitle());
        statement.setString(2, advertisement.getCategory());
        statement.setString(3, advertisement.getProgram());
        statement.setString(4, advertisement.getDescription());
        statement.setDate(5, java.sql.Date.valueOf(advertisement.getOpeningDate()));
        statement.setDate(6, java.sql.Date.valueOf(advertisement.getApplicationDeadline()));
        statement.setBoolean(7, advertisement.isPublished());
    }

    private ScholarshipAdvertisement mapAdvertisement(ResultSet results) throws SQLException {
        return new ScholarshipAdvertisement(
            results.getLong("advertisement_id"),
            results.getString("title"),
            results.getString("category"),
            results.getString("program"),
            results.getString("description"),
            results.getDate("opening_date").toLocalDate(),
            results.getDate("application_deadline").toLocalDate(),
            results.getBoolean("is_published")
        );
    }
}
