/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.bcbg.managedbeans;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.net.URL;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Iterator;
import java.util.logging.Level;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.annotation.PostConstruct;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.bcbg.bpm.managedbeans.BpmManageBeanBaseRoot;
import org.bcbg.config.SisVars;
import org.bcbg.documental.models.ArchivoDocs;
import org.bcbg.documental.models.ArchivoIndexCampoDto;
import org.bcbg.documental.models.ArchivoIndexDto;
import org.bcbg.documental.models.Indexacion;
import org.bcbg.documental.models.IndexacionCampo;
import org.bcbg.documental.models.UsuarioDocs;
import org.bcbg.entities.Departamento;
import org.bcbg.entities.DocumentosXFase;
import org.bcbg.entities.DocumentosXSubFase;
import org.bcbg.entities.HistoricoTramites;
import org.bcbg.entities.Observaciones;
import org.bcbg.entities.Rol;
import org.bcbg.entities.RolUsuario;
import org.bcbg.entities.ServiciosDepartamento;
import org.bcbg.entities.ServiciosDepartamentoRequisitos;
import org.bcbg.entities.SolicitudDepartamento;
import org.bcbg.entities.SolicitudDocumentos;
import org.bcbg.entities.SolicitudServicios;
import org.bcbg.entities.TareasActivas;
import org.bcbg.entities.TipoProceso;
import org.bcbg.entities.TipoTramite;
import org.bcbg.entities.User;
import org.bcbg.entities.UsuarioResponsable;
import org.bcbg.entities.firmaelectronica.FirmaElectronica;
import org.bcbg.models.Correo;
import org.bcbg.models.CorreoArchivo;
import org.bcbg.models.EventPrimefaces;
import org.bcbg.models.FirmaElectronicaModel;
import org.bcbg.session.UserSession;
import org.bcbg.util.DownloadMultipleFiles;
import org.bcbg.util.FilesUtil;
import org.bcbg.util.JsfUti;
import org.bcbg.util.Messages;
import org.bcbg.util.Utils;
import org.bcbg.util.Variables;
import org.primefaces.PrimeFaces;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.event.RowEditEvent;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.TreeNode;
import org.primefaces.model.file.UploadedFile;

/**
 *
 * @author ORIGAMI1
 */
@Named
@ViewScoped
public class VentanillaUnicaMB extends BpmManageBeanBaseRoot implements Serializable {

    @Inject
    private UserSession us;

    private HistoricoTramites historicoTramites;
    private SolicitudServicios solicitudServicios;
    /*  ESTE ES EL DEPARTAMENTO ULTIMO INGRESADO A QUIEN LE TOCO LA TAREA
        HABRAN MAS DE DOS DEPARTAMENTOS CUANDO EXISTAN VARIAS REASIGNACIONES
     */
    private SolicitudDepartamento solicitudDepartamento;

    private SolicitudDepartamento solicitudDepartamentoDevolucionFinal;
    /*  ESTE ES EL LISTADO DE SOLICITUDES DEPARTAMENTOS POR TRÁMITE
        TIENE COMO OBJETIVO BUSCAR EN TODA LA LISTA ALGUNO QUE TENGA
        LA OBSERVACIÓN "DEVOLUCION DE TRAMITE POR" PARA RESOLVER LAS DEVOLUCIONES
        DE TRAMITE A DIFERENTES ÁREAS
     */
    private List<SolicitudDepartamento> solicitudesDepartamentos;
    private List<SolicitudDepartamento> solicitudesDepartamentosUsuarios;
    private Boolean devolucionTramite;
    private List<Departamento> departamentos, departamentosRechazo, departamentosAdm;
    private Departamento departamento, departamentoAdm;
    private String observacionReasignacion;
    private String observacionAprobar;

    private List<User> userList, userListAdm, usuariosSeleccionados, userListRechazo, userListDevolucion,
            usuariosSeleccionadosRechazo, usuariosSeleccionadosTemp, usuariosSeleccionadosTempRechazo;
    private String usuariosSeleccionadosText, usuarioSeleccionadoAdmText;
    private User usuarioSeleccionado, usuarioSeleccionadoAdm;
    private List<User> listRolUsuario;
    private List<UsuarioResponsable> userListSeleccionadosTemp;

    private List<SolicitudDocumentos> documentos, documentosNuevos;
    //private Map<String, List<SolicitudDocumentos>> documentosXFase;
    private List<DocumentosXFase> documentosXFase;
    private List<Observaciones> observaciones;
    private List<Departamento> departamentosSolicitud;
    private File file;
    private UploadedFile uploadedFile;
    private Observaciones ultimaObservacion;
    private Boolean responsable;
    private TreeNode selectedNode;
    private TreeNode treeDepartamento;
    private List<EventPrimefaces> events;
    private SolicitudDocumentos documento;
    private List<ServiciosDepartamentoRequisitos> requisitos;
    private String urls, iframeUrl;
    private List<Indexacion> indices;
    private Indexacion indice;
    private String txtAdicional;
    private Boolean tipoDevolucion;
    private Boolean reemplazaEliminaArchivo = false;
    private List<Rol> rolsUser;
    private SolicitudDocumentos solicitudDocumentoReemplazo;

    private Boolean visiblePanelUsuarios;
    private Boolean visiblePanelAdmContrato;
    private Boolean puedeSUbir, notificar;
    private TipoProceso proceso;
    private List<TipoProceso> procesoList;

    @PostConstruct
    public void init() {
        if (!JsfUti.isAjaxRequest()) {
            loadModel();
        }
    }

    private void loadModel() {
        if (session.getTaskID() != null) {
            System.out.println("usuario actual:" + session.getName_user());
            User usuarioRechazo;
            tipoDevolucion = true;
            documento = new SolicitudDocumentos();
            userListRechazo = new ArrayList<>();
            departamentosRechazo = new ArrayList<>();
            departamentosAdm = new ArrayList<>();
            userListDevolucion = new ArrayList<>();
            solicitudesDepartamentosUsuarios = new ArrayList<>();
            usuariosSeleccionadosTemp = new ArrayList<>();
            userListSeleccionadosTemp = new ArrayList<>();
            usuariosSeleccionadosTempRechazo = new ArrayList<>();
            responsable = Boolean.TRUE;
            devolucionTramite = Boolean.FALSE;
            usuariosSeleccionadosText = " ";
            usuarioSeleccionadoAdmText = " ";
            visiblePanelUsuarios = false;
            visiblePanelAdmContrato = false;
            puedeSUbir = true;
            notificar = true;
            verificaReemplazaEliminaArchivo();
            this.setTaskId(session.getTaskID());
            if (session.getNumTramite() != null) {
                try {
                    TareasActivas ta = appServices.getTareaActiva(session.getNumTramite());
                    if (ta != null) {
                        if (!ta.getCandidate().toLowerCase().trim().contains(session.getName_user().toLowerCase().trim())) {
                            session.setCodigoTramite(ta.getCodigo());
                            this.tareaResuelta();
                            //FTV
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                usuarioSeleccionado = new User();
                usuarioSeleccionadoAdm = new User();
                observacionReasignacion = "";
                departamentos = appServices.getListDepartamentosHijos();
                departamentosAdm = departamentos;

                if (Utils.isNotEmpty(session.getDepts())) {
                    for (Departamento dep : departamentos) {
                        if (dep.getId().equals(session.getDepts().get(0))) {
                            departamento = dep;
                            departamentoAdm = dep;
                            break;
                        }
                    }
                }
                initServiciosDepartamentos();
                initServiciosDepartamentosAdm();
                solicitudServicios = appServices.buscarSolicitudServicios(new SolicitudServicios(new HistoricoTramites(null, session.getNumTramite())));

                if(departamentoAdm != null)
                    userListAdm = appServices.getUserXDepts(departamentoAdm.getIdBcbg());

                //AQUI
                usuarioSeleccionadoAdm = appServices.getUsuario(new User(solicitudServicios.getAdministradorContratoId()));
                usuarioSeleccionadoAdmText = usuarioSeleccionadoAdm != null ? (usuarioSeleccionadoAdm.getId() != null ? usuarioSeleccionadoAdm.getNombreUsuario() : "No Asignado") : "No Asignado";

                //Poner al administrador primero en la lista
                int indexAdm = userListAdm !=  null ? userListAdm.indexOf(usuarioSeleccionadoAdm) : -1;
                if (indexAdm >= 0) {
                    List<User> listTemp = new ArrayList<>(userListAdm);
                    listTemp.remove(indexAdm);
                    listTemp.add(0, usuarioSeleccionadoAdm);
                    userListAdm = listTemp;
                }

                solicitudesDepartamentos = solicitudServicios.getSolicitudDepartamentos();
                List<Long> departamentosResolviendoTramite = new ArrayList<>();
                for (SolicitudDepartamento solicitud : solicitudesDepartamentos) {
                    if (solicitud.getObservacion() != null && solicitud.getObservacion().contains("DEVOLUCION DE TRAMITE POR")) {
                        /*Variable que verifica si hay solicitudes departamento en estado de devolucion de tramite*/
                        devolucionTramite = Boolean.TRUE;
                        System.out.println("departamento id:" + solicitud.getDepartamento().getId());
                        departamentosResolviendoTramite.add(solicitud.getDepartamento().getId());
                        departamentosResolviendoTramite = departamentosResolviendoTramite.stream().distinct().collect(Collectors.toList());
                        if (!session.getName_user().trim().equalsIgnoreCase(solicitud.getResponsables().trim())) {
                            solicitudesDepartamentosUsuarios.add(solicitud);
                        }
                        /*Si en la observacion de la solicitud departamento
                                termina con el nombre del mismo usuario que esta logueado*/
                        System.out.println("observacion: " + solicitud.getObservacion() + "usuario session:" + session.getName_user());
                        if (solicitud.getObservacion().contains(session.getName_user())) {
                            solicitudDepartamento = solicitud;
                            System.out.println("solicitud departamento del usuario de la sesión:" + solicitudDepartamento.toString());
                        }
                        System.out.println("soliciutde departamentos size:" + solicitudesDepartamentosUsuarios.size());

                    }
                }
                System.out.println("departamentos resolviendo el tramite:" + departamentosResolviendoTramite.size());
                /*Si solo queda un dpto resolviendo la devolución del trámite*/
                if (departamentosResolviendoTramite.size() == 1) {
                    for (SolicitudDepartamento solicitud : solicitudesDepartamentos) {
                        if (session.getName_user().trim().equalsIgnoreCase(solicitud.getResponsables().trim())) {
                            /*Si ya todos resolvieron la devolución del tramite se obtiene la solicitud del departamento que devolvio el
                            trámite y la última devolución que se esta resolviendo*/
                            solicitudDepartamentoDevolucionFinal = solicitud;
                        }
                    }
//                    System.out.println("solicitud departamento final:" + solicitudDepartamentoDevolucionFinal.toString());
                    solicitudDepartamento = solicitudServicios.getSolicitudDepartamentos().get(0);
//                    System.out.println("solicitud departamento quien inicio el rechazo:" + solicitudDepartamento.toString());
                }

                if (solicitudDepartamento != null) {
                    System.out.println("solicitud departamento a actualizar:" + solicitudDepartamento.toString());
                }

                loadDepartamentos();
                documentos = appServices.buscarSolicitudDocumentos(new SolicitudDocumentos(new SolicitudServicios(solicitudServicios.getId())));
                ObtenerDocumentosXFase();
                if (usuarioSeleccionadoAdm != null) {
//                    if (obtenerUltimoRequisito().trim().equals("SOLICITUD DE PAGO")
//                            && (obtenerUltimoDocumento().getEsfinal() == true)
//                            && (session.getName_user().equals(usuarioSeleccionadoAdm.getUsuarioNombre()))) {
//                        puedeSUbir = false;
//                    }
                }

                documentosNuevos = new ArrayList<>();
                solicitudServicios.setDocumentos(documentos);                
                historicoTramites = solicitudServicios.getTramite();
                observaciones = appServices.getObservaciones(new Observaciones(new HistoricoTramites(historicoTramites.getId())));
                if (Utils.isNotEmpty(observaciones)) {
                    events = new ArrayList<>();
                    ultimaObservacion = observaciones.get(observaciones.size() - 1);
                    for (Observaciones obs : observaciones) {
                        events.add(new EventPrimefaces(obs.getTarea(), obs.getObservacion(), obs.getUserCre(), Utils.dateFormatPattern("yyyy-MM-dd HH:mm", obs.getFecCre()), "pi pi-user", "#FFFFF", ""));
                    }
                }
                /*Si el trámite esta en estado de devolución*/
                if (devolucionTramite) {
                    if (!solicitudesDepartamentosUsuarios.isEmpty()) {
                        for (SolicitudDepartamento solicitudUsuario : solicitudesDepartamentosUsuarios) {
                            usuarioRechazo = appServices.getUsuario(new User(solicitudUsuario.getResponsables()));
                            System.out.println("usuario rechazo:" + usuarioRechazo);
                            if (!session.getName_user().equalsIgnoreCase(usuarioRechazo.getUsuarioNombre())) {
                                userListDevolucion.add(usuarioRechazo);
                            }
                            userListDevolucion = userListDevolucion.stream().distinct().collect(Collectors.toList());
                        }
                    } else {
                        usuarioRechazo = appServices.getUsuario(new User(solicitudDepartamento.getUsuarioIngreso()));
                        userListDevolucion.add(usuarioRechazo);
                    }
                    System.out.println("lista devolucion init size:" + userListDevolucion.size());
                } else {
                    /*Events listado de los usuarios que han intervenido en el trámite*/
                    for (EventPrimefaces event : events) {
                        usuarioRechazo = appServices.getUsuario(new User(event.getUsers()));
                        if (usuarioRechazo != null) {
                            System.out.println("usuario rechazo:" + usuarioRechazo.getUsuarioNombre());
                            if (session.getName_user().equalsIgnoreCase(usuarioRechazo.getUsuarioNombre())) {
                                userListRechazo = new ArrayList<>();
                            } else {
                                userListRechazo.add(usuarioRechazo);
                            }
                            userListRechazo = userListRechazo.stream().distinct().collect(Collectors.toList());
                        }
                    }
                    System.out.println("user list rechazo:" + userListRechazo.size());
                    if(!solicitudServicios.getSolicitudDepartamentos().isEmpty())                          
                     solicitudDepartamento = solicitudServicios.getSolicitudDepartamentos().get(0);
                          
                    for (Departamento depto : departamentos) {
                        for (User usuario : userListRechazo) {
                            if (depto.getId().equals(usuario.getDepartamentoId())) {
                                departamentosRechazo.add(depto);
                            }

                        }
                    }
                }
                usuariosSeleccionados = new ArrayList<>();
                indices = documentalService.getIndices();
//                System.out.println("indices:" + indices.size());
            } else {
                this.continuar();
            }
        } else {
            this.continuar();
        }
    }

    public String getArchivoPermitido() {
//        System.out.println("doucmento requisito:"+documento.getRequisito());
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
        return "/(\\.|\\/)(gif|jpe?g|png|pdf)$/i";
    }

    private void loadDepartamentos() {
        departamentosSolicitud = new ArrayList<>();
        for (SolicitudDepartamento sd : solicitudServicios.getSolicitudDepartamentos()) {
            if (!departamentosSolicitud.contains(sd.getDepartamento())) {
                departamentosSolicitud.add(sd.getDepartamento());
            }
        }
    }

    public void initListUsuarios() {
        if (selectedNode != null) {
            departamento = (Departamento) selectedNode.getData();
            departamentoAdm = departamento;
//            userList = appServices.getUsuariosXDepts(new RolUsuario(responsable, null, new User(Boolean.TRUE), new Rol(new Departamento(departamento.getId())), Boolean.TRUE));
            JsfUti.executeJS("PF('dtUsuarios').clearFilters()");
        }
    }

    public void ObtenerDocumentosXFase() {
        if (Utils.isNotEmpty(documentos)) {
            Map<String, List<SolicitudDocumentos>> documentosXFaseMap = documentos.stream().collect(Collectors.groupingBy(it -> it.getRequisito() != null ? it.getRequisito().getFase() : ""));
            
            
            ArrayList<String> keyList = new ArrayList<>(documentosXFaseMap.keySet());
            ArrayList<List<SolicitudDocumentos>> valueList = new ArrayList<>(documentosXFaseMap.values());
            documentosXFase = new ArrayList<>();
            for (int i = 0; i < keyList.size(); i++) {
                List<DocumentosXSubFase> docsXSubFase = new ArrayList<>();                
                //int numVisibles = valueList.get(i).frequency(getDocumento().getEsfinal(), true);
                int numVisibles = (int) valueList.get(i).stream().filter(doc -> doc.getEsfinal() == true).count();
                int numNoVisibles = (int) valueList.get(i).stream().filter(doc -> doc.getEsfinal() == false).count();
                documentosXFase.add(new DocumentosXFase(i + 1, "Documentos", valueList.get(i), docsXSubFase, false, false, numVisibles, numNoVisibles));
                
            }
            sortDocumentsXFase(documentosXFase);

            for (int i = 0; i < keyList.size(); i++) {

                Map<String, List<SolicitudDocumentos>> documentosXSubFaseMap = documentosXFase.get(i).getDocumentos().stream().collect(Collectors.groupingBy(it -> it.getRequisito() != null ? it.getRequisito().getSubfase() : ""));
                ArrayList<String> keyListSF = new ArrayList<>(documentosXSubFaseMap.keySet());
                ArrayList<List<SolicitudDocumentos>> valueListSF = new ArrayList<>(documentosXSubFaseMap.values());

                for (int j = 0; j < keyListSF.size(); j++) {
                    String subF = "Tramite";
                    Boolean mostrar = false;
                    Boolean btndetalle = true;
                    Boolean btnVisible = false;
                    if (keyListSF.get(j).equals(" ")) {
                        mostrar = true;
                        subF = "Tramite";
                    } else {
                        btndetalle = false;
                        btnVisible = true;
                        subF = "Tramite";//keyListSF.get(j);
                    }

                    int numVisibles = (int) valueListSF.get(j).stream().filter(doc -> doc.getEsfinal() == true).count();
                    int numNoVisibles = (int) valueListSF.get(j).stream().filter(doc -> doc.getEsfinal() == false).count();
                    documentosXFase.get(i).getDocumentosXSubFase().add(new DocumentosXSubFase(j + 1, "Tramite", valueListSF.get(j), mostrar, btnVisible, numVisibles, numNoVisibles, btndetalle, false));
                    for (int k = 0; k < documentosXFase.get(i).getDocumentosXSubFase().get(j).getDocumentos().size(); k++) {
                        if (documentosXFase.get(i).getDocumentosXSubFase().get(j).getDocumentos().get(k).getEsfinal()) {
                            documentosXFase.get(i).getDocumentosXSubFase().get(j).getDocumentos().get(k).setEsvisible(true);
                        } else {
                            documentosXFase.get(i).getDocumentosXSubFase().get(j).getDocumentos().get(k).setEsvisible(false);
                        }
                    }
                    sortDocuments(documentosXFase.get(i).getDocumentosXSubFase().get(j).getDocumentos());
                }
            }
        }
    }

    public void ObtenerDocumentosXFaseDetalle(int indexFase, int indexSFase, Boolean mostrar, Boolean btndetalle) {
        mostrar = !mostrar;
        int numVisiblesF = 0;
        int numNoVisiblesF = 0;
        for (int i = 0; i < documentosXFase.get(indexFase).getDocumentosXSubFase().size(); i++) {
            for (int k = 0; k < documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).getDocumentos().size(); k++) {
                if (mostrar) {
                    documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).getDocumentos().get(k).setEsvisible(true);
                } else {
                    if (documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).getDocumentos().get(k).getEsfinal()) {
                        documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).getDocumentos().get(k).setEsvisible(true);
                    } else {
                        documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).getDocumentos().get(k).setEsvisible(false);
                    }
                }
            }
            int numVisibles = (int) documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).getDocumentos().stream().filter(doc -> doc.getEsfinal() == true).count();
            int numNoVisibles = (int) documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).getDocumentos().stream().filter(doc -> doc.getEsfinal() == false).count();
            numVisiblesF = numVisiblesF + numVisibles;
            numNoVisiblesF = numNoVisiblesF + numNoVisibles;
            documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).setNumVisibles(numVisibles);
            documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).setNumNoVisibles(numNoVisibles);
        }
        documentosXFase.get(indexFase).getDocumentosXSubFase().get(indexSFase).setBtndetalle(!btndetalle);
        documentosXFase.get(indexFase).getDocumentosXSubFase().get(indexSFase).setBtndetalle2(btndetalle);
        documentosXFase.get(indexFase).setNumVisibles(numVisiblesF);
        documentosXFase.get(indexFase).setNumNoVisibles(numNoVisiblesF);
        documentosXFase.get(indexFase).setMostrarDetalle(mostrar);
    }

    public void verificaReemplazaEliminaArchivo() {

        rolsUser = new ArrayList<>();
        RolUsuario r = new RolUsuario();
        r.setUsuario(us.getUserId());
        List<RolUsuario> rolU = appServices.getRolesUsuarios(r);
        if (!rolU.isEmpty()) {
            rolU.forEach(ru -> {
                rolsUser.add(ru.getRol());
            });
        }
        System.out.println("roles size:" + rolsUser.size());
        rolsUser.forEach(rol -> {
            System.out.println("rol nombre:" + rol.getNombre());
            if (rol.getNombre().equalsIgnoreCase("administrar-archivos")) {
                this.reemplazaEliminaArchivo = true;
                System.out.println("administrar archivo:" + this.reemplazaEliminaArchivo);
            }
        });

    }

    public void initServiciosDepartamentos() {
        try {

            if (departamento != null && departamento.getId() != null) {
                procesoList = new ArrayList<>();
                getUserSeleccionados(usuariosSeleccionados, usuariosSeleccionadosTemp);
                getUserSeleccionados(usuariosSeleccionadosRechazo, usuariosSeleccionadosTempRechazo);

                userList = appServices.getUserXDepts(departamento.getIdBcbg());
                //userListAdm = userList;
                procesoList = appServices.getProcesosXDepartamento(departamento.getId());
                System.out.println("user list:" + userList.size());
            }
        } catch (Exception e) {
            System.out.println("//Exception initServiciosDepartamento: " + e.getMessage());
        }
    }

    public void initServiciosDepartamentosAdm() {
        try {

            if (departamentoAdm != null && departamentoAdm.getId() != null) {

                //getUserSeleccionadosAdm(usuariosSeleccionadosAdm, usuariosSeleccionadosTemp);
                //getUserSeleccionados(usuariosSeleccionadosRechazo, usuariosSeleccionadosTempRechazo);
                //userList = appServices.getUserXDepts(departamento.getIdBcbg());
                userListAdm = appServices.getUserXDepts(departamentoAdm.getIdBcbg());
                System.out.println("user list:" + userListAdm.size());
            }
        } catch (Exception e) {
            System.out.println("//Exception initServiciosDepartamento: " + e.getMessage());
        }
    }

    public void getUserSeleccionados(List<User> usuariosSeleccionados, List<User> usuariosSeleccionadosTemp) {
        if (Utils.isNotEmpty(usuariosSeleccionados)) {
            usuariosSeleccionadosTemp.addAll(usuariosSeleccionados);
            usuariosSeleccionadosTemp = usuariosSeleccionadosTemp.stream().distinct().collect(Collectors.toList());
        }
        if (Utils.isNotEmpty(usuariosSeleccionadosTemp)) {
            for (User usuarioSelect : usuariosSeleccionadosTemp) {
                if (usuarioSelect.getDepartamentoId().equals(departamento.getId())) {
                    usuariosSeleccionados.add(usuarioSelect);
                }
            }
        }
    }

    public void getUserSeleccionadosAdm(List<User> usuariosSeleccionados, List<User> usuariosSeleccionadosTemp) {
        if (Utils.isNotEmpty(usuariosSeleccionados)) {
            usuariosSeleccionadosTemp.addAll(usuariosSeleccionados);
            usuariosSeleccionadosTemp = usuariosSeleccionadosTemp.stream().distinct().collect(Collectors.toList());
        }
        if (Utils.isNotEmpty(usuariosSeleccionadosTemp)) {
            for (User usuarioSelect : usuariosSeleccionadosTemp) {
                if (usuarioSelect.getDepartamentoId().equals(departamentoAdm.getId())) {
                    usuariosSeleccionados.add(usuarioSelect);
                }
            }
        }
    }

    public void onRowSelect(SelectEvent<User> event) {
        usuariosSeleccionadosText = getUsuariosNombres(usuariosSeleccionados);
        usuariosSeleccionados.add(event.getObject());
    }

    /*Evento que sirve para sacar el o los ultimo(s) usuario(s) seleccionado(s)*/
    public void onRowUnselect(UnselectEvent<User> event) {
        usuariosSeleccionadosText = getUsuariosNombres(usuariosSeleccionados);
        usuariosSeleccionados.remove(event.getObject());
        System.out.println("usuario Contrato seleccionado rechazo size:" + usuariosSeleccionados.size());
    }

    public void onRowSelectAdm(SelectEvent<User> event) {
        usuarioSeleccionadoAdmText = usuarioSeleccionadoAdm.getNombreUsuario();
        usuarioSeleccionadoAdm = event.getObject();
//        JsfUti.messageInfo(null, "Usuario añadido correctamente", "");
    }

    /*Evento que sirve para sacar el o los ultimo(s) usuario(s) seleccionado(s)*/
    public void onRowUnselectAdm(UnselectEvent<User> event) {
        usuarioSeleccionadoAdmText = " ";
        usuarioSeleccionadoAdm = new User();
//        JsfUti.messageWarning(null, "Usuario eliminado correctamente", "");
    }

    public void validarReasignar() {
        if (usuarioSeleccionado != null && usuarioSeleccionado.getId() != null) {
            JsfUti.update("frmReasignar");
            JsfUti.executeJS("PF('reasignarDlg').show()");
        } else {
            JsfUti.messageError(null, "Debe asignar a un usuario.", "");
        }
    }

    public void completarTareaAsignarAtenderSolicitud(Integer tipo) {
        try {
            HashMap<String, Object> params = new HashMap<>();
            Integer asignar = 0;
            Correo correo = new Correo();
            String usuarioAsignado = "";
            correo.setAsunto(obtenerUltimosRequisitos() + " TRAMITE: " + solicitudServicios.getTipoServicio().getNombre());
            correo.setNumeroTramite(historicoTramites.getCodigo());
            correo.setRemitente(session.getUsuarioDocs());
            String mensaje = "";
            Boolean enviarCorreo = Boolean.TRUE;
            switch (tipo) {
                case 1://ATENDER
                    if (solicitudServicios.getInforme() == null || solicitudServicios.getInforme().isEmpty()) {
                        JsfUti.messageError(null, "Ingrese una Respuesta/Informe", "");
                        return;
                    }
                    //¿Require validación del trámite?
                    if (solicitudServicios.getTipoServicio().getValidar()) {
                        //ENVIAR A LA TAREA DE VALIDAR
                        asignar = 3;
                        //BUSCA EL USUARIO VALIDADOR
                        if (Utils.isNotEmptyString(solicitudServicios.getCorreoNotificacion())) {
                            correo.setDestinatario(solicitudServicios.getCorreoNotificacion());
                            correo.setDestino(new UsuarioDocs(solicitudServicios.getUsuarioIngreso().getId(), solicitudServicios.getUsuarioIngreso().getNombreUsuario(), solicitudServicios.getUsuarioIngreso().getUsuarioNombre()));
                            mensaje = Utils.mailHtmlNotificacion("Trámite: " + solicitudServicios.getTipoServicio().getNombre(),
                                    "¡Hola! " + solicitudServicios.getEnteSolicitante().getNombreCompleto()
                                    + " se le notifica que el trámite N° " + historicoTramites.getCodigo()
                                    + " se encuentra en validación de solicitud, por favor mantengase atento a su bandeja de correo electrónico.",
                                    "Gracias por la Atención Brindada",
                                    "Este correo fue enviado de forma automática y no requiere respuesta.");
                        }
                        appServices.guardarObservacionHT(historicoTramites, this.getTaskDataByTaskID().getName(), solicitudServicios.getInforme());
                    } else {
                        //FINALIZA EL TRÁMITE
                        asignar = 1;
                        if (Utils.isNotEmptyString(solicitudServicios.getCorreoNotificacion())) {
                            correo.setDestinatario(solicitudServicios.getCorreoNotificacion());
                            correo.setRemitente(session.getUsuarioDocs());
                            correo.setDestino(new UsuarioDocs(solicitudServicios.getUsuarioIngreso().getId(), solicitudServicios.getUsuarioIngreso().getNombreUsuario(), solicitudServicios.getUsuarioIngreso().getUsuarioNombre()));
                            mensaje = Utils.mailHtmlNotificacion("Trámite: " + solicitudServicios.getTipoServicio().getNombre(),
                                    "¡Hola! " + solicitudServicios.getEnteSolicitante().getNombres()
                                    + " se le notifica la finalización del trámite N° " + historicoTramites.getCodigo(),
                                    "Gracias por la Atención Brindada",
                                    "Este correo fue enviado de forma automática y no requiere respuesta.");
                        }
                        solicitudServicios.setFinalizado(Boolean.TRUE);
                        appServices.actualizarSolicitudServicios(solicitudServicios);
                        appServices.guardarObservacionHT(historicoTramites, SisVars.finalizaSolicitud, solicitudServicios.getInforme());
                    }
                    break;
                case 2://REASIGNAR
                    if (observacionReasignacion == null || observacionReasignacion.isEmpty()) {
                        JsfUti.messageError(null, "Ingrese una observación", "");
                        return;
                    }

                    if (Utils.isEmpty(usuariosSeleccionados)) {
                        JsfUti.messageError(null, "Debe reasignar al menos a un usuario al trámite", "");
                        return;
                    }
                    for (User ur : usuariosSeleccionados) {
                        if (!ur.getDisponible()) {
                            JsfUti.messageError(null, ur.getEstadoDisponible(), "");
                            return;
                        }

                    }

                    asignar = 2;
                    usuariosSeleccionadosTemp.addAll(usuariosSeleccionados);

                    usuariosSeleccionados = usuariosSeleccionadosTemp.stream().distinct().collect(Collectors.toList());
                    if (usuarioSeleccionadoAdm != null) {
                        if (usuarioSeleccionadoAdm.getId() != null) // xD haber xD
                        {
                            usuariosSeleccionados.add(usuarioSeleccionadoAdm);
                        }
                    }
                    usuarioAsignado = appServices.getCandidateUserByList(usuariosSeleccionados);
                    System.out.println("usuarios asignados:" + usuarioAsignado);
                    params.put("asignarUsuario", usuarioAsignado);
                    observacionReasignacion = observacionReasignacion + ". Usuario asignado: " + usuarioAsignado;
                    enviarCorreo = Boolean.FALSE;
                    appServices.guardarObservacionHT(historicoTramites, SisVars.reasignacionSolicitud, observacionReasignacion);
                    break;
                case 3://RECHAZAR
                    if (observacionReasignacion == null || observacionReasignacion.isEmpty()) {
                        JsfUti.messageError(null, "Ingrese una observación", "");
                        return;
                    }

                    if (Utils.isEmpty(usuariosSeleccionados) && Utils.isEmpty(usuariosSeleccionadosRechazo)) {
                        JsfUti.messageError(null, "Debe reasignar al menos a un usuario al trámite", "");
                        return;
                    }
                    for (User ur : usuariosSeleccionados) {
                        if (!ur.getDisponible()) {
                            JsfUti.messageError(null, ur.getEstadoDisponible(), "");
                            return;
                        }

                    }
//                    if (tipoDevolucion == null) {
//                        JsfUti.messageError(null, "Debe seleccionar un tipo de devolución", "");
//                        return;
//                    }

                    //LA TAREA SE ASIGNA A LA PERSONA QUE INICIO EL TRÁMITE
                    asignar = 2;
                    initServiciosDepartamentos();
                    usuariosSeleccionadosRechazo = usuariosSeleccionadosTempRechazo;
                    if (!usuariosSeleccionadosRechazo.isEmpty()) {
                        if (!usuariosSeleccionados.isEmpty()) {
                            usuariosSeleccionados.addAll(usuariosSeleccionadosRechazo);
                            usuariosSeleccionados = usuariosSeleccionados.stream().distinct().collect(Collectors.toList());
                        } else {
                            usuariosSeleccionados = usuariosSeleccionadosRechazo.stream().distinct().collect(Collectors.toList());
                        }
                    }
                    usuarioAsignado = appServices.getCandidateUserByList(usuariosSeleccionados);
                    System.out.println("usuario asignado activity:" + usuarioAsignado);
                    params.put("asignarUsuario", usuarioAsignado);
                    observacionReasignacion = observacionReasignacion + "\n <br> Usuario asignado: " + usuarioAsignado;
                    enviarCorreo = Boolean.FALSE;
                    appServices.guardarObservacionHT(historicoTramites, SisVars.rechazoSolicitud, observacionReasignacion);
                    break;
                //RESOLUCIÓN DE DEVOLUCIONES DE TRÁMITES
                case 4:
                    if (observacionReasignacion == null || observacionReasignacion.isEmpty()) {
                        JsfUti.messageError(null, "Ingrese una observación", "");
                        return;
                    }
                    if (solicitudDepartamento.getObservacion().contains("INDIVIDUALMENTE") || solicitudDepartamentoDevolucionFinal != null) {
                        System.out.println("lista devolucion save size:" + userListDevolucion.size());
                        if (!userListDevolucion.isEmpty()) {
                            for (int i = 0; i < userListDevolucion.size(); i++) {
                                /*Comparar el departamento actual de la persona que esta resolviendo el trámite
                                con el departamento de la lista de usuario quienes tienen que resolver la devolución
                                del trámite*/
                                if (session.getDepts().get(0).equals(userListDevolucion.get(i).getDepartamentoId())) {
//                                    System.out.println("usuario devolucion: " + userListDevolucion.get(i).getRecursoHumano().getPersona().getNombres());
                                    /*En caso de encontrar coincidencias se procede a deshabilitar las solicitudes departamento 
                                    de los usuarios encontrados.*/
                                    if (!solicitudesDepartamentosUsuarios.isEmpty()) {
                                        for (SolicitudDepartamento solicitudesDisabled : solicitudesDepartamentosUsuarios) {
                                            if (solicitudesDisabled.getResponsables().trim().equalsIgnoreCase(userListDevolucion.get(i).getUsuarioNombre().trim())) {
                                                System.out.println("solicitudes disabled:" + solicitudesDisabled.toString());
                                                SolicitudDepartamento soli;
                                                soli = solicitudesDisabled;
                                                soli.setEstado(Boolean.FALSE);
                                                soli.setDevolucion(Boolean.FALSE);
                                                soli.setFecha(new Date());
                                                appServices.actualizarSolicitudDepartamento(soli);
                                            }
                                        }
                                    }
                                    userListDevolucion.remove(i--);
                                }
                            }
                            System.out.println("user list devolucion final:" + userListDevolucion.size());
                            if (solicitudDepartamentoDevolucionFinal != null) {
                                usuarioAsignado = solicitudDepartamento.getUsuarioIngreso();
                            } else {
                                usuarioAsignado = appServices.getCandidateUserByList(userListDevolucion);
                            }
                        }
                        System.out.println("usuario asignado activity:" + usuarioAsignado);
                        params.put("asignarUsuario", usuarioAsignado);
                    } else {
                        usuarioAsignado = solicitudDepartamento.getUsuarioIngreso();
                        System.out.println("usuario asignado activity else:" + usuarioAsignado);
                        params.put("asignarUsuario", usuarioAsignado);
                    }

                    asignar = 2;
                    observacionReasignacion = observacionReasignacion + "\n <br> Usuario asignado: " + usuarioAsignado;
                    enviarCorreo = Boolean.FALSE;
                    appServices.guardarObservacionHT(historicoTramites, SisVars.reasignacionSolicitud, observacionReasignacion);
                    break;
            }
            if (asignar == 0) {
                JsfUti.messageError(null, "Error de la aplicación, intente nuevamente", "");
                return;
            }
            params.put("asignar", asignar);
            if (actualizarSolicitud(usuarioAsignado, tipo)) {
                if (Utils.isNotEmptyString(correo.getDestinatario()) && enviarCorreo) {
                    correo.setMensaje(mensaje);
                    if(notificar){
                        appServices.enviarCorreo(correo);
                    }
                }
                if (!enviarCorreo) {
                    for (User ur : usuariosSeleccionados) {
                        if (ur.getRecursoHumano() != null && ur.getRecursoHumano().getPersona() != null && Utils.isNotEmptyString(ur.getRecursoHumano().getPersona().getCorreo())) {
                            correo.setDestinatario(ur.getRecursoHumano().getPersona().getCorreo());
                            correo.setRemitente(session.getUsuarioDocs());
                            correo.setDestino(new UsuarioDocs(ur.getId(), ur.getNombreUsuario(), ur.getUsuarioNombre()));
                            if (tipo == 2) {
                                mensaje = Utils.mailHtmlNotificacion(obtenerUltimosRequisitos() + " Trámite: " + solicitudServicios.getTipoServicio().getNombre(),
                                        "¡Hola! " + ur.getRecursoHumano().getPersona().getDetalleNombre()
                                        + " se le notifica la reasignación del trámite N° " + historicoTramites.getCodigo()
                                        + "<br> Código de Proceso: " + solicitudServicios.getCodigoProceso()
                                        + "<br> Objecto de Contratación: " + solicitudServicios.getAsunto()
                                        + "<br><br> <strong>Observación: " + observacionReasignacion + "</strong>"
                                        + "<br> Últimos Documentos: " + obtenerUltimosRequisitos()
                                        + (solicitudServicios.getFechaMaximaRespuesta() != null
                                        ? " <strong>con fecha máxima de respuesta: </strong> " + new SimpleDateFormat("dd-MM-yyyy").format(solicitudServicios.getFechaMaximaRespuesta()) : ""),
                                        "Gracias por la Atención Brindada",
                                        "Este correo fue enviado de forma automática y no requiere respuesta.");
                            } else {
                                mensaje = Utils.mailHtmlNotificacion(obtenerUltimosRequisitos() + " Trámite: " + solicitudServicios.getTipoServicio().getNombre(),
                                        "¡Hola! " + solicitudServicios.getUsuarioIngreso().getRecursoHumano().getPersona().getDetalleNombre()
                                        + " se le notifica que el trámite N° " + historicoTramites.getCodigo() + "presenta novedades"
                                        + "<br><strong>Observacion:   </strong>" + txtAdicional,
                                        "Gracias por la Atención Brindada",
                                        "Este correo fue enviado de forma automática y no requiere respuesta.");
                            }
                            correo.setMensaje(mensaje);
                            if(notificar){
                                appServices.enviarCorreo(correo);
                            }
                        }
                    }

                }
                this.reasignarTarea(this.getTaskId(), session.getName_user());
                this.completeTask(this.getTaskId(), params);
                this.continuar();
            }
        } catch (Exception e) {
            JsfUti.messageError(null, Messages.error, "");
            LOG.log(Level.SEVERE, null, e);
        }
    }
    

    public void completarTareaValidarSolicitud(Boolean aprobar) {
        try {
            HashMap<String, Object> par = new HashMap<>();
            if (aprobar) {
                if (Utils.isEmptyString(observacionAprobar)) {
                    JsfUti.messageError(null, "Debe ingresar una observación", "");
                    return;
                }
                solicitudServicios.setFinalizado(Boolean.TRUE);
                appServices.actualizarSolicitudServicios(solicitudServicios);
                appServices.guardarObservacionHT(historicoTramites, SisVars.finalizaSolicitud, observacionAprobar);
                par.put("aprobado", 0);
                enviarCorrreo();

            } else {
                if (Utils.isEmptyString(observacionReasignacion)) {
                    JsfUti.messageError(null, "Debe ingresar una observación", "");
                    return;
                }
                par.put("aprobado", 1);
                appServices.guardarObservacionHT(historicoTramites, SisVars.rechazoSolicitud, observacionReasignacion);
            }
            actualizarDocumentos();
            this.reasignarTarea(this.getTaskId(), session.getName_user());
            this.completeTask(this.getTaskId(), par);
            this.continuar();

        } catch (Exception e) {
            JsfUti.messageError(null, Messages.error, "");
            LOG.log(Level.SEVERE, null, e);
        }
    }
    
    public void completarAsignarAtenderTramite(Integer tipo,SolicitudServicios sol_serv,
                                HistoricoTramites historicoTramites,String usuariosAsignados,
                                UsuarioDocs usuarioDocs,List<UsuarioResponsable> userListSeleccionados,String observacion) {
        try {
            HashMap<String, Object> params = new HashMap<>();
            Integer asignar = 0;
            Correo correo = new Correo();
            String usuarioAsignado = "";
            correo.setAsunto("TRAMITE: " + sol_serv.getTipoProceso().getDescripcion());
            correo.setNumeroTramite(historicoTramites.getCodigo());
            correo.setRemitente(usuarioDocs);//session.getUsuarioDocs()
            String mensaje = "";
            Boolean enviarCorreo = Boolean.TRUE;
            userListSeleccionadosTemp = new ArrayList<>();
            switch (tipo) {
                case 1://ATENDER
                    /*if (sol_serv.getInforme() == null || sol_serv.getInforme().isEmpty()) {
                        JsfUti.messageError(null, "Ingrese una Respuesta/Informe", "");
                        return;
                    }*/
                    //¿Require validación del trámite?
                    if (false) {//sol_serv.getTipoServicio().getValidar()
                        //ENVIAR A LA TAREA DE VALIDAR
                        asignar = 3;
                        //BUSCA EL USUARIO VALIDADOR
                        if (Utils.isNotEmptyString(sol_serv.getCorreoNotificacion())) {
                            correo.setDestinatario(sol_serv.getCorreoNotificacion());
                            correo.setDestino(new UsuarioDocs(sol_serv.getUsuarioIngreso().getId(), sol_serv.getUsuarioIngreso().getNombreUsuario(), sol_serv.getUsuarioIngreso().getUsuarioNombre()));
                            mensaje = Utils.mailHtmlNotificacion("Trámite: " + sol_serv.getTipoServicio().getNombre(),
                                    "¡Hola! " + sol_serv.getEnteSolicitante().getNombreCompleto()
                                    + " se le notifica que el trámite N° " + historicoTramites.getCodigo()
                                    + " se encuentra en validación de solicitud, por favor mantengase atento a su bandeja de correo electrónico.",
                                    "Gracias por la Atención Brindada",
                                    "Este correo fue enviado de forma automática y no requiere respuesta.");
                        }
                        appServices.guardarObservacionHT(historicoTramites, this.getTaskDataByTaskID().getName(), solicitudServicios.getInforme());
                    } else {
                        //FINALIZA EL TRÁMITE
                        asignar = 1;
                        if (false) {//Utils.isNotEmptyString(sol_serv.getCorreoNotificacion())
                            correo.setDestinatario(sol_serv.getCorreoNotificacion());
                            correo.setRemitente(session.getUsuarioDocs());
                            correo.setDestino(new UsuarioDocs(sol_serv.getUsuarioIngreso().getId(), sol_serv.getUsuarioIngreso().getNombreUsuario(), sol_serv.getUsuarioIngreso().getUsuarioNombre()));
                            mensaje = Utils.mailHtmlNotificacion("Trámite: " + sol_serv.getTipoServicio().getNombre(),
                                    "¡Hola! " + sol_serv.getEnteSolicitante().getNombres()
                                    + " se le notifica la finalización del trámite N° " + historicoTramites.getCodigo(),
                                    "Gracias por la Atención Brindada",
                                    "Este correo fue enviado de forma automática y no requiere respuesta.");
                        }
                        sol_serv.setFinalizado(Boolean.TRUE);
                        appServices.actualizarSolicitudServicios(sol_serv);
                        appServices.guardarObservacionHT(historicoTramites, SisVars.finalizaSolicitud, sol_serv.getInforme());
                    }
                    break;
                case 2://REASIGNAR
                    /**if (observacionReasignacion == null || observacionReasignacion.isEmpty()) {
                        JsfUti.messageError(null, "Ingrese una observación", "");
                        return;
                    }*/

                    if (Utils.isEmpty(userListSeleccionados)) {
                        JsfUti.messageError(null, "Debe reasignar al menos a un usuario al trámite", "");
                        return;
                    }
                    for (UsuarioResponsable ur : userListSeleccionados) {
                        if (!ur.getUsuario().getDisponible()) {
                            JsfUti.messageError(null, ur.getUsuario().getEstadoDisponible(), "");
                            return;
                        }

                    }

                    asignar = 2;
                    userListSeleccionadosTemp.addAll(userListSeleccionados);
                    userListSeleccionados = getUserListSeleccionadosTemp().stream().distinct().collect(Collectors.toList());
                    if (usuarioSeleccionadoAdm != null) {
                        if (usuarioSeleccionadoAdm.getId() != null) // xD haber xD
                        {
                            usuariosSeleccionados.add(usuarioSeleccionadoAdm);
                        }
                    }
                    usuarioAsignado = getCandidateUsuarioResponsable(userListSeleccionados);
                    System.out.println("usuarios asignados:" + usuarioAsignado);
                    params.put("asignarUsuario", usuarioAsignado);
                    observacionReasignacion = observacion + ". Usuario asignado: " + usuarioAsignado;
                    enviarCorreo = Boolean.FALSE;
                    appServices.guardarObservacionHT(historicoTramites, SisVars.reasignacionSolicitud, observacionReasignacion);
                    break;
                case 3://RECHAZAR
                    if (observacionReasignacion == null || observacionReasignacion.isEmpty()) {
                        JsfUti.messageError(null, "Ingrese una observación", "");
                        return;
                    }

                    if (Utils.isEmpty(usuariosSeleccionados) && Utils.isEmpty(usuariosSeleccionadosRechazo)) {
                        JsfUti.messageError(null, "Debe reasignar al menos a un usuario al trámite", "");
                        return;
                    }
                    for (User ur : usuariosSeleccionados) {
                        if (!ur.getDisponible()) {
                            JsfUti.messageError(null, ur.getEstadoDisponible(), "");
                            return;
                        }

                    }
//                    if (tipoDevolucion == null) {
//                        JsfUti.messageError(null, "Debe seleccionar un tipo de devolución", "");
//                        return;
//                    }

                    //LA TAREA SE ASIGNA A LA PERSONA QUE INICIO EL TRÁMITE
                    asignar = 2;
                    initServiciosDepartamentos();
                    usuariosSeleccionadosRechazo = usuariosSeleccionadosTempRechazo;
                    if (!usuariosSeleccionadosRechazo.isEmpty()) {
                        if (!usuariosSeleccionados.isEmpty()) {
                            usuariosSeleccionados.addAll(usuariosSeleccionadosRechazo);
                            usuariosSeleccionados = usuariosSeleccionados.stream().distinct().collect(Collectors.toList());
                        } else {
                            usuariosSeleccionados = usuariosSeleccionadosRechazo.stream().distinct().collect(Collectors.toList());
                        }
                    }
                    usuarioAsignado = appServices.getCandidateUserByList(usuariosSeleccionados);
                    System.out.println("usuario asignado activity:" + usuarioAsignado);
                    params.put("asignarUsuario", usuarioAsignado);
                    observacionReasignacion = observacionReasignacion + "\n <br> Usuario asignado: " + usuarioAsignado;
                    enviarCorreo = Boolean.FALSE;
                    appServices.guardarObservacionHT(historicoTramites, SisVars.rechazoSolicitud, observacionReasignacion);
                    break;
                //RESOLUCIÓN DE DEVOLUCIONES DE TRÁMITES
                case 4:
                    if (observacionReasignacion == null || observacionReasignacion.isEmpty()) {
                        JsfUti.messageError(null, "Ingrese una observación", "");
                        return;
                    }
                    if (solicitudDepartamento.getObservacion().contains("INDIVIDUALMENTE") || solicitudDepartamentoDevolucionFinal != null) {
                        System.out.println("lista devolucion save size:" + userListDevolucion.size());
                        if (!userListDevolucion.isEmpty()) {
                            for (int i = 0; i < userListDevolucion.size(); i++) {
                                /*Comparar el departamento actual de la persona que esta resolviendo el trámite
                                con el departamento de la lista de usuario quienes tienen que resolver la devolución
                                del trámite*/
                                if (session.getDepts().get(0).equals(userListDevolucion.get(i).getDepartamentoId())) {
//                                    System.out.println("usuario devolucion: " + userListDevolucion.get(i).getRecursoHumano().getPersona().getNombres());
                                    /*En caso de encontrar coincidencias se procede a deshabilitar las solicitudes departamento 
                                    de los usuarios encontrados.*/
                                    if (!solicitudesDepartamentosUsuarios.isEmpty()) {
                                        for (SolicitudDepartamento solicitudesDisabled : solicitudesDepartamentosUsuarios) {
                                            if (solicitudesDisabled.getResponsables().trim().equalsIgnoreCase(userListDevolucion.get(i).getUsuarioNombre().trim())) {
                                                System.out.println("solicitudes disabled:" + solicitudesDisabled.toString());
                                                SolicitudDepartamento soli;
                                                soli = solicitudesDisabled;
                                                soli.setEstado(Boolean.FALSE);
                                                soli.setDevolucion(Boolean.FALSE);
                                                soli.setFecha(new Date());
                                                appServices.actualizarSolicitudDepartamento(soli);
                                            }
                                        }
                                    }
                                    userListDevolucion.remove(i--);
                                }
                            }
                            System.out.println("user list devolucion final:" + userListDevolucion.size());
                            if (solicitudDepartamentoDevolucionFinal != null) {
                                usuarioAsignado = solicitudDepartamento.getUsuarioIngreso();
                            } else {
                                usuarioAsignado = appServices.getCandidateUserByList(userListDevolucion);
                            }
                        }
                        System.out.println("usuario asignado activity:" + usuarioAsignado);
                        params.put("asignarUsuario", usuarioAsignado);
                    } else {
                        usuarioAsignado = solicitudDepartamento.getUsuarioIngreso();
                        System.out.println("usuario asignado activity else:" + usuarioAsignado);
                        params.put("asignarUsuario", usuarioAsignado);
                    }

                    asignar = 2;
                    observacionReasignacion = observacionReasignacion + "\n <br> Usuario asignado: " + usuarioAsignado;
                    enviarCorreo = Boolean.FALSE;
                    appServices.guardarObservacionHT(historicoTramites, SisVars.reasignacionSolicitud, observacionReasignacion);
                    break;
            }
            if (asignar == 0) {
                JsfUti.messageError(null, "Error de la aplicación, intente nuevamente", "");
                return;
            }
            params.put("asignar", asignar);
            if (actualizarSolicitud(usuarioAsignado, tipo)) {
                if (Utils.isNotEmptyString(correo.getDestinatario()) && enviarCorreo) {
                    correo.setMensaje(mensaje);
                    if(notificar){
                        appServices.enviarCorreo(correo);
                    }
                }
                if (!enviarCorreo) {
                    for (User ur : usuariosSeleccionados) {
                        if (ur.getRecursoHumano() != null && ur.getRecursoHumano().getPersona() != null && Utils.isNotEmptyString(ur.getRecursoHumano().getPersona().getCorreo())) {
                            correo.setDestinatario(ur.getRecursoHumano().getPersona().getCorreo());
                            correo.setRemitente(session.getUsuarioDocs());
                            correo.setDestino(new UsuarioDocs(ur.getId(), ur.getNombreUsuario(), ur.getUsuarioNombre()));
                            if (tipo == 2) {
                                mensaje = Utils.mailHtmlNotificacion(obtenerUltimosRequisitos() + " Trámite: " + solicitudServicios.getTipoServicio().getNombre(),
                                        "¡Hola! " + ur.getRecursoHumano().getPersona().getDetalleNombre()
                                        + " se le notifica la reasignación del trámite N° " + historicoTramites.getCodigo()
                                        + "<br> Código de Proceso: " + sol_serv.getCodigoProceso()
                                        + "<br> Objecto de Contratación: " + sol_serv.getAsunto()
                                        + "<br><br> <strong>Observación: " + observacionReasignacion + "</strong>"
                                        + "<br> Últimos Documentos: " + obtenerUltimosRequisitos()
                                        + (sol_serv.getFechaMaximaRespuesta() != null
                                        ? " <strong>con fecha máxima de respuesta: </strong> " + new SimpleDateFormat("dd-MM-yyyy").format(solicitudServicios.getFechaMaximaRespuesta()) : ""),
                                        "Gracias por la Atención Brindada",
                                        "Este correo fue enviado de forma automática y no requiere respuesta.");
                            } else {
                                mensaje = Utils.mailHtmlNotificacion(obtenerUltimosRequisitos() + " Trámite: " + sol_serv.getTipoServicio().getNombre(),
                                        "¡Hola! " + sol_serv.getUsuarioIngreso().getRecursoHumano().getPersona().getDetalleNombre()
                                        + " se le notifica que el trámite N° " + historicoTramites.getCodigo() + "presenta novedades"
                                        + "<br><strong>Observacion:   </strong>" + txtAdicional,
                                        "Gracias por la Atención Brindada",
                                        "Este correo fue enviado de forma automática y no requiere respuesta.");
                            }
                            correo.setMensaje(mensaje);
                            if(notificar){
                                appServices.enviarCorreo(correo);
                            }
                        }
                    }

                }
                this.reasignarTarea(this.getTaskId(), session.getName_user());
                this.completeTask(this.getTaskId(), params);
                this.continuar();
            }
        } catch (Exception e) {
            JsfUti.messageError(null, Messages.error, "");
            LOG.log(Level.SEVERE, null, e);
        }
    }
    
    public void completarTareaAsignarAtenderTramite(Integer tipo) {
        try {
            HashMap<String, Object> params = new HashMap<>();
            Integer asignar = 0;
            Correo correo = new Correo();
            String usuarioAsignado = "";
            //correo.setAsunto(obtenerUltimosRequisitos() + " TRAMITE: " + solicitudServicios.getTipoServicio().getNombre());
            correo.setNumeroTramite(historicoTramites.getCodigo());
            correo.setRemitente(session.getUsuarioDocs());
            String mensaje = "";
            Boolean enviarCorreo = Boolean.TRUE;
            switch (tipo) {
                case 1://ATENDER
                    if ((solicitudServicios.getInforme() == null || solicitudServicios.getInforme().isEmpty())) {
                        JsfUti.messageError(null, "Ingrese una Respuesta", "");
                        return;
                    }
                    if(solicitudServicios.getInforme().length() < 50){
                        JsfUti.messageError(null, "La Respuesta debe tener un minimo de 50 caracteres", "");
                        return;
                    }
                    //¿Require validación del trámite?
                    if (false) {//solicitudServicios.getTipoServicio().getValidar()
                        //ENVIAR A LA TAREA DE VALIDAR
                        asignar = 3;
                        //BUSCA EL USUARIO VALIDADOR
                        if (Utils.isNotEmptyString(solicitudServicios.getCorreoNotificacion())) {
                            correo.setDestinatario(solicitudServicios.getCorreoNotificacion());
                            correo.setDestino(new UsuarioDocs(solicitudServicios.getUsuarioIngreso().getId(), solicitudServicios.getUsuarioIngreso().getNombreUsuario(), solicitudServicios.getUsuarioIngreso().getUsuarioNombre()));
                            mensaje = Utils.mailHtmlNotificacion("Trámite: " + solicitudServicios.getTipoServicio().getNombre(),
                                    "¡Hola! " + solicitudServicios.getEnteSolicitante().getNombreCompleto()
                                    + " se le notifica que el trámite N° " + historicoTramites.getCodigo()
                                    + " se encuentra en validación de solicitud, por favor mantengase atento a su bandeja de correo electrónico.",
                                    "Gracias por la Atención Brindada",
                                    "Este correo fue enviado de forma automática y no requiere respuesta.");
                        }
                        appServices.guardarObservacionHT(historicoTramites, this.getTaskDataByTaskID().getName(), solicitudServicios.getInforme());
                    } else {
                        //FINALIZA EL TRÁMITE
                        asignar = 1;
                        if (Utils.isNotEmptyString(solicitudServicios.getCorreoNotificacion())) {
                            correo.setDestinatario(solicitudServicios.getCorreoNotificacion());
                            correo.setRemitente(session.getUsuarioDocs());
                            correo.setDestino(new UsuarioDocs(solicitudServicios.getUsuarioIngreso().getId(), solicitudServicios.getUsuarioIngreso().getNombreUsuario(), solicitudServicios.getUsuarioIngreso().getUsuarioNombre()));
                            mensaje = Utils.mailHtmlNotificacion("Trámite: " /*+ solicitudServicios.getTipoServicio().getNombre()*/,
                                    "¡Hola! " + solicitudServicios.getEnteSolicitante().getNombres()
                                    + " se le notifica la finalización del trámite N° " + historicoTramites.getCodigo(),
                                    "Gracias por la Atención Brindada",
                                    "Este correo fue enviado de forma automática y no requiere respuesta.");
                        }
                        solicitudServicios.setFinalizado(Boolean.TRUE);
                        appServices.actualizarSolicitudServicios(solicitudServicios);
                        appServices.guardarObservacionHT(historicoTramites, SisVars.finalizaSolicitud, solicitudServicios.getInforme());
                    }
                    break;
                case 2://REASIGNAR
                    if (observacionReasignacion == null || observacionReasignacion.isEmpty()) {
                        JsfUti.messageError(null, "Ingrese una observación", "");
                        return;
                    }
                    
                    if (proceso == null) {
                        JsfUti.messageError(null, "Debe seleccionar un tramite", "");
                        return;
                    }

                    if (Utils.isEmpty(usuariosSeleccionados)) {
                        JsfUti.messageError(null, "Debe reasignar al menos a un usuario al trámite", "");
                        return;
                    }
                    for (User ur : usuariosSeleccionados) {
                        if (!ur.getDisponible()) {
                            JsfUti.messageError(null, ur.getEstadoDisponible(), "");
                            return;
                        }

                    }

                    asignar = 2;
                    usuariosSeleccionadosTemp.addAll(usuariosSeleccionados);

                    usuariosSeleccionados = usuariosSeleccionadosTemp.stream().distinct().collect(Collectors.toList());
                    if (usuarioSeleccionadoAdm != null) {
                        if (usuarioSeleccionadoAdm.getId() != null) // xD haber xD
                        {
                            usuariosSeleccionados.add(usuarioSeleccionadoAdm);
                        }
                    }
                    usuarioAsignado = appServices.getCandidateUserByList(usuariosSeleccionados);
                    System.out.println("usuarios asignados:" + usuarioAsignado);
                    params.put("asignarUsuario", usuarioAsignado);
                    observacionReasignacion = observacionReasignacion + ". Usuario asignado: " + usuarioAsignado;
                    enviarCorreo = Boolean.FALSE;
                    appServices.guardarObservacionHT(historicoTramites, SisVars.reasignacionSolicitud, observacionReasignacion);
                    //actualizar proceso
                    solicitudServicios.setTipoProceso(this.proceso);
                    appServices.actualizarSolicitudServicios(solicitudServicios);
                    break;
                case 3://RECHAZAR
                    if (observacionReasignacion == null || observacionReasignacion.isEmpty()) {
                        JsfUti.messageError(null, "Ingrese una observación", "");
                        return;
                    }

                    if (Utils.isEmpty(usuariosSeleccionados) && Utils.isEmpty(usuariosSeleccionadosRechazo)) {
                        JsfUti.messageError(null, "Debe reasignar al menos a un usuario al trámite", "");
                        return;
                    }
                    for (User ur : usuariosSeleccionados) {
                        if (!ur.getDisponible()) {
                            JsfUti.messageError(null, ur.getEstadoDisponible(), "");
                            return;
                        }

                    }
//                    if (tipoDevolucion == null) {
//                        JsfUti.messageError(null, "Debe seleccionar un tipo de devolución", "");
//                        return;
//                    }

                    //LA TAREA SE ASIGNA A LA PERSONA QUE INICIO EL TRÁMITE
                    asignar = 2;
                    initServiciosDepartamentos();
                    usuariosSeleccionadosRechazo = usuariosSeleccionadosTempRechazo;
                    if (!usuariosSeleccionadosRechazo.isEmpty()) {
                        if (!usuariosSeleccionados.isEmpty()) {
                            usuariosSeleccionados.addAll(usuariosSeleccionadosRechazo);
                            usuariosSeleccionados = usuariosSeleccionados.stream().distinct().collect(Collectors.toList());
                        } else {
                            usuariosSeleccionados = usuariosSeleccionadosRechazo.stream().distinct().collect(Collectors.toList());
                        }
                    }
                    usuarioAsignado = appServices.getCandidateUserByList(usuariosSeleccionados);
                    System.out.println("usuario asignado activity:" + usuarioAsignado);
                    params.put("asignarUsuario", usuarioAsignado);
                    observacionReasignacion = observacionReasignacion + "\n <br> Usuario asignado: " + usuarioAsignado;
                    enviarCorreo = Boolean.FALSE;
                    appServices.guardarObservacionHT(historicoTramites, SisVars.rechazoSolicitud, observacionReasignacion);
                    break;
                //RESOLUCIÓN DE DEVOLUCIONES DE TRÁMITES
                case 4:
                    if (observacionReasignacion == null || observacionReasignacion.isEmpty()) {
                        JsfUti.messageError(null, "Ingrese una observación", "");
                        return;
                    }
                    if (solicitudDepartamento.getObservacion().contains("INDIVIDUALMENTE") || solicitudDepartamentoDevolucionFinal != null) {
                        System.out.println("lista devolucion save size:" + userListDevolucion.size());
                        if (!userListDevolucion.isEmpty()) {
                            for (int i = 0; i < userListDevolucion.size(); i++) {
                                /*Comparar el departamento actual de la persona que esta resolviendo el trámite
                                con el departamento de la lista de usuario quienes tienen que resolver la devolución
                                del trámite*/
                                if (session.getDepts().get(0).equals(userListDevolucion.get(i).getDepartamentoId())) {
//                                    System.out.println("usuario devolucion: " + userListDevolucion.get(i).getRecursoHumano().getPersona().getNombres());
                                    /*En caso de encontrar coincidencias se procede a deshabilitar las solicitudes departamento 
                                    de los usuarios encontrados.*/
                                    if (!solicitudesDepartamentosUsuarios.isEmpty()) {
                                        for (SolicitudDepartamento solicitudesDisabled : solicitudesDepartamentosUsuarios) {
                                            if (solicitudesDisabled.getResponsables().trim().equalsIgnoreCase(userListDevolucion.get(i).getUsuarioNombre().trim())) {
                                                System.out.println("solicitudes disabled:" + solicitudesDisabled.toString());
                                                SolicitudDepartamento soli;
                                                soli = solicitudesDisabled;
                                                soli.setEstado(Boolean.FALSE);
                                                soli.setDevolucion(Boolean.FALSE);
                                                soli.setFecha(new Date());
                                                appServices.actualizarSolicitudDepartamento(soli);
                                            }
                                        }
                                    }
                                    userListDevolucion.remove(i--);
                                }
                            }
                            System.out.println("user list devolucion final:" + userListDevolucion.size());
                            if (solicitudDepartamentoDevolucionFinal != null) {
                                usuarioAsignado = solicitudDepartamento.getUsuarioIngreso();
                            } else {
                                usuarioAsignado = appServices.getCandidateUserByList(userListDevolucion);
                            }
                        }
                        System.out.println("usuario asignado activity:" + usuarioAsignado);
                        params.put("asignarUsuario", usuarioAsignado);
                    } else {
                        usuarioAsignado = solicitudDepartamento.getUsuarioIngreso();
                        System.out.println("usuario asignado activity else:" + usuarioAsignado);
                        params.put("asignarUsuario", usuarioAsignado);
                    }

                    asignar = 2;
                    observacionReasignacion = observacionReasignacion + "\n <br> Usuario asignado: " + usuarioAsignado;
                    enviarCorreo = Boolean.FALSE;
                    appServices.guardarObservacionHT(historicoTramites, SisVars.reasignacionSolicitud, observacionReasignacion);
                    break;
            }
            if (asignar == 0) {
                JsfUti.messageError(null, "Error de la aplicación, intente nuevamente", "");
                return;
            }
            params.put("asignar", asignar);
            if (actualizarSolicitud(usuarioAsignado, tipo)) {
                if (Utils.isNotEmptyString(correo.getDestinatario()) && enviarCorreo) {
                    correo.setMensaje(mensaje);
                    if(notificar){
                        appServices.enviarCorreo(correo);
                    }
                }
                if (!enviarCorreo) {
                    for (User ur : usuariosSeleccionados) {
                        if (ur.getRecursoHumano() != null && ur.getRecursoHumano().getPersona() != null && Utils.isNotEmptyString(ur.getRecursoHumano().getPersona().getCorreo())) {
                            correo.setDestinatario(ur.getRecursoHumano().getPersona().getCorreo());
                            correo.setRemitente(session.getUsuarioDocs());
                            correo.setDestino(new UsuarioDocs(ur.getId(), ur.getNombreUsuario(), ur.getUsuarioNombre()));
                            if (tipo == 2) {
                                mensaje = Utils.mailHtmlNotificacion(obtenerUltimosRequisitos() + " Trámite: " /*+ solicitudServicios.getTipoServicio().getNombre()*/,
                                        "¡Hola! <strong>" + ur.getRecursoHumano().getPersona().getNombres()+" "+ ur.getRecursoHumano().getPersona().getApellidos()+"</strong>"//+ ur.getRecursoHumano().getPersona().getDetalleNombre()
                                        + " se le notifica la reasignación del trámite <strong>N° " + historicoTramites.getCodigo()+"</strong>"
                                        /*+ "<br> Código de Proceso: " + solicitudServicios.getCodigoProceso()*/
                                        + "<br> Objeto de Tramite: " + solicitudServicios.getAsunto()
                                        + "<br><br> <strong>Observación: " + observacionReasignacion + "</strong>"
                                        + "<br> Últimos Documentos: " + obtenerUltimosRequisitos()
                                        + (solicitudServicios.getFechaMaximaRespuesta() != null
                                        ? " <strong>con fecha máxima de respuesta: </strong> " + new SimpleDateFormat("dd-MM-yyyy").format(solicitudServicios.getFechaMaximaRespuesta()) : ""),
                                        "Gracias por la Atención Brindada",
                                        "Este correo fue enviado de forma automática y no requiere respuesta.");
                            } else {
                                mensaje = Utils.mailHtmlNotificacion(obtenerUltimosRequisitos() + " Trámite: " + solicitudServicios.getTipoServicio().getNombre(),
                                        "¡Hola! " + solicitudServicios.getUsuarioIngreso().getRecursoHumano().getPersona().getDetalleNombre()
                                        + " se le notifica que el trámite N° " + historicoTramites.getCodigo() + "presenta novedades"
                                        + "<br><strong>Observacion:   </strong>" + txtAdicional,
                                        "Gracias por la Atención Brindada",
                                        "Este correo fue enviado de forma automática y no requiere respuesta.");
                            }
                            correo.setMensaje(mensaje);
                            if(notificar){
                                appServices.enviarCorreo(correo);
                            }
                        }
                    }

                }
                this.reasignarTarea(this.getTaskId(), session.getName_user());
                this.completeTask(this.getTaskId(), params);
                this.continuarTramite();
            }
        } catch (Exception e) {
            JsfUti.messageError(null, Messages.error, "");
            LOG.log(Level.SEVERE, null, e);
        }
    }

    
    public String getCandidateUsuarioResponsable(List<UsuarioResponsable> usuarios) {
        String cadena = "";
        for (UsuarioResponsable user : usuarios) {
            cadena = cadena + "," + user.getUsuario().getUsuarioNombre();
        }
        return cadena.substring(1);
    }


    private void enviarCorrreo() {
        if (Utils.isNotEmptyString(solicitudServicios.getCorreoNotificacion())) {
            Correo correo = new Correo();
            correo.setAsunto("Trámite: " + solicitudServicios.getTipoServicio().getNombre());
            correo.setDestinatario(solicitudServicios.getCorreoNotificacion());
            correo.setMensaje(Utils.mailHtmlFinTramite(historicoTramites, solicitudServicios.getEnteSolicitante().getNombresApellidos()));
            appServices.enviarCorreo(correo);
        }
    }

    private String obtenerUltimosRequisitos() {
        String concatenatedString = "";
        String delimiter = " - ";
        if (!documentosNuevos.isEmpty()) {
            for (SolicitudDocumentos doc : documentosNuevos) {
                concatenatedString += concatenatedString.equals("") ? doc.getRequisito().getNombre() : delimiter + doc.getRequisito().getNombre();
            }
        } else if (!documentos.isEmpty()) {
            concatenatedString += documentos.get(documentos.size() - 1).getRequisito().getNombre();
        }
        return concatenatedString;
    }

    private String obtenerUltimoRequisito() {
        String concatenatedString = "";
        String delimiter = " - ";
        if (!documentos.isEmpty()) {
            concatenatedString += documentos.get(documentos.size() - 1).getRequisito().getNombre();
        }
        return concatenatedString;
    }
    
    private SolicitudDocumentos obtenerUltimoDocumento() {
        SolicitudDocumentos documento = new SolicitudDocumentos();
        String delimiter = " - ";
        if (!documentos.isEmpty()) {
            documento = documentos.get(documentos.size() - 1);
        }
        return documento;
    }

    private Boolean actualizarSolicitud(String usuarioAsignado, Integer tipo) {
        solicitudDepartamento.setUsuarioIngreso(session.getName_user());
        if (!devolucionTramite) {
            solicitudDepartamento.setObservacion(solicitudServicios.getDescripcionInconveniente());
        } else if (devolucionTramite && solicitudDepartamentoDevolucionFinal == null) {
            solicitudDepartamento.setEstado(Boolean.FALSE);
        }
        solicitudDepartamento.setFecha(new Date());
        System.out.println("usuario asignado db:" + usuarioAsignado);
        solicitudDepartamento.setResponsables(usuarioAsignado);

        SolicitudServicios solicitudREST = solicitudServicios;
        solicitudREST.setDocumentos(null);
        solicitudREST.setSolicitudDepartamentos(null);
        solicitudREST.setAdministradorContratoId(usuarioSeleccionadoAdm != null ? usuarioSeleccionadoAdm.getId() : null);
        if (appServices.actualizarSolicitudServicios(solicitudREST) != null) {
            System.out.println("entro solicitud rest != null");
            if (appServices.actualizarSolicitudDepartamento(solicitudDepartamento) != null) {
                System.out.println("entro actualizar solicitud departamento != null");
                switch (tipo) {
                    case 2://ASIGNAR
                        solicitudDepartamento = new SolicitudDepartamento();
                        solicitudDepartamento.setEstado(Boolean.TRUE);
                        solicitudDepartamento.setFecha(new Date());
                        solicitudDepartamento.setDepartamento(departamento);
                        solicitudDepartamento.setSolicitud(solicitudREST);
                        solicitudDepartamento.setResponsables(usuarioAsignado);
                        solicitudDepartamento.setUsuarioIngreso(session.getName_user());
                        appServices.guardarSolicitudDepartamento(solicitudDepartamento);
                        break;
                    case 3://REACHAZAR
                        for (User usuario : usuariosSeleccionados) {
                            System.out.println("departamento id rechazo:" + usuario.getDepartamentoId());
                            String tipoDevolucionString;
                            if (tipoDevolucion) {
                                tipoDevolucionString = ",INDIVIDUALMENTE";
                            } else {
                                tipoDevolucionString = ",CUALQUIERA";
                            }

                            System.out.println("entro creacion solicitud departamento");
                            //SOLICITUD PARA RESOLVER LAS DEVOLUCIONES DE LOS TRÁMITES
                            SolicitudDepartamento solicitudDepartamentoDevolucion = new SolicitudDepartamento();
                            solicitudDepartamentoDevolucion.setUsuarioIngreso(session.getName_user());
                            solicitudDepartamentoDevolucion.setObservacion("DEVOLUCION DE TRAMITE POR," + usuario.getUsuarioNombre().trim() + tipoDevolucionString);
                            solicitudDepartamentoDevolucion.setFecha(new Date());
                            solicitudDepartamentoDevolucion.setResponsables(usuario.getUsuarioNombre().trim());
                            solicitudDepartamentoDevolucion.setDepartamento(new Departamento(usuario.getDepartamentoId()));
                            solicitudDepartamentoDevolucion.setEstado(Boolean.TRUE);
                            solicitudDepartamentoDevolucion.setSolicitud(solicitudREST);
                            solicitudDepartamentoDevolucion.setDevolucion(Boolean.TRUE);
                            appServices.guardarSolicitudDepartamento(solicitudDepartamentoDevolucion);
                        }
                        break;
                    //RESOLVER DEVOLUCIÓN DE TRÁMITE 
                    case 4:
                        System.out.println("entro caso 4");
                        if (solicitudDepartamentoDevolucionFinal != null) {
                            /*Cuando ya todos los usuarios han  resuelto la devolución del tramite
                            se actualiza la solicitud departamento del ultimo usuario que resolvio*/
                            solicitudDepartamentoDevolucionFinal.setUsuarioIngreso(session.getName_user());
                            solicitudDepartamentoDevolucionFinal.setEstado(Boolean.FALSE);
                            solicitudDepartamentoDevolucionFinal.setFecha(new Date());
                            solicitudDepartamentoDevolucionFinal.setResponsables(usuarioAsignado);
                            appServices.actualizarSolicitudDepartamento(solicitudDepartamentoDevolucionFinal);
                        }
                        if (solicitudDepartamento.getObservacion().contains("CUALQUIERA")) {
                            System.out.println("entro cualquiera");
                            for (SolicitudDepartamento solicitud : solicitudesDepartamentosUsuarios) {
                                solicitud.setUsuarioIngreso(session.getName_user());
                                solicitud.setEstado(Boolean.FALSE);
                                solicitud.setFecha(new Date());
                                solicitud.setResponsables(usuarioAsignado);
                                appServices.actualizarSolicitudDepartamento(solicitud);
                            }

                        }
                        break;
                }
                return actualizarDocumentos();
            } else {
                JsfUti.messageError(null, Messages.error, "");
                return Boolean.FALSE;
            }
        } else {
            JsfUti.messageError(null, Messages.error, "");
            return Boolean.FALSE;
        }
    }

    public Boolean actualizarDocumentos() {
        if (Utils.isNotEmpty(documentosNuevos)) {
            documentosNuevos.forEach(docs -> {
                docs.setSolicitud(new SolicitudServicios(solicitudServicios.getId()));
            });
            if (Utils.isNotEmpty(appServices.actualizarSolicitudDocumentos(documentosNuevos))) {
                return Boolean.TRUE;
            } else {
                JsfUti.messageError(null, Messages.error, "");
                return Boolean.FALSE;
            }
        } else {
            return Boolean.TRUE;
        }
    }

    public void GuardarDoscSinReasignar() throws IOException {
        if (Utils.isNotEmpty(documentosNuevos)) {
            documentosNuevos.forEach(docs -> {
                docs.setSolicitud(new SolicitudServicios(solicitudServicios.getId()));
            });
            appServices.actualizarSolicitudDocumentos(documentosNuevos);
            documentos = appServices.buscarSolicitudDocumentos(new SolicitudDocumentos(new SolicitudServicios(solicitudServicios.getId())));
            ObtenerDocumentosXFase();
            documentosNuevos = new ArrayList<>();
            solicitudServicios.setDocumentos(documentos);
        }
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

                uploadedFile = event.getFile();
                file = FilesUtil.copyFileServer(event.getFile(), SisVars.rutaRepositorioArchivo);
                JsfUti.messageInfo(null, "Información", "El archivo se subió correctamente.");

                ArchivoIndexDto archivoIndex = new ArchivoIndexDto();
                archivoIndex.setTramite(solicitudServicios.getTipoServicio().getNombre());
                archivoIndex.setNumTramite(historicoTramites.getCodigo());
                archivoIndex.setEstado(Boolean.TRUE);

                if (documento.getRequisito() != null) {
                    if (Utils.isNotEmptyString(documento.getDescripcion())) {
                        archivoIndex.setDetalleDocumento(documento.getDescripcion() + " " + documento.getRequisito().getNombre());
                    } else {
                        archivoIndex.setDetalleDocumento(documento.getRequisito().getNombre());
                    }
                } else if (Utils.isNotEmptyString(documento.getDescripcion())) {
                    archivoIndex.setDetalleDocumento(documento.getDescripcion());
                } else {
                    archivoIndex.setDetalleDocumento(solicitudServicios.getTipoServicio().getNombre());
                }

                archivoIndex.setTipoIndexacion(indice.getDescripcion());
                List<ArchivoIndexCampoDto> detalles = new ArrayList<>();
                for (IndexacionCampo ic : indice.getCampos()) {
                    detalles.add(new ArchivoIndexCampoDto(ic.getTipoDato(), ic.getDescripcion(), ic.getCategorias(), ic.getDetalle(), ic.getObligatorio()));
                }
                archivoIndex.setDetalles(detalles);
                ArchivoDocs docs = documentalService.guardarArchivo(uploadedFile, archivoIndex);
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

    public void handleFileUploadReemplazo(FileUploadEvent event) {
        try {
            uploadedFile = event.getFile();
            file = FilesUtil.copyFileServer(event.getFile(), SisVars.rutaRepositorioArchivo);
            JsfUti.messageInfo(null, "Información", "El archivo se subió correctamente.");
        } catch (Exception e) {
            JsfUti.messageError(null, "Ocurrió un error al subir el archivo", "");
        }
    }

    public void agregarDocumento(Boolean tieneFirma, String archivo) {
        try {
            if (file != null && uploadedFile != null && documento != null) {
//            SolicitudDocumentos documento = new SolicitudDocumentos();
                documento.setEstado("A");
                documento.setFechaCreacion(new Date());
                String nombreU = file.getAbsolutePath().substring(file.getAbsolutePath().lastIndexOf('\\') + 1, file.getAbsolutePath().length());
                documento.setNombreArchivo(nombreU);
                documento.setTipoArchivo(uploadedFile.getContentType());
                documento.setTieneFirmaElectronica(tieneFirma);
                documento.setRutaArchivo(!archivo.isEmpty() ? archivo : file.getAbsolutePath());
                documento.setUsuario(session.getName_user());
                documento.setSolicitud(new SolicitudServicios(solicitudServicios.getId()));
                documento.setEsfinal(true);
                this.documentosNuevos.add(documento);

                JsfUti.executeJS("PF('DlgoDocumento').hide()");
                file = null;
                uploadedFile = null;
            } else {
                JsfUti.messageError(null, "Debe subir un documento para continuar y escribir una despcripción", "");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void agregarFirmarDocumento(Boolean imagenPDF) {
        try {
            if (file != null && uploadedFile != null) {
                if (session.getFirmaElectronica() != null) {
                    FirmaElectronica fe = session.getFirmaElectronica();
                    fe.setArchivoFirmar(file.getAbsolutePath());
                    fe.setMotivo(solicitudServicios.getTipoServicio().getNombre().toUpperCase());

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

    public void abrirDlgReemplazo(int indexF, int indexSF,
            int index) {
        //solicitudDocumentoReemplazo = documentos.get(index);
        //solicitudDocumentoReemplazo = documentosXFase.get(indexF).getDocumentos().get(index);
        solicitudDocumentoReemplazo = documentosXFase.get(indexF).getDocumentosXSubFase().get(indexSF).getDocumentos().get(index);
        JsfUti.executeJS("PF('DlgoReemplazarDocumento').show()");
        JsfUti.update("formReemplazo");
    }

    public void reemplazarDocumento() {
        try {
            if (file != null && uploadedFile != null && solicitudDocumentoReemplazo != null) {
                solicitudDocumentoReemplazo.setNombreArchivo(uploadedFile.getFileName());
                solicitudDocumentoReemplazo.setTipoArchivo(uploadedFile.getContentType());
                solicitudDocumentoReemplazo.setRutaArchivo(file.getAbsolutePath());
                guardar(solicitudDocumentoReemplazo);
                JsfUti.messageInfo(null, Messages.transaccionOK, "");
                JsfUti.executeJS("PF('DlgoReemplazarDocumento').hide()");
                file = null;
                uploadedFile = null;
            } else {
                JsfUti.messageError(null, "Debe subir un documento para continuar", "");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void asignarVisibilidadDocumento(int indexF, int indexSF, int index) {
        String summary = documentosXFase.get(indexF).getDocumentosXSubFase().get(indexSF).getDocumentos().get(index).getEsfinal() ? "Checked" : "Unchecked";
        solicitudDocumentoReemplazo = documentosXFase.get(indexF).getDocumentosXSubFase().get(indexSF).getDocumentos().get(index);
        if (summary.equals("Checked")) {
            solicitudDocumentoReemplazo.setEsfinal(true);
        } else {
            solicitudDocumentoReemplazo.setEsfinal(false);
        }
        guardar(solicitudDocumentoReemplazo);
        /*
        solicitudDocumentoReemplazo = documentosXFase.get(indexF).getDocumentosXSubFase().get(indexSF).getDocumentos().get(index);
        solicitudDocumentoReemplazo.;
        guardar(solicitudDocumentoReemplazo);
         */

        int numVisiblesF = 0;
        int numNoVisiblesF = 0;
        for (int i = 0; i < documentosXFase.get(indexF).getDocumentosXSubFase().size(); i++) {
            int numVisibles = (int) documentosXFase.get(indexF).getDocumentosXSubFase().get(i).getDocumentos().stream().filter(doc -> doc.getEsfinal() == true).count();
            int numNoVisibles = (int) documentosXFase.get(indexF).getDocumentosXSubFase().get(i).getDocumentos().stream().filter(doc -> doc.getEsfinal() == false).count();
            numVisiblesF = numVisiblesF + numVisibles;
            numNoVisiblesF = numNoVisiblesF + numNoVisibles;
            documentosXFase.get(indexF).getDocumentosXSubFase().get(i).setNumVisibles(numVisibles);
            documentosXFase.get(indexF).getDocumentosXSubFase().get(i).setNumNoVisibles(numNoVisibles);
        }
        documentosXFase.get(indexF).setNumVisibles(numVisiblesF);
    }

    public void archivoFirmado(SelectEvent event) {
        FirmaElectronica fe = (FirmaElectronica) event.getObject();
        if (fe != null) {
            File f = new File(fe.getArchivoFirmar());
            if (f.exists()) {
                f.delete();
            }
            agregarDocumento(Boolean.TRUE, fe.getArchivoFirmado());
        } else {
            JsfUti.messageError(null, "Error al firmar electrónicamente", "Intente nuevamente");
        }

    }

    public void enviarCorreo() {
        System.out.println("texto adicional:" + txtAdicional);
        List<CorreoArchivo> listCorreoArchivo = new ArrayList<>();
        CorreoArchivo correoArchivo;
        Boolean validar = false;
        if (!documentos.isEmpty() || !documentosNuevos.isEmpty()) {

            for (SolicitudDocumentos solic : documentos) {
                if (solic.getCheck()) {
                    validar = true;
                    correoArchivo = new CorreoArchivo(solic.getRutaArchivo(), solic.getTipoArchivo());
                    listCorreoArchivo.add(correoArchivo);
                }
            }
            for (SolicitudDocumentos sol : documentosNuevos) {
                if (sol.getCheck()) {
                    validar = true;
                    correoArchivo = new CorreoArchivo(sol.getRutaArchivo(), sol.getTipoArchivo());
                    listCorreoArchivo.add(correoArchivo);
                }
            }
            if (!validar) {
                JsfUti.messageError(null, "Adjunte un requisito", "Información");
                return;
            }
            Correo correo = new Correo(
                    solicitudServicios.getCorreoNotificacion(),
                    "Trámite: " + solicitudServicios.getTipoServicio().getNombre(),
                    Utils.mailHtmlNotificacion("Trámite N° " + historicoTramites.getCodigo() + "-" + solicitudServicios.getTipoServicio().getNombre(),
                            "<strong>¡Hola! </strong><br><strong>" + solicitudServicios.getEnteSolicitante().getNombreCompleto() + "</strong>"
                            + " Se envía los archivos correspondientes al trámite generado.",
                            "<br><strong>Observacion:   </strong><br>" + txtAdicional
                            + "<strong>Gracias por la atención brindada</strong><br><br>",
                            "Este correo fue enviado de forma automática y no requiere respuesta."),
                    listCorreoArchivo,
                    historicoTramites.getCodigo(),
                    solicitudServicios.getEnteSolicitante().getNombreCompleto(),
                    session.getUsuarioDocs(), session.getUsuarioDocs());
            appServices.enviarCorreo(correo);
            JsfUti.messageInfo(null, "Se realizo el envio de Correo", "Información");
            JsfUti.executeJS("PF('correoDlg').hide()");
        } else {
            JsfUti.messageError(null, "Adjunte un requisito", "Información");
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

    public void eliminarDocumentoBD(int indexF, int indexSF,
            int index) {
        try {
            //SolicitudDocumentos sd = documentos.get(index);
            SolicitudDocumentos sd = documentosXFase.get(indexF).getDocumentosXSubFase().get(indexSF).getDocumentos().get(index);
            if (sd != null) {
                File f = new File(sd.getRutaArchivo());
                if (f.exists()) {
                    f.delete();
                }
                eliminar(sd);
                documentos = appServices.buscarSolicitudDocumentos(new SolicitudDocumentos(new SolicitudServicios(solicitudServicios.getId())));
                documentosXFase.get(indexF).getDocumentosXSubFase().get(indexSF).getDocumentos().remove(index);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void abrirDlgArchivos(SolicitudDocumentos solicitudDocumentos, int index) {
        if (solicitudDocumentos != null) {
            documento = solicitudDocumentos;
        } else {
            documento = new SolicitudDocumentos();
        }
        ServiciosDepartamentoRequisitos req = null;
        if (solicitudServicios.getTipoServicio() != null) {
            req = new ServiciosDepartamentoRequisitos(new ServiciosDepartamento(solicitudServicios.getTipoServicio().getId()));
        } else if (solicitudServicios.getTipoTramite() != null && solicitudServicios.getTipoServicio() == null) {
            req = new ServiciosDepartamentoRequisitos(new TipoTramite(solicitudServicios.getTipoTramite().getId()));
        }
        if (req != null) {
            requisitos = appServices.getDeptsItemsRequisito(req);
            sortRequisitos(requisitos);
        }
        JsfUti.executeJS("PF('DlgoDocumento').show()");
        JsfUti.update("formDocumento");
    }

    public SolicitudDocumentos crearSolicitudDocumento(File file, UploadedFile upLoadedFile) {
        SolicitudDocumentos solicitudDocumentos = new SolicitudDocumentos();
        if (documento != null && documento.getId() != null) {
            solicitudDocumentos.setId(documento.getId());
            solicitudDocumentos.setRequisito(documento.getRequisito());
//            System.out.println("id documento" + documento.getId());
        }
        if (documento.getRequisito() != null && documento.getRequisito().getId() != null) {
            solicitudDocumentos.setRequisito(new ServiciosDepartamentoRequisitos(documento.getRequisito().getId()));
        }
        solicitudDocumentos.setEstado("A");
        solicitudDocumentos.setSolicitud(solicitudServicios);
        solicitudDocumentos.setUsuario(session.getName_user());
        solicitudDocumentos.setFechaCreacion(new Date());
        solicitudDocumentos.setNombreArchivo(file.getName());
        solicitudDocumentos.setTipoArchivo(upLoadedFile.getContentType());
        solicitudDocumentos.setRutaArchivo(file.getAbsolutePath());
        solicitudDocumentos.setTieneFirmaElectronica(Boolean.FALSE);
        solicitudDocumentos.setEsfinal(true);
        return solicitudDocumentos;
    }

    public void verUrl(String url) {
        iframeUrl = url;
    }

    public void abrirNuevaPagina() {
        JsfUti.redirectNewTab(iframeUrl);
    }

    public void agregarUrl() {
        try {
            if (Utils.isNotEmptyString(urls)) {
                if (!solicitudServicios.getUrls().contains(urls)) {
                    if (Utils.isValidUrl(urls)) {
                        if (Utils.isNotEmptyString(solicitudServicios.getNotaGuia())) {
                            solicitudServicios.setNotaGuia(urls + ";" + solicitudServicios.getNotaGuia());
                        } else {
                            solicitudServicios.setNotaGuia(urls);
                        }
                        urls = "";
                        JsfUti.update("formMain");
                    } else {
                        JsfUti.messageError(null, "Ingrese una URL valida", "");
                    }
                } else {
                    JsfUti.messageError(null, "URL ya esta ingresada", "");
                }
            } else {
                JsfUti.messageError(null, "Ingrese una URL valida", "");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void eliminarUrl(String index) {
        System.out.println("eliminarUrl");
        try {
            List<String> temp = solicitudServicios.getUrls();
            temp.remove(index);
            Collections.sort(temp, Collections.reverseOrder());

            if (Utils.isNotEmpty(temp)) {
                solicitudServicios.setNotaGuia("");
                for (String s : temp) {
                    solicitudServicios.setNotaGuia(s + ";" + solicitudServicios.getNotaGuia());
                }
            } else {
                solicitudServicios.setNotaGuia(null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void onRowEdit(RowEditEvent<IndexacionCampo> event) {

    }

    public void onRowCancel(RowEditEvent<IndexacionCampo> event) {
    }

    public void editarArchivos(String archivoId) {
        ss.borrarDatos();
        ss.instanciarParametros();
        ss.agregarParametro("archivoId", archivoId);
        JsfUti.redirectFacesNewTab("/procesos/documentos/documento.xhtml");
    }

    public static void sortDocuments(List<SolicitudDocumentos> list) {
        list.sort((o1, o2) -> o1.getFechaCreacion().compareTo(o2.getFechaCreacion()));
    }

    public static void sortDocumentsXFase(List<DocumentosXFase> list) {
        list.sort((o1, o2) -> o1.getFase().compareTo(o2.getFase()));
    }

    public static void sortRequisitos(List<ServiciosDepartamentoRequisitos> list) {
        list.sort((o1, o2) -> o1.getNombre().compareTo(o2.getNombre()));
    }

    public void getDownloadFileFase(List<SolicitudDocumentos> docs, String fase, String subfase) {
        List<String> namesS = new ArrayList<>();
        for (int i = 0; i < docs.size(); i++) {
            try {
                if(docs.get(i).getEsfinal() == true){
                    downloadUsingStream(Utils.getUrlDownloadFile(docs.get(i).getRutaArchivo()), "C:/ZIPS/" + docs.get(i).getNombreArchivo());
                    namesS.add("C:/ZIPS/" + docs.get(i).getNombreArchivo());
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        zipFiles(namesS, fase, subfase);
    }

    public void zipFiles(List<String> files, String fase, String subfase) {
        FileOutputStream fos = null;
        ZipOutputStream zipOut = null;
        FileInputStream fis = null;
        fase = "Documentos";
        subfase = "Tramite";
        try {
            String url_out = "C:/archivos/tramites/" + fase + "-" + subfase + ".zip";
            fos = new FileOutputStream(url_out);
            zipOut = new ZipOutputStream(new BufferedOutputStream(fos));
            for (String filePath : files) {
                File input = new File(filePath);
                fis = new FileInputStream(input);
                ZipEntry ze = new ZipEntry(input.getName());
                System.out.println("Zipping the file: " + input.getName());
                zipOut.putNextEntry(ze);
                byte[] tmp = new byte[4 * 1024];
                int size = 0;
                while ((size = fis.read(tmp)) != -1) {
                    zipOut.write(tmp, 0, size);
                }
                zipOut.flush();
                fis.close();
            }
            zipOut.close();
            System.out.println("Done... Zipped the files...");
            JsfUti.redirectNewTab(Utils.getUrlDownloadFile2(url_out));
        } catch (FileNotFoundException e) {
            // TODO Auto-generated catch block0
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            try {
                if (fos != null) {
                    fos.close();
                }
            } catch (Exception ex) {

            }
        }
    }

    private static void downloadUsingStream(String urlStr, String file) throws IOException {
        URL url = new URL(urlStr);
        BufferedInputStream bis = new BufferedInputStream(url.openStream());
        FileOutputStream fis = new FileOutputStream(file);
        byte[] buffer = new byte[1024];
        int count = 0;
        while ((count = bis.read(buffer, 0, 1024)) != -1) {
            fis.write(buffer, 0, count);
        }
        fis.close();
        bis.close();
    }

    public String getUsuariosNombres(List<User> usuarios) {
        String cadena = "";
        if (Utils.isNotEmpty(usuarios)) {
            for (User user : usuarios) {
                cadena = cadena + "," + user.getNombreUsuario();
            }
            return cadena.substring(1);
        }
        return cadena;
    }

    public void enabletableAsignarUsuarios() {
        this.visiblePanelUsuarios = !this.visiblePanelUsuarios;
        if (this.visiblePanelUsuarios) {
            this.visiblePanelAdmContrato = !this.visiblePanelUsuarios;
           }
        //PrimeFaces.current().executeScript("dialogScroll('dlgReasignar', 'frmReasignar');");
    }

    public void enabletableAsignarAdmContrato() {
        this.visiblePanelAdmContrato = !this.visiblePanelAdmContrato;
        if (this.visiblePanelAdmContrato) {
            this.visiblePanelUsuarios = !this.visiblePanelAdmContrato;
        }
        //PrimeFaces.current().executeScript("dialogScroll('dlgReasignar', 'frmReasignar');");
    }

//<editor-fold defaultstate="collapsed" desc="Getters and Setters">
    public TreeNode getSelectedNode() {
        return selectedNode;
    }

    public void setSelectedNode(TreeNode selectedNode) {
        this.selectedNode = selectedNode;
    }

    public Boolean getResponsable() {
        return responsable;
    }

    public void setResponsable(Boolean responsable) {
        this.responsable = responsable;
    }

    public HistoricoTramites getHistoricoTramites() {
        return historicoTramites;
    }

    public void setHistoricoTramites(HistoricoTramites historicoTramites) {
        this.historicoTramites = historicoTramites;
    }

    public SolicitudServicios getSolicitudServicios() {
        return solicitudServicios;
    }

    public void setSolicitudServicios(SolicitudServicios solicitudServicios) {
        this.solicitudServicios = solicitudServicios;
    }

    public List<Departamento> getDepartamentos() {
        return departamentos;
    }

    public void setDepartamentos(List<Departamento> departamentos) {
        this.departamentos = departamentos;
    }

    public Departamento getDepartamento() {
        return departamento;
    }

    public void setDepartamento(Departamento departamento) {
        this.departamento = departamento;
    }

    public Departamento getDepartamentoAdm() {
        return departamentoAdm;
    }

    public void setDepartamentoAdm(Departamento departamentoAdm) {
        this.departamentoAdm = departamentoAdm;
    }

    public List<User> getUserList() {
        return userList;
    }

    public void setUserList(List<User> userList) {
        this.userList = userList;
    }

    public List<User> getUserListAdm() {
        return userListAdm;
    }

    public void setUserListAdm(List<User> userListAdm) {
        this.userListAdm = userListAdm;
    }

    public List<User> getListRolUsuario() {
        return listRolUsuario;
    }

    public void setListRolUsuario(List<User> listRolUsuario) {
        this.listRolUsuario = listRolUsuario;
    }

    public List<SolicitudDocumentos> getDocumentos() {
        return documentos;
    }

    public void setDocumentos(List<SolicitudDocumentos> documentos) {
        this.documentos = documentos;
    }

    public List<DocumentosXFase> getDocumentosXFase() {
        return documentosXFase;
    }

    public void setDocumentosXFase(List<DocumentosXFase> documentosXFase) {
        this.documentosXFase = documentosXFase;
    }

    public String getObservacionReasignacion() {
        return observacionReasignacion;
    }

    public void setObservacionReasignacion(String observacionReasignacion) {
        this.observacionReasignacion = observacionReasignacion;
    }

    public List<Observaciones> getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(List<Observaciones> observaciones) {
        this.observaciones = observaciones;
    }

    public List<SolicitudDocumentos> getDocumentosNuevos() {
        return documentosNuevos;
    }

    public void setDocumentosNuevos(List<SolicitudDocumentos> documentosNuevos) {
        this.documentosNuevos = documentosNuevos;
    }

    public List<User> getUsuariosSeleccionados() {
        return usuariosSeleccionados;
    }

    public void setUsuariosSeleccionados(List<User> usuariosSeleccionados) {
        this.usuariosSeleccionados = usuariosSeleccionados;
    }

    public String getUsuariosSeleccionadosText() {
        return usuariosSeleccionadosText;
    }

    public void setUsuariosSeleccionadosText(String usuariosSeleccionadosText) {
        this.usuariosSeleccionadosText = usuariosSeleccionadosText;
    }

    public String getUsuarioSeleccionadoAdmText() {
        return usuarioSeleccionadoAdmText;
    }

    public void setUsuarioSeleccionadoAdmText(String usuarioSeleccionadoAdmText) {
        this.usuarioSeleccionadoAdmText = usuarioSeleccionadoAdmText;
    }

    public List<Departamento> getDepartamentosSolicitud() {
        return departamentosSolicitud;
    }

    public void setDepartamentosSolicitud(List<Departamento> departamentosSolicitud) {
        this.departamentosSolicitud = departamentosSolicitud;
    }

    public User getUsuarioSeleccionado() {
        return usuarioSeleccionado;
    }

    public void setUsuarioSeleccionado(User usuarioSeleccionado) {
        this.usuarioSeleccionado = usuarioSeleccionado;
    }

    public User getUsuarioSeleccionadoAdm() {
        return usuarioSeleccionadoAdm;
    }

    public void setUsuarioSeleccionadoAdm(User usuarioSeleccionadoAdm) {
        this.usuarioSeleccionadoAdm = usuarioSeleccionadoAdm;
    }

    public Observaciones getUltimaObservacion() {
        return ultimaObservacion;
    }

    public void setUltimaObservacion(Observaciones ultimaObservacion) {
        this.ultimaObservacion = ultimaObservacion;
    }

    public TreeNode getTreeDepartamento() {
        return treeDepartamento;
    }

    public void setTreeDepartamento(TreeNode treeDepartamento) {
        this.treeDepartamento = treeDepartamento;
    }

    public List<EventPrimefaces> getEvents() {
        return events;
    }

    public void setEvents(List<EventPrimefaces> events) {
        this.events = events;
    }

    public String getObservacionAprobar() {
        return observacionAprobar;
    }

    public void setObservacionAprobar(String observacionAprobar) {
        this.observacionAprobar = observacionAprobar;
    }

//</editor-fold>
    public SolicitudDocumentos getDocumento() {
        return documento;
    }

    public void setDocumento(SolicitudDocumentos documento) {
        this.documento = documento;
    }

    public List<ServiciosDepartamentoRequisitos> getRequisitos() {
        return requisitos;
    }

    public void setRequisitos(List<ServiciosDepartamentoRequisitos> requisitos) {
        this.requisitos = requisitos;
    }

    public String getUrls() {
        return urls;
    }

    public void setUrls(String urls) {
        this.urls = urls;
    }

    public String getIframeUrl() {
        return iframeUrl;
    }

    public void setIframeUrl(String iframeUrl) {
        this.iframeUrl = iframeUrl;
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

    public String getTxtAdicional() {
        return txtAdicional;
    }

    public void setTxtAdicional(String txtAdicional) {
        this.txtAdicional = txtAdicional;
    }

    public List<User> getUserListRechazo() {
        return userListRechazo;
    }

    public void setUserListRechazo(List<User> userListRechazo) {
        this.userListRechazo = userListRechazo;
    }

    public List<SolicitudDepartamento> getSolicitudesDepartamentos() {
        return solicitudesDepartamentos;
    }

    public void setSolicitudesDepartamentos(List<SolicitudDepartamento> solicitudesDepartamentos) {
        this.solicitudesDepartamentos = solicitudesDepartamentos;
    }

    public Boolean getDevolucionTramite() {
        return devolucionTramite;
    }

    public void setDevolucionTramite(Boolean devolucionTramite) {
        this.devolucionTramite = devolucionTramite;
    }

    public List<SolicitudDepartamento> getSolicitudesDepartamentosUsuarios() {
        return solicitudesDepartamentosUsuarios;
    }

    public void setSolicitudesDepartamentosUsuarios(List<SolicitudDepartamento> solicitudesDepartamentosUsuarios) {
        this.solicitudesDepartamentosUsuarios = solicitudesDepartamentosUsuarios;
    }

    public SolicitudDepartamento getSolicitudDepartamentoDevolucionFinal() {
        return solicitudDepartamentoDevolucionFinal;
    }

    public void setSolicitudDepartamentoDevolucionFinal(SolicitudDepartamento solicitudDepartamentoDevolucionFinal) {
        this.solicitudDepartamentoDevolucionFinal = solicitudDepartamentoDevolucionFinal;
    }

    public List<User> getUserListDevolucion() {
        return userListDevolucion;
    }

    public void setUserListDevolucion(List<User> userListDevolucion) {
        this.userListDevolucion = userListDevolucion;
    }

    public Boolean getTipoDevolucion() {
        return tipoDevolucion;
    }

    public void setTipoDevolucion(Boolean tipoDevolucion) {
        this.tipoDevolucion = tipoDevolucion;
    }

    public List<User> getUsuariosSeleccionadosRechazo() {
        return usuariosSeleccionadosRechazo;
    }

    public void setUsuariosSeleccionadosRechazo(List<User> usuariosSeleccionadosRechazo) {
        this.usuariosSeleccionadosRechazo = usuariosSeleccionadosRechazo;
    }

    public List<Departamento> getDepartamentosRechazo() {
        return departamentosRechazo;
    }

    public void setDepartamentosRechazo(List<Departamento> departamentosRechazo) {
        this.departamentosRechazo = departamentosRechazo;
    }

    public List<Departamento> getDepartamentosAdm() {
        return departamentosAdm;
    }

    public void setDepartamentosAdm(List<Departamento> departamentosAdm) {
        this.departamentosAdm = departamentosAdm;
    }

    public Boolean getReemplazaEliminaArchivo() {
        return reemplazaEliminaArchivo;
    }

    public void setReemplazaEliminaArchivo(Boolean reemplazaEliminaArchivo) {
        this.reemplazaEliminaArchivo = reemplazaEliminaArchivo;
    }

    public Boolean getVisiblePanelUsuarios() {
        return visiblePanelUsuarios;
    }

    public void setVisiblePanelUsuarios(Boolean visiblePanelUsuarios) {
        this.visiblePanelUsuarios = visiblePanelUsuarios;
    }

    public Boolean getVisiblePanelAdmContrato() {
        return visiblePanelAdmContrato;
    }

    public void setVisiblePanelAdmContrato(Boolean visiblePanelAdmContrato) {
        this.visiblePanelAdmContrato = visiblePanelAdmContrato;
    }

    public Boolean getPuedeSUbir() {
        return puedeSUbir;
    }

    public void setPuedeSUbir(Boolean puedeSUbir) {
        this.puedeSUbir = puedeSUbir;
    }

    public Boolean getNotificar() {
        return notificar;
    }

    public void setNotificar(Boolean notificar) {
        this.notificar = notificar;
    }

    public List<UsuarioResponsable> getUserListSeleccionadosTemp() {
        return userListSeleccionadosTemp;
    }
  
    public void setUserListSeleccionadosTemp(List<UsuarioResponsable> userListSeleccionadosTemp) {
        this.userListSeleccionadosTemp = userListSeleccionadosTemp;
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
    

    /*public StreamedContent fileDownload;

    public StreamedContent setFileDownload(SolicitudDocumentos doc) {
        fileDownload = DefaultStreamedContent.builder()
                    .contentType("application/pdf")
                    .name("downloaded_file.pdf")
                    .stream(() -> this.getClass().getResourceAsStream(doc.getNombreArchivo()))
                    .build();
        return fileDownload;
    }

    public StreamedContent getFileDownload() {
        return this.fileDownload;
    }*/
  

}
