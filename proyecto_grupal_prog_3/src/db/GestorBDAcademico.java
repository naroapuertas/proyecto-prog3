package db;

import java.beans.Statement;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import domain.Tarea;

public class GestorBDAcademico {

	private Connection con; //nos sirve para conectarnos con la base de datos

	///metodo que realiza la conexion con la base de datos
	public void initBD(String nombreBD) {
		con = null;

		//si la carpeta de la base de datos no existe la creamos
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
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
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

}
