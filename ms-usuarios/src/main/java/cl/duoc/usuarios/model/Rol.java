package cl.duoc.usuarios.model;

// Los 4 roles de la app. Cada uno tiene privilegios distintos (la app los muestra según el rol)
public enum Rol {
    CLIENTE,        // crea y sigue sus propias solicitudes
    TECNICO,        // atiende solicitudes y cambia su estado
    SUPERVISOR,     // ve todas las solicitudes y el resumen
    ADMINISTRADOR   // todo lo anterior + gestiona usuarios y roles
}
