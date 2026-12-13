//MIREN BENITEZ RUIZ
package domain;

public class Usuario {
 private int id;
 private String nombre;
 private String nombreUsuario;
 private int saludMental; // 0 a 100


 public Usuario(int id, String nombre, int saludMental) {
     this.id = id;
     this.nombre = nombre;
     this.saludMental = saludMental;
 }

 public Usuario(int id, String nombreUsuario) {
     super();
     this.id = id;
     this.nombreUsuario = nombreUsuario;
 }

 public int getId() { return id; }
 public void setId(int id) { this.id = id; }

 public String getNombre() { return nombre; }
 public void setNombre(String nombre) { this.nombre = nombre; }

 public String getNombreUsuario() { return nombreUsuario; }
 public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

 public int getSaludMental() { return saludMental; }
 public void setSaludMental(int saludMental) { this.saludMental = saludMental; }
}