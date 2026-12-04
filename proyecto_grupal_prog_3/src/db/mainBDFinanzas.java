package db;

import java.time.LocalDate;

import domain.Gasto;
import domain.Gasto.TipoGasto;

public class mainBDFinanzas {

	public static void main(String[] args) {
		GestorBDFinanzas gestor = new GestorBDFinanzas();
		gestor.crearBBDD();

		gestor.insertarPresupuesto("2026-12", 500.0);
		int idPres = gestor.obtenerIdPresupuesto("2026-12");

		gestor.insertarGasto(new Gasto("Compra semanal", TipoGasto.COMIDA, 45.50, LocalDate.now(), false), idPres);
		System.out.println("Gastos guardados: " + gestor.obtenerGastos(idPres).size());
	}
}