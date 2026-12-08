package db;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

import domain.Tarea;

public class mainBDAcademico {

	public static void main(String[] args) {
		String rutaBD = "data/test_academico.db";

		// Opcional: borramos la BD de prueba anterior para que los IDs siempre empiecen en 1
		File ficheroBD = new File(rutaBD);
		if (ficheroBD.exists()) {
			ficheroBD.delete();
		}

		GestorBDAcademico gestor = new GestorBDAcademico();

		// 1. Conectar y crear tabla
		gestor.initBD(rutaBD);
		gestor.crearTablas();
		System.out.println("1. Base de datos conectada y tabla creada.\n");

		// 2. Insertar dos tareas
		Tarea t1 = new Tarea("Programación III", "Terminar gestor BD", LocalDate.of(2026, 12, 15), 4);
		Tarea t2 = new Tarea("Bases de Datos", "Repasar consultas SQL", LocalDate.of(2026, 12, 20), 2);

		gestor.insertarTarea(t1);
		gestor.insertarTarea(t2);
		System.out.println("2. Tareas insertadas:");
		System.out.println("   -> ID asignado a t1: " + t1.getId());
		System.out.println("   -> ID asignado a t2: " + t2.getId() + "\n");
		
		// 3. Obtener y mostrar tareas
		System.out.println("3. Tareas actuales en la BD:");
		List<Tarea> tareas = gestor.obtenerTareas();
		for (Tarea t : tareas) {
				System.out.println("   - [" + t.getId() + "] " + t.getAsignatura() + ": " + t.getNombre()
				+ " | Fecha: " + t.getFechaLimite() + " | Estrés: " + t.getNivelEstres()
				+ " | Completada: " + t.isCompletada());
				}
				System.out.println();

		// 4. Actualizar estado de completada de la primera tarea
		t1.setCompletada(true);
		gestor.actualizarCompletada(t1);
		System.out.println("4. Tarea 1 marcada como completada. Comprobando en BD:");
		for (Tarea t : gestor.obtenerTareas()) {
				if (t.getId() == t1.getId()) {
					System.out.println("   -> Estado en BD de '" + t.getNombre() + "': completada = " + t.isCompletada() + "\n");
				}
		}
		
		
		// 5. Borrar la segunda tarea
		gestor.borrarTarea(t2.getId());
		System.out.println("5. Tarea 2 borrada. Tareas restantes en la BD: " + gestor.obtenerTareas().size());

		// 6. Cerrar conexión
		gestor.closeBD();
		System.out.println("6. Conexión cerrada correctamente.");
		
	}

}
