package org.bcbg.ws.service;

import org.bcbg.ws.entities.rrhh.AccionPersonal;
import org.bcbg.ws.entities.rrhh.RecursoHumano;
import org.bcbg.ws.entities.security.Usuario;
import org.bcbg.ws.models.Data;
import org.bcbg.ws.repository.rrhh.AccionPersonalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class AccionPersonalService {

    @Autowired
    private AccionPersonalRepository repository;
    @Autowired
    private UsuarioService usuarioService;

    public Data verificarUsuario(Usuario usuario) {
        System.out.println("usuario.getUsuarioRRHH(): " + usuario.getUsuarioRRHH());
        AccionPersonal accionPersonal = repository. findFirstByDestinoIdOrderByIdDesc(usuario.getUsuarioRRHH());
        AccionPersonal accionPersonal2 = repository.findFirstByOrgigenIdOrderByIdDesc(usuario.getUsuarioRRHH());
        Data data = new Data();
        Boolean disponible = false;
        
        if (accionPersonal != null) {
            if(accionPersonal.getTipoDesc().equals("ASCENSO"))
                disponible = Boolean.TRUE;
            else if (accionPersonal.getFechaHasta() == null) {//El usuario NO esta en bomberos
                if(accionPersonal2 != null){
                    if(accionPersonal2.getFechaHasta() == null)
                            disponible = Boolean.TRUE;
                }                
            }
            else if (new Date().after(accionPersonal.getFechaHasta())) {
                disponible = Boolean.TRUE;                
            }
            else{
                if(accionPersonal2 != null){
                    if(!accionPersonal2.getEliminado()){
                        if(accionPersonal2.getFechaHasta() == null)
                            disponible = Boolean.TRUE;
                        else if(accionPersonal.getFechaDesde().equals(accionPersonal2.getFechaDesde()))
                            disponible = Boolean.TRUE;
                    }
                }
            }
            
            if (!disponible) {
                Usuario reemplazo = usuarioService.usuarioXrrhh(accionPersonal.getOrgigenId());
                data.setId(1L);
                if (reemplazo != null) {
                    data.setData("No se le pueden asignar trámites por motivo de " + accionPersonal.getTipoDesc()
                            + ". en su lugar puede escoger a " + reemplazo.getNombreUsuario());
                } else {
                    data.setData("No se le pueden asignar trámites por motivo de " + accionPersonal.getTipoDesc());
                }

            } else {
                data.setId(0L); //El usuario esta disponible
                data.setData("El usuario esta disponble");
            }
        } else {
            data.setId(0L); //El usuario esta disponible
            data.setData("El usuario esta disponble");
        }

        return data;

    }

}
