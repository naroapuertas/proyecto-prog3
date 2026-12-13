// MIREN BENITEZ RUIZ

package db;

import domain.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class UsuarioDAO {

    private static final int SALUD_MENTAL_INICIAL = 50;

    private UsuarioDAO() { }

    public static Usuario buscarPorNombre(String nombre) throws SQLException {
        String sql = "SELECT id, nombre, salud_mental FROM usuario WHERE nombre = ?";
        try (Connection con = GestorBDBienestar.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(rs.getInt("id"), rs.getString("nombre"), rs.getInt("salud_mental"));
                }
                return null;
            }
        }
    }

    public static Usuario insertar(String nombre) throws SQLException {
        String sql = "INSERT INTO usuario (nombre, salud_mental) VALUES (?, ?)";
        try (Connection con = GestorBDBienestar.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, SALUD_MENTAL_INICIAL);
            ps.executeUpdate();
        }
        return buscarPorNombre(nombre);
    }

    public static Usuario obtenerOCrear(String nombre) throws SQLException {
        Usuario usuario = buscarPorNombre(nombre);
        return usuario != null ? usuario : insertar(nombre);
    }

    public static void actualizarSaludMental(int idUsuario, int saludMental) throws SQLException {
        String sql = "UPDATE usuario SET salud_mental = ? WHERE id = ?";
        try (Connection con = GestorBDBienestar.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, saludMental);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    public static void eliminar(int idUsuario) throws SQLException {
        String sql = "DELETE FROM usuario WHERE id = ?";
        try (Connection con = GestorBDBienestar.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }
}