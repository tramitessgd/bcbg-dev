package org.bcbg.ws.repository.origami;

import org.bcbg.ws.entities.origami.RegistroUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AclRegistroUserRepository extends JpaRepository<RegistroUsuario, Long> {

}
