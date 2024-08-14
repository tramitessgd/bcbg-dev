package org.bcbg.mail.model;

import org.bcbg.mail.entity.Usuario;

import java.io.File;
import java.util.List;

public class CorreoDTO {
    private String numeroTramite;
    private String destinatario;
    private String asunto;
    private String mensaje;
    private Usuario remitente;
    private Usuario destino;
    private List<CorreoArchivoDTO> archivos;
    private List<CorreoAdjuntoDTO> adjuntos;

    public CorreoDTO() {
    }

    public CorreoDTO(String destinatario, String asunto, String mensaje, List<CorreoArchivoDTO> archivos) {
        this.destinatario = destinatario;
        this.asunto = asunto;
        this.mensaje = mensaje;
        this.archivos = archivos;
    }
    
     public CorreoDTO(String destinatario, String asunto, String mensaje, List<CorreoArchivoDTO> archivos,List<CorreoAdjuntoDTO> adjuntos) {
        this.destinatario = destinatario;
        this.asunto = asunto;
        this.mensaje = mensaje;
        this.archivos = archivos;
        this.adjuntos = adjuntos;
    }

    public String getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(String destinatario) {
        this.destinatario = destinatario;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public List<CorreoArchivoDTO> getArchivos() {
        return archivos;
    }

    public void setArchivos(List<CorreoArchivoDTO> archivos) {
        this.archivos = archivos;
    }

    public List<CorreoAdjuntoDTO> getAdjuntos() {
        return adjuntos;
    }

    public void setAdjuntos(List<CorreoAdjuntoDTO> adjuntos) {
        this.adjuntos = adjuntos;
    }

    public String getNumeroTramite() {
        return numeroTramite;
    }

    public void setNumeroTramite(String numeroTramite) {
        this.numeroTramite = numeroTramite;
    }

    public Usuario getRemitente() {
        return remitente;
    }

    public void setRemitente(Usuario remitente) {
        this.remitente = remitente;
    }

    public Usuario getDestino() {
        return destino;
    }

    public void setDestino(Usuario destino) {
        this.destino = destino;
    }
}
