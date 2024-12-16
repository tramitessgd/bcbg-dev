package org.bcbg.ws.service;

import org.bcbg.ws.entities.origami.SolicitudDepartamento;
import org.bcbg.ws.config.ApplicationProperties;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.bcbg.ws.dto.DataTramite;
import org.bcbg.ws.entities.origami.SolicitudServicios;
import org.bcbg.ws.entities.security.Usuario;
import org.bcbg.ws.util.BcbgUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ResourceUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Service
public class DocumentoService {

    @Autowired
    private ApplicationProperties properties;
    @Autowired
    private UsuarioService usuarioService;

    public byte[] generatedReportTramite(SolicitudDepartamento solicitudDepartamento) {
        try {
            System.out.println("generatedReportTramite: " + solicitudDepartamento.getId());
            SolicitudServicios solicitudServicios = solicitudDepartamento.getSolicitud();
            String cargo = solicitudServicios.getEnteSolicitante().getCargoInstitucional()!=null?"-"+solicitudServicios.getEnteSolicitante().getCargoInstitucional():"";
            Usuario usuario = usuarioService.findOne(new Usuario(solicitudServicios.getUsuarioCreacion(), null, null, null));
            DataTramite tramite = new DataTramite(solicitudDepartamento.getDepartamento().getNombre(),
                    //solicitudServicios.getTramite().getNumTramite(),
                    solicitudServicios.getTramite().getCodigo(), 
                    solicitudServicios.getRepresentante() + cargo, 
                    solicitudServicios.getFechaCreacion(),
                    //solicitudServicios.getTipoServicio() != null ? solicitudServicios.getTipoServicio().getNombre() : solicitudServicios.getTipoTramite().getDescripcion(),
                    solicitudServicios.getTipoServicio() != null ? solicitudServicios.getTipoServicio().getNombre() : "",
                    usuario.getRecursoHumano().getPersona().getDetalleNombre()
                    /*solicitudServicios.getCampoReferencia()*/);
            tramite.setObservacion(solicitudServicios.getDescripcionInconveniente() != null ? solicitudServicios.getDescripcionInconveniente() : "");
            tramite.setAsunto(solicitudServicios.getAsunto() != null ? solicitudServicios.getAsunto() : "");
            System.out.println("generatedReportTramite: " + tramite.toString());
            System.out.println("generatedReportTramite: " + properties.getUrlZull() + "reportes/inicioTramite/ticket/" + solicitudServicios.getId());
            Map par = new HashMap();
            par.putAll(getUrlsImagenes());
            par.put("qrCode", properties.getUrlZull() + "reportes/inicioTramite/ticket/" + solicitudServicios.getId());
            return this.generarPDF(armarRutaJasper("TicketTramite"), tramite, par);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public byte[] generarPDF(String resourceLocation, Object dataSource, Map parameters) throws FileNotFoundException, JRException {
        System.out.println("generarPDF: " + resourceLocation);
        File file = ResourceUtils.getFile(resourceLocation);
        JRBeanCollectionDataSource jrBeanCollectionDataSource = new JRBeanCollectionDataSource(Arrays.asList(dataSource));
        System.out.println("generarPDF: " + parameters.toString());
        System.out.println("generarPDF: " + Arrays.asList(dataSource).toString());
        JasperPrint jasperPrint = JasperFillManager.fillReport(file.getAbsolutePath(), parameters, jrBeanCollectionDataSource);
        System.out.println("generarPDF: " + jasperPrint.toString());
        return JasperExportManager.exportReportToPdf(jasperPrint);
    }

    public String armarRutaJasper(String nombre) {
        String os = System.getProperty("os.name");
        if (!properties.getActiveProfile().contains("prod")) {
            System.out.println("classpath:reportes/" + nombre + ".jasper");
            return "classpath:reportes/" + nombre + ".jasper";
        } else {
            System.out.println("C:\\origamibcbg\\services\\origami-ws-bcbg\\reportes\\" + nombre + ".jasper");
            return "C:\\origamibcbg\\services\\origami-ws-bcbg\\reportes\\" + nombre + ".jasper";
            
        }

    }


    public  Map getUrlsImagenes() {
        String os = System.getProperty("os.name");
        Map map = new HashMap();
        if (!properties.getActiveProfile().contains("prod")) {
            map.put("HEADER_URL", "classpath:imagenes/cabecera.png");
            map.put("WATERMARK_URL", "classpath:imagenes/marca_agua.png");
            map.put("FOOTER_URL", "classpath:imagenes/pie_pagina.png");
        } else {
            map.put("HEADER_URL", "C:\\origamibcbg\\services\\origami-ws-bcbg\\imagenes\\cabecera.png");
            map.put("WATERMARK_URL", "C:\\origamibcbg\\services\\origami-ws-bcbg\\imagenes\\marca_agua.png");
            map.put("FOOTER_URL", "C:\\origamibcbg\\services\\origami-ws-bcbg\\imagenes\\pie_pagina.png");
        }
        return map;
    }
}
