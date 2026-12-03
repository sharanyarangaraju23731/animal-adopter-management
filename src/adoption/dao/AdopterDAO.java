package adoption.dao;

import adoption.exception.DatabaseException;
import adoption.model.ActivityLevel;
import adoption.model.Adopter;
import adoption.model.AnimalType;
import adoption.model.LivingEnvironment;
import adoption.model.Size;
import adoption.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AdopterDAO implements DAO<Adopter> {

    private static final String ANY = "ANY";

    private static final String SELECT_SQL = "SELECT * FROM adopters";

    private static final String INSERT_SQL =
            "INSERT INTO adopters (name, phone, email, preferred_type, preferred_size, "
            + "preferred_activity, living_environment, available_hours_per_day, "
            + "has_experience, has_children, registered_on) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_SQL =
            "UPDATE adopters SET name = ?, phone = ?, email = ?, preferred_type = ?, "
            + "preferred_size = ?, preferred_activity = ?, living_environment = ?, "
            + "available_hours_per_day = ?, has_experience = ?, has_children = ?, "
            + "registered_on = ? WHERE adopter_id = ?";

    @Override
    public void add(Adopter adopter) throws DatabaseException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_SQL, new String[] {"adopter_id"})) {

            setAdopterParameters(ps, adopter);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    adopter.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == DatabaseException.ORA_UNIQUE_VIOLATION) {
                throw new DatabaseException("An adopter with this email already exists.", e);
            }
            throw new DatabaseException("Could not add the adopter.", e);
        }
    }

    @Override
    public void update(Adopter adopter) throws DatabaseException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {

            setAdopterParameters(ps, adopter);
            ps.setInt(12, adopter.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            if (e.getErrorCode() == DatabaseException.ORA_UNIQUE_VIOLATION) {
                throw new DatabaseException("Another adopter already uses this email.", e);
            }
            throw new DatabaseException("Could not update the adopter.", e);
        }
    }

    @Override
    public void delete(int id) throws DatabaseException {
        String sql = "DELETE FROM adopters WHERE adopter_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            if (e.getErrorCode() == DatabaseException.ORA_CHILD_RECORD_FOUND) {
                throw new DatabaseException(
                        "This adopter has adoption applications and cannot be deleted.", e);
            }
            throw new DatabaseException("Could not delete the adopter.", e);
        }
    }

    @Override
    public Optional<Adopter> findById(int id) throws DatabaseException {
        String sql = SELECT_SQL + " WHERE adopter_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not find the adopter.", e);
        }
    }

    @Override
    public List<Adopter> findAll() throws DatabaseException {
        List<Adopter> adopters = new ArrayList<>();
        String sql = SELECT_SQL + " ORDER BY adopter_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                adopters.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not load adopters.", e);
        }
        return adopters;
    }

    private void setAdopterParameters(PreparedStatement ps, Adopter a) throws SQLException {
        ps.setString(1, a.getName());
        ps.setString(2, a.getPhone());
        ps.setString(3, a.getEmail());
        ps.setString(4, a.getPreferredType() == null ? ANY : a.getPreferredType().name());
        ps.setString(5, a.getPreferredSize() == null ? ANY : a.getPreferredSize().name());
        ps.setString(6, a.getPreferredActivity().name());
        ps.setString(7, a.getLivingEnvironment().name());
        ps.setInt(8, a.getAvailableHoursPerDay());
        ps.setInt(9, a.hasExperience() ? 1 : 0);
        ps.setInt(10, a.hasChildren() ? 1 : 0);
        ps.setDate(11, java.sql.Date.valueOf(a.getRegisteredOn()));
    }

    private Adopter mapRow(ResultSet rs) throws SQLException {
        String type = rs.getString("preferred_type");
        String size = rs.getString("preferred_size");

        return new Adopter(
                rs.getInt("adopter_id"),
                rs.getString("name"),
                rs.getString("phone"),
                rs.getString("email"),
                ANY.equals(type) ? null : AnimalType.valueOf(type),
                ANY.equals(size) ? null : Size.valueOf(size),
                ActivityLevel.valueOf(rs.getString("preferred_activity")),
                LivingEnvironment.valueOf(rs.getString("living_environment")),
                rs.getInt("available_hours_per_day"),
                rs.getInt("has_experience") == 1,
                rs.getInt("has_children") == 1,
                rs.getDate("registered_on").toLocalDate());
    }
}