package org.bcbg.ws.mappers;

import org.bcbg.ws.dto.CatEnteDTO;
import org.bcbg.ws.entities.origami.Persona;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CatEnteMapper {

    CatEnteDTO toDTO(Persona persona);

    Persona toEntity(CatEnteDTO catEnteDTO);

}
