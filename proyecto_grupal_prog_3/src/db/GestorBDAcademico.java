//SOFIA MONGE GONZALEZ 

package db;

import java.sql.Statement;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import domain.Tarea;

public class GestorBDAcademico {

	private Connection con; //nos sirve para conectarnos con la base de datos

	///metodo que realiza la conexion con la base de datos
	public void initBD(String nombreBD) {
		con = null;
		
		File dir = new File(nombreBD).getParentFile();
		if (dir != null && !dir.exists()) {
			dir.mkdirs();
		}

		try {
			Class.forName("org.sqlite.JDBC");
			con = DriverManager.getConnection("jdbc:sqlite:" + nombreBD);

		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	public void closeBD() {
		if (con != null) {
			try {
				con.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	///CREAR LA TABLA TAREA CON SEIS CAMPOS: id, asignatura, nombre, fechaLimite, nivelEstres y completada
	///IF NOT EXISTS: si la tabla ya existe no se vuelve a crear, asi los datos se conservan
	///la fecha se guarda como texto (aaaa-mm-dd) y completada como 0 o 1 porque SQLite no tiene boolean
	public void crearTablas() {
		
		String sql = "CREATE TABLE IF NOT EXISTS Tarea ("
				+ "id INTEGER PRIMARY KEY AUTOINCREMENT,"
				+ "asignatura TEXT,"
				+ "nombre TEXT,"
				+ "fechaLimite TEXT,"
				+ "nivelEstres int,"
				+ "completada int);";

		try {
			PreparedStatement ps = con.prepareStatement(sql);
			ps.execute();
			ps.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}
	
	///INSERTAR EN LA TABLA LA INFORMACION DE UNA TAREA
	///despues de insertar, le ponemos a la tarea el id que le ha dado la base de datos
		public void insertarTarea(Tarea t) {
			String sql = "INSERT INTO Tarea(asignatura,nombre,fechaLimite,nivelEstres,completada)VALUES(?,?,?,?,?);";
			try {
				PreparedStatement ps = con.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS);
				ps.setString(1, t.getAsignatura());
				ps.setString(2, t.getNombre());
				ps.setString(3, t.getFechaLimite().toString()); //LocalDate pasada a String
				ps.setInt(4, t.getNivelEstres());
				if (t.isCompletada()) { //boolean pasado a int
					ps.setInt(5, 1);
				} else {
					ps.setInt(5, 0);
				}
				ps.execute();

				ResultSet rs = ps.getGeneratedKeys(); //aqui esta el id generado
				if (rs.next()) {
					t.setId(rs.getLong(1));
				}
				rs.close();
				ps.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		///DEVUELVE UN ARRAYLIST CON TODAS LAS TAREAS QUE HAYA EN LA BASE DE DATOS
		public List<Tarea> obtenerTareas() {
			List<Tarea> lTareas = new ArrayList<Tarea>();
			String sql = "SELECT * FROM Tarea;";
			try {
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery(); //aqui se guarda el resultado de la SELECT
				while (rs.next()) {
					int id = rs.getInt(1);
					String asignatura = rs.getString(2);
					String nombre = rs.getString(3);
					LocalDate fecha = LocalDate.parse(rs.getString(4)); //String pasado a LocalDate
					int nivelEstres = rs.getInt(5);
					int completada = rs.getInt(6);

					Tarea t = new Tarea(asignatura, nombre, fecha, nivelEstres);
					t.setId(id);
					t.setCompletada(completada == 1);
					lTareas.add(t);
				}
				rs.close();
				ps.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			return lTareas;
		}
		
		///MODIFICAR EN LA BASE DE DATOS SI UNA TAREA ESTA COMPLETADA (la busca por su id)
		public void actualizarCompletada(Tarea t) {
			String sql = "UPDATE Tarea SET completada = ? WHERE id = ?;";
			try {
				PreparedStatement ps = con.prepareStatement(sql);
				if (t.isCompletada()) {
					ps.setInt(1, 1);
				} else {
					ps.setInt(1, 0);
				}
				ps.setLong(2, t.getId());
				ps.execute();
				ps.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		///BORRAR DE LA TABLA LA TAREA CUYO id RECIBE (de momento no se usa en la ventana)
		public void borrarTarea(long id) {
			String sql = "DELETE FROM Tarea WHERE id = ?;";
			try (PreparedStatement ps = con.prepareStatement(sql);) {
				ps.setLong(1, id);
				ps.execute();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

}
