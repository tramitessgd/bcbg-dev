package org.bcbg.ws.mappers;

import org.bcbg.ws.dto.DepartamentoDTO;
import org.bcbg.ws.entities.origami.Departamento;
import org.mapstruct.BeforeMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface DepartamentoMapper {


    DepartamentoDTO toDTO(Departamento entity);

    Departamento toEntity(DepartamentoDTO dto);

}
