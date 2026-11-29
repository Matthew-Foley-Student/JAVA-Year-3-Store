package com.gcu.data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.gcu.data.entity.User;

// Milestone 4: data access for the users table using Spring JDBC (JdbcTemplate)
// used by UserService for registration and login
// Spring Boot creates the DataSource and JdbcTemplate from spring.datasource.* in application.properties
@Repository
public class UserDataService implements DataAccessInterface<User> {

	private static final String SELECT_USER = "SELECT user_id, email, password_hash, first_name, last_name, role, "
			+ "phone, username, date_of_birth, created_at, updated_at FROM users";

	private final JdbcTemplate jdbcTemplate;

	public UserDataService(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	// turns one row of the users table into a User object
	private final RowMapper<User> userMapper = (ResultSet rs, int rowNum) -> {
		User user = new User();
		user.setId(rs.getLong("user_id"));
		user.setEmail(rs.getString("email"));
		user.setPasswordHash(rs.getString("password_hash"));
		user.setFirstName(rs.getString("first_name"));
		user.setLastName(rs.getString("last_name"));
		user.setRole(rs.getString("role"));
		user.setPhone(rs.getString("phone"));
		user.setUsername(rs.getString("username"));
		if (rs.getDate("date_of_birth") != null) {
			user.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
		}
		user.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
		user.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
		return user;
	};

	@Override
	public List<User> findAll() {
		return jdbcTemplate.query(SELECT_USER + " ORDER BY user_id", userMapper);
	}

	@Override
	public User findById(Long id) {
		List<User> users = jdbcTemplate.query(SELECT_USER + " WHERE user_id = ?", userMapper, id);
		return users.isEmpty() ? null : users.get(0);
	}

	public User findByEmail(String email) {
		List<User> users = jdbcTemplate.query(SELECT_USER + " WHERE email = ?", userMapper, email);
		return users.isEmpty() ? null : users.get(0);
	}

	public User findByUsername(String username) {
		List<User> users = jdbcTemplate.query(SELECT_USER + " WHERE LOWER(username) = LOWER(?)", userMapper,
				username);
		return users.isEmpty() ? null : users.get(0);
	}

	public boolean emailExists(String email) {
		Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE email = ?", Integer.class,
				email);
		return count != null && count > 0;
	}

	public boolean usernameExists(String username) {
		Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM users WHERE LOWER(username) = LOWER(?)", Integer.class, username);
		return count != null && count > 0;
	}

	// registration: inserts the new user and reads back the AUTO_INCREMENT user_id
	@Override
	public User create(User user) {
		String sql = "INSERT INTO users (email, password_hash, first_name, last_name, role, phone, username, created_at) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
		LocalDateTime now = LocalDateTime.now();
		KeyHolder keyHolder = new GeneratedKeyHolder();
		jdbcTemplate.update(connection -> {
			PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			ps.setString(1, user.getEmail());
			ps.setString(2, user.getPasswordHash());
			ps.setString(3, user.getFirstName());
			ps.setString(4, user.getLastName());
			ps.setString(5, user.getRole() == null ? "CUSTOMER" : user.getRole());
			ps.setString(6, user.getPhone());
			ps.setString(7, user.getUsername());
			ps.setTimestamp(8, Timestamp.valueOf(now));
			return ps;
		}, keyHolder);
		user.setId(keyHolder.getKey().longValue());
		user.setCreatedAt(now);
		return user;
	}

	@Override
	public boolean update(User user) {
		int rows = jdbcTemplate.update(
				"UPDATE users SET email = ?, password_hash = ?, first_name = ?, last_name = ?, role = ?, phone = ?, "
						+ "username = ?, updated_at = ? WHERE user_id = ?",
				user.getEmail(), user.getPasswordHash(), user.getFirstName(), user.getLastName(), user.getRole(),
				user.getPhone(), user.getUsername(), Timestamp.valueOf(LocalDateTime.now()), user.getId());
		return rows == 1;
	}

	@Override
	public boolean delete(Long id) {
		return jdbcTemplate.update("DELETE FROM users WHERE user_id = ?", id) == 1;
	}

	private static LocalDateTime toLocalDateTime(Timestamp timestamp) throws SQLException {
		return timestamp == null ? null : timestamp.toLocalDateTime();
	}
}
