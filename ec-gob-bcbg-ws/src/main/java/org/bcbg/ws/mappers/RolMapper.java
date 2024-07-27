package org.bcbg.ws.mappers;

import org.bcbg.ws.dto.RolDTO;
import org.bcbg.ws.entities.origami.Rol;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {DepartamentoMapper.class})
public interface RolMapper {

    RolDTO toDTO(Rol rol);

    Rol toEntity(RolDTO rolDTO);

}
