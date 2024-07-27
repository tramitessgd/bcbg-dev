package org.bcbg.ws.mappers;

import org.bcbg.ws.dto.RolUsuarioDTO;
import org.bcbg.ws.entities.origami.RolUsuario;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {DepartamentoMapper.class})
public interface RolUsuarioMapper {

    RolUsuarioDTO toDTO(RolUsuario rolUsuario);

    RolUsuario toEntity(RolUsuarioDTO rolUsuarioDTO);

}
