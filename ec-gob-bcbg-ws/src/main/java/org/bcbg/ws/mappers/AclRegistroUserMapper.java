package org.bcbg.ws.mappers;

import org.bcbg.ws.dto.AclRegistroUserDTO;
import org.bcbg.ws.entities.origami.RegistroUsuario;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AclRegistroUserMapper {

    AclRegistroUserDTO toDTO(RegistroUsuario aclRegistroUser);

    RegistroUsuario toEntity(AclRegistroUserDTO aclRegistroUserDTO);

}
