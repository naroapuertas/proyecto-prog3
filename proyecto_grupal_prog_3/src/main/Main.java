package main;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import gui.VentanaPrincipal;
import domain.Usuario;
import gui.VentanaLogin;
public class Main {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			//LOGIN: antes de abrir la aplicacion pedimos usuario y contraseña
			//como es modal, el codigo se queda parado aqui hasta que se cierre
			VentanaLogin login = new VentanaLogin();
			login.setVisible(true);
			Usuario usuario = login.getUsuarioLogueado();
			
			//si ha cerrado el login sin entrar, cerramos el programa
			if (usuario == null) {
				System.exit(0);
			}
			//la unica ventana (JFrame) de toda la aplicacion, el resto de pantallas son JPanel dentro de ella
			JFrame ventana = new JFrame("Sims Universitario - Dashboard Estudiantil");
			VentanaPrincipal principal = new VentanaPrincipal(usuario);
			ventana.add(principal);
			ventana.setSize(900, 680);
			ventana.setLocationRelativeTo(null);
			//que la ventana ocupe toda la pantalla
			ventana.setExtendedState(JFrame.MAXIMIZED_BOTH);
			ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			
			//al cerrar la ventana paramos el hilo de desgaste emocional
			ventana.addWindowListener(new WindowAdapter() {
				@Override
				public void windowClosing(WindowEvent e) {
					principal.detenerHilo();
				}
			});
			ventana.setVisible(true);
		});
	}

}
