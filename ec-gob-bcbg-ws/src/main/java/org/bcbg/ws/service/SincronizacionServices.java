package org.bcbg.ws.service;

import org.bcbg.ws.async.RemoteService;
import org.bcbg.ws.dto.Correo;
import org.bcbg.ws.entities.databcbg.CompaniaBCBG;
import org.bcbg.ws.entities.databcbg.DepartamentoBCBG;
import org.bcbg.ws.entities.origami.Departamento;
import org.bcbg.ws.entities.origami.TareasActivas;
import org.bcbg.ws.entities.origami.Valores;
import org.bcbg.ws.entities.security.Usuario;
import org.bcbg.ws.repository.databcbg.CompaniaBCBGRepository;
import org.bcbg.ws.repository.databcbg.DepartamentoBCBGRepository;
import org.bcbg.ws.repository.origami.DepartamentoRepository;
import org.bcbg.ws.repository.origami.ValoresRepository;
import org.bcbg.ws.util.BcbgUtil;
import org.bcbg.ws.util.Constantes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Service
public class SincronizacionServices {

    @Autowired
    private DepartamentoRepository departamentoRepository;
    @Autowired
    private DepartamentoBCBGRepository departamentoBCBGRepository;
    @Autowired
    private CompaniaBCBGRepository companiaBCBGRepository;
    @Autowired
    private TareasActivasService tareasActivasService;
    @Autowired
    private ValoresRepository valoresRepository;
    @Autowired
    private UsuarioService usuarioService;
    @Autowired
    private RemoteService remoteService;

    public void actualizarDatosDepartamento() {
        List<DepartamentoBCBG> departamentosBCBG = departamentoBCBGRepository.findAll();
        Departamento depOrg;
        for (DepartamentoBCBG depsBcbg : departamentosBCBG) {
            depOrg = new Departamento();
            Optional<Departamento> depOp = departamentoRepository.findByIdBcbgAndTipo(depsBcbg.getId(), Constantes.tipoLugarDep);
            if (depOp.isPresent()) {
                depOrg = depOp.get();
            }
            depOrg.setIdBcbg(depsBcbg.getId());
            depOrg.setTipo(Constantes.tipoLugarDep);
            depOrg.setNombre(depsBcbg.getNombre());
            depOrg.setCodigo(depsBcbg.getCodigo());
            depOrg.setEstado(!depsBcbg.getEstado());
            departamentoRepository.save(depOrg);
        }
        List<CompaniaBCBG> companiasBCBG = companiaBCBGRepository.findAll();
        for (CompaniaBCBG c : companiasBCBG) {
            depOrg = new Departamento();
            Optional<Departamento> depOp = departamentoRepository.findByIdBcbgAndTipo(c.getId(), Constantes.tipoLugarComp);
            if (depOp.isPresent()) {
                depOrg = depOp.get();
            }
            depOrg.setIdBcbg(c.getId());
            depOrg.setTipo(Constantes.tipoLugarComp);
            depOrg.setNombre(c.getNombre());
            depOrg.setCodigo(c.getCodigo());
            depOrg.setEstado(!c.getEstado());
            departamentoRepository.save(depOrg);
        }
        System.out.println("actualizarDatosDepartamento - ok");
    }


    public void tramitesXcaducar() {
        Valores v = valoresRepository.findByCode("DIAS_NOTIFICACION_TRAMITE_CADUCA");

        List<TareasActivas> tareasActivas = tareasActivasService.findAllTareasActivas();
        for (TareasActivas t : tareasActivas) {
            // if (t.getFechaEntrega()) {
            Usuario u = usuarioService.findOne(new Usuario(t.getAssignee()));
            if (u != null) {
                String message = BcbgUtil.mailHtmlNotificacion("Trámite: <strong>" + t.getCodigo() + "</strong>",
                        "Se le notifica que el trámite " + t.getCodigo() + " de " + t.getNombreSolicitante() + " esta próximo a caducar.",
                        "Gracias por la atención brindada",
                        "Este correo fue enviado de forma automática y no requiere respuesta.");
                Correo correo = new Correo();
                correo.setDestinatario(u.getRecursoHumano().getPersona().getCorreo());
                correo.setAsunto("Trámite: " + t.getCodigo());
                correo.setMensaje(message);
                remoteService.enviarCorreo(correo);
            }

            //  }
        }
    }


}
