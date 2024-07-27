package org.bcbg.ws.mappers;

import org.bcbg.ws.dto.ServiciosDepartamentoItemsDTO;
import org.bcbg.ws.entities.origami.ServiciosDepartamento;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {DepartamentoMapper.class})
public interface ServiciosDepartamentoMapper {

    ServiciosDepartamentoItemsDTO toDTO(ServiciosDepartamento serviciosDepartamento);

    ServiciosDepartamento toEntity(ServiciosDepartamentoItemsDTO serviciosDepartamentoItemsDTO);

}
