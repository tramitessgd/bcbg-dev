package org.bcbg.ws.repository.origami;

import org.bcbg.ws.entities.origami.Valores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface ValoresRepository extends JpaRepository<Valores, Long> {
    Valores findByCode(String code);

    List<Valores> findAllByOrderByIdDesc();

    List<Valores> findAllByCodeContains(String code);
}
