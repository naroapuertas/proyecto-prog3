// MIREN BENITEZ RUIZ

package gui;

import java.awt.Component;
import java.awt.Image;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JTable;
import javax.swing.ListCellRenderer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;


public class IconosBienestar {

    private static final String CARPETA = "resources/images/";
    private static final int TAMANO = 20; 

    private static final Map<String, ImageIcon> ICONOS = new HashMap<>();

    static {
        cargar("Deporte", "deporte.png");
        cargar("Ocio", "ocio.png");
        cargar("Viajes", "viajes.png");
        cargar("Descanso", "descanso.png");
        cargar("Comida reconfortante", "comida.png");
    }

    private IconosBienestar() { }

    private static void cargar(String categoria, String archivo) {
        File fichero = new File(CARPETA + archivo);
        if (!fichero.exists()) {
            System.err.println("Aviso: no se encuentra la imagen " + fichero.getPath()
                    + " (la categoría \"" + categoria + "\" se verá sin icono).");
            return;
        }
        Image escalada = new ImageIcon(fichero.getPath()).getImage()
                .getScaledInstance(TAMANO, TAMANO, Image.SCALE_SMOOTH);
        ICONOS.put(categoria, new ImageIcon(escalada));
    }

    /** Devuelve el icono de la categoría, o null si no tiene. */
    public static Icon icono(String categoria) {
        return ICONOS.get(categoria);
    }

    /** Para el desplegable (JComboBox): */
    public static ListCellRenderer<Object> renderizadorLista() {
        return new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor,
                    int indice, boolean seleccionada, boolean foco) {
                JLabel etiqueta = (JLabel) super.getListCellRendererComponent(
                        lista, valor, indice, seleccionada, foco);
                etiqueta.setIcon(icono(String.valueOf(valor)));
                etiqueta.setIconTextGap(8);
                return etiqueta;
            }
        };
    }

    /** Para la columna "Categoría" de la tabla */
    public static TableCellRenderer renderizadorTabla() {
        return new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object valor,
                    boolean seleccionada, boolean foco, int fila, int columna) {
                JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(
                        tabla, valor, seleccionada, foco, fila, columna);
                etiqueta.setIcon(icono(String.valueOf(valor)));
                etiqueta.setIconTextGap(8);
                return etiqueta;
            }
        };
    }
}