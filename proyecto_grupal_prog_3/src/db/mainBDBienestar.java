// MIREN BENITEZ RUIZ

package db;

import domain.Actividad;
import domain.Usuario;

import java.sql.SQLException;
import java.util.List;

public class mainBDBienestar {

    public static void main(String[] args) {
        try {
            GestorBDBienestar.crearTablas();
            System.out.println("1. Tablas creadas (o ya existían).");

            Usuario usuario = UsuarioDAO.obtenerOCrear("usuario_prueba");
            System.out.println("2. Usuario: " + usuario);

            Actividad correr = new Actividad("Correr 5 km", "Deporte", 20);
            Actividad cine = new Actividad("Ir al cine", "Ocio", 10);
            ActividadDAO.insertar(correr, usuario.getId());
            ActividadDAO.insertar(cine, usuario.getId());
            System.out.println("3. Insertadas 2 actividades (ids " + correr.getId() + " y " + cine.getId() + ").");

            mostrar("4. Actividades guardadas", ActividadDAO.listarPorUsuario(usuario.getId()));

            ActividadDAO.actualizarNombre(correr.getId(), "Correr 10 km");
            UsuarioDAO.actualizarSaludMental(usuario.getId(), 80);
            System.out.println("5. Modificados el nombre de una actividad y la salud mental (80).");
            mostrar("   Actividades ahora", ActividadDAO.listarPorUsuario(usuario.getId()));
            System.out.println("   " + UsuarioDAO.buscarPorNombre("usuario_prueba"));

            ActividadDAO.eliminar(cine.getId());
            mostrar("6. Tras borrar 'Ir al cine'", ActividadDAO.listarPorUsuario(usuario.getId()));

            UsuarioDAO.eliminar(usuario.getId());
            System.out.println("7. Usuario de prueba eliminado (con sus actividades).");
            System.out.println("TODO CORRECTO.");
        } catch (SQLException e) {
            System.err.println("Error con la base de datos: " + e.getMessage());
        }
    }

    private static void mostrar(String titulo, List<Actividad> lista) {
        System.out.println(titulo + " (" + lista.size() + "):");
        for (Actividad a : lista) {
            System.out.println("   - [" + a.getId() + "] " + a);
        }
    }
}