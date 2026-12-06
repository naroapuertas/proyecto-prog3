package db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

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

}
