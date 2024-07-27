package org.bcbg.ws.repository.origami;

import java.util.List;
import org.bcbg.ws.entities.origami.TipoProceso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;


public interface TipoProcesoRepository extends JpaRepository<TipoProceso, Long>{
    
    @Query("SELECT p FROM TipoProceso p  WHERE p.departamento.id = ?1")
    List<TipoProceso> findAllByDepartamento(Long idDepartamento);
    
}
