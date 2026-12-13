// MIREN BENITEZ RUIZ

package domain;

public class Usuario {

    private int id;
    private String nombre;
    private int saludMental; // 0 a 100

    public Usuario(int id, String nombre, int saludMental) {
        this.id = id;
        this.nombre = nombre;
        this.saludMental = saludMental;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getSaludMental() { return saludMental; }
    public void setSaludMental(int saludMental) { this.saludMental = saludMental; }

    @Override
    public String toString() {
        return nombre + " (salud mental: " + saludMental + "%)";
    }
}