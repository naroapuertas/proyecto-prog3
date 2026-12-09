package domain;


//clase para guardar los datos del usuario que ha iniciado sesion
public class Usuario {
	
	private int id;
	private String nombreUsuario;
	
	//constructor
	public Usuario(int id, String nombreUsuario) {
		super();
		this.id = id;
		this.nombreUsuario = nombreUsuario;
	}

	//getters y setters
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNombreUsuario() {
		return nombreUsuario;
	}

	public void setNombreUsuario(String nombreUsuario) {
		this.nombreUsuario = nombreUsuario;
	}

	//toString
	@Override
	public String toString() {
		return "Usuario [id=" + id + ", nombreUsuario=" + nombreUsuario + "]";
	}
}