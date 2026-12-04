package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class GestorBDFinanzas {
	protected static final String DATABASE_FILE = "resources/db/sims_universitario.db";
	protected static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;

	//crear db
	public void crearBBDD() {
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING); 
				Statement stmt = con.createStatement()) {
				
			//crear tabla PRESUPUESTO
			String sqlPresupuesto = "CREATE TABLE IF NOT EXISTS PRESUPUESTO ("
					+ "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
					+ "MES_ANIO VARCHAR(20) NOT NULL UNIQUE, "
					+ "CANTIDAD DECIMAL NOT NULL);";
			stmt.execute(sqlPresupuesto);
			
			//tabla GASTO relacionada con PRESUPUESTO
			String sqlGasto = "CREATE TABLE IF NOT EXISTS GASTO ("
					+ "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
					+ "CONCEPTO VARCHAR(50) NOT NULL, "
					+ "TIPO VARCHAR(20) NOT NULL, "
					+ "PRECIO DECIMAL NOT NULL, "
					+ "FECHA DATE NOT NULL, "
					+ "ES_FIJO INT NOT NULL, "
					+ "ID_PRESUPUESTO INT, "
					+ "FOREIGN KEY (ID_PRESUPUESTO) REFERENCES PRESUPUESTO(ID));";
			stmt.execute(sqlGasto);
			
		} catch(Exception e) {
			
		}
	}
	
	public void insertarPresupuesto(String mesAnio, double cantidad) {
		String sqlInsertar = "INSERT OR IGNORE INTO PRESUPUESTO (MES_ANIO, CANTIDAD) VALUES (?,?)";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING); 
				PreparedStatement pstmt = con.prepareStatement(sqlInsertar)) {
			pstmt.setString(1, mesAnio);
			pstmt.setDouble(2, cantidad);
			pstmt.executeUpdate();	
		} catch(Exception e) {
			System.err.println("Error al insertar presupuesto: " + e.getMessage());
		}
	}
	
	public int obtenerIdPresupuesto(String mesAnio) {
		int idPresupuesto = -1;
		String sqlObtenerId = "SELECT ID FROM PRESUPUESTO WHERE MES_ANIO = ?";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING); 
				PreparedStatement pstmt = con.prepareStatement(sqlObtenerId)) {
			pstmt.setString(1, mesAnio);	
			ResultSet rs = pstmt.executeQuery();
				if(rs.next()) {
					idPresupuesto = rs.getInt("ID");
				}
				rs.close();
		} catch(Exception e) {
			System.err.println("Error al insertar presupuesto: " + e.getMessage());
		}
		return idPresupuesto;
	}
}
