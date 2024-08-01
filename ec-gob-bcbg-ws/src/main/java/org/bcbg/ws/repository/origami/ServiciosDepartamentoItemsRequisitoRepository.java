package org.bcbg.ws.repository.origami;

import org.bcbg.ws.entities.origami.ServiciosDepartamentoRequisitos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;

public interface ServiciosDepartamentoItemsRequisitoRepository extends JpaRepository<ServiciosDepartamentoRequisitos, Long>, PagingAndSortingRepository<ServiciosDepartamentoRequisitos, Long> {

    @Query("SELECT new org.bcbg.ws.entities.origami.ServiciosDepartamentoRequisitos(req.id,req.nombre, req.descripcion, req.requerido, req.estado, req.formato_archivo, req.fase, req.subfase) FROM ServiciosDepartamentoRequisitos req WHERE req.tipoTramite.id=:id AND req.nombre <> 'REQUISITOS DE INGRESO'")
    List<ServiciosDepartamentoRequisitos> findByTipoTramite_Id(Long id);
    
    @Query("SELECT new org.bcbg.ws.entities.origami.ServiciosDepartamentoRequisitos(req.id,req.nombre, req.descripcion, req.requerido, req.estado, req.formato_archivo, req.fase, req.subfase) FROM ServiciosDepartamentoRequisitos req WHERE req.tipoProceso.id=:id")
    List<ServiciosDepartamentoRequisitos> findByTipoProceso_Id(Long id);

    List<ServiciosDepartamentoRequisitos> findAllByServiciosDepartamento_Abreviatura(String abreviatura);

}
