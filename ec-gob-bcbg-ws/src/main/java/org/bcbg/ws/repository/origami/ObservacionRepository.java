package org.bcbg.ws.repository.origami;

import org.bcbg.ws.entities.origami.Observaciones;
import org.bcbg.ws.entities.origami.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ObservacionRepository extends JpaRepository<Observaciones, Long> {
}
