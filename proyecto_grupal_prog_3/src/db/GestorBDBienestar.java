// MIREN BENITEZ RUIZ

package db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;


public class GestorBDBienestar {

    private static final String RUTA_BD = "resources/db/bienestar.db";
    private static final String URL = "jdbc:sqlite:" + RUTA_BD;

    private static final String SQL_TABLA_USUARIO =
            "CREATE TABLE IF NOT EXISTS usuario ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "nombre TEXT NOT NULL UNIQUE, "
            + "salud_mental INTEGER NOT NULL DEFAULT 50)";

    private static final String SQL_TABLA_ACTIVIDAD =
            "CREATE TABLE IF NOT EXISTS actividad ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "usuario_id INTEGER NOT NULL, "
            + "nombre TEXT NOT NULL, "
            + "categoria TEXT NOT NULL, "
            + "impacto INTEGER NOT NULL, "
            + "fecha TEXT NOT NULL, "
            + "FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE)";

    private GestorBDBienestar() { }

    public static Connection conectar() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encuentra el driver de SQLite. Comprueba que el .jar de la "
                    + "carpeta lib está añadido al Build Path del proyecto.", e);
        }
        try {
            Path carpeta = Paths.get(RUTA_BD).getParent();
            if (carpeta != null) {
                Files.createDirectories(carpeta);
            }
        } catch (IOException e) {
            throw new SQLException("No se pudo crear la carpeta de la base de datos: " + e.getMessage(), e);
        }

        Connection con = DriverManager.getConnection(URL);
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON"); // SQLite no comprueba las claves ajenas si no se activa
        } catch (SQLException e) {
            con.close();
            throw e;
        }
        return con;
    }

    public static void crearTablas() throws SQLException {
        try (Connection con = conectar(); Statement st = con.createStatement()) {
            st.execute(SQL_TABLA_USUARIO);
            st.execute(SQL_TABLA_ACTIVIDAD);
        }
    }
}