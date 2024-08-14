package org.bcbg.mail.entity;

import java.io.File;
import org.bson.codecs.pojo.annotations.BsonId;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;

@Document("correo")
public class Correo {

    @BsonId
    private String id;
    private String destinatario;
    private String numeroTramite;
    private String asunto;
    private String mensaje;
    private Boolean enviado;
    private Date fechaEnvio;
    private Usuario remitente;
    private Usuario destino;

    private List<CorreoArchivo> archivos;
    private List<File> adjuntos;

    public Correo() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public Boolean getEnviado() {
        return enviado;
    }

    public void setEnviado(Boolean enviado) {
        this.enviado = enviado;
    }

    public Date getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(Date fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public List<CorreoArchivo> getArchivos() {
        return archivos;
    }

    public void setArchivos(List<CorreoArchivo> archivos) {
        this.archivos = archivos;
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

    /**
     * @return the adjuntos
     */
    public List<File> getAdjuntos() {
        return adjuntos;
    }

    /**
     * @param adjuntos the adjuntos to set
     */
    public void setAdjuntos(List<File> adjuntos) {
        this.adjuntos = adjuntos;
    }

    @Override
    public String toString() {
        return "Correo{"
                + "id=" + id
                + ", destinatario='" + destinatario + '\''
                + ", asunto='" + asunto + '\''
                + ", mensaje='" + mensaje + '\''
                + ", enviado=" + enviado
                + '}';
    }

}
