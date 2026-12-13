//NAROA PUERTAS ZORRILLA
package gui;

import java.util.List;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;

import db.GestorBDFinanzas;
import domain.Gasto;

//hilo que suma lo gastado en TODOS los meses del usuario sin congelar la ventana
public class HiloAnalisisGastos extends Thread {
	
	private GestorBDFinanzas gestorBD;
	private int idUsuario;
	private JProgressBar barra;
	private JButton boton;
	
	public HiloAnalisisGastos(GestorBDFinanzas gestorBD, int idUsuario, JProgressBar barra, JButton boton) {
		this.gestorBD = gestorBD;
		this.idUsuario = idUsuario;
		this.barra = barra;
		this.boton = boton;
	}
	
	@Override
	public void run() {
		List<String> meses = gestorBD.obtenerMesesUsuario(idUsuario);
		double total = 0;
		
		//recorremos mes a mes y vamos sumando
		for (int i = 0; i < meses.size(); i++) {
			int idPresupuesto = gestorBD.obtenerIdPresupuesto(meses.get(i), idUsuario);
			for (Gasto g : gestorBD.obtenerGastos(idPresupuesto)) {
				total += g.getPrecio();
			}
			
			//cada mes avanza la barra en 10 pasitos para que se vea cargar
			for (int paso = 1; paso <= 10; paso++) {
				int progreso = (i * 10 + paso) * 100 / (meses.size() * 10);
				//la GUI siempre desde el hilo de swing con invokeLater
				SwingUtilities.invokeLater(() -> barra.setValue(progreso));
				try {
					Thread.sleep(150);
				} catch (InterruptedException e) {
					return;
				}
			}
		}
		
		//al acabar enseñamos el resultado y volvemos a activar el boton
		String mensaje = "Total gastado en " + meses.size() + " meses: " + String.format("%.2f", total) + " €";
		SwingUtilities.invokeLater(() -> {
			barra.setValue(100);
			JOptionPane.showMessageDialog(null, mensaje, "Historial de gastos", JOptionPane.INFORMATION_MESSAGE);
			boton.setEnabled(true);
		});
	}
}