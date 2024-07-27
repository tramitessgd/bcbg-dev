package org.origami.repository;

import org.origami.entities.LogsTransaccionales;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public interface LogsTransaccionalesRepository extends MongoRepository<LogsTransaccionales, String> {

    List<LogsTransaccionales> findAllByFechaCreacionBetween(Date desde, Date hasta);

    Long countByFechaCreacionBetween(Date desde, Date hasta);

   List<LogsTransaccionales> findAllByFechaCreacionBetween(Date desde, Date hasta, Pageable pageable);

    //@Query(value = "{ 'fechaCreacion' : { $gt :  ?0 , $lt :  ?1 }}")
    //List<LogsTransaccionales> findAllByFechaCreacionBetween(Date desde, Date hasta, Pageable pageable);

    Page<LogsTransaccionales> countByFechaCreacionBetween(Date desde, Date hasta, Pageable pageable);
}

