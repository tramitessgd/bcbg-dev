package org.bcbg.ws.repository.rrhh;

import org.bcbg.ws.entities.rrhh.RecursoHumano;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecursoHumanoRepository extends JpaRepository<RecursoHumano, Long> {

    List<RecursoHumano> findAllByTipoLugarAndLugarTrabajo(Long tipoLugar, Long lugarTrabajo);
    
    List<RecursoHumano> findAllByLugarTrabajoAndCategoria(Long lugarTrabajo,Long categoria);

    RecursoHumano findTopByPersonaRH_CedulaOrderByIdDesc(String cedula);

}
