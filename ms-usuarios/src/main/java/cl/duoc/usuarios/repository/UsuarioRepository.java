package cl.duoc.usuarios.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.duoc.usuarios.model.Usuario;

// JpaRepository ya trae save, findAll, findById, deleteById...
// Los otros dos métodos los arma Spring Data a partir de su nombre (consultas derivadas)
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCase(String correo);
}
