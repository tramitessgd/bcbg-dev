package org.bcbg.ws.repository.origami;

import org.bcbg.ws.entities.origami.SecuenciaGeneral;
import org.springframework.data.repository.CrudRepository;

public interface SecuenciaGeneralRepository extends CrudRepository<SecuenciaGeneral, Long> {

    SecuenciaGeneral findByCode(String code);

    SecuenciaGeneral findByCodeAndAnio(String code, Integer anio);

    SecuenciaGeneral findByCodeAndAnioAndDepartamento(String code, Integer anio, Long departamento);

}
