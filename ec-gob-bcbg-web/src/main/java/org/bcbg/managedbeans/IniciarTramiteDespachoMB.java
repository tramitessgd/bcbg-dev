/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.bcbg.managedbeans;

import com.itextpdf.text.pdf.PdfReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Formatter;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import org.activiti.engine.runtime.ProcessInstance;
import org.apache.commons.lang3.StringUtils;
import org.bcbg.bpm.managedbeans.BpmManageBeanBaseRoot;
import org.bcbg.config.SisVars;
import org.bcbg.documental.models.ArchivoDocs;
import org.bcbg.documental.models.ArchivoIndexCampoDto;
import org.bcbg.documental.models.ArchivoIndexDto;
import org.bcbg.documental.models.Indexacion;
import org.bcbg.documental.models.IndexacionCampo;
import org.bcbg.documental.models.Tesauro;
//import org.bcbg.documental.models.TipoProceso;
import org.bcbg.documental.models.UsuarioDocs;
import org.bcbg.entities.Departamento;
import org.bcbg.entities.Dominio;
import org.bcbg.entities.HistoricoTramites;
import org.bcbg.entities.Persona;
import org.bcbg.entities.SecuenciaTramites;
import org.bcbg.entities.ServiciosDepartamento;
import org.bcbg.entities.ServiciosDepartamentoRequisitos;
import org.bcbg.entities.SolicitudDepartamento;
import org.bcbg.entities.SolicitudDocumentos;
import org.bcbg.entities.SolicitudServicios;
import org.bcbg.entities.TipoTramite;
import org.bcbg.entities.User;
import org.bcbg.entities.UsuarioResponsable;
import org.bcbg.entities.UsuarioResponsableServicio;
import org.bcbg.entities.firmaelectronica.FirmaElectronica;
import org.bcbg.entities.TipoProceso;
import org.bcbg.models.Correo;
import org.bcbg.models.FirmaElectronicaModel;
import org.bcbg.models.ListaRequisitosModel;
import org.bcbg.util.FilesUtil;
import org.bcbg.util.JsfUti;
import org.bcbg.util.Messages;
import org.bcbg.util.Utils;
import org.bcbg.util.Variables;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.event.FilesUploadEvent;
import org.primefaces.event.FlowEvent;
import org.primefaces.event.RowEditEvent;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;
import org.primefaces.model.file.UploadedFile;
import java.util.stream.Collectors;
import org.apache.commons.fileupload.RequestContext;
import org.primefaces.PrimeFaces;


/**
 *
 * @author jesus
 */
@Named
@ViewScoped
public class IniciarTramiteDespachoMB extends BpmManageBeanBaseRoot implements Serializable {

    private List<TipoTramite> tipoTramites;
    private TipoTramite tipoTramite;
    private SolicitudServicios solicitudServicios;
    private HistoricoTramites historicoTramites;
    private ServiciosDepartamentoRequisitos serviciosDepartamentoItemRequisito;
    private List<ServiciosDepartamentoRequisitos> serviciosRequisitoList;
    private ServiciosDepartamento item;
    private List<ServiciosDepartamento> itemList;
    private List<Departamento> departamentos;
    private Departamento departamento;
    private Departamento departamentoNotificar;
    private ListaRequisitosModel requisitosModel;
    private List<ListaRequisitosModel> requisitosModelList;
    private SolicitudDocumentos solicitudDocumentos,documento;
    private List<TipoProceso> procesoList;
    private TipoProceso proceso;
            
    private List<UsuarioResponsable> userList, userListSeleccionados;
    private UsuarioResponsable userSelect;
    private List<UsuarioResponsable> usuariosSelect;
    // private UploadedFile file;
    private List<UsuarioResponsable> usuariosNotif;
    private List<UploadedFile> files;
    private Persona solicitante;
    private String observacion, asunto;
    private String identificacion;
    private Boolean pasoUno, pasoDos, validarTipoServicio, categoriaTramite, tramiteInterno, eleccionUsuarios,
            existeResponsable,disabledBtn;
    private String activarPaso;
    private SolicitudDepartamento solicitudDepartamentoDB;
    private List<Dominio> dominios;
    private String dominio, correo, correoSecundario, dominioSecundario, campoReferencia, codigoProceso;
    private int size;
    private Boolean solicitudInterna, selecionarCorreoSecundario, seleccionarCorreo, notificar;
    private List<Indexacion> indices;
    private Indexacion indice;
    private List<Tesauro> sugerencias;
    private VentanillaUnicaMB ventanilla;
    private String usuariosSeleccionadosText;
    private File file;
    private UploadedFile uploadedFile,loadFile;
    private List<File> listFile;
    private List<SolicitudDocumentos> documentos, documentosNuevos;
    private ArchivoDocs docs;
     
    
     @PostConstruct
    public void init() {
        loadModel();
    }

    private void loadModel() {
        loadData();
        loadIndices();
        initDepartamentos();
        initListTramite();
        this.loadDominios();
        initServicios();
        this.setDisabledBtn((Boolean) false);       
    }

    public void loadData() {
        solicitudDepartamentoDB = new SolicitudDepartamento();
        departamento = null;
        setProcesoList(null);
        selecionarCorreoSecundario = Boolean.FALSE;
        seleccionarCorreo = Boolean.FALSE;
        dominio = "@outlook.com";
        dominioSecundario = "@outlook.com";
        correo = "";
        correoSecundario = "";
        activarPaso = "0";
        pasoUno = Boolean.TRUE;
        pasoDos = Boolean.FALSE;
        disabledBtn = Boolean.FALSE;
        validarTipoServicio = Boolean.TRUE;
        solicitante = new Persona();
        notificar = true;
        usuariosSeleccionadosText = " ";
        System.out.println("usuario sesion:"+session.getUserId());
        if (session.getUserId() != null) {
            String userName = session.getName_user();
             solicitante = new Persona();
        }
        tipoTramite = new TipoTramite();
        requisitosModelList = new ArrayList<>();
        userList = new ArrayList<>();
        usuariosSelect = new ArrayList<>();
        categoriaTramite = Boolean.FALSE;
        eleccionUsuarios = Boolean.TRUE;
        existeResponsable = Boolean.FALSE;
        userSelect = new UsuarioResponsable();
        solicitudInterna = Boolean.FALSE;
        ventanilla = new VentanillaUnicaMB();
        userListSeleccionados = new ArrayList<>();
        indice = new Indexacion();
        documentosNuevos = new ArrayList<>();
        documento = new SolicitudDocumentos();
        listFile = new ArrayList<>();
        solicitudServicios = appServices.buscarSolicitudServicios(new SolicitudServicios(new HistoricoTramites(null, session.getNumTramite())));
    }

    public void mostrarPasoUno() {
        activarPaso = "0";
        pasoUno = Boolean.TRUE;
        pasoDos = Boolean.FALSE;
    }

    public void mostrarPasoDos() {
        try {
            loadIndices();            
            System.out.println("usuariosSelect:"+usuariosSelect.size());
            if (validarPasoUno()) {
                activarPaso = "1";
                pasoUno = Boolean.FALSE;
                pasoDos = Boolean.TRUE;
                PrimeFaces.current().executeScript("disableButton();");
                JsfUti.update("formMain");
                JsfUti.update("dtUsuariosSelect");
            }
             
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void generarNumTramite() {
        Calendar c = Calendar.getInstance();
        int anio = c.get(Calendar.YEAR);
        Formatter fmt = new Formatter();
        SecuenciaTramites num = new SecuenciaTramites();
        num.setFecha(new Date());
        num.setNumeroTramite(null);
        num = (SecuenciaTramites) service.methodPOST(num, SisVars.ws + "secuenciaTramites/save",
                SecuenciaTramites.class);
        Integer secuencia = (Integer) service.methodPOST(SisVars.ws + "secuencial/tramite/code/NUMERO_TRAMITE",
                Integer.class);
        historicoTramites = new HistoricoTramites();
        historicoTramites.setSecuencial(secuencia.longValue());
        historicoTramites.setNumTramite(num.getId());
        String codigoExterno = solicitudInterna ? "INT-" : "EXT-";
        historicoTramites.setCodigo("BCBG-DDVI-"
                + fmt.format("%05d", historicoTramites.getSecuencial()) + "-" + anio);

    }

    private Boolean validarPasoUno() {
        
        if (solicitante.getId() == null) {
            JsfUti.messageError(null, "Debe ingresar los datos el solicitante", "");
            return Boolean.FALSE;
        }
        if (!validarSolicitante()) {
            return Boolean.FALSE;
        }

        return Boolean.TRUE;
    }

    public void enviarCorrreo(SolicitudServicios solicitudServicio) {
        if (Utils.isNotEmpty(usuariosSelect)) {
            for (UsuarioResponsable ur : usuariosSelect) {
                if (ur.getUsuario() != null && ur.getUsuario().getRecursoHumano() != null
                        && ur.getUsuario().getRecursoHumano().getPersona() != null) {
                    if (Utils.isNotEmptyString(ur.getUsuario().getRecursoHumano().getPersona().getCorreo())) {
                        Correo correoEnviar = new Correo();
                        correoEnviar.setAsunto("TRAMITE: " + proceso.getDescripcion());
                        correoEnviar.setNumeroTramite(historicoTramites.getCodigo());
                        correoEnviar.setNombresDetinatario(ur.getUsuario().getNombreUsuario());
                        correoEnviar.setDestinatario(ur.getUsuario().getRecursoHumano().getPersona().getCorreo());
                        correoEnviar.setMensaje(Utils.mailHtmlNotificacion(
                                "TRAMITE N° " + historicoTramites.getCodigo(),
                                "<strong>¡Hola! </strong><br><strong>"
                                        + ur.getUsuario().getRecursoHumano().getPersona().getNombres()+" "+ ur.getUsuario().getRecursoHumano().getPersona().getApellidos()
                                        + "</strong>"
                                        + " se le notifica el inicio del Tramite con número: <strong>"
                                        + historicoTramites.getCodigo()
                                        + " </strong>, el cual puede consultar en su bandeja de tareas."                                      
                                        + "<br> Asunto de Tramite: "+ solicitudServicio.getAsunto() + "</strong>"
                                        + "<br> Documentos: " + obtenerUltimosRequisitos(solicitudServicio.getDocumentos())
                                ,
                                "<strong>Gracias por la Atención Brindada</strong><br>",
                                "Este correo fue enviado de forma automática y no requiere respuesta."));
                        //decryptFiles(listFile);
                        correoEnviar.setAdjuntos(listFile);                        
                        correoEnviar.setRemitente(session.getUsuarioDocs());
                        correoEnviar.setDestino(new UsuarioDocs(ur.getUsuario().getId(),
                                ur.getUsuario().getNombreUsuario(), ur.getUsuario().getUsuarioNombre()));
                        appServices.enviarCorreo(correoEnviar);
                        //encryptFiles(listFile);
                        try{
                            listFile.clear();
                            uploadedFile.delete();
                        }catch(Exception e){
                            e.printStackTrace();
                        }
                    }
                }
            }

        }

        if (Utils.isNotEmptyString(solicitante.getCorreo())) {
            Correo correoEnviar = new Correo();
            correoEnviar.setNumeroTramite(historicoTramites.getCodigo());
            correoEnviar.setNombresDetinatario(solicitante.getNombreCompleto());
            correoEnviar.setAsunto("TRAMITE: " + proceso.getDescripcion());
            correoEnviar.setDestinatario(solicitante.getCorreo());            
            correoEnviar.setMensaje(Utils.mailHtmlNotificacion(
                    "TRAMITE N° " + historicoTramites.getCodigo(),
                    "<strong>¡Hola! </strong><br><strong>" + solicitante.getNombresApellidos() + "</strong>"
                            + " se le notifica el inicio del Tramite con número: <strong>"
                            + historicoTramites.getCodigo() + " </strong>",
                    "<strong>Gracias por la Atención Brindada</strong><br>"
                    + "<br> Asunto de Tramite: "+ solicitudServicio.getAsunto()
                    + "<br> Documentos: " + obtenerUltimosRequisitos(solicitudServicio.getDocumentos()),
                    "Este correo fue enviado de forma automática y no requiere respuesta."));
            correoEnviar.setRemitente(session.getUsuarioDocs());

            // if(solicitante.getIdentificacion().equals(session.get))
            if (solicitante.getUsuario() != null) {
                correoEnviar.setDestino(new UsuarioDocs(solicitante.getUsuario().getId(),
                        solicitante.getNombreCompleto(), solicitante.getUsuario().getData()));
            }

            appServices.enviarCorreo(correoEnviar);
        }
    }
    public void decryptFiles(List<File> files){
       try{
           for(File f: files){
                 FilesUtil.decrypt(SisVars.keyFiles, f.getAbsolutePath());
            }
          }catch (Throwable e) {
            e.printStackTrace();
        }
    }
    
    public void encryptFiles(List<File> files){
       try{
           for(File f: files){
                 FilesUtil.encrypt(SisVars.keyFiles, f.getAbsolutePath());
            }
          }catch (Throwable e) {
            e.printStackTrace();
        }
    }
    
    private String obtenerUltimosRequisitos(List<SolicitudDocumentos> documentos){
        String concatenatedString = "";
        String delimiter = " - ";
        if(documentos != null)
            if(!documentos.isEmpty()){
                for (SolicitudDocumentos doc : documentos) {
                concatenatedString += concatenatedString.equals("") ? doc.getRequisito().getNombre() : delimiter + doc.getRequisito().getNombre();
                }
            }           
        return concatenatedString;            
    }

    public void initListUsuarios() {
        try {
            userList = new ArrayList<>();
            usuariosSelect = new ArrayList<>();
            existeResponsable = Boolean.TRUE;
            List<UsuarioResponsable> users = appServices.getUsuariosResponsables(departamento.getId());
            if (!users.isEmpty()) {
                userList.addAll(users);
            } else {
                userList = appServices.getUsuarioXDepts(departamento.getId(),departamento.getIdBcbg());
            }
            for (UsuarioResponsable ur : userList) {
                if (Utils.isNotEmpty(ur.getServicios())) {
                    for (UsuarioResponsableServicio urs : ur.getServicios()) {
                        if (urs.getServicio().getId().equals(item.getId())) {
                            usuariosSelect.add(ur);
                        }
                    }
                }
            }
            System.out.println("usuariosSelect: " + usuariosSelect.size());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void iniciarTramiteActiviti() {
        try {
            String usuariosAsignados = appServices.getCandidateUsuarioResponsable(usuariosSelect);
            solicitudServicios = this.crearSolicitudServicio(usuariosAsignados);
            
            //agregarDocumentoAdjunto(false, "");
            generarNumTramite();
            SolicitudServicios sol_serv = new SolicitudServicios();
            String usuarioJefe = appServices
                    .getCandidateUserByList(appServices.getUserXDeptsXrevisores(departamento.getIdBcbg()));
            if (usuarioJefe != null && !usuarioJefe.isEmpty()) {
                if (validacionesTramite()) {
                    //String usuariosAsignados = appServices.getCandidateUsuarioResponsable(usuariosSelect);
                    HashMap<String, Object> pars = this.getParamTramite(usuariosAsignados, usuarioJefe,"/procesos/gestionDespacho/atenderSolicitudTramite.xhtml");
                    ProcessInstance p = this.startProcessByDefinitionKey(tipoTramite.getActivitykey(), pars);                          
                    if (p != null) {
                        historicoTramites.setNameUser(usuariosAsignados);
                        historicoTramites.setIdProceso(p.getId());
                        historicoTramites.setTipoTramite(tipoTramite);
                        historicoTramites.setSolicitante(solicitante);
                        historicoTramites.setNombreSolicitante(solicitante.getNombreCompleto());
                        historicoTramites.setCorreoNotificacion(solicitudServicios.getCorreoNotificacion());
                        solicitudServicios.setTramite(historicoTramites);
                        // usuario_ingreso
                        SolicitudDepartamento solicitudDepartamento = new SolicitudDepartamento();
                        solicitudDepartamento.setEstado(Boolean.TRUE);
                        solicitudDepartamento.setDepartamento(departamento);
                        solicitudDepartamento.setSolicitud(solicitudServicios);
                        sol_serv = solicitudDepartamento.getSolicitud();
                        solicitudDepartamento.setResponsables(usuariosAsignados);
                        solicitudDepartamento.setFecha(new Date());
                        /*solicitudDepartamento = (SolicitudDepartamento) service.methodPOST(solicitudDepartamento,
                                SisVars.ws + "solicitudDepartamentos/guardar", SolicitudDepartamento.class);*/
                        solicitudDepartamento = appServices.guardarSolicitudDepartamento(solicitudDepartamento);
                        observacion = "";
                        asunto = "";
                        agregarDocumentoAdjunto(false, "", solicitudDepartamento );
                        if (solicitudDepartamento != null && solicitudDepartamento.getId() != null) {
                            /*agregarDocumentoAdjunto(false, "");
                            generarNumTramite();
                            historicoTramites.setNameUser(usuariosAsignados);
                            historicoTramites.setIdProceso(p.getId());
                            historicoTramites.setTipoTramite(tipoTramite);
                            historicoTramites.setSolicitante(solicitante);
                            historicoTramites.setNombreSolicitante(solicitante.getNombreCompleto());*/
                            solicitudDepartamentoDB = solicitudDepartamento;
                            historicoTramites = solicitudDepartamento.getSolicitud().getTramite();
                            JsfUti.messageInfo(null, Messages.iniciarProcesoOk, "");
                            JsfUti.executeJS("PF('continuarDlg').show()");
                            solicitudServicios = solicitudDepartamento.getSolicitud();
                            //agregarDocumentoAdjunto(false, "");
                            if(notificar){
                                enviarCorrreo(sol_serv);
                            }                            
                            item = new ServiciosDepartamento();
                            proceso = new TipoProceso();
                            /*ventanilla.completarAsignarAtenderTramite(1, sol_serv,
                                    historicoTramites, usuariosAsignados,session.getUsuarioDocs(),userListSeleccionados,observacion);*/
                            JsfUti.update("formMain");
                            JsfUti.update("frmContinuar");
                        } else {
                            JsfUti.messageError(null, Messages.error, "");
                        }

                    } else {
                        JsfUti.messageError(null, Messages.error, "");
                    }
                }
            } else {
                JsfUti.messageError(null, "Error",
                        "No existe un usuario asignado para la validación de la solicitud, por favor asigne a un revisor antes de continuar con el trámite.");
            }

        } catch (Exception e) {
            System.out.println("//EXCEPTION " + e.getMessage());
            JsfUti.messageError(null, Messages.error, "");
            LOG.log(Level.SEVERE, null, e);
        }
    }

    public Boolean validacionesTramite() {
        try {

            if (asunto == null || asunto.isEmpty()) {
                JsfUti.messageError(null, "", "Ingrese un asunto");
                return Boolean.FALSE;
            }
            if (observacion == null || observacion.isEmpty()) {
                JsfUti.messageError(null, "", "Ingrese una observación");
                return Boolean.FALSE;
            }
            if (solicitudInterna == null) {
                JsfUti.messageError(null, "", "Especifique si es un trámite externo o interno");
                return Boolean.FALSE;
            }
            return Boolean.TRUE;
        } catch (Exception e) {
            System.out.println("//Exception validacionesTramite " + e.getMessage());
            return false;
        }
    }

    public SolicitudServicios crearSolicitudServicio(String usuariosAsignados) {
        SolicitudServicios solicitudServicio = new SolicitudServicios();
        solicitudServicio.setSolicitudInterna(solicitudInterna);
        solicitudServicio.setDescripcionInconveniente(observacion.toUpperCase());
        solicitudServicio.setAsunto(asunto.toUpperCase());        
        solicitudServicio.setCampoReferencia(campoReferencia != null ? campoReferencia.toUpperCase() : null);
        solicitudServicio.setCodigoProceso(codigoProceso != null ? codigoProceso.toUpperCase() : null);
        solicitudServicio.setAsignados(usuariosAsignados);
        solicitudServicio.setAsignado(Boolean.TRUE);
        solicitudServicio.setFechaCreacion(new Date());
        solicitudServicio.setStatus("A");
        solicitudServicio.setPrioridad(50);
        solicitudServicio.setCorreoNotificacion(solicitante.getCorreo());
        //historicoTramites.setCorreoNotificacion(solicitudServicio.getCorreoNotificacion());
        solicitudServicio.setDepartamento(departamento);
        if (proceso != null) {
            solicitudServicio.setTipoProceso(proceso);
        }
        solicitudServicio.setTipoTramite(tipoTramite);
        solicitudServicio.setRepresentante(solicitante.getNombreCompleto());
        //solicitudServicio.setTramite(historicoTramites);
        solicitudServicio.setEnteSolicitante(solicitante);
        solicitudServicio.setDocumentos(initDocumentos());
        solicitudServicio.setUsuarioIngreso(appServices.getUsuario(new User(session.getUserId())));
        return solicitudServicio;
    }

    public HashMap<String, Object> getParam(String usuariosAsignados, String jefe) {
        try {
            HashMap<String, Object> pars = new HashMap<>();
            pars.put("asignarUsuario", usuariosAsignados);
            pars.put("validarSolicitud", jefe);
            pars.put("prioridad", 50);
            return pars;
        } catch (Exception e) {
            System.out.println("//Exception getParam " + e.getMessage());
            return new HashMap<>();
        }
    }
    
     public HashMap<String, Object> getParamTramite(String usuariosAsignados, String jefe,String form) {
        try {
            HashMap<String, Object> pars = new HashMap<>();
            pars.put("asignarUsuario", usuariosAsignados);
            pars.put("validarSolicitud", jefe);
            pars.put("prioridad", 50);
            pars.put("form",form);
            return pars;
        } catch (Exception e) {
            System.out.println("//Exception getParam " + e.getMessage());
            return new HashMap<>();
        }
    }

    public Boolean validarRequisitos() {
        if (Utils.isEmpty(requisitosModelList)) {
            return Boolean.FALSE;
        } else {
            for (ListaRequisitosModel rq : requisitosModelList) {
                if (rq.getServiciosRequisitos().getRequerido() && Utils.isEmpty(rq.getFile())) {
                    return Boolean.TRUE;
                }
            }
        }
        return Boolean.FALSE;
    }

    public void continuarProceso() {
        JsfUti.redirectFaces("/procesos/dashBoard.xhtml");
    }

    public void initListTramite() {
        tipoTramite = appServices.findTipoTramite(new TipoTramite(Boolean.TRUE, "VU"));
        if (tipoTramite == null || tipoTramite.getId() == null) {
            JsfUti.messageError("", "", "No existe un trámite de ventanilla única");
        }
        tramiteInterno = tipoTramite.getInterno();
    }

    private void initDepartamentos() {
        departamentos = appServices.findAllCustomDireccionDepartamento();
        departamentos = departamentos.stream()
                    .filter(d->"DEP-64".equals(d.getCodigo().trim()))
                    .collect(Collectors.toList());
        procesoList = new ArrayList<>();
        procesoList = appServices.getProcesosXDepartamento(departamentos.get(0).getId());
    }
    
    private void loadIndices(){
        indices = new ArrayList<>();
        indices = documentalService.getIndices().stream().filter(e -> e.getDescripcion().equals("Documentos"))                                                
                                    .collect(Collectors.toList());
    }

    public void initDepartamentoDesdeTipoTramite() {
        tramiteInterno = tipoTramite.getInterno();
        categoriaTramite = Boolean.FALSE;
        if (tipoTramite != null && tipoTramite.getId() != null && tipoTramite.getDepartamento() != null) {
            departamento = tipoTramite.getDepartamento();
            initProcesosDepartamentos();
            validarTipoServicio = tipoTramite.getAbreviatura().equals("PAPC") ? Boolean.TRUE : Boolean.FALSE;
        } else {
            validarTipoServicio = Boolean.TRUE;
            departamento = null;
        }
        initRequisitos();
    }

    public void initProcesosDepartamentos() {
        try {
            categoriaTramite = Boolean.FALSE;
            if (departamento != null && departamento.getId() != null) {
                //itemList = new ArrayList<>();
                procesoList = new ArrayList<>();
                ServiciosDepartamento i = new ServiciosDepartamento(new Departamento(departamento.getId()),
                        new TipoTramite(tipoTramite.getId()));
                //itemList = appServices.getListItems(i);
                procesoList = appServices.getProcesosXDepartamento(departamento.getId());

            }
        } catch (Exception e) {
            System.out.println("//Exception initServiciosDepartamento: " + e.getMessage());
        }
    }

    public void initServicios() {
        ServiciosDepartamento i = new ServiciosDepartamento(new TipoTramite(tipoTramite.getId()));
        itemList = appServices.getListItems(i);        
    }

    public void initRequisitos() {
        try {
            serviciosRequisitoList = new ArrayList<>();
            requisitosModelList = new ArrayList<>();
            departamento = proceso.getDepartamento();
            ServiciosDepartamentoRequisitos req = null;
            req = new ServiciosDepartamentoRequisitos(new TipoProceso(proceso.getId()));
            
            if (req != null) {
                //serviciosRequisitoList = appServices.getDeptsItemsRequisito(req);
                serviciosRequisitoList = appServices.getRequisitoProceso(req.getTipoProceso().getId());
                for (ServiciosDepartamentoRequisitos sv : serviciosRequisitoList) {
                    requisitosModel = new ListaRequisitosModel();
                    requisitosModel.setServiciosRequisitos(sv);
                    requisitosModel.setFile(requisitosModel.getFile());
                    requisitosModelList.add(requisitosModel);
                }
            }
            initListUsuarios();
        } catch (Exception e) {
            System.out.println("//Exception Requisitos " + e.getMessage());
        }
    }
    public void findRequisitos() {
        try {
            serviciosRequisitoList = new ArrayList<>();
            requisitosModelList = new ArrayList<>();

            ServiciosDepartamentoRequisitos req = null;
            req = new ServiciosDepartamentoRequisitos(new TipoProceso(proceso==null?solicitudServicios.getTipoProceso().getId():proceso.getId()));
            
            if (req != null) {
                //serviciosRequisitoList = appServices.getDeptsItemsRequisito(req);
                serviciosRequisitoList = appServices.getRequisitoProceso(req.getTipoProceso().getId());
                for (ServiciosDepartamentoRequisitos sv : serviciosRequisitoList) {
                    requisitosModel = new ListaRequisitosModel();
                    requisitosModel.setServiciosRequisitos(sv);
                    requisitosModel.setFile(requisitosModel.getFile());
                    requisitosModelList.add(requisitosModel);
                }
            }
        } catch (Exception e) {
            System.out.println("//Exception Requisitos " + e.getMessage());
        }
    }
    
    public String getArchivoPermitido() {
        if (documento.getRequisito() != null && !documento.getRequisito().getNombre().isEmpty()) {
            return documento.getRequisito().getFormato_archivo().contains("pdf") ? "PDF"
                    : documento.getRequisito().getFormato_archivo().contains("zip") ? "ZIP"
                    : documento.getRequisito().getFormato_archivo().contains("word") ? "WORD"
                    : documento.getRequisito().getFormato_archivo().contains("excel")
                    ? "EXCEL"
                    : "JPEG";
        }
        return "";
    }

    public String getTipoArchivo() {
        if (documento.getRequisito() != null && !documento.getRequisito().getNombre().isEmpty()) {
            System.out.println("formato:" + documento.getRequisito().getFormato_archivo());
            return documento.getRequisito().getFormato_archivo().contains("pdf") ? "/(\\.|\\/)(pdf)$/"
                    : documento.getRequisito().getFormato_archivo().contains("zip")
                    ? "/(\\.|\\/)(zip)$/"
                    : documento.getRequisito().getFormato_archivo().contains("word")
                    ? "/(\\.|\\/)(doc|docx)$/"
                    : documento.getRequisito().getFormato_archivo().contains("excel")
                    ? "/(\\.|\\/)(xls|xlsx)$/"
                    : "/(\\.|\\/)(jpe?g)$/";
        }  
        JsfUti.executeJS("PF('myButtonWidget').disable()");
        return "/(\\.|\\/)(gif|jpe?g|png|pdf)$/i";
    }
 
    public void cargarArchivos(FilesUploadEvent event) {
        try {
            System.out.println("cargarArchivos");
            if (files == null) {
                files = new ArrayList<>();
            }

            for (UploadedFile uploadedFile : event.getFiles().getFiles()) {
                File f = FilesUtil.copyFileServer(uploadedFile, SisVars.rutaRepositorioArchivo);
                anadirFiles(f, uploadedFile, false);
            }
            JsfUti.update("messages");
            JsfUti.messageInfo(null, "Información", "El archivo se subió correctamente.");
            JsfUti.executeJS("PF('DlgoDocumento').hide()");
            JsfUti.executeJS(" PF('myButtonWidget').enable()");
            JsfUti.update("formDocumento");
        } catch (IOException e) {
            JsfUti.messageError(null, "Ocurrió un error al subir el archivo", "");
        }
    }
      
    public void cargarArchivo(FileUploadEvent event) {
        this.uploadedFile = null;
        System.out.println("event.getFile().getContentType():  " + event.getFile().getContentType());
        uploadedFile  = event.getFile();
        if (uploadedFile != null && uploadedFile.getContent() != null && uploadedFile.getContent().length > 0 && uploadedFile.getFileName() != null) {
            System.out.println("file: " + uploadedFile.getContentType());
            this.uploadedFile = uploadedFile;
            JsfUti.messageInfo(null, "Archivo cargado correctamente", "");
        }
    }
    
        public void grabarArchivo() {
        try {
                if (uploadedFile != null) {
                    if (docs != null) {
                        if (Utils.isNotEmpty(docs.getImagenes())) {
                            ss.borrarDatos();
                            ss.instanciarParametros();
                            ss.agregarParametro("archivoId", docs.getId());
                             JsfUti.messageInfo(null, "Archivo guardado correctamente", "");
                            closeDialogDoc();                            
                        } else if (Utils.isNotEmptyString(docs.getId())) {
                            JsfUti.messageInfo(null, "Archivo cargado correctamente", "");
                            closeDialogDoc();
                        } else {
                            JsfUti.messageError(null, Messages.intenteNuevamente, "");
                        }
                    } else {
                        JsfUti.messageError(null, Messages.intenteNuevamente, "");
                    }
                } else {
                    JsfUti.messageError(null, Messages.subirArchivo, "");
                }            
        } catch (Exception e) {
            e.printStackTrace();            
        }

    }
        
     public ArchivoIndexDto crearAchivoDto(String contentType) {
        ArchivoIndexDto archivoIndex = new ArchivoIndexDto();
        archivoIndex.setDetalleDocumento(indice.getDescripcionArchivo());
        archivoIndex.setEstado(Boolean.TRUE);
        archivoIndex.setTipoIndexacion(indice.getDescripcion());
        archivoIndex.setFormatoUpload(contentType);
        List<ArchivoIndexCampoDto> detalles = new ArrayList<>();
        for (IndexacionCampo ic : indice.getCampos()) {
            detalles.add(new ArchivoIndexCampoDto(ic.getTipoDato(), ic.getDescripcion(), ic.getCategorias(), ic.getDetalle(), ic.getObligatorio()));
        }
        archivoIndex.setDetalles(detalles);
        return archivoIndex;
    }
 
    
    public void handleFileUpload(FileUploadEvent event) {
        try {
            if (indice != null) {
                for (IndexacionCampo ic : indice.getCampos()) {
                    if (ic.getObligatorio()) {
                        if (Utils.isEmptyString(ic.getDetalle())) {
                            JsfUti.messageError(null, Messages.camposObligatorios, "");
                            return;
                        }
                    }   
                }         
                setUploadedFile(event.getFile());
                file = FilesUtil.copyFileServer(event.getFile(), SisVars.rutaRepositorioArchivo);
                JsfUti.messageInfo(null, "Información", "El archivo se subió correctamente.");
                ArchivoIndexDto archivoIndex = new ArchivoIndexDto();
                //archivoIndex.setTramite(historicoTramites.getCodigo());//solicitudServicios.getTipoServicio().getNombre()
                //archivoIndex.setNumTramite(historicoTramites.getCodigo());
                archivoIndex.setEstado(Boolean.TRUE);
                JsfUti.executeJS("PF('myButtonWidget').enable()");
                if (documento.getRequisito() != null) {
                    if (Utils.isNotEmptyString(documento.getDescripcion())) {
                        archivoIndex.setDetalleDocumento(documento.getDescripcion() + " " + documento.getRequisito().getNombre());
                    } else {
                        archivoIndex.setDetalleDocumento(documento.getRequisito().getNombre());
                    }
                } else if (Utils.isNotEmptyString(documento.getDescripcion())) {
                    archivoIndex.setDetalleDocumento(documento.getDescripcion());
                } else {
                    //archivoIndex.setDetalleDocumento(historicoTramites.getCodigo());//solicitudServicios.getTipoServicio().getNombre()
                }

                archivoIndex.setTipoIndexacion(indice.getDescripcion());
                List<ArchivoIndexCampoDto> detalles = new ArrayList<>();
                for (IndexacionCampo ic : indice.getCampos()) {
                    detalles.add(new ArchivoIndexCampoDto(ic.getTipoDato(), ic.getDescripcion(), ic.getCategorias(), ic.getDetalle(), ic.getObligatorio()));
                }
                archivoIndex.setDetalles(detalles);
                docs = documentalService.guardarArchivo(getUploadedFile(), archivoIndex);
                if(proceso != null){
                    file = new File(docs.getRuta());
                    listFile.add(file);
                }
                    
                if (docs != null) {
                    documento.setCodigoVerificacion(docs.getId());
                }
            } else {
                JsfUti.messageError(null, "Debe escoger el tipo de índexación", "");
            }

        } catch (Exception e) {
            JsfUti.messageError(null, "Ocurrió un error al subir el archivo", "");
        }
        
    }

    public void aceptarDocumento() {
        JsfUti.executeJS("PF('DlgoDocumento').hide()");
        JsfUti.update("formDocumento");
    }
    
    public void agregarDocumento(Boolean tieneFirma, String archivo) {
        try {
            if (file != null && getUploadedFile() != null && documento != null) {
//            SolicitudDocumentos documento = new SolicitudDocumentos();
                findRequisitos();
                documento.setEstado("A");
                documento.setFechaCreacion(new Date());
                String nombreU = file.getAbsolutePath().substring(file.getAbsolutePath().lastIndexOf('\\') + 1, file.getAbsolutePath().length());
                documento.setNombreArchivo(nombreU);
                documento.setTipoArchivo(getUploadedFile().getContentType());
                documento.setTieneFirmaElectronica(tieneFirma);
                documento.setRutaArchivo(!archivo.isEmpty() ? archivo : file.getAbsolutePath());
                documento.setUsuario(session.getName_user());
                documento.setSolicitud(new SolicitudServicios(solicitudServicios.getId()));
                documento.setEsfinal(true);
                documento.setRequisito(requisitosModelList.get(0).getServiciosRequisitos());                
                documentosNuevos.add(documento);

                JsfUti.executeJS("PF('DlgoDocumento').hide()");
                file = null;
                setUploadedFile(null);
            } else {
                JsfUti.messageError(null, "Debe subir un documento para continuar y escribir una despcripción", "");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void agregarDocumentoAdjunto(Boolean tieneFirma, String archivo,SolicitudDepartamento solicitudDepartamento ) {
        try {
            if (file != null && getUploadedFile() != null && documento != null) {
//            SolicitudDocumentos documento = new SolicitudDocumentos();
                findRequisitos();
                documento.setEstado("A");
                documento.setFechaCreacion(new Date());
                String nombreU = file.getAbsolutePath().substring(file.getAbsolutePath().lastIndexOf('\\') + 1, file.getAbsolutePath().length());
                documento.setNombreArchivo(nombreU);
                documento.setTipoArchivo(getUploadedFile().getContentType());
                documento.setTieneFirmaElectronica(tieneFirma);
                documento.setRutaArchivo(!archivo.isEmpty() ? archivo : file.getAbsolutePath());
                documento.setUsuario(session.getName_user());
                documento.setSolicitud(new SolicitudServicios(solicitudDepartamento.getSolicitud().getId()));
                documento.setEsfinal(true);
                documento.setRequisito(requisitosModelList.get(0).getServiciosRequisitos());
                documentosNuevos.add(documento);
                GuardarDocs();
                JsfUti.executeJS("PF('DlgoDocumento').hide()");
                file = null;
                setUploadedFile(null);
            } else {
                JsfUti.messageError(null, "Error", "Debe subir un documento para continuar y escribir una despcripción");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
     public void eliminarDocumento(int index) {
        SolicitudDocumentos sd = this.documentosNuevos.get(index);
        File f = new File(sd.getRutaArchivo());
        if (f.exists()) {
            f.delete();
        }
        documentosNuevos.remove(index);
    }
    
    
     public void agregarFirmarDocumento(Boolean imagenPDF) {
        try {
            if (file != null && getUploadedFile() != null) {
                if (session.getFirmaElectronica() != null) {
                    FirmaElectronica fe = session.getFirmaElectronica();
                    fe.setArchivoFirmar(file.getAbsolutePath());
                   // fe.setMotivo(solicitudServicios.getTipoServicio().getNombre().toUpperCase());

                    fe.setNumeroPagina(1);
                    fe.setUrlQr("");

                    FirmaElectronicaModel firma = new FirmaElectronicaModel();
                    firma.setFechaCreacion(new Date());
                    firma.setFechaFirmar(new Date());
                    firma.setFirmaElectronica(fe);

                    ss.instanciarParametros();

                    ss.agregarParametro("firmaElectronicaModel", firma);
                    ss.agregarParametro("imagenPDF", imagenPDF);
                    ss.agregarParametro("fechaFirma", new Date());
                    JsfUti.openDialogFrame("/resources/dialog/dlgFirmaElectronicaFecha.xhtml", "95%", "95%");

                } else {
                    JsfUti.messageError(null, "Debe cargar y validar su firma electrónica para continuar", "");
                }
            } else {
                JsfUti.messageError(null, "Debe subir un documento para continuar", "");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }        
    
      public void GuardarDoscSinReasignar() throws IOException {
        if (Utils.isNotEmpty(documentosNuevos)) {
           try{
            appServices.actualizarSolicitudDocumentos(documentosNuevos);
            JsfUti.messageInfo(null, "Información", "El archivo se guardo correctamente.");
            JsfUti.update("tbSolicitud:pnlDocs_content");       
            JsfUti.redirectFaces("/procesos/gestionDespacho/atenderSolicitudTramite.xhtml");
            }catch(Exception e){
            System.out.print("GuardarDoscSinReasignar-"+e.getMessage());
            }
           /* documentos = appServices.buscarSolicitudDocumentos(new SolicitudDocumentos(new SolicitudServicios(solicitudServicios.getId())));
            //ObtenerDocumentosXFase();
            documentosNuevos = new ArrayList<>();
            solicitudServicios.setDocumentos(documentos);*/
        }
    }
      
    public void GuardarDocs() throws IOException {
        if (Utils.isNotEmpty(documentosNuevos)) {
           try{
            appServices.actualizarSolicitudDocumentos(documentosNuevos);  
            PrimeFaces.current().executeScript("enableButton();"); 
            }catch(Exception e){
                System.out.print("GuardarDoscSinReasignar-"+e.getMessage());
            }
        }
    }

    public void anadirFiles(File f, UploadedFile uploadedFile, Boolean estaFirmado) {
        try {
            if (f != null) {
                requisitosModel.setFile(f);

                ArchivoIndexDto archivoIndex = new ArchivoIndexDto();
                archivoIndex.setTramite(item.getNombre() + "\n" + requisitosModel.getServiciosRequisitos().getNombre());
                archivoIndex.setNumTramite(historicoTramites.getCodigo());
                archivoIndex.setEstado(Boolean.TRUE);
                archivoIndex.setDetalleDocumento(indice.getDescripcionArchivo());
                archivoIndex.setTipoIndexacion(indice.getDescripcion());
                List<ArchivoIndexCampoDto> detalles = new ArrayList<>();
                for (IndexacionCampo ic : indice.getCampos()) {
                    detalles.add(new ArchivoIndexCampoDto(ic.getTipoDato(), ic.getDescripcion(), ic.getCategorias(),
                            ic.getDetalle(), ic.getObligatorio()));
                }
                archivoIndex.setDetalles(detalles);
                ArchivoDocs docs;
                if (!estaFirmado) {
                    docs = documentalService.guardarArchivo(uploadedFile, archivoIndex);
                } else {
                    String contentType = "application/pdf";
                    String nombreArchivo = new Date().getTime() + "_"
                            + StringUtils.stripAccents(indice.getDescripcionArchivo()).replace(" ", "_")
                                    .replace("-", "_").concat(".pdf");
                    docs = documentalService.guardarArchivo(contentType, nombreArchivo, Files.readAllBytes(f.toPath()),
                            archivoIndex);
                }
                if (docs != null) {
                    System.out.println("docs.getId(): " + docs.getId());
                    requisitosModel.getServiciosRequisitos().setIdOrigamiDocs(docs.getId());
                }
                this.requisitosModelList.add(this.requisitosModelList.indexOf(requisitosModel), requisitosModel);
                this.requisitosModelList.remove(this.requisitosModelList.indexOf(requisitosModel));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void openDlgNotificar() {
        loadUserNotificacion();
        JsfUti.executeJS("PF('dlgNotificar').show()");
        JsfUti.update("formNotificar");
    }

    public void loadUserNotificacion() {
        departamentoNotificar = new Departamento();
        // usuariosNotificacion = new ArrayList<>();
        // usuariosListaDlg = new ArrayList<>();
    }

    public void initUsuariosNotificar() {
        usuariosNotif = appServices.getUsuarioXDepts(departamentoNotificar.getId(),departamentoNotificar.getIdBcbg());
    }

    public Boolean validarResponsable(List<UsuarioResponsable> roles) {
        if (!Utils.isEmpty(roles)) {
            for (UsuarioResponsable r : roles) {
                if (r.getDepartamento().equals(departamento)
                        && r.getResponsable()) {
                    return Boolean.TRUE;
                }
            }
        }
        return Boolean.FALSE;
    }

    public List<SolicitudDocumentos> initDocumentos() {
        List<SolicitudDocumentos> documentos = new ArrayList<>();
        for (ListaRequisitosModel model : requisitosModelList) {

            if (model.getFile() != null) {
                for (int i = 0; i < model.getFile().size(); i++) {
                    solicitudDocumentos = new SolicitudDocumentos();
                    solicitudDocumentos.setEstado("A");
                    solicitudDocumentos.setUsuario(session.getName_user());
                    solicitudDocumentos.setFechaCreacion(new Date());
                    solicitudDocumentos.setTieneFirmaElectronica(Boolean.FALSE);
                    solicitudDocumentos.setRequisito(model.getServiciosRequisitos());
                    solicitudDocumentos.setNombreArchivo(model.getFile().get(i).getName());
                    solicitudDocumentos.setDescripcion(model.getServiciosRequisitos().getUrlDocumento());
                    solicitudDocumentos.setEsfinal(true);
                    try {
                        solicitudDocumentos.setTipoArchivo(Files.probeContentType(model.getFile().get(i).toPath()));
                    } catch (Exception e) {
                        solicitudDocumentos.setTipoArchivo(model.getServiciosRequisitos().getFormato_archivo());
                    }
                    solicitudDocumentos.setRutaArchivo(model.getFile().get(i).getAbsolutePath());
                    solicitudDocumentos.setCodigoVerificacion(model.getServiciosRequisitos().getIdOrigamiDocs());
                    documentos.add(solicitudDocumentos);
                }
            } else {
                solicitudDocumentos = new SolicitudDocumentos();
                solicitudDocumentos.setEstado("A");
                solicitudDocumentos.setUsuario(session.getName_user());
                solicitudDocumentos.setFechaCreacion(new Date());
                solicitudDocumentos.setTieneFirmaElectronica(Boolean.FALSE);
                solicitudDocumentos.setRequisito(model.getServiciosRequisitos());
                solicitudDocumentos.setNombreArchivo("Archivo no cargado");
                solicitudDocumentos.setDescripcion(model.getServiciosRequisitos().getUrlDocumento());
                documentos.add(solicitudDocumentos);
            }

        }

        return Utils.isNotEmpty(documentos) ? documentos : null;
    }

    public void abrirDlgBuscarDocs(ListaRequisitosModel model) {
        this.requisitosModel = model;
        JsfUti.openDialogFrame("/resources/dialog/dlgDocumentos.xhtml", "80%", "95%");
    }

    public void documentoSeleccionado(SelectEvent event) {
        try {
            ArchivoDocs docs = (ArchivoDocs) event.getObject();
            File f = new File(docs.getRuta());
            requisitosModel.setFile(f);
            this.requisitosModelList.add(this.requisitosModelList.indexOf(requisitosModel), requisitosModel);
            this.requisitosModelList.remove(this.requisitosModelList.indexOf(requisitosModel));

            ArchivoIndexDto archivoIndex = new ArchivoIndexDto();
            archivoIndex.setTramite(item.getNombre() + "\n" + requisitosModel.getServiciosRequisitos().getNombre());
            archivoIndex.setNumTramite(historicoTramites.getCodigo());
            archivoIndex.setEstado(Boolean.TRUE);
            archivoIndex.setDetalleDocumento(docs.getDetalleDocumento());
            archivoIndex.setTipoIndexacion(docs.getTipoIndexacion());
            List<ArchivoIndexCampoDto> detalles = new ArrayList<>();
            for (IndexacionCampo ic : docs.getDetalles()) {
                detalles.add(new ArchivoIndexCampoDto(ic.getTipoDato(), ic.getDescripcion(), ic.getCategorias(),
                        ic.getDetalle(), ic.getObligatorio()));
            }
            archivoIndex.setDetalles(detalles);
            documentalService.guardarArchivo(f, archivoIndex);
            JsfUti.update("messages");
            JsfUti.messageInfo(null, "Información", "Los archivos se cargaron correctamente");
            //JsfUti.update(":formMain:dtRequisitos");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void abrirDlgArchivos() {
        this.requisitosModel = null;
        JsfUti.executeJS("PF('DlgoDocumento').show()");
        JsfUti.update("formDocumento");
    }

    public void setFile(ListaRequisitosModel model) {
        model.setFile(new ArrayList<>());
    }

    public void buscarSolicitante() {
        try {
            if (solicitante.getIdentificacion() != null) {
                if (!solicitante.getIdentificacion().isEmpty()) {
                    Persona enteREST = appServices.buscarCatEnte(new Persona(solicitante.getIdentificacion()));
                    if (enteREST == null) {
                        ss.instanciarParametros();
                        ss.agregarParametro("ciRuc_", solicitante.getIdentificacion());
                        showDlg("/resources/dialog/dlgCrearPersona");
                    } else {
                        solicitante = enteREST;
                        obtenerCorreoConDominio();
                    }
                    JsfUti.update("formMain:pnlSolicitante");
                } else {
                    ss.instanciarParametros();
                    ss.agregarParametro("ciRuc_", solicitante.getIdentificacion());
                    showDlg("/resources/dialog/dlgCrearPersona");
                }

            }
        } catch (Exception e) {
            System.out.println("Exception " + e.getMessage());
        }
    }  

    private void obtenerCorreoConDominio() {
        if (solicitante != null && solicitante.getCorreo() != null && !solicitante.getCorreo().isEmpty()) {
            String[] dom = solicitante.getCorreo().split("@");//solicitante.getUsuario().getCorreo().split("@");
            correo = solicitante.getCorreo();//dom[0];
            dominio = "@" + dom[1];
            size = solicitante.getCorreo().length();//23;
        } else {
            size = 38;
        }
        if (solicitante != null && solicitante.getCorreoSecundario() != null
                && !solicitante.getCorreoSecundario().isEmpty()) {
            System.out.println("dom:" + solicitante.getCorreoSecundario().replaceAll("\\s+",""));
            if (!solicitante.getCorreoSecundario().replaceAll("\\s+","").equals("")) {
                String[] dom = solicitante.getCorreoSecundario().split("@");
                correoSecundario = dom[0];
                if(!dom[1].equals(""))
                    dominioSecundario = "@" + dom[1];
                else
                    dominioSecundario = "@";
            }else{
                correoSecundario = "";
                dominioSecundario = "";
            }
        }
    }

    public Boolean deshabilitarCorreo() {
        if (dominio.contains(Variables.dominioCorreo)) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    public Boolean habilitarCorreoSecundario() {
        if (dominio.contains(Variables.dominioCorreo)) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    public String onFlowProcess(FlowEvent event) {
        if (event.getNewStep().equals("requisitos")) {
            if (solicitante.getId() == null) {
                JsfUti.messageError(null, "Debe ingresar los datos el solicitante", "");
                return event.getOldStep();
            }
            if (departamento == null || departamento.getId() == null) {
                JsfUti.messageError(null, "Debe escoger el departamento", "");
                return event.getOldStep();
            }
            if (tipoTramite == null || tipoTramite.getId() == null) {
                JsfUti.messageError(null, "Debe escoger el tipo de trámite", "");
                return event.getOldStep();
            }
            if (item == null || item.getId() == null) {
                JsfUti.messageError(null, "Debe escoger el servicio", "");
                return event.getOldStep();
            }
        }
        return event.getNewStep();
    }

    /**
     * Se ejecuta una vez que el dialog framework invocado se cierra y devuelve
     * el objecto CatEnte seleccionado y setea el ente como solicitante
     *
     * @param event Evento con los datos de la vista y el objecto que retorna el
     *              dialogFramework
     */
    public void selectSolicitante(SelectEvent event) {
        solicitante = (Persona) event.getObject();
        obtenerCorreoConDominio();
    }

    public void limpiarDatosSolicitante() {
        solicitante = new Persona();
        correo = "";
        dominio = "@outlook.com";
        correoSecundario = "";
    }

    public void actualizarDatosSolicitante() {
        if (validarSolicitante()) {
            solicitante.setCorreo(correo);
            solicitante.setFechaMod(new Date());
            solicitante.setUserMod(session.getName_user());
            Persona enteREST = appServices.registrarActualizarCatEnte(solicitante);
            if (enteREST != null) {
                String[] dom = solicitante.getCorreo().split("@");
                correo = solicitante.getCorreo();//dom[0];
                dominio = "@" + dom[1];
                size = solicitante.getCorreo().length();//23;
                JsfUti.messageInfo(null, "Datos actualizados", "");
            } else {
                JsfUti.messageError(null, "Intente nuevamente", "");
            }
        }
    }

    public Boolean validarSolicitante() {
        if (solicitante.getIdentificacion() == null || solicitante.getIdentificacion().isEmpty()) {
            JsfUti.messageError(null, "Ingrese una identificación", "");
            return Boolean.FALSE;
        }
        if (solicitante.getIdentificacion().length() == 13) {
            if (solicitante.getRazonSocial() == null || solicitante.getRazonSocial().isEmpty()) {
                JsfUti.messageError(null, "Ingrese la razón social", "");
                return Boolean.FALSE;
            }
            if (solicitante.getNombreComercial() == null || solicitante.getNombreComercial().isEmpty()) {
                JsfUti.messageError(null, "Ingrese el nombre comercial", "");
                return Boolean.FALSE;
            }
        } else if (solicitante.getIdentificacion().length() == 10) {
            if (solicitante.getNombres() == null || solicitante.getNombres().isEmpty()) {
                JsfUti.messageError(null, "Ingrese los nombres del solicitante", "");
                return Boolean.FALSE;
            }
            if (solicitante.getApellidos() == null || solicitante.getApellidos().isEmpty()) {
                JsfUti.messageError(null, "Ingrese los apellidos del solicitante", "");
                return Boolean.FALSE;
            }
        }

        if (correo == null || correo.isEmpty()) {
            JsfUti.messageError(null, "Ingrese el correo del solicitante", "");
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    public void redirectTab() {
        if (solicitudDepartamentoDB != null && solicitudDepartamentoDB.getId() != null) {
            ss.borrarDatos();
            ss.borrarParametros();
            System.out.println("URL REPORTE " + SisVars.ws + "documento/solicitud/" + solicitudDepartamentoDB.getId());
            ss.setUrlWebService(SisVars.ws + "documento/solicitud/" + solicitudDepartamentoDB.getId());
            JsfUti.executeJS("PF('dlgTicked').show()");
            JsfUti.update("frmTicked");
        } else {
            JsfUti.messageError(null, "Error al imprimir, por favor intente nuevamente", "");
        }
    }

    public void updateCategoriatramite() {
        if (item == null) {
            categoriaTramite = Boolean.FALSE;
        } else {
            categoriaTramite = Boolean.TRUE;
        }
    }

    public void closeDialogNotificacion() {
        JsfUti.executeJS("PF('dlgNotificar').hide()");
        JsfUti.update("formNotificar");
        JsfUti.update("formMain:dataListUserNotif");
    }

    public void closeDialogDoc() {
        JsfUti.executeJS("PF('DlgoDocumento').hide()");
        JsfUti.update("formDocumento");
        JsfUti.update("formMain");
    }

    public void loadDominios() {
        dominios = service.methodListGET(SisVars.ws + "dominio/findAll", Dominio[].class);
    }

    public void onRowEdit(RowEditEvent<IndexacionCampo> event) {

    }

    public void onRowCancel(RowEditEvent<IndexacionCampo> event) {
    }

    public void validarCampoTesauro() {
        if (indice != null && Utils.isNotEmptyString(indice.getDescripcionArchivo())) {
            String[] palabras = indice.getDescripcionArchivo().split(" ");
            for (String s : palabras) {
                s = s.trim().toLowerCase();
                Tesauro tes = documentalService.validarIndexacionTesauro(new Tesauro(s));
                if (tes != null) {
                    if (!sugerencias.contains(tes)) {
                        sugerencias.add(tes);
                    }
                }
            }
        }
    }

    public void agregarFirmarDocumento() {
        try {
            if (requisitosModel != null && Utils.isNotEmpty(requisitosModel.getFile())) {
                if (requisitosModel.getFile().size() == 1) {
                    if (session.getFirmaElectronica() != null) {

                        FirmaElectronica fe = session.getFirmaElectronica();
                        File f = requisitosModel.getFile().get(0);
                        fe.setArchivoFirmar(f.getAbsolutePath());
                        fe.setMotivo(requisitosModel.getServiciosRequisitos().getNombre().toUpperCase());

                        FilesUtil.decrypt(SisVars.keyFiles, f.getAbsolutePath());

                        PdfReader reader = new PdfReader(new FileInputStream(f));
                        Integer numeroPagina = reader.getNumberOfPages();
                        reader.close();
                        FilesUtil.encrypt(SisVars.keyFiles, f.getAbsolutePath());
                        fe.setNumeroPagina(numeroPagina);
                        fe.setUrlQr("");

                        FirmaElectronicaModel firma = new FirmaElectronicaModel();
                        firma.setFechaCreacion(new Date());
                        firma.setFechaFirmar(new Date());
                        firma.setFirmaElectronica(fe);

                        ss.instanciarParametros();

                        ss.agregarParametro("firmaElectronicaModel", firma);
                        ss.agregarParametro("imagenPDF", Boolean.TRUE);
                        ss.agregarParametro("fechaFirma", new Date());
                        JsfUti.openDialogFrame("/resources/dialog/dlgFirmaElectronicaFecha.xhtml", "95%", "95%");

                    } else {
                        JsfUti.messageError(null, "Debe cargar y validar su firma electrónica para continuar", "");
                    }
                } else {
                    JsfUti.messageError(null, "Solo se puede firmar un documento", "");
                }
            } else {
                JsfUti.messageError(null, "Debe subir un documento para continuar", "");
            }

        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    public void archivoFirmado(SelectEvent event) {
        FirmaElectronica fe = (FirmaElectronica) event.getObject();
        if (fe != null) {
            requisitosModel.getFile().remove(0);
            File f = new File(fe.getArchivoFirmado());
            anadirFiles(f, null, Boolean.TRUE);
            JsfUti.executeJS("PF('DlgoDocumento').hide()");
            JsfUti.update("formDocumento");
            JsfUti.update("formMain");
        } else {
            JsfUti.messageError(null, "Error al firmar electrónicamente", "Intente nuevamente");
        }

    }
    
    public void onRowSelect(SelectEvent<UsuarioResponsable> event) {
        usuariosSeleccionadosText = getUsuariosNombres(userListSeleccionados);
        userListSeleccionados.add(event.getObject());
    }

    /*Evento que sirve para sacar el o los ultimo(s) usuario(s) seleccionado(s)*/
    public void onRowUnselect(UnselectEvent<UsuarioResponsable> event) {
        usuariosSeleccionadosText = getUsuariosNombres(userListSeleccionados);
        userListSeleccionados.remove(event.getObject());
        System.out.println("usuario Contrato seleccionado rechazo size:" + userListSeleccionados.size());
    }
    
    public String getUsuariosNombres(List<UsuarioResponsable> usuarios) {
        String cadena = "";
        if (Utils.isNotEmpty(usuarios)) {
            for (UsuarioResponsable user : usuarios) {
                cadena = cadena + "," + user.getUsuario().getNombreUsuario();
            }
            return cadena.substring(1);
        }
        return cadena;
    }

    // <editor-fold defaultstate="collapsed" desc="Getters and Setters">
    public Boolean getSelecionarCorreoSecundario() {
        return selecionarCorreoSecundario;
    }

    public void setSelecionarCorreoSecundario(Boolean selecionarCorreoSecundario) {
        this.selecionarCorreoSecundario = selecionarCorreoSecundario;
    }

    public Boolean getSeleccionarCorreo() {
        return seleccionarCorreo;
    }

    public void setSeleccionarCorreo(Boolean seleccionarCorreo) {
        this.seleccionarCorreo = seleccionarCorreo;
    }

    public Boolean getNotificar() {
        return notificar;
    }

    public void setNotificar(Boolean notificar) {
        this.notificar = notificar;
    }
    
    public String getDominioSecundario() {
        return dominioSecundario;
    }

    public void setDominioSecundario(String dominioSecundario) {
        this.dominioSecundario = dominioSecundario;
    }

    public String getCorreoSecundario() {
        return correoSecundario;
    }

    public void setCorreoSecundario(String correoSecundario) {
        this.correoSecundario = correoSecundario;
    }

    public Boolean getSolicitudInterna() {
        return solicitudInterna;
    }

    public void setSolicitudInterna(Boolean solicitudInterna) {
        this.solicitudInterna = solicitudInterna;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public Boolean getExisteResponsable() {
        return existeResponsable;
    }

    public void setExisteResponsable(Boolean existeResponsable) {
        this.existeResponsable = existeResponsable;
    }

    public ListaRequisitosModel getRequisitosModel() {
        return requisitosModel;
    }

    public void setRequisitosModel(ListaRequisitosModel requisitosModel) {
        this.requisitosModel = requisitosModel;
    }

    public List<Dominio> getDominios() {
        return dominios;
    }

    public void setDominios(List<Dominio> dominios) {
        this.dominios = dominios;
    }

    public String getDominio() {
        return dominio;
    }

    public void setDominio(String dominio) {
        this.dominio = dominio;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public HistoricoTramites getHistoricoTramites() {
        return historicoTramites;
    }

    public void setHistoricoTramites(HistoricoTramites historicoTramites) {
        this.historicoTramites = historicoTramites;
    }

    public TipoTramite getTipoTramite() {
        return tipoTramite;
    }

    public void setTipoTramite(TipoTramite tipoTramite) {
        this.tipoTramite = tipoTramite;
    }

    public List<TipoTramite> getTipoTramites() {
        return tipoTramites;
    }

    public void setTipoTramites(List<TipoTramite> tipoTramites) {
        this.tipoTramites = tipoTramites;
    }

    public ServiciosDepartamentoRequisitos getServiciosDepartamentoItemRequisito() {
        return serviciosDepartamentoItemRequisito;
    }

    public void setServiciosDepartamentoItemRequisito(
            ServiciosDepartamentoRequisitos serviciosDepartamentoItemRequisito) {
        this.serviciosDepartamentoItemRequisito = serviciosDepartamentoItemRequisito;
    }

    public List<ServiciosDepartamentoRequisitos> getServiciosRequisitoList() {
        return serviciosRequisitoList;
    }

    public void setServiciosRequisitoList(List<ServiciosDepartamentoRequisitos> serviciosRequisitoList) {
        this.serviciosRequisitoList = serviciosRequisitoList;
    }

    public ServiciosDepartamento getItem() {
        return item;
    }

    public void setItem(ServiciosDepartamento item) {
        this.item = item;
    }

    public List<ServiciosDepartamento> getItemList() {
        return itemList;
    }

    public void setItemList(List<ServiciosDepartamento> itemList) {
        this.itemList = itemList;
    }

    // public List<ServiciosDepartamento> getServiciosDepartamentos() {
    // return serviciosDepartamentos;
    // }
    //
    // public void setServiciosDepartamentos(List<ServiciosDepartamento>
    // serviciosDepartamentos) {
    // this.serviciosDepartamentos = serviciosDepartamentos;
    // }
    public List<ListaRequisitosModel> getRequisitosModelList() {
        return requisitosModelList;
    }

    public void setRequisitosModelList(List<ListaRequisitosModel> requisitosModelList) {
        this.requisitosModelList = requisitosModelList;
    }

    public List<UsuarioResponsable> getUserList() {
        return userList;
    }

    public void setUserList(List<UsuarioResponsable> userList) {
        this.userList = userList;
    }

    public Departamento getDepartamento() {
        return departamento;
    }

    public void setDepartamento(Departamento departamento) {
        this.departamento = departamento;
    }

    public List<Departamento> getDepartamentos() {
        return departamentos;
    }

    public void setDepartamentos(List<Departamento> departamentos) {
        this.departamentos = departamentos;
    }

    public Persona getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Persona solicitante) {
        this.solicitante = solicitante;
    }

    public Departamento getDepartamentoNotificar() {
        return departamentoNotificar;
    }

    public void setDepartamentoNotificar(Departamento departamentoNotificar) {
        this.departamentoNotificar = departamentoNotificar;
    }

    public String getObservacion() {
        return observacion;
    }

    public List<UsuarioResponsable> getUsuariosSelect() {
        return usuariosSelect;
    }

    public void setUsuariosSelect(List<UsuarioResponsable> usuariosSelect) {
        this.usuariosSelect = usuariosSelect;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public Boolean getPasoUno() {
        return pasoUno;
    }

    public void setPasoUno(Boolean pasoUno) {
        this.pasoUno = pasoUno;
    }

    public Boolean getPasoDos() {
        return pasoDos;
    }

    public void setPasoDos(Boolean pasoDos) {
        this.pasoDos = pasoDos;
    }

    public List<UsuarioResponsable> getUsuariosNotif() {
        return usuariosNotif;
    }

    public void setUsuariosNotif(List<UsuarioResponsable> usuariosNotif) {
        this.usuariosNotif = usuariosNotif;
    }

    public String getActivarPaso() {
        return activarPaso;
    }

    public void setActivarPaso(String activarPaso) {
        this.activarPaso = activarPaso;
    }

    public Boolean getValidarTipoServicio() {
        return validarTipoServicio;
    }

    public void setValidarTipoServicio(Boolean validarTipoServicio) {
        this.validarTipoServicio = validarTipoServicio;
    }

    public Boolean getCategoriaTramite() {
        return categoriaTramite;
    }

    public void setCategoriaTramite(Boolean categoriaTramite) {
        this.categoriaTramite = categoriaTramite;
    }

    public Boolean getTramiteInterno() {
        return tramiteInterno;
    }

    public void setTramiteInterno(Boolean tramiteInterno) {
        this.tramiteInterno = tramiteInterno;
    }

    public Boolean getEleccionUsuarios() {
        return eleccionUsuarios;
    }

    public void setEleccionUsuarios(Boolean eleccionUsuarios) {
        this.eleccionUsuarios = eleccionUsuarios;
    }

    public UsuarioResponsable getUserSelect() {
        return userSelect;
    }

    public void setUserSelect(UsuarioResponsable userSelect) {
        this.userSelect = userSelect;
    }

    public List<Indexacion> getIndices() {
        return indices;
    }

    public void setIndices(List<Indexacion> indices) {
        this.indices = indices;
    }

    public Indexacion getIndice() {
        return indice;
    }

    public void setIndice(Indexacion indice) {
        this.indice = indice;
    }

    public String getCampoReferencia() {
        return campoReferencia;
    }

    public void setCampoReferencia(String campoReferencia) {
        this.campoReferencia = campoReferencia;
    }

    public String getCodigoProceso() {
        return codigoProceso;
    }

    public void setCodigoProceso(String codigoProceso) {
        this.codigoProceso = codigoProceso;
    }

    public List<Tesauro> getSugerencias() {
        return sugerencias;
    }

    public void setSugerencias(List<Tesauro> sugerencias) {
        this.sugerencias = sugerencias;
    }
    // </editor-fold>

    /**
     * @return the identificacion
     */
    public String getIdentificacion() {
        return identificacion;
    }

    /**
     * @param identificacion the identificacion to set
     */
    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }

    /**
     * @return the proceso
     */
    public TipoProceso getProceso() {
        return proceso;
    }

    /**
     * @param proceso the proceso to set
     */
    public void setProceso(TipoProceso proceso) {
        this.proceso = proceso;
    }

    /**
     * @return the procesoList
     */
    public List<TipoProceso> getProcesoList() {
        return procesoList;
    }

    /**
     * @param procesoList the procesoList to set
     */
    public void setProcesoList(List<TipoProceso> procesoList) {
        this.procesoList = procesoList;
    }
    
    public List<SolicitudDocumentos> getDocumentosNuevos() {
        return documentosNuevos;
    }

    public void setDocumentosNuevos(List<SolicitudDocumentos> documentosNuevos) {
        this.documentosNuevos = documentosNuevos;
    }
    
    public SolicitudDocumentos getDocumento() {
        return documento;
    }

    public void setDocumento(SolicitudDocumentos documento) {
        this.documento = documento;
    }
        /**
     * @return the uploadedFile
     */
    public UploadedFile getUploadedFile() {
        return uploadedFile;
    }

    /**
     * @param uploadedFile the uploadedFile to set
     */
    public void setUploadedFile(UploadedFile uploadedFile) {
        this.uploadedFile = uploadedFile;
    }

    /**
     * @return the listFile
     */
    public List<File> getListFile() {
        return listFile;
    }

    /**
     * @param listFile the listFile to set
     */
    public void setListFile(List<File> listFile) {
        this.listFile = listFile;
    }

    /**
     * @return the loadFile
     */
    public UploadedFile getLoadFile() {
        return loadFile;
    }

    /**
     * @param loadFile the loadFile to set
     */
    public void setLoadFile(UploadedFile loadFile) {
        this.loadFile = loadFile;
    }

    /**
     * @return the disabledBtn
     */
    public Boolean getDisabledBtn() {
        return disabledBtn;
    }

    /**
     * @param disabledBtn the disabledBtn to set
     */
    public void setDisabledBtn(Boolean disabledBtn) {
        this.disabledBtn = disabledBtn;
    }
}
