package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;

public class GestorBDFinanzas {
	protected static final String DATABASE_FILE = "resources/db/sims_universitario.db";
	protected static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;

	//crear db
	public void crearBBDD() {
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING); 
				Statement stmt = con.createStatement()) {
				
			//crear tabla presupuesto
			String sqlPresupuesto = "CREATE TABLE IF NOT EXISTS PRESUPUESTO ("
					+ "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
					+ "MES_ANIO VARCHAR(20) NOT NULL UNIQUE, "
					+ "CANTIDAD DECIMAL NOT NULL);";
			stmt.execute(sqlPresupuesto);
			
		} catch(Exception e) {
			
		}
	}
}
