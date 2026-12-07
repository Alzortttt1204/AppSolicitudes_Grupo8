package cl.duoc.solicitudes.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.duoc.solicitudes.model.Solicitud;

// JpaRepository ya trae findAll, findById, save, existsById y deleteById
public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {

    // Spring arma la consulta por el nombre: WHERE usuario_id = ? ORDER BY id DESC
    List<Solicitud> findByUsuarioIdOrderByIdDesc(Long usuarioId);
}
