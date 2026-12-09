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
			
			//actualizamos la barra (la GUI siempre desde el hilo de swing con invokeLater)
			int progreso = (i + 1) * 100 / meses.size();
			SwingUtilities.invokeLater(() -> barra.setValue(progreso));
			
			//pausa para que se vea avanzar la barra
			try {
				Thread.sleep(500);
			} catch (InterruptedException e) {
				return;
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