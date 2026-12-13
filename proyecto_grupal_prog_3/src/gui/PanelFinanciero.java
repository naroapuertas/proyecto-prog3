//NAROA PUERTAS ZORRILLA
package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.ParseException;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.text.MaskFormatter;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import db.GestorBDFinanzas;
import domain.Gasto.TipoGasto;
import domain.GestionFinanciera;
import domain.Gasto;
import java.awt.Component;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JList;
import java.awt.Color;
import java.awt.Cursor;
//nuestro panel financiero
public class PanelFinanciero extends JPanel {

	private static final long serialVersionUID = 1L;
	
	private GestionFinanciera gestion;
	private GestorBDFinanzas gestorBD;
	private int idPresupuestoActual;
	private String mesAnioActual;
	private int idUsuario;
	
	public PanelFinanciero(GestionFinanciera gestion, int idUsuario) {
		super();
		this.gestion = gestion;
		this.idUsuario = idUsuario;
		//BD		this.idPresupuestoActual = gestorBD.obtenerIdPresupuesto(mesAnioActual, idUsuario);
		//activamos la bd
		this.gestorBD = new GestorBDFinanzas();
		this.gestorBD.crearBBDD();
		
		//buscar el presupuesto de la fecha actual
		this.mesAnioActual = LocalDate.now().toString().substring(0, 7);
		this.idPresupuestoActual = gestorBD.obtenerIdPresupuesto(mesAnioActual, idUsuario);
		
		//saber si es nuevo presupuesto o ya estaba
		if (idPresupuestoActual == -1) {
			gestorBD.insertarPresupuesto(mesAnioActual, gestion.getPresupuestoMensual(), idUsuario);
			this.idPresupuestoActual = gestorBD.obtenerIdPresupuesto(mesAnioActual, idUsuario);
		} else {
			gestion.setPresupuestoMensual(gestorBD.obtenerCantidadPresupuesto(idPresupuestoActual));
			for (Gasto g : gestorBD.obtenerGastos(idPresupuestoActual)) {
				gestion.registrarGasto(g);
			}
		}
		//LAYOUTS
		//definimos tipo de layout
		this.setLayout(new BorderLayout());
		//margen alrededor para que no quede todo pegado al borde
		this.setBorder(BorderFactory.createEmptyBorder(10, 30, 20, 30));
		
		//escribimos el titulo en un jlabel
		JLabel titulo = new JLabel("Módulo financiero");
		//lo ponemos centrado, grande y en negrita
		titulo.setHorizontalAlignment(SwingConstants.CENTER);
		titulo.setFont(new Font("SansSerif", Font.BOLD, 26));
		//color del titulo (mostaza oscuro
		titulo.setForeground(new Color(150, 110, 0));
		
		//añadimos titulo al jpanel, arriba
		this.add(titulo, BorderLayout.NORTH);	
		
		//creamos 3 jlabel que digan lo gastado, lo restante y el porcentaje(String.format para que solo enseñe dos decimales)
		JLabel gastado = new JLabel("Gastado: " + String.format("%.2f",  gestion.getTotalGastado()));
		JLabel restante = new JLabel("Restante: " + String.format("%.2f",  gestion.getRestante()) );
		JLabel porcentaje = new JLabel("Porcentaje: " + String.format("%.2f",  gestion.getPorcentajeRestante()) );
		
		//queremos añadir los jlabel al panel, pero como cada zona solo guarda un componente, solo se veria el ultimo que añadimos:
		//entonces creamos un panel para añadirlos
		JPanel panelResumen = new JPanel(new GridLayout(3, 1));
		
		//los añadimos a este panel
		panelResumen.add(gastado);
		panelResumen.add(restante);
		panelResumen.add(porcentaje);
		
		//letra mas grande y un borde con titulo para el resumen
		Font fuenteResumen = new Font("SansSerif", Font.PLAIN, 20);
		gastado.setFont(fuenteResumen);
		restante.setFont(fuenteResumen);
		porcentaje.setFont(fuenteResumen);
		pintarRestante(restante);
		panelResumen.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createTitledBorder("Resumen del mes"),
				BorderFactory.createEmptyBorder(10, 20, 10, 20)));
		
		//CUESTIONARIO DE LA PARTE WEST
		
		//creamos el panel, queremos dos columnas(nombre pregunta y respuesta) y 5 filas(5 datos)
		JPanel panelCuestionario = new JPanel(new GridLayout(6, 2));
		//borde con titulo para el cuestionario
		panelCuestionario.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createTitledBorder("Nuevo gasto"),
				BorderFactory.createEmptyBorder(10, 10, 10, 10)));
		
		//vamos añadiendo las opciones
		JLabel concepto = new JLabel("Concepto");
		panelCuestionario.add(concepto);
		JTextField respuestaConcepto = new JTextField(15);
		panelCuestionario.add(envolver(respuestaConcepto));
		JLabel tipo = new JLabel("Tipo");
		panelCuestionario.add(tipo);
		JComboBox<TipoGasto> respuestaTipo = new JComboBox<>(TipoGasto.values());
		
		//iconos de combo box
		//ponemos una imagen en cada opcion del desplegable: resources/images/comida.png, ocio.png...
		respuestaTipo.setRenderer(new DefaultListCellRenderer() {
			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
				JLabel etiqueta = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
				if (value != null) {
					TipoGasto tipoOpcion = (TipoGasto) value;
					String ruta = "resources/images/" + tipoOpcion.name().toLowerCase() + ".png";
					System.out.println("Ruta: [" + ruta + "] | Existe: " + new java.io.File(ruta).exists() + " | Bytes: " + new java.io.File(ruta).length());
					//tamaño de la imagen del png, modificar
					etiqueta.setIcon(new ImageIcon(new ImageIcon("resources/images/" + tipoOpcion.name().toLowerCase() + ".png").getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH)));
				}
				return etiqueta;
			}
		});
		
		panelCuestionario.add(envolver(respuestaTipo));
		JLabel importe = new JLabel("Importe");
		panelCuestionario.add(importe);
		JTextField respuestaImporte = new JTextField(8);
		panelCuestionario.add(envolver(respuestaImporte));
		JLabel fecha = new JLabel("Fecha");
		panelCuestionario.add(fecha);
		JFormattedTextField respuestaFecha = crearCampoFecha();
		panelCuestionario.add(envolver(respuestaFecha));
		//mensajitos de ayuda al pasar el raton por encima
		respuestaConcepto.setToolTipText("Por ejemplo: Bocata, Gimnasio, Libros...");
		respuestaImporte.setToolTipText("Usa punto para los decimales, por ejemplo 12.5");
		respuestaFecha.setToolTipText("Formato aaaa-mm-dd, no puede ser futura");
		
		JLabel esFijo = new JLabel("Es fijo");
		panelCuestionario.add(esFijo);
		JCheckBox respuestaEsFijo = new JCheckBox();
		respuestaEsFijo.setToolTipText("Márcalo si se repite cada mes (alquiler, gimnasio...)");
		panelCuestionario.add(envolver(respuestaEsFijo));
		JLabel vacio = new JLabel(" ");
		panelCuestionario.add(vacio);
		JButton botonRegistrarGasto = new JButton("Registrar gasto");
		//boton amarillo como el de finanzas del menu, en negrita y con la mano al pasar el raton
		botonRegistrarGasto.setBackground(new Color(255, 240, 150));
		botonRegistrarGasto.setFont(botonRegistrarGasto.getFont().deriveFont(Font.BOLD));
		botonRegistrarGasto.setCursor(new Cursor(Cursor.HAND_CURSOR));
		panelCuestionario.add(envolver(botonRegistrarGasto));
		//PANEL CENTRAL: cuestionario a la izquierda y resumen a la derecha, los dos en medio de la pantalla
		//GridBagLayout centra lo que metemos en medio del espacio libre
		JPanel panelCentral = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		//separacion entre las dos cajas
		gbc.insets = new Insets(0, 25, 0, 25);
		//las dos cajas con la misma altura
		gbc.fill = GridBagConstraints.VERTICAL;
		//ancho fijo para el resumen (si no cambia de tamaño al salir el texto del raton)
		panelResumen.setPreferredSize(new Dimension(420, 0));
		panelCentral.add(panelCuestionario, gbc);
		panelCentral.add(panelResumen, gbc);
		this.add(panelCentral, BorderLayout.CENTER);
		botonRegistrarGasto.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				//leemos el concepto, no puede estar vacio
				String conceptoGasto = respuestaConcepto.getText();
				if (conceptoGasto.isEmpty()) {
					JOptionPane.showMessageDialog(null, "El concepto no puede estar vacío", "Error", JOptionPane.ERROR_MESSAGE);
					return;
				}
				
				//leemos el importe, tiene que ser un numero (si no es un numero da NumberFormatException)
				double importeGasto;
				try {
					importeGasto = Double.parseDouble(respuestaImporte.getText());
				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(null, "El importe debe ser un número (con punto para los decimales, por ejemplo 12.5)", "Error", JOptionPane.ERROR_MESSAGE);
					return;
				}
				
				//el importe tiene que ser mayor que 0
				if (importeGasto <= 0) {
					JOptionPane.showMessageDialog(null, "El importe debe ser mayor que 0", "Error", JOptionPane.ERROR_MESSAGE);
					return;
				}
				
				//leemos la fecha, tiene que tener el formato aaaa-mm-dd
				LocalDate fechaGasto;
				try {
					fechaGasto = LocalDate.parse(respuestaFecha.getText());
				} catch (DateTimeParseException ex) {
					JOptionPane.showMessageDialog(null, "La fecha debe tener el formato aaaa-mm-dd (por ejemplo 2026-11-15)", "Error", JOptionPane.ERROR_MESSAGE);
					return;
				}
				
				//la fecha no puede ser futura
				if (fechaGasto.isAfter(LocalDate.now())) {
					JOptionPane.showMessageDialog(null, "La fecha no puede ser futura", "Error", JOptionPane.ERROR_MESSAGE);
					return;
				}
				
				//si el gasto es mayor que lo que nos queda, preguntamos si quiere registrarlo igualmente
				if (importeGasto > gestion.getRestante()) {
					int opcion = JOptionPane.showConfirmDialog(null, "Este gasto supera lo que te queda del presupuesto. ¿Quieres registrarlo igualmente?", "Presupuesto superado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
					if (opcion != JOptionPane.YES_OPTION) {
						return;
					}
				}
				
				//creamos el gasto con los datos del formulario y lo registramos en la gestion
				TipoGasto tipoGasto = (TipoGasto) respuestaTipo.getSelectedItem();
				Gasto nuevoGasto = new Gasto(conceptoGasto, tipoGasto, importeGasto, fechaGasto, respuestaEsFijo.isSelected());
				gestion.registrarGasto(nuevoGasto);
				//lo registramos en la BD
				gestorBD.insertarGasto(nuevoGasto, idPresupuestoActual);
				
				//actualizamos los 3 labels del resumen
				gastado.setText("Gastado: " + String.format("%.2f", gestion.getTotalGastado()));
				restante.setText("Restante: " + String.format("%.2f", gestion.getRestante()));
				pintarRestante(restante);
				porcentaje.setText("Porcentaje: " + String.format("%.2f", gestion.getPorcentajeRestante()));
				
				//dejamos el formulario limpio
				respuestaConcepto.setText("");
				respuestaImporte.setText("");
				respuestaTipo.setSelectedIndex(0);
				respuestaFecha.setText(LocalDate.now().toString());
				respuestaEsFijo.setSelected(false);
				
				//avisamos: si queda menos del 50% es un aviso, si no un mensaje normal
				if (gestion.getPorcentajeRestante() < 50) {
					JOptionPane.showMessageDialog(null, "Atención: te queda menos del 50% de tu presupuesto mensual", "Aviso", JOptionPane.WARNING_MESSAGE);
				} else {
					JOptionPane.showMessageDialog(null, "Gasto registrado correctamente", "Gasto registrado", JOptionPane.INFORMATION_MESSAGE);
				}
			}
		});
		
		//FILA PARA FIJAR EL PRESUPUESTO (va abajo porque arriba ya esta el titulo)
		JLabel presupuesto = new JLabel("Presupuesto mensual:");
		JTextField respuestaPresupuesto = new JTextField("" + gestion.getPresupuestoMensual(), 8);
		JButton botonFijarPresupuesto = new JButton("Fijar presupuesto");
		botonFijarPresupuesto.setCursor(new Cursor(Cursor.HAND_CURSOR));
		//como cada zona solo guarda un componente, los metemos en un panel y añadimos el panel abajo
		JPanel panelSur = new JPanel();
		panelSur.add(presupuesto);
		panelSur.add(respuestaPresupuesto);
		panelSur.add(botonFijarPresupuesto);
		//BORRAR: quita el ultimo gasto registrado (de la lista y de la BD)
		JButton botonBorrarUltimo = new JButton("Borrar último gasto");
		botonBorrarUltimo.setCursor(new Cursor(Cursor.HAND_CURSOR));
		panelSur.add(botonBorrarUltimo);
		botonBorrarUltimo.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (gestion.getListaGastos().isEmpty()) {
					JOptionPane.showMessageDialog(null, "No hay ningún gasto para borrar", "Aviso", JOptionPane.WARNING_MESSAGE);
					return;
				}
				Gasto ultimo = gestion.getListaGastos().get(gestion.getListaGastos().size() - 1);
				int opcion = JOptionPane.showConfirmDialog(null, "¿Borrar el gasto \"" + ultimo.getConcepto() + "\" de " + String.format("%.2f", ultimo.getPrecio()) + "?", "Borrar gasto", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
				if (opcion != JOptionPane.YES_OPTION) {
					return;
				}
				//lo borramos de la BD y de la gestion
				gestorBD.borrarGasto(ultimo.getId());
				gestion.getListaGastos().remove(ultimo);
				
				//actualizamos los 3 labels del resumen
				gastado.setText("Gastado: " + String.format("%.2f", gestion.getTotalGastado()));
				restante.setText("Restante: " + String.format("%.2f", gestion.getRestante()));
				pintarRestante(restante);
				porcentaje.setText("Porcentaje: " + String.format("%.2f", gestion.getPorcentajeRestante()));
			}
		});
		
		//HILO: boton para sumar lo gastado en todos los meses y barra para ver como avanza
		JButton botonAnalizar = new JButton("Analizar historial");
		botonAnalizar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		JProgressBar barraAnalisis = new JProgressBar(0, 100);
		barraAnalisis.setStringPainted(true);
		panelSur.add(botonAnalizar);
		panelSur.add(barraAnalisis);
		this.add(panelSur, BorderLayout.SOUTH);
		
		//EVENTO DEL BOTON ANALIZAR: lanzamos el hilo
		botonAnalizar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				//desactivamos el boton para que no se lancen dos hilos a la vez (el hilo lo vuelve a activar al acabar)
				botonAnalizar.setEnabled(false);
				barraAnalisis.setValue(0);
				HiloAnalisisGastos hilo = new HiloAnalisisGastos(gestorBD, idUsuario, barraAnalisis, botonAnalizar);
				//start() y no run(): con run() se ejecutaria en este mismo hilo y la ventana se congelaria
				hilo.start();
			}
		});
		
		//EVENTO DEL BOTON FIJAR PRESUPUESTO
		botonFijarPresupuesto.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				try {
					double nuevoPresupuesto = Double.parseDouble(respuestaPresupuesto.getText());
					
					//si es <= 0 el setter de GestionFinanciera lanza IllegalArgumentException
					gestion.setPresupuestoMensual(nuevoPresupuesto);					
					gestorBD.actualizarPresupuesto(idPresupuestoActual, nuevoPresupuesto);
					
					//actualizamos los 3 labels del resumen
					gastado.setText("Gastado: " + String.format("%.2f", gestion.getTotalGastado()));
					restante.setText("Restante: " + String.format("%.2f", gestion.getRestante()));
					pintarRestante(restante);
					porcentaje.setText("Porcentaje: " + String.format("%.2f", gestion.getPorcentajeRestante()));
					JOptionPane.showMessageDialog(null, "Presupuesto mensual actualizado", "Presupuesto", JOptionPane.INFORMATION_MESSAGE);
				} catch (NumberFormatException ex) {
					//este catch va primero porque NumberFormatException es un tipo de IllegalArgumentException
					JOptionPane.showMessageDialog(null, "El presupuesto debe ser un número (con punto para los decimales, por ejemplo 300.5)", "Error", JOptionPane.ERROR_MESSAGE);
				} catch (IllegalArgumentException ex) {
					JOptionPane.showMessageDialog(null, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
				}
			}
		});
		
		//MOUSELISTENER DEL RESUMEN: al pasar el raton se enseña informacion extra
		//añadimos un 4º label al panelResumen (por eso cambiamos su layout a 4 filas)
		JLabel detalle = new JLabel(" ");
		panelResumen.setLayout(new GridLayout(4, 1));
		panelResumen.add(detalle);
		
		//usamos MouseAdapter para no escribir los 5 metodos del MouseListener, solo los que usamos
		panelResumen.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				int numGastos = gestion.getListaGastos().size();
				
				//si no hay gastos no dividimos (para no dividir entre 0)
				double media = 0;
				if (numGastos > 0) {
					media = gestion.getTotalGastado() / numGastos;
				}
				detalle.setText("Gastos registrados: " + numGastos + " | Gasto medio: " + String.format("%.2f", media));
			}
			
			@Override
			public void mouseExited(MouseEvent e) {
				detalle.setText(" ");
			}
		});
 
	}
	

	//metemos el componente en un panel con FlowLayout para que no ocupe toda la celda del GridLayout
	private JPanel envolver(JComponent componente) {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		panel.add(componente);
		return panel;
	}
	
	//IAG (herramienta: Claude)
	//ADAPTADO
	//campo de fecha con mascara aaaa-mm-dd (# = solo numeros, los guiones ya vienen puestos)
	private JFormattedTextField crearCampoFecha() {
		JFormattedTextField campo;
		try {
			MaskFormatter mascara = new MaskFormatter("####-##-##");
			mascara.setPlaceholderCharacter('_');
			campo = new JFormattedTextField(mascara);
		} catch (ParseException e) {
			System.err.println("Error al crear la máscara de la fecha: " + e.getMessage());
			campo = new JFormattedTextField();
		}
		campo.setColumns(8);
		//si la fecha esta a medias no la cambia sola, asi salta nuestro mensaje de error
		campo.setFocusLostBehavior(JFormattedTextField.PERSIST);
		campo.setText(LocalDate.now().toString());
		return campo;
	}
	//si nos queda dinero el restante sale en verde, si nos hemos pasado en rojo
	private void pintarRestante(JLabel restante) {
		if (gestion.getRestante() < 0) {
			restante.setForeground(Color.RED);
		} else {
			restante.setForeground(new Color(0, 150, 0));
		}
	}
}