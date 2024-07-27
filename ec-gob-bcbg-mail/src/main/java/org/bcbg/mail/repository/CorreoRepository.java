package org.bcbg.mail.repository;

import org.bcbg.mail.entity.Correo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface CorreoRepository extends MongoRepository<Correo, Long>, PagingAndSortingRepository<Correo, Long> {
}
