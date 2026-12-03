package adoption.dao;

import adoption.exception.DatabaseException;
import adoption.model.AdoptionApplication;
import adoption.model.ApplicationStatus;
import adoption.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ApplicationDAO implements DAO<AdoptionApplication> {

    private static final String SELECT_SQL =
            "SELECT a.application_id, a.animal_id, a.adopter_id, a.status, "
            + "a.compatibility_score, a.application_date, a.remarks, "
            + "an.name AS animal_name, ad.name AS adopter_name "
            + "FROM applications a "
            + "JOIN animals an ON a.animal_id = an.animal_id "
            + "JOIN adopters ad ON a.adopter_id = ad.adopter_id";

    @Override
    public void add(AdoptionApplication app) throws DatabaseException {
        String sql = "INSERT INTO applications (animal_id, adopter_id, status, "
                   + "compatibility_score, application_date, remarks) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, new String[] {"application_id"})) {

            ps.setInt(1, app.getAnimalId());
            ps.setInt(2, app.getAdopterId());
            ps.setString(3, app.getStatus().name());
            ps.setInt(4, app.getCompatibilityScore());
            ps.setDate(5, java.sql.Date.valueOf(app.getApplicationDate()));
            ps.setString(6, app.getRemarks());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    app.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == DatabaseException.ORA_UNIQUE_VIOLATION) {
                throw new DatabaseException(
                        "This adopter has already applied for this animal.", e);
            }
            throw new DatabaseException("Could not submit the application.", e);
        }
    }

    @Override
    public void update(AdoptionApplication app) throws DatabaseException {
        String sql = "UPDATE applications SET status = ?, compatibility_score = ?, "
                   + "remarks = ? WHERE application_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, app.getStatus().name());
            ps.setInt(2, app.getCompatibilityScore());
            ps.setString(3, app.getRemarks());
            ps.setInt(4, app.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException("Could not update the application.", e);
        }
    }

    public void updateStatus(int applicationId, ApplicationStatus status, String remarks)
            throws DatabaseException {

        String sql = "UPDATE applications SET status = ?, remarks = ? WHERE application_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setString(2, remarks);
            ps.setInt(3, applicationId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException("Could not update the application status.", e);
        }
    }

    @Override
    public void delete(int id) throws DatabaseException {
        String sql = "DELETE FROM applications WHERE application_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException("Could not delete the application.", e);
        }
    }

    @Override
    public Optional<AdoptionApplication> findById(int id) throws DatabaseException {
        List<AdoptionApplication> result =
                runQuery(SELECT_SQL + " WHERE a.application_id = ?", id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    @Override
    public List<AdoptionApplication> findAll() throws DatabaseException {
        return runQuery(SELECT_SQL + " ORDER BY a.application_id", null);
    }

    public List<AdoptionApplication> findByStatus(ApplicationStatus status)
            throws DatabaseException {
        return runQuery(SELECT_SQL + " WHERE a.status = ? ORDER BY a.application_id",
                        status.name());
    }

    public List<AdoptionApplication> findByAdopterId(int adopterId) throws DatabaseException {
        return runQuery(SELECT_SQL + " WHERE a.adopter_id = ? ORDER BY a.application_id",
                        adopterId);
    }

    private List<AdoptionApplication> runQuery(String sql, Object parameter)
            throws DatabaseException {

        List<AdoptionApplication> applications = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (parameter instanceof Integer) {
                ps.setInt(1, (Integer) parameter);
            } else if (parameter instanceof String) {
                ps.setString(1, (String) parameter);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not load applications.", e);
        }
        return applications;
    }

    private AdoptionApplication mapRow(ResultSet rs) throws SQLException {
        AdoptionApplication app = new AdoptionApplication(
                rs.getInt("application_id"),
                rs.getInt("animal_id"),
                rs.getInt("adopter_id"),
                ApplicationStatus.valueOf(rs.getString("status")),
                rs.getInt("compatibility_score"),
                rs.getDate("application_date").toLocalDate(),
                rs.getString("remarks"));

        app.setAnimalName(rs.getString("animal_name"));
        app.setAdopterName(rs.getString("adopter_name"));
        return app;
    }
}