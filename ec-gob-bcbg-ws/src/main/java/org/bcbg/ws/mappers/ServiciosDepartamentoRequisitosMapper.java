package org.bcbg.ws.mappers;

import org.bcbg.ws.dto.ServiciosDepartamentoItemsRequisitosDTO;
import org.bcbg.ws.entities.origami.ServiciosDepartamentoRequisitos;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ServiciosDepartamentoRequisitosMapper {

    ServiciosDepartamentoItemsRequisitosDTO toDto(ServiciosDepartamentoRequisitos entity);

    ServiciosDepartamentoRequisitos toEntity(ServiciosDepartamentoItemsRequisitosDTO dto);


    List<ServiciosDepartamentoItemsRequisitosDTO> toDto(List<ServiciosDepartamentoRequisitos> entity);

}
