package org.bcbg.ws.mappers;


import org.bcbg.ws.dto.TipoProcesoDTO;
import org.bcbg.ws.entities.origami.TipoProceso;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TipoProcesoMapper {
    
    TipoProcesoDTO toDTO(TipoProceso entity);

    TipoProceso toEntity(TipoProcesoDTO dto);
    
}
