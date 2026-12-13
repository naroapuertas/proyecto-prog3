package db;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import domain.Actividad;
import domain.Gasto;
import domain.Gasto.TipoGasto;
import domain.Tarea;
import domain.Usuario;

public class GestorBD {
	private static final String RUTA_BD = "resources/db/sims_universitario.db";
	private static final String URL = "jdbc:sqlite:" + RUTA_BD;
	private static final int SALUD_MENTAL_INICIAL = 50;
	
	/// Metodo para obtener la conexion a la unica base de datos de la aplicacion
		public static Connection conectar() throws SQLException {
			File dir = new File(RUTA_BD).getParentFile();
			if (dir != null && !dir.exists()) {
				dir.mkdirs();
			}
			try {
				Class.forName("org.sqlite.JDBC");
			} catch (ClassNotFoundException e) {
				throw new SQLException("No se encuentra el driver SQLite en el Build Path.", e);
			}
			Connection con = DriverManager.getConnection(URL);
			try (Statement st = con.createStatement()) {
				st.execute("PRAGMA foreign_keys = ON;");
			}
			return con;
		}
		
		/// Crea todas las tablas de la aplicacion en orden (primero USUARIO por las claves ajenas)
		public void crearTablas() {
			String sqlUsuario = "CREATE TABLE IF NOT EXISTS USUARIO ("
					+ "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
					+ "NOMBRE_USUARIO TEXT NOT NULL UNIQUE, "
					+ "CONTRASENA TEXT NOT NULL, "
					+ "SALUD_MENTAL INTEGER NOT NULL DEFAULT 50);";
			
			String sqlTarea = "CREATE TABLE IF NOT EXISTS TAREA ("
					+ "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
					+ "ID_USUARIO INTEGER NOT NULL, "
					+ "ASIGNATURA TEXT NOT NULL, "
					+ "NOMBRE TEXT NOT NULL, "
					+ "FECHA_LIMITE TEXT NOT NULL, "
					+ "NIVEL_ESTRES INTEGER NOT NULL, "
					+ "COMPLETADA INTEGER NOT NULL, "
					+ "FOREIGN KEY (ID_USUARIO) REFERENCES USUARIO(ID) ON DELETE CASCADE);";
			
			String sqlPresupuesto = "CREATE TABLE IF NOT EXISTS PRESUPUESTO ("
					+ "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
					+ "MES_ANIO TEXT NOT NULL, "
					+ "CANTIDAD REAL NOT NULL, "
					+ "ID_USUARIO INTEGER NOT NULL, "
					+ "UNIQUE (MES_ANIO, ID_USUARIO), "
					+ "FOREIGN KEY (ID_USUARIO) REFERENCES USUARIO(ID) ON DELETE CASCADE);";
			
			String sqlGasto = "CREATE TABLE IF NOT EXISTS GASTO ("
					+ "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
					+ "CONCEPTO TEXT NOT NULL, "
					+ "TIPO TEXT NOT NULL, "
					+ "PRECIO REAL NOT NULL, "
					+ "FECHA TEXT NOT NULL, "
					+ "ES_FIJO INTEGER NOT NULL, "
					+ "ID_PRESUPUESTO INTEGER NOT NULL, "
					+ "FOREIGN KEY (ID_PRESUPUESTO) REFERENCES PRESUPUESTO(ID) ON DELETE CASCADE);";
			
			String sqlActividad = "CREATE TABLE IF NOT EXISTS ACTIVIDAD ("
					+ "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
					+ "ID_USUARIO INTEGER NOT NULL, "
					+ "NOMBRE TEXT NOT NULL, "
					+ "CATEGORIA TEXT NOT NULL, "
					+ "IMPACTO INTEGER NOT NULL, "
					+ "FECHA TEXT NOT NULL, "
					+ "FOREIGN KEY (ID_USUARIO) REFERENCES USUARIO(ID) ON DELETE CASCADE);";
			
			try (Connection con = conectar(); Statement st = con.createStatement()) {
				st.execute(sqlUsuario);
				st.execute(sqlTarea);
				st.execute(sqlPresupuesto);
				st.execute(sqlGasto);
				st.execute(sqlActividad);
			} catch (SQLException e) {
				System.err.println("Error al crear las tablas: " + e.getMessage());
			}
		}
		
		/// 1. SECCION USUARIOS (Registro, Login y Salud Mental)
		

		public boolean existeUsuario(String nombreUsuario) {
			String sql = "SELECT ID FROM USUARIO WHERE NOMBRE_USUARIO = ?;";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, nombreUsuario);
				try (ResultSet rs = ps.executeQuery()) {
					return rs.next();
				}
			} catch (SQLException e) {
				System.err.println("Error al comprobar usuario: " + e.getMessage());
				return false;
			}
		}
		
		public boolean registrarUsuario(String nombreUsuario, String contrasena) {
			String sql = "INSERT INTO USUARIO (NOMBRE_USUARIO, CONTRASENA, SALUD_MENTAL) VALUES (?, ?, ?);";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, nombreUsuario);
				ps.setString(2, cifrarContrasena(contrasena));
				ps.setInt(3, SALUD_MENTAL_INICIAL);
				ps.executeUpdate();
				return true;
			} catch (SQLException e) {
				System.err.println("Error al registrar usuario: " + e.getMessage());
				return false;
			}
		}

		private String cifrarContrasena(String contrasena) { //generado con IA
			try {
				MessageDigest md = MessageDigest.getInstance("SHA-256");
				byte[] bytes = md.digest(contrasena.getBytes(StandardCharsets.UTF_8));
				StringBuilder sb = new StringBuilder();
				for (byte b : bytes) {
					sb.append(String.format("%02x", b));
				}
				return sb.toString();
			} catch (NoSuchAlgorithmException e) {
				return contrasena;
			}
		}
		
		
		public Usuario comprobarLogin(String nombreUsuario, String contrasena) {
			String sql = "SELECT ID, NOMBRE_USUARIO, SALUD_MENTAL FROM USUARIO WHERE NOMBRE_USUARIO = ? AND CONTRASENA = ?;";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, nombreUsuario);
				ps.setString(2, cifrarContrasena(contrasena));
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						// Nota: Si tu constructor de Usuario es solo (id, nombre), usa ese y luego setSaludMental
						Usuario u = new Usuario(rs.getInt("ID"), rs.getString("NOMBRE_USUARIO"));
						u.setSaludMental(rs.getInt("SALUD_MENTAL"));
						return u;
					}
				}
			} catch (SQLException e) {
				System.err.println("Error en login: " + e.getMessage());
			}
			return null;
		}
		
		public void actualizarSaludMental(int idUsuario, int saludMental) {
			String sql = "UPDATE USUARIO SET SALUD_MENTAL = ? WHERE ID = ?;";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setInt(1, saludMental);
				ps.setInt(2, idUsuario);
				ps.executeUpdate();
			} catch (SQLException e) {
				System.err.println("Error al actualizar salud mental: " + e.getMessage());
			}
		}
		
		
		
		/// 2. SECCION ACADEMICA (Tareas)
		public void insertarTarea(Tarea t, int idUsuario) {
			String sql = "INSERT INTO TAREA (ID_USUARIO, ASIGNATURA, NOMBRE, FECHA_LIMITE, NIVEL_ESTRES, COMPLETADA) VALUES (?, ?, ?, ?, ?, ?);";
			try (Connection con = conectar();
					PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
				ps.setInt(1, idUsuario);
				ps.setString(2, t.getAsignatura());
				ps.setString(3, t.getNombre());
				ps.setString(4, t.getFechaLimite().toString());
				ps.setInt(5, t.getNivelEstres());
				ps.setInt(6, t.isCompletada() ? 1 : 0);
				ps.executeUpdate();

				try (ResultSet rs = ps.getGeneratedKeys()) {
					if (rs.next()) {
						t.setId(rs.getLong(1));
					}
				}
			} catch (SQLException e) {
				System.err.println("Error al insertar tarea: " + e.getMessage());
			}
		}
		
		public List<Tarea> obtenerTareas(int idUsuario) {
			List<Tarea> lTareas = new ArrayList<>();
			String sql = "SELECT ID, ASIGNATURA, NOMBRE, FECHA_LIMITE, NIVEL_ESTRES, COMPLETADA FROM TAREA WHERE ID_USUARIO = ?;";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setInt(1, idUsuario);
				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						Tarea t = new Tarea(
								rs.getString("ASIGNATURA"),
								rs.getString("NOMBRE"),
								LocalDate.parse(rs.getString("FECHA_LIMITE")),
								rs.getInt("NIVEL_ESTRES"));
						t.setId(rs.getLong("ID"));
						t.setCompletada(rs.getInt("COMPLETADA") == 1);
						lTareas.add(t);
					}
				}
			} catch (SQLException e) {
				System.err.println("Error al obtener tareas: " + e.getMessage());
			}
			return lTareas;
		}
		
		public void actualizarCompletada(Tarea t) {
			String sql = "UPDATE TAREA SET COMPLETADA = ? WHERE ID = ?;";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setInt(1, t.isCompletada() ? 1 : 0);
				ps.setLong(2, t.getId());
				ps.executeUpdate();
			} catch (SQLException e) {
				System.err.println("Error al actualizar tarea: " + e.getMessage());
			}
		}
		
		
		public void borrarTarea(long idTarea) {
			String sql = "DELETE FROM TAREA WHERE ID = ?;";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setLong(1, idTarea);
				ps.executeUpdate();
			} catch (SQLException e) {
				System.err.println("Error al borrar tarea: " + e.getMessage());
			}
		}
		
		/// 3. SECCION FINANZAS (Presupuestos y Gastos)
		public void insertarPresupuesto(String mesAnio, double cantidad, int idUsuario) {
			String sql = "INSERT OR IGNORE INTO PRESUPUESTO (MES_ANIO, CANTIDAD, ID_USUARIO) VALUES (?, ?, ?);";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, mesAnio);
				ps.setDouble(2, cantidad);
				ps.setInt(3, idUsuario);
				ps.executeUpdate();
			} catch (SQLException e) {
				System.err.println("Error al insertar presupuesto: " + e.getMessage());
			}
		}
		
		public int obtenerIdPresupuesto(String mesAnio, int idUsuario) {
			String sql = "SELECT ID FROM PRESUPUESTO WHERE MES_ANIO = ? AND ID_USUARIO = ?;";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, mesAnio);
				ps.setInt(2, idUsuario);
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						return rs.getInt("ID");
					}
				}
			} catch (SQLException e) {
				System.err.println("Error al obtener ID presupuesto: " + e.getMessage());
			}
			return -1;
		}
		
		public double obtenerCantidadPresupuesto(int idPresupuesto) {
			String sql = "SELECT CANTIDAD FROM PRESUPUESTO WHERE ID = ?;";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setInt(1, idPresupuesto);
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						return rs.getDouble("CANTIDAD");
					}
				}
			} catch (SQLException e) {
				System.err.println("Error al obtener cantidad presupuesto: " + e.getMessage());
			}
			return 0;
		}
		
		public void actualizarPresupuesto(int idPresupuesto, double nuevaCantidad) {
			String sql = "UPDATE PRESUPUESTO SET CANTIDAD = ? WHERE ID = ?;";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setDouble(1, nuevaCantidad);
				ps.setInt(2, idPresupuesto);
				ps.executeUpdate();
			} catch (SQLException e) {
				System.err.println("Error al actualizar presupuesto: " + e.getMessage());
			}
		}
		
		public List<String> obtenerMesesUsuario(int idUsuario) {
			List<String> meses = new ArrayList<>();
			String sql = "SELECT MES_ANIO FROM PRESUPUESTO WHERE ID_USUARIO = ? ORDER BY MES_ANIO;";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setInt(1, idUsuario);
				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						meses.add(rs.getString("MES_ANIO"));
					}
				}
			} catch (SQLException e) {
				System.err.println("Error al obtener meses: " + e.getMessage());
			}
			return meses;
		}
		
		public void insertarGasto(Gasto gasto, int idPresupuesto) {
			String sql = "INSERT INTO GASTO (CONCEPTO, TIPO, PRECIO, FECHA, ES_FIJO, ID_PRESUPUESTO) VALUES (?, ?, ?, ?, ?, ?);";
			try (Connection con = conectar();
					PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
				ps.setString(1, gasto.getConcepto());
				ps.setString(2, gasto.getTipo().name());
				ps.setDouble(3, gasto.getPrecio());
				ps.setString(4, gasto.getFecha().toString());
				ps.setInt(5, gasto.isEsFijo() ? 1 : 0);
				ps.setInt(6, idPresupuesto);
				ps.executeUpdate();

				try (ResultSet rs = ps.getGeneratedKeys()) {
					if (rs.next()) {
						gasto.setId(rs.getInt(1));
					}
				}
			} catch (SQLException e) {
				System.err.println("Error al insertar gasto: " + e.getMessage());
			}
		}
		
		public List<Gasto> obtenerGastos(int idPresupuesto) {
			List<Gasto> gastos = new ArrayList<>();
			String sql = "SELECT ID, CONCEPTO, TIPO, PRECIO, FECHA, ES_FIJO FROM GASTO WHERE ID_PRESUPUESTO = ?;";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setInt(1, idPresupuesto);
				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						Gasto g = new Gasto(
								rs.getString("CONCEPTO"),
								TipoGasto.valueOf(rs.getString("TIPO")),
								rs.getDouble("PRECIO"),
								LocalDate.parse(rs.getString("FECHA")),
								rs.getInt("ES_FIJO") == 1);
						g.setId(rs.getInt("ID"));
						gastos.add(g);
					}
				}
			} catch (SQLException e) {
				System.err.println("Error al obtener gastos: " + e.getMessage());
			}
			return gastos;
		}
		
		public void borrarGasto(int idGasto) {
			String sql = "DELETE FROM GASTO WHERE ID = ?;";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setInt(1, idGasto);
				ps.executeUpdate();
			} catch (SQLException e) {
				System.err.println("Error al borrar gasto: " + e.getMessage());
			}
		}
		
		/// 4. SECCION BIENESTAR (Actividades)
		public void insertarActividad(Actividad actividad, int idUsuario) {
			String sql = "INSERT INTO ACTIVIDAD (ID_USUARIO, NOMBRE, CATEGORIA, IMPACTO, FECHA) VALUES (?, ?, ?, ?, ?);";
			try (Connection con = conectar();
					PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
				ps.setInt(1, idUsuario);
				ps.setString(2, actividad.getNombre());
				ps.setString(3, actividad.getCategoria());
				ps.setInt(4, actividad.getImpactoBienestar());
				ps.setString(5, actividad.getFecha().toString());
				ps.executeUpdate();

				try (ResultSet rs = ps.getGeneratedKeys()) {
					if (rs.next()) {
						actividad.setId(rs.getInt(1));
					}
				}
			} catch (SQLException e) {
				System.err.println("Error al insertar actividad: " + e.getMessage());
			}
		}
		
		
		public List<Actividad> obtenerActividades(int idUsuario) {
			List<Actividad> lista = new ArrayList<>();
			String sql = "SELECT ID, NOMBRE, CATEGORIA, IMPACTO, FECHA FROM ACTIVIDAD WHERE ID_USUARIO = ? ORDER BY FECHA;";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setInt(1, idUsuario);
				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						Actividad a = new Actividad(
								rs.getString("NOMBRE"),
								rs.getString("CATEGORIA"),
								rs.getInt("IMPACTO"),
								LocalDateTime.parse(rs.getString("FECHA")));
						a.setId(rs.getInt("ID"));
						lista.add(a);
					}
				}
			} catch (SQLException e) {
				System.err.println("Error al obtener actividades: " + e.getMessage());
			}
			return lista;
		}
		
		public void actualizarNombreActividad(int idActividad, String nuevoNombre) {
			String sql = "UPDATE ACTIVIDAD SET NOMBRE = ? WHERE ID = ?;";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, nuevoNombre);
				ps.setInt(2, idActividad);
				ps.executeUpdate();
			} catch (SQLException e) {
				System.err.println("Error al actualizar actividad: " + e.getMessage());
			}
		}
		
		public void borrarActividad(int idActividad) {
			String sql = "DELETE FROM ACTIVIDAD WHERE ID = ?;";
			try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setInt(1, idActividad);
				ps.executeUpdate();
			} catch (SQLException e) {
				System.err.println("Error al borrar actividad: " + e.getMessage());
			}
		}


}
