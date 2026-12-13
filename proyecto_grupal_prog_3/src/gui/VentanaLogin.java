package gui;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import db.GestorBDUsuarios;
import domain.Usuario;

//ventana de login, sale antes que la principal (modal: el main espera a que se cierre)
public class VentanaLogin extends JDialog {

	private static final long serialVersionUID = 1L;
	
	private GestorBDUsuarios gestorUsuarios = new GestorBDUsuarios();
	//si cierra sin entrar se queda en null
	private Usuario usuarioLogueado;
	
	public VentanaLogin() {
		super((JFrame) null, "Iniciar sesión", true);
		gestorUsuarios.crearTablaUsuarios();
		
		//3 filas: usuario, contraseña y botones
		this.setLayout(new GridLayout(3, 2, 10, 10));
		JTextField respuestaUsuario = new JTextField(15);
		JPasswordField respuestaContrasena = new JPasswordField(15);
		JButton botonLogin = new JButton("Iniciar sesión");
		JButton botonRegistro = new JButton("Registrarse");
		this.add(new JLabel("Usuario"));
		this.add(respuestaUsuario);
		this.add(new JLabel("Contraseña"));
		this.add(respuestaContrasena);
		this.add(botonLogin);
		this.add(botonRegistro);
		
		//INICIAR SESION
		botonLogin.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				usuarioLogueado = gestorUsuarios.comprobarLogin(respuestaUsuario.getText(), new String(respuestaContrasena.getPassword()));
				if (usuarioLogueado == null) {
					JOptionPane.showMessageDialog(VentanaLogin.this, "Usuario o contraseña incorrectos", "Error", JOptionPane.ERROR_MESSAGE);
				} else {
					dispose();
				}
			}
		});
		
		//REGISTRARSE (si el nombre ya existe la BD no deja por el UNIQUE y devuelve false)
		botonRegistro.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String nombre = respuestaUsuario.getText();
				String contrasena = new String(respuestaContrasena.getPassword());
				if (nombre.isEmpty() || contrasena.isEmpty() || !gestorUsuarios.registrarUsuario(nombre, contrasena)) {
					JOptionPane.showMessageDialog(VentanaLogin.this, "Datos vacíos o usuario ya existente", "Error", JOptionPane.ERROR_MESSAGE);
					return;
				}
				JOptionPane.showMessageDialog(VentanaLogin.this, "Usuario registrado, ya puedes iniciar sesión", "Registro", JOptionPane.INFORMATION_MESSAGE);
			}
		});
		
		this.pack();
		this.setLocationRelativeTo(null);
	}
	
	public Usuario getUsuarioLogueado() {
		return usuarioLogueado;
	}
}