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
	}

}
