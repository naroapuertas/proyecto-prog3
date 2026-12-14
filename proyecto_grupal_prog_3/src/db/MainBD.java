package db;

import java.io.File;

///ESTE MAIN HA SIDO GENERADO CON AIG
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import domain.Actividad;
import domain.Gasto;
import domain.Gasto.TipoGasto;
import domain.Tarea;
import domain.Usuario;

public class MainBD {
	public static void main(String[] args) {
		// Borramos la BD anterior si existe para hacer una prueba limpia desde cero
		File bdAnterior = new File("resources/db/sims_universitario.db");
		if (bdAnterior.exists()) {
			bdAnterior.delete();
		}
		
		GestorBD gestor = new GestorBD();
		gestor.crearTablas();
		//System.out.println("=== 1. TABLAS CREADAS CORRECTAMENTE ===\n");
		
		
		/// PRUEBA 1: USUARIOS (Registro, login y salud mental)
		gestor.registrarUsuario("sofia_m", "1234");
		Usuario u = gestor.comprobarLogin("sofia_m", "1234");
		System.out.println("Usuario logueado: " + u.getNombre() + " (ID: " + u.getId() + ", Salud mental: " + u.getSaludMental() + ")");

		gestor.actualizarSaludMental(u.getId(), 75);
		u = gestor.comprobarLogin("sofia_m", "1234");
		System.out.println("Salud mental actualizada en BD: " + u.getSaludMental() + "\n");
		
		/// PRUEBA 2: ACADEMICO (Tareas del usuario)
		Tarea t1 = new Tarea("Programacion III", "Unificar base de datos", LocalDate.of(2026, 12, 18), 4);
		Tarea t2 = new Tarea("Calculo", "Ejercicios tema 4", LocalDate.of(2026, 12, 22), 2);
		gestor.insertarTarea(t1, u.getId());
		gestor.insertarTarea(t2, u.getId());

		t1.setCompletada(true);
		gestor.actualizarCompletada(t1);

		List<Tarea> tareas = gestor.obtenerTareas(u.getId());
		System.out.println("Tareas del usuario (" + tareas.size() + "):");
		for (Tarea t : tareas) {
			System.out.println(" - [" + t.getId() + "] " + t.getAsignatura() + ": " + t.getNombre() + " -> Completada: " + t.isCompletada());
		}

		gestor.borrarTarea(t2.getId());
		System.out.println("Tareas tras borrar una: " + gestor.obtenerTareas(u.getId()).size() + "\n");
		
		/// PRUEBA 3: FINANZAS (Presupuesto y gastos del usuario)
		gestor.insertarPresupuesto("2026-12", 500.0, u.getId());
		int idPres = gestor.obtenerIdPresupuesto("2026-12", u.getId());

		Gasto g1 = new Gasto("Compra supermercado", TipoGasto.COMIDA, 45.50, LocalDate.now(), false);
		Gasto g2 = new Gasto("Abono transporte", TipoGasto.TRANSPORTE, 20.00, LocalDate.now(), true);
		gestor.insertarGasto(g1, idPres);
		gestor.insertarGasto(g2, idPres);

		List<Gasto> gastos = gestor.obtenerGastos(idPres);
		System.out.println("Presupuesto 2026-12: " + gestor.obtenerCantidadPresupuesto(idPres) + " EUR | Gastos (" + gastos.size() + "):");
		for (Gasto g : gastos) {
			System.out.println(" - [" + g.getId() + "] " + g.getConcepto() + ": " + g.getPrecio() + " EUR");
		}

		gestor.borrarGasto(g2.getId());
		System.out.println("Gastos tras borrar uno: " + gestor.obtenerGastos(idPres).size() + "\n");
		
		/// PRUEBA 4: BIENESTAR (Actividades del usuario)
		Actividad a1 = new Actividad("Salir a correr", "Deporte", 15, LocalDateTime.now());
		Actividad a2 = new Actividad("Ver una pelicula", "Ocio", 10, LocalDateTime.now());
		gestor.insertarActividad(a1, u.getId());
		gestor.insertarActividad(a2, u.getId());

		gestor.actualizarNombreActividad(a1.getId(), "Correr 5 km");

		List<Actividad> actividades = gestor.obtenerActividades(u.getId());
		System.out.println("Actividades de bienestar (" + actividades.size() + "):");
		for (Actividad a : actividades) {
			System.out.println(" - [" + a.getId() + "] " + a.getNombre() + " (" + a.getCategoria() + ", +" + a.getImpactoBienestar() + ")");
		}

		gestor.borrarActividad(a2.getId());
		System.out.println("Actividades tras borrar una: " + gestor.obtenerActividades(u.getId()).size());
		//System.out.println("\n=== TODO FUNCIONA CORRECTAMENTE ===");
	}

}
