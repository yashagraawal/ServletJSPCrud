package org.servletjspcrud;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserService {

    private final DataSource dataSource;

    public UserService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Users> getAll() {
        String sql = "SELECT id, name, age, email, location FROM users ORDER BY id";
        List<Users> users = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                users.add(mapRow(resultSet));
            }
            return users;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch users", e);
        }
    }

    public Users getById(Integer id) {
        String sql = "SELECT id, name, age, email, location FROM users WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRow(resultSet);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch user by id", e);
        }
    }

    public void create(Users user) {
        String sql = "INSERT INTO users (name, age, email, location) VALUES (?, ?, ?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getName());
            setNullableInt(statement, 2, user.getAge());
            statement.setString(3, user.getEmail());
            statement.setString(4, user.getLocation());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create user", e);
        }
    }

    public void update(Integer id, Users user) {
        String sql = "UPDATE users SET name = ?, age = ?, email = ?, location = ? WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getName());
            setNullableInt(statement, 2, user.getAge());
            statement.setString(3, user.getEmail());
            statement.setString(4, user.getLocation());
            statement.setInt(5, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update user", e);
        }
    }

    public void delete(Integer id) {
        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete user", e);
        }
    }

    private Users mapRow(ResultSet resultSet) throws SQLException {
        Users user = new Users();
        user.setId(resultSet.getInt("id"));

        int age = resultSet.getInt("age");
        user.setAge(resultSet.wasNull() ? null : age);

        user.setName(resultSet.getString("name"));
        user.setEmail(resultSet.getString("email"));
        user.setLocation(resultSet.getString("location"));
        return user;
    }

    private void setNullableInt(PreparedStatement statement, int parameterIndex, Integer value) throws SQLException {
        if (value == null) {
            statement.setNull(parameterIndex, Types.INTEGER);
        } else {
            statement.setInt(parameterIndex, value);
        }
    }
}
