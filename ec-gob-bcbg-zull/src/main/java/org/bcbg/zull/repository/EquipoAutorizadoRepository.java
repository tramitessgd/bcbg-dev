package org.bcbg.zull.repository;

import org.bcbg.zull.entity.EquipoAutorizado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipoAutorizadoRepository extends JpaRepository<EquipoAutorizado, Integer> {

    List<EquipoAutorizado> findAllByExcluir(Boolean excluir);

    EquipoAutorizado findFirstByIpOrderByIdDesc(String ip);

}
