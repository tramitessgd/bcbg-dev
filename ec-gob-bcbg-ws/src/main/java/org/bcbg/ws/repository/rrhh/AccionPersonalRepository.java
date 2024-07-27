package org.bcbg.ws.repository.rrhh;

import org.bcbg.ws.entities.rrhh.AccionPersonal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccionPersonalRepository extends JpaRepository<AccionPersonal, Long> {

     AccionPersonal findFirstByDestinoIdOrderByIdDesc(Long usuarioDestino);
     
     AccionPersonal findFirstByOrgigenIdOrderByIdDesc(Long usuarioDestino);

}
