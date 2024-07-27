package org.origami.docs.repository;

import org.origami.docs.entity.FirmaElectronica;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface FirmaElectronicaRepository extends MongoRepository<FirmaElectronica, String> {
}
