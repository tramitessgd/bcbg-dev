package org.bcbg.ws.mappers;

import org.bcbg.ws.dto.SolicitudDocumentosDTO;
import org.bcbg.ws.dto.UsuarioResponsableDto;
import org.bcbg.ws.entities.origami.SolicitudDocumentos;
import org.bcbg.ws.entities.origami.UsuarioResponsable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

@Mapper(componentModel = "spring", uses = {DepartamentoMapper.class})
public interface UsuarioResponsableMapper {

    @Mappings({@Mapping(target = "usuario", ignore = true)})
    UsuarioResponsableDto toDTO(UsuarioResponsable entity);

    @Mappings({@Mapping(target = "usuario", ignore = true)})
    UsuarioResponsable toEntity(UsuarioResponsableDto dto);

    List<UsuarioResponsableDto> toDTO(List<UsuarioResponsable> list);


}
