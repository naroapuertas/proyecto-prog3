// MIREN BENITEZ RUIZ

package db;

import domain.Actividad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class ActividadDAO {

    private ActividadDAO() { }

    /** INSERCIÓN: guarda la actividad y le asigna el id que le dio la base de datos. */
    public static void insertar(Actividad actividad, int idUsuario) throws SQLException {
        String sql = "INSERT INTO actividad (usuario_id, nombre, categoria, impacto, fecha) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = GestorBDBienestar.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, actividad.getNombre());
            ps.setString(3, actividad.getCategoria());
            ps.setInt(4, actividad.getImpactoBienestar());
            ps.setString(5, actividad.getFecha().toString());
            ps.executeUpdate();

            // Mismo "con": last_insert_rowid() devuelve el id de la fila que acabamos de insertar
            try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    actividad.setId(rs.getInt(1));
                }
            }
        }
    }

    /** CONSULTA: todas las actividades de un usuario, de la más antigua a la más reciente. */
    public static List<Actividad> listarPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT id, nombre, categoria, impacto, fecha FROM actividad "
                + "WHERE usuario_id = ? ORDER BY fecha";
        List<Actividad> lista = new ArrayList<>();
        try (Connection con = GestorBDBienestar.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Actividad a = new Actividad(rs.getString("nombre"), rs.getString("categoria"),
                            rs.getInt("impacto"), LocalDateTime.parse(rs.getString("fecha")));
                    a.setId(rs.getInt("id"));
                    lista.add(a);
                }
            }
        }
        return lista;
    }

    /** MODIFICACIÓN: cambia el nombre de una actividad. */
    public static void actualizarNombre(int idActividad, String nuevoNombre) throws SQLException {
        String sql = "UPDATE actividad SET nombre = ? WHERE id = ?";
        try (Connection con = GestorBDBienestar.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoNombre);
            ps.setInt(2, idActividad);
            ps.executeUpdate();
        }
    }

    /** BORRADO: elimina una actividad. */
    public static void eliminar(int idActividad) throws SQLException {
        String sql = "DELETE FROM actividad WHERE id = ?";
        try (Connection con = GestorBDBienestar.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idActividad);
            ps.executeUpdate();
        }
    }
}