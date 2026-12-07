package cl.duoc.usuarios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Entidad: cada objeto Usuario es una fila de la tabla "usuarios".
// Las claves NO se guardan tal cual: se guarda su hash (ver HashClave).
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    // El correo es el nombre de usuario: no se puede repetir
    @Column(nullable = false, unique = true)
    private String correo;

    private String telefono;

    @Column(nullable = false)
    private String claveHash;

    // Respuesta a la pregunta de seguridad (también con hash), se usa para recuperar la clave
    @Column(nullable = false)
    private String respuestaHash;

    // Se guarda como texto (CLIENTE, TECNICO...) para que se lea fácil en la consola H2
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getClaveHash() { return claveHash; }
    public void setClaveHash(String claveHash) { this.claveHash = claveHash; }

    public String getRespuestaHash() { return respuestaHash; }
    public void setRespuestaHash(String respuestaHash) { this.respuestaHash = respuestaHash; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
}
