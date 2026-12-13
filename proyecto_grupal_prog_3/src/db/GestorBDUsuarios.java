package db;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.File;

import domain.Usuario;

//gestor de la tabla USUARIO: registro e inicio de sesion
public class GestorBDUsuarios {
	//usamos la misma BD que finanzas
	protected static final String DATABASE_FILE = "resources/db/sims_universitario.db";
	protected static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;
	
	//crear tabla USUARIO (el nombre de usuario no se puede repetir, por eso UNIQUE)
	public void crearTablaUsuarios() {
		//si la carpeta de la BD no existe (por ejemplo al clonar el repositorio) la creamos
		new File("resources/db").mkdirs();
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				Statement stmt = con.createStatement()) {
			
			String sqlUsuario = "CREATE TABLE IF NOT EXISTS USUARIO ("
					+ "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
					+ "NOMBRE_USUARIO VARCHAR(30) NOT NULL UNIQUE, "
					+ "CONTRASENA VARCHAR(64) NOT NULL);";
			stmt.execute(sqlUsuario);
			
		} catch (SQLException e) {
			System.err.println("Error al crear la tabla de usuarios: " + e.getMessage());
		}
	}
	
	//para saber si ya hay alguien registrado con ese nombre
	public boolean existeUsuario(String nombreUsuario) {
		boolean existe = false;
		String sqlExiste = "SELECT ID FROM USUARIO WHERE NOMBRE_USUARIO = ?;";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sqlExiste)) {
			pstmt.setString(1, nombreUsuario);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				existe = true;
			}
			rs.close();
		} catch (SQLException e) {
			System.err.println("Error al comprobar si existe el usuario: " + e.getMessage());
		}
		return existe;
	}
	
	//registramos un usuario nuevo, devuelve true si se ha guardado bien
	public boolean registrarUsuario(String nombreUsuario, String contrasena) {
		String sqlInsertar = "INSERT INTO USUARIO (NOMBRE_USUARIO, CONTRASENA) VALUES (?, ?);";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sqlInsertar)) {
			pstmt.setString(1, nombreUsuario);
			//la contraseña no se guarda tal cual, se guarda cifrada
			pstmt.setString(2, cifrarContrasena(contrasena));
			pstmt.executeUpdate();
			return true;
		} catch (SQLException e) {
			System.err.println("Error al registrar el usuario: " + e.getMessage());
			return false;
		}
	}
	
	//comprobamos usuario y contraseña: si estan bien devolvemos el Usuario, si no devolvemos null
	public Usuario comprobarLogin(String nombreUsuario, String contrasena) {
		Usuario usuario = null;
		String sqlLogin = "SELECT ID, NOMBRE_USUARIO FROM USUARIO WHERE NOMBRE_USUARIO = ? AND CONTRASENA = ?;";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sqlLogin)) {
			pstmt.setString(1, nombreUsuario);
			//comparamos con la contraseña cifrada, que es como esta guardada
			pstmt.setString(2, cifrarContrasena(contrasena));
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				usuario = new Usuario(rs.getInt("ID"), rs.getString("NOMBRE_USUARIO"));
			}
			rs.close();
		} catch (SQLException e) {
			System.err.println("Error al comprobar el login: " + e.getMessage());
		}
		return usuario;
	}
	
	//IAG (herramienta: Claude)
	//ciframos la contraseña con SHA-256 para no guardarla en texto plano en la BD
	private String cifrarContrasena(String contrasena) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] bytes = md.digest(contrasena.getBytes(StandardCharsets.UTF_8));
			//pasamos los bytes a texto hexadecimal (2 caracteres por byte)
			StringBuilder sb = new StringBuilder();
			for (byte b : bytes) {
				sb.append(String.format("%02x", b));
			}
			return sb.toString();
		} catch (NoSuchAlgorithmException e) {
			//SHA-256 viene siempre con java, pero por si acaso
			System.err.println("Error al cifrar la contraseña: " + e.getMessage());
			return contrasena;
		}
	}
}