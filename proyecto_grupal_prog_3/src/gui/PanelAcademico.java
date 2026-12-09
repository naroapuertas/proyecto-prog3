//SOFIA MONGE GONZALEZ
package gui;

import java.awt.BorderLayout;
import java.awt.Image;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JList;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;

import domain.GestionAcademica;
import domain.Tarea;

public class PanelAcademico extends JPanel {
 
	private GestionAcademica gestion;
	private ModeloTablaEntregas modelo;
	private JTable tabla;
 
	private JTextField txtAsignatura;
	private JTextField txtNombre;
	private JTextField txtFecha;
	private JComboBox<Integer> cmbEstres;
	private JButton btnAnadir;
	private JTextField txtBuscar;
	
	private JLabel lblUrgentes;
	private JLabel lblCuentaAtras;
 
	public PanelAcademico(GestionAcademica gestion) {
		this.gestion = gestion;
		setLayout(new BorderLayout());
 
		//NORTE: formulario para añadir tareas
		JPanel panelFormulario = new JPanel();
		txtAsignatura = new JTextField(10);
		txtNombre = new JTextField(10);
		txtFecha = new JTextField(8);
		cmbEstres = new JComboBox<Integer>(new Integer[] { 1, 2, 3, 4, 5 });
		btnAnadir = new JButton("Añadir");
		
		//iconos de combo box
				//ponemos una imagen en cada opcion del desplegable: 
				cmbEstres.setRenderer(new DefaultListCellRenderer() {
					@Override
					public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
						JLabel etiqueta = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
						if (value != null) {
							Integer nivelEstres = (Integer) value;
							//tamaño de la imagen del png, modificar
							etiqueta.setIcon(new ImageIcon(new ImageIcon("resources/images/estres" + nivelEstres + ".png").getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH)));
						}
						return etiqueta;
					}
				});
 
		panelFormulario.add(new JLabel("Asignatura:"));
		panelFormulario.add(txtAsignatura);
		panelFormulario.add(new JLabel("Entrega:"));
		panelFormulario.add(txtNombre);
		panelFormulario.add(new JLabel("Fecha (dd/MM/yyyy):"));
		panelFormulario.add(txtFecha);
		panelFormulario.add(new JLabel("Estrés:"));
		panelFormulario.add(cmbEstres);
		panelFormulario.add(btnAnadir);
		add(panelFormulario, BorderLayout.NORTH);
		
		
		
		/// SUR: panel inferior para mostrar la información de los hilos
		JPanel panelSur = new JPanel(new BorderLayout());
		lblUrgentes = new JLabel("Entregas urgentes (2 días o menos): 0");
		lblCuentaAtras = new JLabel("Calculando próxima entrega...");

		panelSur.add(lblUrgentes, BorderLayout.WEST);
		panelSur.add(lblCuentaAtras, BorderLayout.EAST);
		add(panelSur, BorderLayout.SOUTH);

				
		iniciarHiloVigilante();
		iniciarHiloCuentaAtras();
 
		//CENTRO: tabla
		JPanel panelCentro = new JPanel(new BorderLayout());
 
		JPanel panelBusqueda = new JPanel();
		txtBuscar = new JTextField(15);
		panelBusqueda.add(new JLabel("Buscar:"));
		panelBusqueda.add(txtBuscar);
		panelCentro.add(panelBusqueda, BorderLayout.NORTH);
 
		modelo = new ModeloTablaEntregas(gestion.getTareasOrdenadas());
		tabla = new JTable(modelo);
		tabla.setRowHeight(22);
 
		//renderer: pinta cada fila segun la urgencia de la tarea
		tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				Tarea t = modelo.getTareaEn(row);
 
				if (isSelected) {
					c.setBackground(table.getSelectionBackground());
					c.setForeground(table.getSelectionForeground());
				} else if (t.isCompletada()) {
					c.setBackground(Color.WHITE);
					c.setForeground(Color.GRAY);
				} else {
					c.setForeground(Color.BLACK);
					switch (t.getUrgencia()) {
					case URGENTE:
						c.setBackground(new Color(255, 170, 170)); //rojo
						break;
					case MEDIA:
						c.setBackground(new Color(255, 240, 150)); //amarillo
						break;
					default:
						c.setBackground(new Color(180, 235, 180)); //verde
						break;
					}
				}
				return c;
			}
		});
 
		panelCentro.add(new JScrollPane(tabla), BorderLayout.CENTER);
		add(panelCentro, BorderLayout.CENTER);
 
		
 
		//boton añadir
		btnAnadir.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				try {
					String asignatura = txtAsignatura.getText();
					String nombre = txtNombre.getText();
					DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
					LocalDate fecha = LocalDate.parse(txtFecha.getText().trim(), formato);
					int estres = (Integer) cmbEstres.getSelectedItem();

					Tarea nueva = new Tarea(asignatura, nombre, fecha, estres);
					gestion.anadirTarea(nueva);
					actualizarTabla();

					
					txtAsignatura.setText("");
					txtNombre.setText("");
					txtFecha.setText("");
					cmbEstres.setSelectedIndex(0);
					} catch (DateTimeParseException ex) {
					JOptionPane.showMessageDialog(PanelAcademico.this, "Formato de fecha incorrecto. Usa dd/MM/yyyy", "Error", JOptionPane.ERROR_MESSAGE);
					}
			}
		});
 
		//KeyListener busqueda: filtra la tabla segun se va escribiendo
		txtBuscar.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				actualizarTabla();
			}
		});
 
		//doble clic en una fila: marca la tarea como completada
		tabla.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) {
					int fila = tabla.rowAtPoint(e.getPoint());
					if (fila >= 0) {
						Tarea t = modelo.getTareaEn(fila);
						gestion.completarTarea(t);
						actualizarTabla();
					}
				}
			}
		});
	}
		
		
		
		///4-12-2026 creo el hilo 1: con el objetivo de que sea el vigilante de entregas urgentes.Cada 5 segundos cuenta las tareas urgentes sin completar
		private void iniciarHiloVigilante() {
			Thread hiloVigilante = new Thread(new Runnable() {
				@Override
				public void run() {
					while (true) {
						int urgentes = 0;
						for (Tarea t : gestion.getTareasOrdenadas()) {
							if (!t.isCompletada() && t.getUrgencia() == Tarea.Urgencia.URGENTE) {
								urgentes++;
							}
						}

						lblUrgentes.setText("Entregas urgentes (2 días o menos): " + urgentes);
						if (urgentes > 0) {
							lblUrgentes.setForeground(Color.RED);
						} else {
							lblUrgentes.setForeground(Color.BLACK);
						}
						tabla.repaint();

						try {
							Thread.sleep(5000);
						} catch (InterruptedException e) {
							e.printStackTrace();
						}
					}
				}

			});
			
			hiloVigilante.start();
		}
		
		///5-12-2026 creo el hilo 2: con el objetivo de crear una cuenta atras hasta las proximas entregas
		private void iniciarHiloCuentaAtras() {
			Thread hiloCuentaAtras = new Thread(new Runnable() {
				@Override
				public void run() {
					while (true) {
						LocalDateTime ahora = LocalDateTime.now();
						String texto = "No hay entregas pendientes";
						
						for (Tarea t : gestion.getTareasOrdenadas()) {
							LocalDateTime limite = t.getFechaLimite().atTime(23, 59, 59);
							if (!t.isCompletada() && limite.isAfter(ahora)) {
								Duration d = Duration.between(ahora, limite);
								texto = "Próxima entrega: " + t.getNombre() + " - quedan " + d.toDays() + " d "
										+ String.format("%02d h %02d min %02d s", d.toHours() % 24, d.toMinutes() % 60,
												d.getSeconds() % 60);
								break;
							}
						}

						final String textoFinal = texto;
						lblCuentaAtras.setText(texto);

						try {
							Thread.sleep(1000);
						} catch (InterruptedException e) {
							e.printStackTrace();
						}
					}
				}
			});
			 hiloCuentaAtras.start();		}
						
		
		
	
 
	//vuelve a cargar la tabla con las tareas que coinciden con el texto de busqueda
	private void actualizarTabla() {
		modelo.setTareas(gestion.filtrar(txtBuscar.getText()));
	}

 

}