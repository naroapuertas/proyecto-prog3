package db;

import java.io.File;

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
		System.out.println("=== 1. TABLAS CREADAS CORRECTAMENTE ===\n");
		
		
		/// PRUEBA 1: USUARIOS (Registro, login y salud mental)
		gestor.registrarUsuario("sofia_m", "1234");
		Usuario u = gestor.comprobarLogin("sofia_m", "1234");
		System.out.println("Usuario logueado: " + u.getNombre() + " (ID: " + u.getId() + ", Salud mental: " + u.getSaludMental() + ")");

		gestor.actualizarSaludMental(u.getId(), 75);
		u = gestor.comprobarLogin("sofia_m", "1234");
		System.out.println("Salud mental actualizada en BD: " + u.getSaludMental() + "\n");
		
		/// PRUEBA 2: ACADEMICO (Tareas del usuario)
		
	}

}
