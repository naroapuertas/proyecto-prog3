package db;

import java.time.LocalDate;
import java.util.List;

import domain.Tarea;

public class mainBDAcademico {
	public static void main(String[] args) {
		GestorBDAcademico gestor = new GestorBDAcademico();
		gestor.initBD("data/academico.db"); // Crea la carpeta 'data' y el archivo si no existen
		gestor.crearTablas();

		Tarea t1 = new Tarea("Programación", "Terminar BD", LocalDate.now().plusDays(3), 4);
		gestor.insertarTarea(t1);
		System.out.println("ID asignado: " + t1.getId());

		List<Tarea> tareas = gestor.obtenerTareas();
		System.out.println("Tareas en BD: " + tareas.size());

		gestor.closeBD();
	}

}
