
package adoption.dao;

import adoption.exception.DatabaseException;
import adoption.model.ActivityLevel;
import adoption.model.Animal;
import adoption.model.AnimalStatus;
import adoption.model.AnimalType;
import adoption.model.Bird;
import adoption.model.Cat;
import adoption.model.Dog;
import adoption.model.Rabbit;
import adoption.model.Size;
import adoption.model.Temperament;
import adoption.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AnimalDAO implements DAO<Animal> {

    private static final String SELECT_SQL =
            "SELECT * FROM animals";

    private static final String INSERT_SQL =
            "INSERT INTO animals (name, type, breed, age, animal_size, "
            + "temperament, activity_level, daily_care_hours, "
            + "good_with_kids, house_trained, indoor_only, status, date_rescued) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_SQL =
            "UPDATE animals SET name = ?, type = ?, breed = ?, age = ?, "
            + "animal_size = ?, temperament = ?, activity_level = ?, "
            + "daily_care_hours = ?, good_with_kids = ?, house_trained = ?, "
            + "indoor_only = ?, status = ?, date_rescued = ? "
            + "WHERE animal_id = ?";

    @Override
    public void add(Animal animal) throws DatabaseException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     INSERT_SQL, new String[]{"animal_id"})) {

            setAnimalParameters(ps, animal);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    animal.setId(keys.getInt(1));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new DatabaseException(
                    "Could not add animal: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Animal animal) throws DatabaseException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {

            setAnimalParameters(ps, animal);
            ps.setInt(14, animal.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            throw new DatabaseException(
                    "Could not update animal: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) throws DatabaseException {
        String sql = "DELETE FROM animals WHERE animal_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();

            if (e.getErrorCode()
                    == DatabaseException.ORA_CHILD_RECORD_FOUND) {
                throw new DatabaseException(
                        "This animal has adoption applications and cannot be deleted.",
                        e);
            }

            throw new DatabaseException(
                    "Could not delete animal: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Animal> findById(int id) throws DatabaseException {
        String sql = SELECT_SQL + " WHERE animal_id = ?";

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
            e.printStackTrace();
            throw new DatabaseException(
                    "Could not find animal: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Animal> findAll() throws DatabaseException {
        return runQuery(
                SELECT_SQL + " ORDER BY animal_id",
                new ArrayList<>()
        );
    }

    public List<Animal> findAvailable() throws DatabaseException {
        return runQuery(
                SELECT_SQL
                        + " WHERE status = 'AVAILABLE' ORDER BY animal_id",
                new ArrayList<>()
        );
    }

    public List<Animal> search(
            String keyword,
            AnimalType type,
            Size size,
            AnimalStatus status) throws DatabaseException {

        StringBuilder sql =
                new StringBuilder(SELECT_SQL + " WHERE 1 = 1");

        List<String> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim().toLowerCase() + "%";
            sql.append(
                    " AND (LOWER(name) LIKE ? OR LOWER(breed) LIKE ?)"
            );
            params.add(like);
            params.add(like);
        }

        if (type != null) {
            sql.append(" AND type = ?");
            params.add(type.name());
        }

        if (size != null) {
            sql.append(" AND animal_size = ?");
            params.add(size.name());
        }

        if (status != null) {
            sql.append(" AND status = ?");
            params.add(status.name());
        }

        sql.append(" ORDER BY animal_id");
        return runQuery(sql.toString(), params);
    }

    private List<Animal> runQuery(
            String sql,
            List<String> params) throws DatabaseException {

        List<Animal> animals = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    animals.add(mapRow(rs));
                }
            }

            System.out.println(
                    "Animals loaded successfully: " + animals.size());

        } catch (SQLException e) {
            e.printStackTrace();
            throw new DatabaseException(
                    "Could not load animals. SQL error: "
                            + e.getMessage(), e);

        } catch (IllegalArgumentException | NullPointerException e) {
            e.printStackTrace();
            throw new DatabaseException(
                    "Could not map animal data: " + e.getMessage(), e);
        }

        return animals;
    }

    private void setAnimalParameters(
            PreparedStatement ps,
            Animal animal) throws SQLException {

        ps.setString(1, animal.getName());
        ps.setString(2, animal.getType().name());
        ps.setString(3, animal.getBreed());
        ps.setInt(4, animal.getAge());
        ps.setString(5, animal.getSize().name());
        ps.setString(6, animal.getTemperament().name());
        ps.setString(7, animal.getActivityLevel().name());
        ps.setInt(8, animal.getDailyCareHours());
        ps.setInt(9, animal.isGoodWithKids() ? 1 : 0);
        ps.setInt(10, animal.isHouseTrained() ? 1 : 0);
        ps.setInt(11, animal.isIndoorOnly() ? 1 : 0);
        ps.setString(12, animal.getStatus().name());

        LocalDate date = animal.getDateRescued();
        if (date == null) {
            ps.setNull(13, java.sql.Types.DATE);
        } else {
            ps.setDate(13, java.sql.Date.valueOf(date));
        }
    }

    private Animal mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("animal_id");
        String name = rs.getString("name");
        AnimalType type = AnimalType.valueOf(
                rs.getString("type").trim().toUpperCase());
        String breed = rs.getString("breed");
        int age = rs.getInt("age");

        Size size = Size.valueOf(
                rs.getString("animal_size").trim().toUpperCase());
        Temperament temperament = Temperament.valueOf(
                rs.getString("temperament").trim().toUpperCase());
        ActivityLevel activity = ActivityLevel.valueOf(
                rs.getString("activity_level").trim().toUpperCase());

        int hours = rs.getInt("daily_care_hours");
        boolean goodWithKids = rs.getInt("good_with_kids") == 1;
        boolean houseTrained = rs.getInt("house_trained") == 1;
        boolean indoorOnly = rs.getInt("indoor_only") == 1;

        AnimalStatus status = AnimalStatus.valueOf(
                rs.getString("status").trim().toUpperCase());

        java.sql.Date sqlDate = rs.getDate("date_rescued");
        LocalDate dateRescued =
                sqlDate == null ? null : sqlDate.toLocalDate();

        switch (type) {
            case DOG:
                return new Dog(id, name, breed, age, size, temperament,
                        activity, hours, goodWithKids, houseTrained,
                        status, dateRescued);

            case CAT:
                return new Cat(id, name, breed, age, size, temperament,
                        activity, hours, goodWithKids, indoorOnly,
                        status, dateRescued);

            case RABBIT:
                return new Rabbit(id, name, breed, age, size, temperament,
                        activity, hours, goodWithKids, indoorOnly,
                        status, dateRescued);

            case BIRD:
                return new Bird(id, name, breed, age, size, temperament,
                        activity, hours, goodWithKids, indoorOnly,
                        status, dateRescued);

            default:
                throw new IllegalArgumentException(
                        "Unsupported animal type: " + type);
        }
    }
}
