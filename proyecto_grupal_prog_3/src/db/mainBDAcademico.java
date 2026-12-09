package db;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

import domain.Tarea;

public class mainBDAcademico {

	public static void main(String[] args) {
		GestorBDAcademico bd = new GestorBDAcademico();

		/// conexion y creamos tabla
		bd.initBD("data/academico.db");
		bd.crearTablas();

		///tareas de prueba insertadas
		Tarea t1 = new Tarea("Programacion", "Practica BD", LocalDate.of(2026, 12, 15), 4);
		Tarea t2 = new Tarea("Calculo", "Ejercicios tema 3", LocalDate.of(2026, 12, 20), 2);
		bd.insertarTarea(t1);
		bd.insertarTarea(t2);
		System.out.println("ID t1: " + t1.getId());
		System.out.println("ID t2: " + t2.getId());

		///tareas
		List<Tarea> lista = bd.obtenerTareas();
		System.out.println("Tareas en la BD: " + lista.size());
		for (Tarea t : lista) {
			System.out.println(t.getId() + " - " + t.getAsignatura() + ": " + t.getNombre() + " (completada: " + t.isCompletada() + ")");
		}

		///t1 = completada + actualizamos la BD
		t1.setCompletada(true);
		bd.actualizarCompletada(t1);
		System.out.println("Despues de completar t1:");
		for (Tarea t : bd.obtenerTareas()) {
			System.out.println(t.getId() + " - " + t.getNombre() + " -> " + t.isCompletada());
		}

		///borramos t2
		bd.borrarTarea(t2.getId());
		System.out.println("Tareas despues de borrar t2: " + bd.obtenerTareas().size());

		///cerramos la base de datos
		bd.closeBD();
		
		
	}

}
