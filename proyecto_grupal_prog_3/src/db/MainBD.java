package db;

import java.io.File;

public class MainBD {
	public static void main(String[] args) {
		// Borramos la BD anterior si existe para hacer una prueba limpia desde cero
		File bdAnterior = new File("resources/db/sims_universitario.db");
		if (bdAnterior.exists()) {
			bdAnterior.delete();
		}
	}

}
