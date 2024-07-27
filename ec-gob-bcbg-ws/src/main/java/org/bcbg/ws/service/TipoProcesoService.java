
package org.bcbg.ws.service;

import java.util.List;
import org.bcbg.ws.entities.origami.TipoProceso;
import org.bcbg.ws.repository.origami.TipoProcesoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TipoProcesoService {
    
    @Autowired
    private TipoProcesoRepository repository;
    
    public List<TipoProceso> findAllByDeparatamento(Long idDepartamento){
        System.out.println("findAllByDeparatamento: " + idDepartamento.toString());
        return repository.findAllByDepartamento(idDepartamento);
    }
    
}
