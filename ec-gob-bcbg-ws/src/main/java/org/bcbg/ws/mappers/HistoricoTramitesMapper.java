package org.bcbg.ws.mappers;

import org.bcbg.ws.dto.HistoricoTramitesDTO;
import org.bcbg.ws.entities.origami.HistoricoTramites;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface HistoricoTramitesMapper {

    HistoricoTramitesDTO toDTO(HistoricoTramites historicoTramites);

    HistoricoTramites toEntity(HistoricoTramitesDTO historicoTramitesDTO);

}
