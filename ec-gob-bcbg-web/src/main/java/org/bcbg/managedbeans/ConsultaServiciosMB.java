/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.bcbg.managedbeans;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import org.bcbg.bpm.managedbeans.BpmManageBeanBaseRoot;
import org.bcbg.config.RolesEspeciales;
import org.bcbg.config.SisVars;
import org.bcbg.documental.models.Notificacion;
import org.bcbg.entities.Departamento;
import org.bcbg.entities.HistoricoTramites;
import org.bcbg.entities.Observaciones;
import org.bcbg.entities.RequisitosErrores;
import org.bcbg.entities.Rol;
import org.bcbg.entities.ServiciosDepartamento;
import org.bcbg.entities.ServiciosDepartamentoRequisitos;
import org.bcbg.entities.SolicitudDepartamento;
import org.bcbg.entities.SolicitudDocumentos;
import org.bcbg.entities.SolicitudServicios;
import org.bcbg.entities.TareasActivas;
import org.bcbg.entities.TipoTramite;
import org.bcbg.entities.User;
import org.bcbg.lazymodels.LazyModelWS;
import org.bcbg.models.Data;
import org.bcbg.models.UserTask;
import org.bcbg.util.FilesUtil;
import org.bcbg.util.JsfUti;
import org.bcbg.util.Utils;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import org.activiti.engine.history.HistoricTaskInstance;
import org.apache.commons.io.FileUtils;
import org.bcbg.entities.DocumentosXFase;
import org.bcbg.entities.DocumentosXSubFase;
import org.bcbg.entities.RolUsuario;
import org.bcbg.models.DatosReporte;
import org.bcbg.models.EventPrimefaces;
import org.bcbg.session.UserSession;
import org.bcbg.util.Messages;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.event.TabChangeEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.file.UploadedFile;

/**
 *
 * @author OrigamiEC
 */
@Named
@ViewScoped
public class ConsultaServiciosMB extends BpmManageBeanBaseRoot implements Serializable {


    @Inject
    private UserSession us;

    private LazyModelWS<SolicitudServicios> lazyVentanilla, lazySolicitudesProceso, lazyMiVentanilla, lazyVentanillaTodos;
    private LazyModelWS<SolicitudDepartamento> lazyVentanillaUsuario;
    private SolicitudServicios solicitudServicio;
    private SolicitudDepartamento solicitudDepartamento;
    private Integer indexDocumento;
    private SolicitudDocumentos documento, documentoGuardar;
    private List<SolicitudDocumentos> documentos;
    private List<RequisitosErrores> listRequisitosErrores;
    private Notificacion notificacion;
    private List<ServiciosDepartamentoRequisitos> requisitos;

    private List<Departamento> departamentos;
    private List<SolicitudDepartamento> solicitudDepartamentos;
    private Departamento departamento;
    private List<DocumentosXFase> documentosXFase;

    private Boolean renderedView;
    private Boolean servicioActivo, notificacionActiva;
    private List<Data> listData;
    private String ciUser;
    private StreamedContent imageProcessInstance;
    private List<ServiciosDepartamento> serviciosDepartamentos;
    protected List<HistoricTaskInstance> tareas = new ArrayList<>();
    private List<Observaciones> observaciones = new ArrayList<>();
    private List<TipoTramite> tiposTramites = new ArrayList<>();

    private List<EventPrimefaces> events;
    private Date fechaActual;
    private Boolean reemplazaEliminaArchivo = false;
    private List<Rol> rolsUser;
    private SolicitudDocumentos solicitudDocumentoReemplazo;
    private File file;
    private UploadedFile uploadedFile;
    private int activeIndex;

    @PostConstruct
    public void init() {
        try {
            System.out.println("init");
            renderedView = Boolean.FALSE;
            servicioActivo = Boolean.FALSE;
            notificacionActiva = Boolean.FALSE;
            this.fechaActual = new Date();
            initServiciosDepartamentos();
            documentos = new ArrayList<>();
            activeIndex = 1;
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void loadModel() {
        renderedView = Boolean.FALSE;
        solicitudServicio = new SolicitudServicios();
        documentos = new ArrayList<>();
        listRequisitosErrores = new ArrayList<>();
        solicitudDepartamentos = new ArrayList<>();
        serviciosDepartamentos = new ArrayList<>();
        validateLazyVU();
    }

    public void validateLazyVU() {
        //Lo comentado es para que busque solo los asignados a mi departamento
        /*
        if (departamento != null && departamento.getId() != null) {
            //SERVICIOS X PROCESOS DE VENTANILLA UNICA
            initSolicituVU(new SolicitudServicios(new ServiciosDepartamento(new Departamento(departamento.getId()))), Boolean.FALSE);
        } else {
            if (session.getEsVentanilla()) {
                initSolicituVU(new SolicitudServicios(new ServiciosDepartamento(new Departamento( Boolean.TRUE ))), Boolean.FALSE);
            } else {
                lazyVentanilla = null;
                lazySolicitudesProceso = null;
                JsfUti.messageError(null, "Debe seleccionar un departamento", "");
            }
        }
        */
        //Aqui trae de todos los departamentos en caso de tener rol de Ventanilla
        if (session.getEsVentanilla()) {
            initSolicituVU(new SolicitudServicios(new ServiciosDepartamento(new Departamento( Boolean.TRUE ))), Boolean.FALSE);
        } else {
            lazyVentanilla = null;
            lazySolicitudesProceso = null;
            JsfUti.messageError(null, "Debe seleccionar un departamento", "");
        }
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

    public void getTitulosCreditosDeuda() {
        if (ciUser.equals("")) {
            JsfUti.messageError(null, "Agregue la identificación de la persona a consultar los Títulos créditos.", "");
            return;
        }
        listData = new ArrayList<>();
//        listData = appServices.getEmisionesGim(new Data("1102190343", solicitudServicio.getId()));
        JsfUti.executeJS("PF('dlgTituloCredito').show()");
        JsfUti.update("formTituloCredito");
    }

    public void tareaActiva(Integer numTramite) {
        List<TareasActivas> tareas = (List<TareasActivas>) appServices.getTareaActiva(numTramite);
        if (Utils.isNotEmpty(tareas)) {
            setServicioActivo(Boolean.TRUE);
        } else {
            setServicioActivo(Boolean.FALSE);
        }
    }

    private void initServiciosDepartamentos() {
        Rol rol;
        ciUser = "";
        departamentos = new ArrayList<>();
        departamento = new Departamento();
        try {

            if (session.getIsUserAdmin()) {
                departamentos = appServices.getListDepartamentos();
            } else {
                departamento = appServices.buscarDepartamento(new Departamento(session.getDepts().get(0)));
                departamentos.add(departamento);
            }
            System.out.println("departamento: " + departamento.getId());
        } catch (Exception e) {
            e.printStackTrace();
            JsfUti.messageError(null, "Su usuario no tiene asociado un departamento", "");
        }

        loadModel();
        verificaReemplazaEliminaArchivo();
    }

    public String obtenerDepartamentoActual(Long SolicitudServicioId) {
        String departamentoActual = "";
        solicitudDepartamentos = appServices.buscarSolicitudDepartamentos(new SolicitudDepartamento(new SolicitudServicios(SolicitudServicioId)));
        if (solicitudDepartamentos.size() > 1) {
            departamentoActual = solicitudDepartamentos.get(solicitudDepartamentos.size() - 1).getDepartamento().getNombre();
        } else {
            departamentoActual = "";
        }
        System.out.println("departamento actual:" + departamentoActual);
        return departamentoActual;
    }

    public void detalleSolicitudServicio(SolicitudServicios servicio) {
        try {
            solicitudServicio = servicio;
            tareaActiva(servicio.getTramite().getNumTramite().intValue());
            tareas = this.getTaskByProcessInstanceIdMain(servicio.getTramite().getIdProceso());
            observaciones = appServices.getObservaciones(new Observaciones(new HistoricoTramites(servicio.getTramite().getId())));
            SolicitudDocumentos solicitudDocumentos = new SolicitudDocumentos(new SolicitudServicios(solicitudServicio.getId()));
            documentos = new ArrayList<>(appServices.buscarSolicitudDocumentos(solicitudDocumentos));
            //sortDocuments(documentos);
            
            ObtenerDocumentosXFase();

            getListRequisitosErrores(servicio);
            ServiciosDepartamentoRequisitos req = null;
            if (solicitudServicio.getTipoServicio() != null) {
                req = new ServiciosDepartamentoRequisitos(new ServiciosDepartamento(solicitudServicio.getTipoServicio().getId()));
            } else if (solicitudServicio.getTipoTramite() != null && solicitudServicio.getTipoServicio() == null) {
                req = new ServiciosDepartamentoRequisitos(new TipoTramite(solicitudServicio.getTipoTramite().getId()));
            }
            if (req != null) {
                requisitos = appServices.getDeptsItemsRequisito(req);
            }
            SolicitudDepartamento solicitudDepartamento = new SolicitudDepartamento(new SolicitudServicios(servicio.getId()));
            solicitudDepartamentos = appServices.buscarSolicitudDepartamentos(solicitudDepartamento);
            //loadFlujo();
            renderedView = Boolean.TRUE;

            events = new ArrayList<>();

            if (Utils.isNotEmpty(observaciones)) {
                for (Observaciones obs : observaciones) {
                    events.add(new EventPrimefaces(obs.getTarea(), obs.getObservacion(), obs.getUserCre(), Utils.dateFormatPattern("yyyy-MM-dd HH:mm", obs.getFecCre()), "pi pi-user", "#FFFFF", ""));
                }
            }

        } catch (Exception e) {
            System.out.println("exception detalleSolicitudServicio " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void ObtenerDocumentosXFase(){
        Map<String, List<SolicitudDocumentos>> documentosXFaseMap = documentos.stream().collect(Collectors.groupingBy(it -> it.getRequisito().getFase()));

        ArrayList<String> keyList = new ArrayList<>(documentosXFaseMap.keySet());
        ArrayList<List<SolicitudDocumentos>> valueList = new ArrayList<>(documentosXFaseMap.values());            
        documentosXFase = new ArrayList<>();
        for (int i = 0; i < keyList.size(); i++){
            List<DocumentosXSubFase> docsXSubFase = new ArrayList<>();
            //int numVisibles = valueList.get(i).frequency(getDocumento().getEsfinal(), true);
            int numVisibles = (int) valueList.get(i).stream().filter(doc -> doc.getEsfinal()== true).count();
            int numNoVisibles = (int) valueList.get(i).stream().filter(doc -> doc.getEsfinal()== false).count();
            documentosXFase.add(new DocumentosXFase(i+1, keyList.get(i), valueList.get(i), docsXSubFase, false, false, numVisibles, numNoVisibles)); 
        }
        sortDocumentsXFase(documentosXFase);
        
        for (int i = 0; i < keyList.size(); i++){
            
            Map<String, List<SolicitudDocumentos>> documentosXSubFaseMap = documentosXFase.get(i).getDocumentos().stream().collect(Collectors.groupingBy(it -> it.getRequisito().getSubfase()));
            ArrayList<String> keyListSF = new ArrayList<>(documentosXSubFaseMap.keySet());
            ArrayList<List<SolicitudDocumentos>> valueListSF = new ArrayList<>(documentosXSubFaseMap.values());   

            for (int j = 0; j < keyListSF.size(); j++){
                String subF = "";
                Boolean mostrar = false;
                Boolean btndetalle = true;
                Boolean btnVisible = false;
                if(keyListSF.get(j).equals(" ")){
                    mostrar = true;
                    subF = "Documentos";
                }
                else{
                    btndetalle = false;
                    btnVisible = true;
                    subF = keyListSF.get(j);
                }
                
                int numVisibles = (int) valueListSF.get(j).stream().filter(doc -> doc.getEsfinal()== true).count();
                int numNoVisibles = (int) valueListSF.get(j).stream().filter(doc -> doc.getEsfinal()== false).count();
                documentosXFase.get(i).getDocumentosXSubFase().add(new DocumentosXSubFase(j+1, subF, valueListSF.get(j), mostrar, btnVisible, numVisibles, numNoVisibles, btndetalle, false));
                for (int k=0; k < documentosXFase.get(i).getDocumentosXSubFase().get(j).getDocumentos().size(); k++){
                    if(documentosXFase.get(i).getDocumentosXSubFase().get(j).getDocumentos().get(k).getEsfinal())
                        documentosXFase.get(i).getDocumentosXSubFase().get(j).getDocumentos().get(k).setEsvisible(true);
                    else
                        documentosXFase.get(i).getDocumentosXSubFase().get(j).getDocumentos().get(k).setEsvisible(false);
                }
                sortDocuments(documentosXFase.get(i).getDocumentosXSubFase().get(j).getDocumentos());            
            }
        }
    }
    
    public void ObtenerDocumentosXFaseDetalle(int indexFase, int indexSFase, Boolean mostrar, Boolean btndetalle){        
        mostrar = !mostrar;
        int numVisiblesF = 0;
        int numNoVisiblesF = 0;
        for(int i = 0; i < documentosXFase.get(indexFase).getDocumentosXSubFase().size(); i++){
            for (int k=0; k < documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).getDocumentos().size(); k++){
                if(mostrar){
                    documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).getDocumentos().get(k).setEsvisible(true);
                }else{
                    if(documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).getDocumentos().get(k).getEsfinal())
                        documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).getDocumentos().get(k).setEsvisible(true);
                    else
                        documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).getDocumentos().get(k).setEsvisible(false);
                }
            }
            int numVisibles = (int) documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).getDocumentos().stream().filter(doc -> doc.getEsfinal()== true).count();
            int numNoVisibles = (int) documentosXFase.get(indexFase).getDocumentosXSubFase().get(i).getDocumentos().stream().filter(doc -> doc.getEsfinal()== false).count();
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
    
    public void getDownloadFileFase(List<SolicitudDocumentos> docs, String fase, String subfase) {
        List<String> namesS = new ArrayList<>();
        for(int i=0; i < docs.size(); i++){
            try {
                if(docs.get(i).getEsfinal() == true){
                    downloadUsingStream(Utils.getUrlDownloadFile(docs.get(i).getRutaArchivo()), "C:/ZIPS/"+ docs.get(i).getNombreArchivo());
                    namesS.add("C:/ZIPS/"+ docs.get(i).getNombreArchivo());
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        zipFiles(namesS, fase, subfase);
    }
    
    public void zipFiles(List<String> files, String fase, String subfase){
        FileOutputStream fos = null;
        ZipOutputStream zipOut = null;
        FileInputStream fis = null;
        try {
            String url_out = "C:/archivos/tramites/"+ fase + "-" + subfase +".zip";
            fos = new FileOutputStream(url_out);
            zipOut = new ZipOutputStream(new BufferedOutputStream(fos));
            int index=1;
            for(String filePath:files){
                File input = new File(filePath);
                fis = new FileInputStream(input);
                ZipEntry ze = new ZipEntry(input.getName());
                System.out.println("Zipping the file: "+input.getName());
                zipOut.putNextEntry(ze);
                byte[] tmp = new byte[4*1024];
                int size = 0;
                while((size = fis.read(tmp)) != -1){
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
        } 
        catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally{
            try{
                if(fos != null) fos.close();
            } catch(Exception ex){
            
            }
        }
    }
    
    private static void downloadUsingStream(String urlStr, String file) throws IOException{
        URL url = new URL(urlStr);
        BufferedInputStream bis = new BufferedInputStream(url.openStream());
        FileOutputStream fis = new FileOutputStream(file);
        byte[] buffer = new byte[1024];
        int count=0;
        while((count = bis.read(buffer,0,1024)) != -1)
        {
            fis.write(buffer, 0, count);
        }
        fis.close();
        bis.close();
    }

    public void asignarVisibilidadDocumento(int indexF, int indexSF, int index) {
        String summary = documentosXFase.get(indexF).getDocumentosXSubFase().get(indexSF).getDocumentos().get(index).getEsfinal() ? "Checked" : "Unchecked";
        solicitudDocumentoReemplazo = documentosXFase.get(indexF).getDocumentosXSubFase().get(indexSF).getDocumentos().get(index);
        if(summary.equals("Checked")){
            solicitudDocumentoReemplazo.setEsfinal(true);
        }else{
            solicitudDocumentoReemplazo.setEsfinal(false);
        }
        guardar(solicitudDocumentoReemplazo);
        
        int numVisiblesF = 0;
        int numNoVisiblesF = 0;
        for(int i = 0; i < documentosXFase.get(indexF).getDocumentosXSubFase().size(); i++){
            int numVisibles = (int) documentosXFase.get(indexF).getDocumentosXSubFase().get(i).getDocumentos().stream().filter(doc -> doc.getEsfinal()== true).count();
            int numNoVisibles = (int) documentosXFase.get(indexF).getDocumentosXSubFase().get(i).getDocumentos().stream().filter(doc -> doc.getEsfinal()== false).count();
            numVisiblesF = numVisiblesF + numVisibles;
            numNoVisiblesF = numNoVisiblesF + numNoVisibles;
            documentosXFase.get(indexF).getDocumentosXSubFase().get(i).setNumVisibles(numVisibles);
            documentosXFase.get(indexF).getDocumentosXSubFase().get(i).setNumNoVisibles(numNoVisibles);
        }
        documentosXFase.get(indexF).setNumVisibles(numVisiblesF);
    }
    
    public void loadFlujo() {
        InputStream diagram = engine.getProcessInstanceDiagram(solicitudServicio.getTramite().getIdProceso());
        if (diagram != null) {
            imageProcessInstance = DefaultStreamedContent.builder().stream(() -> diagram).build();
        }
    }

    private void getListRequisitosErrores(SolicitudServicios servicio) {
//        notificacion = appServices.findNotificacionNoRevisadaNoAprobada(new Data(servicio.getId()));
//        if (notificacion != null) {
//            listRequisitosErrores = appServices.findRequisitosByNotificacion(notificacion.getId());
////            System.out.println("tamaño " + listRequisitosErrores.size());
//            notificacionActiva = Boolean.TRUE;
//        } else {
//            notificacionActiva = Boolean.FALSE;
//        }
    }

    public void abrirDlgArchivos(SolicitudDocumentos solicitudDocumentos, int index) {
        if (solicitudDocumentos != null) {
            documento = solicitudDocumentos;
//            System.out.println("documento seleccionado " + documento.getRequisito().getDescripcion() == null ? documento.getRequisito().getNombre() : documento.getRequisito().getDescripcion());
            indexDocumento = index;
        } else {
            documento = new SolicitudDocumentos();
        }
        JsfUti.executeJS("PF('DlgoDocumento').show()");
        JsfUti.update("formDocumento");
    }

    @Override
    public void handleFileUpload(FileUploadEvent event) {
        try {
            File f = FilesUtil.copyFileServer(event.getFile(), SisVars.rutaRepositorioArchivo);
            documentoGuardar = crearSolicitudDocumento(f, event.getFile());
            SolicitudDocumentos reques = (SolicitudDocumentos) service.methodPOST(documentoGuardar, SisVars.ws + "solicitudDocumento/Ventanilla/guardar", SolicitudDocumentos.class);
            if (reques != null) {
                if (indexDocumento != null) {
                    try {
                        if (documento.getId() != null) {
                            documentos.remove(indexDocumento.intValue());
                            documentos.add(reques);
                        } else {
                            documentos.add(reques);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        JsfUti.messageError(null, "Ocurrió un error al subir el archivo", "");
                    }
                }
                JsfUti.messageInfo(null, "Información", "El archivo se subió correctamente.");
            } else {
                JsfUti.messageError(null, "Error al subir el archivo", "");
            }
            JsfUti.executeJS("PF('DlgoDocumento').hide()");
        } catch (IOException e) {
            e.printStackTrace();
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

    public void abrirDlgReemplazo(int indexF, int indexSF, 
            int index) {
        //solicitudDocumentoReemplazo = documentos.get(index);
        //solicitudDocumentoReemplazo = documentosXFase.get(indexF).getDocumentos().get(index);
        solicitudDocumentoReemplazo = documentosXFase.get(indexF).getDocumentosXSubFase().get(indexSF).getDocumentos().get(index);
        JsfUti.executeJS("PF('DlgoReemplazarDocumento').show()");
        JsfUti.update("formReemplazo");
    }

    public void eliminarDocumentoBD(int indexF, int indexSF,
            int index) {
        try {
            SolicitudDocumentos sd = documentosXFase.get(indexF).getDocumentosXSubFase().get(indexSF).getDocumentos().get(index);
            if (sd != null) {
                File f = new File(sd.getRutaArchivo());
                if (f.exists()) {
                    f.delete();
                }
                eliminar(sd);
                documentos = appServices.buscarSolicitudDocumentos(new SolicitudDocumentos(new SolicitudServicios(solicitudServicio.getId())));
                documentosXFase.get(indexF).getDocumentosXSubFase().get(indexSF).getDocumentos().remove(index);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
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
        solicitudDocumentos.setSolicitud(solicitudServicio);
        solicitudDocumentos.setUsuario(session.getName_user());
        solicitudDocumentos.setFechaCreacion(new Date());
        solicitudDocumentos.setNombreArchivo(file.getName());
        solicitudDocumentos.setTipoArchivo(upLoadedFile.getContentType());
        solicitudDocumentos.setRutaArchivo(file.getAbsolutePath());
        solicitudDocumentos.setTieneFirmaElectronica(Boolean.FALSE);
        return solicitudDocumentos;
    }

    public void showReporteTicket(SolicitudServicios solicitud) {
        try {
            String url;             
            ss.borrarDatos();
            if (solicitud != null) {
                url = SisVars.ws + "reportes/inicioTramite/ticket/" + solicitud.getId();
                ss.setNombreDocumento(solicitud.getTramite().getCodigo());
            } else {
                url = SisVars.ws + "reportes/inicioTramite/reimprimirTicket/" + solicitudServicio.getId();
                ss.setNombreDocumento(solicitudServicio.getTramite().getCodigo());
            }            
            ss.setUrlWebService(url);       
            JsfUti.redirectFacesNewTab("/ReporteWS");

        } catch (Exception e) {
            System.out.println(e);
        }
    }

//    public void enviarReimpresionTramite() {
//        try {
//            if (Utils.isNotEmptyString(solicitudServicio.getCorreoNotificacion())) {
//                Correo correo = new Correo();
//                correo.setAsunto("Trámite: " + solicitudServicio.getTipoServicio().getNombre());
//                correo.setDestinatario(solicitudServicio.getCorreoNotificacion());
//                correo.setMensaje(Utils.mailHtmlNotificacion("Trámite N° " + solicitudServicio.getTramite().getCodigo() + "-" + solicitudServicio.getTipoServicio().getNombre(),
//                        "<strong>¡Hola! </strong><br><strong>" + solicitudServicio.getEnteSolicitante().getNombresApellidos() + "</strong>"
//                        + " se le notifica el reingreso de sus documentos del Trámite con número: <strong>" + solicitudServicio.getTramite().getCodigo() + " </strong>",
//                        "<strong>Gracias por la Atención Brindada</strong><br>",
//                        "Este correo fue enviado de forma automática y no requiere respuesta."));
//                appServices.enviarCorreo(correo);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
    public void generarPDF() {
        try {
            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            ss.borrarDatos();
            ss.borrarParametros();

            solicitudServicio.setUsersTasks(new ArrayList<>());
            if (tareas != null && !tareas.isEmpty()) {
                for (Observaciones obs : observaciones) {
                    UserTask ut = new UserTask(obs.getTarea() + ": " + obs.getObservacion(), obs.getUserCre() != null ? (obs.getUserCre() + " " + getNombresUsuario(obs.getUserCre())) : "", obs.getFecCre(), obs.getFecCre());
                    solicitudServicio.getUsersTasks().add(ut);
                }
                /* for (HistoricTaskInstance hti : tareas) {
                    UserTask ut = new UserTask(hti.getName(), hti.getAssignee() != null ? hti.getAssignee() + " " + getNombresUsuario(hti.getAssignee()) : (hti.getId() != null ? (usuariosCandidatos(hti.getId()) != null ? usuariosCandidatos(hti.getId()) : "") : ""),
                            hti.getCreateTime(), hti.getEndTime());
                    solicitudServicio.getUsersTasks().add(ut);
                }*/
            }
            ss.setData(solicitudServicio);
            ss.setUrlWebService(SisVars.ws + "reportes/solicitudServicio/consultaServicios");
            JsfUti.redirectFacesNewTab("/DocumentoWs");
        } catch (Exception e) {
            System.out.println("exception generarPDF " + e.getMessage());
        }
    }
    public void generarTicket(){
        
        if (solicitudServicio != null && solicitudServicio.getId() != null) {
            ss.borrarDatos();
            ss.borrarParametros();
            SolicitudDepartamento solicitud = new SolicitudDepartamento();
            solicitud = appServices.buscarSolicitudDepartamento(solicitudServicio.getId());
            ss.setUrlWebService(SisVars.ws + "documento/solicitud/" + solicitud.getId());
            JsfUti.executeJS("PF('dlgTicked').show()");
            JsfUti.update("frmTicked");
        } else {
            JsfUti.messageError(null, "Error al imprimir, por favor intente nuevamente", "");
        }
            /*ss.setUrlWebService(SisVars.ws + "documento/solicitud/" + solicitudServicio.getId());
            JsfUti.redirectFacesNewTab("/DocumentoWs");*/
    }

    public void onTabChange(TabChangeEvent event) {
        SolicitudServicios solicitud;
        switch (event.getTab().getId()) {
            case "tabVU"://SERVICIOS X PROCESOS DE VENTANILLA UNICA
//                initSolicituVU(new SolicitudServicios(new ServiciosDepartamento(new Departamento(departamento.getId()))), Boolean.FALSE);
                validateLazyVU();
                break;
            case "tabTI":
                initSolicituVU(new SolicitudServicios(new User(session.getUserId())), Boolean.TRUE);
                break;
            case "tabPD"://SERVICIOS POR PROCESOS BPMN
                solicitud = new SolicitudServicios(new TipoTramite(new Departamento(departamento.getId())));
                lazySolicitudesProceso = new LazyModelWS<>(SisVars.ws + "solicitudServicios/mapper" + Utils.armarUrlCamposObj(solicitud, SolicitudServicios.class, null)
                        + "&sort=id,DESC", SolicitudServicios[].class, session.getToken());
                tiposTramites = new ArrayList<>();
                List<TipoTramite> tempTipo = appServices.getTipoTramites(new TipoTramite(new Departamento(departamento.getId())));
                if (Utils.isNotEmpty(tempTipo)) {
                    tiposTramites.addAll(tempTipo);
                }
                break;
            case "tabVentanillaUsuario":
//                lazyVentanillaTodos = new LazyModelWS<>(SisVars.ws + "solicitudServicios/mapper?sort=id,DESC", SolicitudServicios[].class, session.getToken());
//                solicitud = new SolicitudServicios(new SolicitudDepartamento());
                solicitudDepartamento = new SolicitudDepartamento(new Departamento(departamento.getId()), Boolean.TRUE);
                lazyVentanillaUsuario = new LazyModelWS<>(SisVars.ws + "solicitudDepartamentos/findAllPage" + Utils.armarUrlCamposObj(solicitudDepartamento, SolicitudDepartamento.class, null)
                        + "&sort=id,DESC&departamento.id=" + departamento.getId() + "&devolucion=true", SolicitudDepartamento[].class, session.getToken());
                tiposTramites = new ArrayList<>();
                List<ServiciosDepartamento> temp = appServices.getListItems(new ServiciosDepartamento(null, null));
                if (Utils.isNotEmpty(temp)) {
                    serviciosDepartamentos.addAll(temp);
                }
                break;
        }
    }

    private void initSolicituVU(SolicitudServicios solicitud, Boolean misTramitesIniciados) {

        List<ServiciosDepartamento> temp = appServices.getListItems(new ServiciosDepartamento(new Departamento(departamento.getId())));
        if (Utils.isNotEmpty(temp)) {
            serviciosDepartamentos.addAll(temp);
        }
        if (misTramitesIniciados) {
            lazyMiVentanilla = new LazyModelWS<>(SisVars.ws + "solicitudServicios/mapper" + Utils.armarUrlCamposObj(solicitud, SolicitudServicios.class, null)
                    + "&sort=id,DESC&usuarioCreacion=" + session.getUserId(), SolicitudServicios[].class, session.getToken());
        } else {
            lazyVentanilla = new LazyModelWS<>(SisVars.ws + "solicitudServicios/mapper" + Utils.armarUrlCamposObj(solicitud, SolicitudServicios.class, null)
                    + "&sort=id,DESC", SolicitudServicios[].class, session.getToken());
        }
    }
    
    public static void sortDocuments(List<SolicitudDocumentos> list) {
        list.sort((o1, o2)-> o1.getFechaCreacion().compareTo(o2.getFechaCreacion()));
    }
    
    public static void sortDocumentsXFase(List<DocumentosXFase> list) {
        list.sort((o1, o2)-> o1.getFase().compareTo(o2.getFase()));
    }

//<editor-fold defaultstate="collapsed" desc="Getters and Setters">
    public LazyModelWS<SolicitudServicios> getLazyVentanillaTodos() {
        return lazyVentanillaTodos;
    }

    public void setLazyVentanillaTodos(LazyModelWS<SolicitudServicios> lazyVentanillaTodos) {
        this.lazyVentanillaTodos = lazyVentanillaTodos;
    }

    public LazyModelWS<SolicitudServicios> getLazyMiVentanilla() {
        return lazyMiVentanilla;
    }

    public void setLazyMiVentanilla(LazyModelWS<SolicitudServicios> lazyMiVentanilla) {
        this.lazyMiVentanilla = lazyMiVentanilla;
    }

    public List<TipoTramite> getTiposTramites() {
        return tiposTramites;
    }

    public void setTiposTramites(List<TipoTramite> tiposTramites) {
        this.tiposTramites = tiposTramites;
    }

    public List<Observaciones> getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(List<Observaciones> observaciones) {
        this.observaciones = observaciones;
    }

    public List<HistoricTaskInstance> getTareas() {
        return tareas;
    }

    public void setTareas(List<HistoricTaskInstance> tareas) {
        this.tareas = tareas;
    }

    public List<ServiciosDepartamento> getServiciosDepartamentos() {
        return serviciosDepartamentos;
    }

    public void setServiciosDepartamentos(List<ServiciosDepartamento> serviciosDepartamentos) {
        this.serviciosDepartamentos = serviciosDepartamentos;
    }

    public StreamedContent getImageProcessInstance() {
        return imageProcessInstance;
    }

    public void setImageProcessInstance(StreamedContent imageProcessInstance) {
        this.imageProcessInstance = imageProcessInstance;
    }

    public LazyModelWS<SolicitudServicios> getLazyVentanilla() {
        return lazyVentanilla;
    }

    public void setLazyVentanilla(LazyModelWS<SolicitudServicios> lazyVentanilla) {
        this.lazyVentanilla = lazyVentanilla;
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

    public Boolean getRenderedView() {
        return renderedView;
    }

    public void setRenderedView(Boolean renderedView) {
        this.renderedView = renderedView;
    }

    public SolicitudServicios getSolicitudServicio() {
        return solicitudServicio;
    }

    public void setSolicitudServicio(SolicitudServicios solicitudServicio) {
        this.solicitudServicio = solicitudServicio;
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
    
    public List<SolicitudDepartamento> getSolicitudDepartamentos() {
        return solicitudDepartamentos;
    }

    public void setSolicitudDepartamentos(List<SolicitudDepartamento> solicitudDepartamentos) {
        this.solicitudDepartamentos = solicitudDepartamentos;
    }

    public Boolean getServicioActivo() {
        return servicioActivo;
    }

    public void setServicioActivo(Boolean servicioActivo) {
        this.servicioActivo = servicioActivo;
    }

    public LazyModelWS<SolicitudServicios> getLazySolicitudesProceso() {
        return lazySolicitudesProceso;
    }

    public void setLazySolicitudesProceso(LazyModelWS<SolicitudServicios> lazySolicitudesProceso) {
        this.lazySolicitudesProceso = lazySolicitudesProceso;
    }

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

    public List<RequisitosErrores> getListRequisitosErrores() {
        return listRequisitosErrores;
    }

    public void setListRequisitosErrores(List<RequisitosErrores> listRequisitosErrores) {
        this.listRequisitosErrores = listRequisitosErrores;
    }

    public Boolean getNotificacionActiva() {
        return notificacionActiva;
    }

    public void setNotificacionActiva(Boolean notificacionActiva) {
        this.notificacionActiva = notificacionActiva;
    }

    public List<Data> getListData() {
        return listData;
    }

    public void setListData(List<Data> listData) {
        this.listData = listData;
    }

    public String getCiUser() {
        return ciUser;
    }

    public void setCiUser(String ciUser) {
        this.ciUser = ciUser;
    }

    public List<EventPrimefaces> getEvents() {
        return events;
    }

    public void setEvents(List<EventPrimefaces> events) {
        this.events = events;
    }

    public Date getFechaActual() {
        return fechaActual;
    }

    public void setFechaActual(Date fechaActual) {
        this.fechaActual = fechaActual;
    }

    public Boolean getReemplazaEliminaArchivo() {
        return reemplazaEliminaArchivo;
    }

    public void setReemplazaEliminaArchivo(Boolean reemplazaEliminaArchivo) {
        this.reemplazaEliminaArchivo = reemplazaEliminaArchivo;
    }

    public LazyModelWS<SolicitudDepartamento> getLazyVentanillaUsuario() {
        return lazyVentanillaUsuario;
    }

    public void setLazyVentanillaUsuario(LazyModelWS<SolicitudDepartamento> lazyVentanillaUsuario) {
        this.lazyVentanillaUsuario = lazyVentanillaUsuario;
    }
        /**
     * @return the activeIndex
     */
    public int getActiveIndex() {
        return activeIndex;
    }

    /**
     * @param activeIndex the activeIndex to set
     */
    public void setActiveIndex(int activeIndex) {
        this.activeIndex = activeIndex;
    }
//</editor-fold>
}
