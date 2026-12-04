package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import domain.Gasto;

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
			
		} catch(SQLException e) {
			System.err.println("Error al crear la base de datos: " + e.getMessage());
		}
	}
	
	public void insertarPresupuesto(String mesAnio, double cantidad) {
		String sqlInsertar = "INSERT OR IGNORE INTO PRESUPUESTO (MES_ANIO, CANTIDAD) VALUES (?,?)";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING); 
				PreparedStatement pstmt = con.prepareStatement(sqlInsertar)) {
			pstmt.setString(1, mesAnio);
			pstmt.setDouble(2, cantidad);
			pstmt.executeUpdate();	
		} catch(SQLException e) {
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
		} catch(SQLException e) {
			System.err.println("Error al obtener ID del presupuesto: " + e.getMessage());
		}
		return idPresupuesto;
	}
	
	public void insertarGasto(Gasto gasto, int idPresupuesto) {
		String sqlInsertar = "INSERT INTO GASTO (CONCEPTO, TIPO, PRECIO, FECHA, ES_FIJO, ID_PRESUPUESTO) VALUES (?, ?, ?, ?, ?, ?);";		
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING); 
				PreparedStatement pstmt = con.prepareStatement(sqlInsertar)) {
			
			pstmt.setString(1, gasto.getConcepto());
			pstmt.setString(2, gasto.getTipo().name());
			pstmt.setDouble(3, gasto.getPrecio());
			pstmt.setString(4, gasto.getFecha().toString());
			pstmt.setInt(5, gasto.isEsFijo() ? 1 : 0);
			pstmt.setInt(6, idPresupuesto);
			
			pstmt.executeUpdate();
			
		} catch (SQLException e) {
			System.err.println("Error al insertar gasto: " + e.getMessage());
		}
	}
}
