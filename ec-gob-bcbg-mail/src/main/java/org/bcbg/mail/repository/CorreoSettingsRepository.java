package org.bcbg.mail.repository;

import org.bcbg.mail.entity.CorreoSettings;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CorreoSettingsRepository extends MongoRepository<CorreoSettings, String> {

    CorreoSettings findFirstByOrderByIdDesc();
    CorreoSettings findByCorreo(String correo);

}
