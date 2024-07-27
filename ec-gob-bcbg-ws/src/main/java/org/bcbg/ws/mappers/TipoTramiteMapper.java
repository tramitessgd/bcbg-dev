package org.bcbg.ws.mappers;

import org.bcbg.ws.dto.TipoTramiteDTO;
import org.bcbg.ws.entities.origami.TipoTramite;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {DepartamentoMapper.class})
public interface TipoTramiteMapper {

    TipoTramiteDTO toDTO(TipoTramite tipoTramite);

    TipoTramite toEntity(TipoTramiteDTO tipoTramiteDTO);
}
