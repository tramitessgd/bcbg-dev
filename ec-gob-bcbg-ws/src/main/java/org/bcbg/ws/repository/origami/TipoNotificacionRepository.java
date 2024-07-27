package org.bcbg.ws.repository.origami;

import org.bcbg.ws.entities.origami.TipoNotificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TipoNotificacionRepository extends JpaRepository<TipoNotificacion, Long> {

    List<TipoNotificacion> getAllByEstadoIsTrueAndClaseOrderByNombre(Integer clase);

}
