package org.bcbg.ws.repository.origami;

import org.bcbg.ws.entities.origami.SolicitudDepartamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.jpa.repository.Query;

public interface SolicitudDepartamentoRepository extends JpaRepository<SolicitudDepartamento, Long>, PagingAndSortingRepository<SolicitudDepartamento, Long> {

    @Query("SELECT new org.bcbg.ws.entities.origami.SolicitudDepartamento(solDep.id) " +
            "FROM SolicitudDepartamento solDep " +
            "WHERE solDep.solicitud.id =:idSolicitud AND " +
            "solDep.fecha = (select min(sd.fecha) from SolicitudDepartamento sd where sd.solicitud.id=:idSolicitud)")
    SolicitudDepartamento findBySolicitud_id(Long idSolicitud);
}
