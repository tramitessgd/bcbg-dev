package org.bcbg.ws.async;

import org.bcbg.ws.entities.databcbg.CompaniaBCBG;
import org.bcbg.ws.entities.databcbg.DepartamentoBCBG;
import org.bcbg.ws.entities.origami.Departamento;
import org.bcbg.ws.repository.databcbg.CompaniaBCBGRepository;
import org.bcbg.ws.repository.databcbg.DepartamentoBCBGRepository;
import org.bcbg.ws.repository.origami.DepartamentoRepository;
import org.bcbg.ws.service.SincronizacionServices;
import org.bcbg.ws.util.Constantes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
public class TareaAutomatica {

    @Autowired
    private SincronizacionServices sincronizacionServices;


   // @Scheduled(cron = "0 0/1 * * * ?") //Cada 1 minuto
    public void actualizarDatosDepartamento() throws SQLException {
        sincronizacionServices.actualizarDatosDepartamento();
    }
    // @Scheduled(cron = "0 0/1 * * * ?") //Cada 1 minuto
    public void tramitesXcaducar() throws SQLException {
        sincronizacionServices.tramitesXcaducar();
    }


}
