package org.bcbg.ws.repository.rrhh;

import org.bcbg.ws.entities.rrhh.PersonaRH;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonaRHRepository extends JpaRepository<PersonaRH, Long> {
    PersonaRH findTopByCedulaOrderByIdDesc(String ciRuc);
}
