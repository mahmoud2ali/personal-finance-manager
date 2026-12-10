package com.personalfinance.infrastructure.persistence.jdbc;

import com.personalfinance.domain.enums.CategoryType;
import com.personalfinance.domain.model.Category;
import com.personalfinance.domain.repository.CategoryRepository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcCategoryRepository implements CategoryRepository {

    private final DataSource dataSource;

    public JdbcCategoryRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void save(Category category) {

        String sql = """
                INSERT INTO categories (name, type)
                VALUES (?, ?)
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, category.getName());
            statement.setString(2, category.getType().name());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save category", e);
        }
    }

    public List<Category> findAll() {

        String sql = "SELECT * FROM categories";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            List<Category> categories = new ArrayList<>();

            while (resultSet.next()) {
                categories.add(mapRow(resultSet));
            }

            return categories;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve categories", e);
        }
    }

    public Category findById(int id) {

        String sql = "SELECT * FROM categories WHERE id = ?";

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
            throw new RuntimeException("Failed to find category", e);
        }
    }

    public Category update(Category category) {

        String sql = """
            UPDATE categories
            SET name = ?, type = ?
            WHERE id = ?
            RETURNING *
            """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, category.getName());
            statement.setString(2, category.getType().name());
            statement.setInt(3, category.getId());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapRow(resultSet);
                }

                return null;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update category", e);
        }
    }

    public void deleteById(int id) {

        String sql = "DELETE FROM categories WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete category", e);
        }
    }

    public boolean existsByNameAndType(String name, CategoryType type) {

        System.out.println(name + " " + type);
        String sql = """
                SELECT EXISTS (
                    SELECT 1 FROM categories
                    WHERE LOWER(name) = LOWER(?) AND type = ?
                )
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setString(2, type.name());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBoolean(1);
                }

                return false;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to check category existence", e);
        }
    }

    public boolean existsById(int id) {

        String sql = """
            SELECT EXISTS (
                SELECT 1
                FROM categories
                WHERE id = ?
            )
            """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getBoolean(1);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to check category existence", e);
        }
    }

    public boolean hasTransactions(int categoryId) {

        String sql = """
            SELECT EXISTS (
                SELECT 1
                FROM transactions
                WHERE category_id = ?
            )
            """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, categoryId);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getBoolean(1);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to check category transactions", e);
        }
    }

    private Category mapRow(ResultSet resultSet) throws SQLException {
        return new Category(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                CategoryType.valueOf(resultSet.getString("type")),
                resultSet.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
