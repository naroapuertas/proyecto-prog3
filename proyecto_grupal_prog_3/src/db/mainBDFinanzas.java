//NAROA PUERTAS ZORRILLA
package db;

import java.time.LocalDate;

import domain.Gasto;
import domain.Gasto.TipoGasto;

public class mainBDFinanzas {

	public static void main(String[] args) {
		GestorBDFinanzas gestor = new GestorBDFinanzas();
		gestor.crearBBDD();

		//ahora el presupuesto es de un usuario (usamos el 1 para probar)
		gestor.insertarPresupuesto("2026-12", 500.0, 1);
		int idPres = gestor.obtenerIdPresupuesto("2026-12", 1);

		gestor.insertarGasto(new Gasto("Compra semanal", TipoGasto.COMIDA, 45.50, LocalDate.now(), false), idPres);
		System.out.println("Gastos guardados: " + gestor.obtenerGastos(idPres).size());
	}
}