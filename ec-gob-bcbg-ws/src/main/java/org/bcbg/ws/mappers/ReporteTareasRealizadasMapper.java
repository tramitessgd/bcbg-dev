package org.bcbg.ws.mappers;

import org.bcbg.ws.dto.ReporteBandejaTareasDTO;
import org.bcbg.ws.entities.origami.TareasHistoricas;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReporteTareasRealizadasMapper {

    ReporteBandejaTareasDTO toDTO(TareasHistoricas tareas);

    TareasHistoricas toEntity(ReporteBandejaTareasDTO dto);

    List<ReporteBandejaTareasDTO> toListDTO(List<TareasHistoricas> tareas);

}
