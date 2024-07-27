package org.origami.repository;

import org.origami.entities.LogsInicioSesion;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface LogsInicioSesionRepository
        extends MongoRepository<LogsInicioSesion, String>, PagingAndSortingRepository<LogsInicioSesion, String> {
}
