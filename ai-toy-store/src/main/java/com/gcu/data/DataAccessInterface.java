package com.gcu.data;

import java.util.List;

// Milestone 4: generic DAO (Data Access Object) interface for Spring JDBC
// every data service that talks to MySQL with JdbcTemplate implements this
// so the business layer always has the same CRUD methods to call
public interface DataAccessInterface<T> {

	List<T> findAll();

	// returns null if there is no row with that id
	T findById(Long id);

	// inserts the row and returns it with the new id from MySQL
	T create(T t);

	// returns true if a row was updated
	boolean update(T t);

	// returns true if a row was deleted
	boolean delete(Long id);
}
