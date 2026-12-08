package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import domain.Gasto;
import domain.Gasto.TipoGasto;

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
	
	public List<Gasto> obtenerGastos(int idPresupuesto) {
		List<Gasto> gastos = new ArrayList<>();
		String sqlSelect = "SELECT ID, CONCEPTO, TIPO, PRECIO, FECHA, ES_FIJO FROM GASTO WHERE ID_PRESUPUESTO = ?;";		
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING); 
				PreparedStatement pstmt = con.prepareStatement(sqlSelect)) {
			
			pstmt.setInt(1, idPresupuesto);	
			ResultSet rs = pstmt.executeQuery();
			
			while (rs.next()) {
				String concepto = rs.getString("CONCEPTO");
				TipoGasto tipo = TipoGasto.valueOf(rs.getString("TIPO"));
				double precio = rs.getDouble("PRECIO");
				LocalDate fecha = LocalDate.parse(rs.getString("FECHA"));
				boolean esFijo = rs.getInt("ES_FIJO") == 1;
				
				Gasto g = new Gasto(concepto, tipo, precio, fecha, esFijo);
				gastos.add(g);
			}
			rs.close();
			
		} catch (SQLException e) {
			System.err.println("Error al obtener los gastos: " + e.getMessage());
		}
		return gastos;
	}
	
	public void actualizarPresupuesto(int idPresupuesto, double nuevaCantidad) {
		String sqlUpdate = "UPDATE PRESUPUESTO SET CANTIDAD = ? WHERE ID = ?;";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING); 
				PreparedStatement pstmt = con.prepareStatement(sqlUpdate)) {
			
			pstmt.setDouble(1, nuevaCantidad);
			pstmt.setInt(2, idPresupuesto);
			pstmt.executeUpdate();
			
		} catch (SQLException e) {
			System.err.println("Error al actualizar el presupuesto: " + e.getMessage());
		}
	}
	
	public void borrarGasto(int idGasto) {
		String sqlDelete = "DELETE FROM GASTO WHERE ID = ?;";	
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING); 
				PreparedStatement pstmt = con.prepareStatement(sqlDelete)) {
			
			pstmt.setInt(1, idGasto);
			pstmt.executeUpdate();
			
		} catch (SQLException e) {
			System.err.println("Error al borrar el gasto: " + e.getMessage());
		}
	}
	
	//Para que al abrir la ventana recupere también el importe del presupuesto guardado en BD
	public double obtenerCantidadPresupuesto(int idPresupuesto) {
		double cantidad = 0;
		String sql = "SELECT CANTIDAD FROM PRESUPUESTO WHERE ID = ?;";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setInt(1, idPresupuesto);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				cantidad = rs.getDouble("CANTIDAD");
			}
			rs.close();
		} catch (SQLException e) {
			System.err.println("Error al obtener cantidad del presupuesto: " + e.getMessage());
		}
		return cantidad;
	}



	
	
}
