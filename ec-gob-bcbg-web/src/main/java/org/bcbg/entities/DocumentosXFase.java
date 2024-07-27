/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.bcbg.entities;

import java.io.Serializable;
import java.util.List;

/**
 *
 * @author Administrador
 */
public class DocumentosXFase implements Serializable {
    private int id;
    private String fase;
    private List<SolicitudDocumentos> documentos;
    private List<DocumentosXSubFase> documentosXSubFase;
    private Boolean showtable;
    private Boolean mostrarDetalle;
    private int numVisibles;
    private int numNoVisibles;

    public DocumentosXFase(int id, String fase, List<SolicitudDocumentos> documentos, List<DocumentosXSubFase> documentosXSubFase, Boolean showtable, Boolean mostrarDetalle, int numVisibles, int numNoVisibles) {
        this.id = id;
        this.fase = fase;
        this.documentos = documentos;
        this.documentosXSubFase = documentosXSubFase;
        this.showtable = showtable;
        this.mostrarDetalle = mostrarDetalle;
        this.numVisibles = numVisibles;
        this.numNoVisibles = numNoVisibles;
    }
    
    public void enabletable() {
            this.showtable = !this.showtable;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    
    public String getFase() {
        return fase;
    }

    public void setFase(String fase) {
        this.fase = fase;
    }

    public List<SolicitudDocumentos> getDocumentos() {
        return documentos;
    }

    public void setDocumentos(List<SolicitudDocumentos> documentos) {
        this.documentos = documentos;
    }

    public List<DocumentosXSubFase> getDocumentosXSubFase() {
        return documentosXSubFase;
    }

    public void setDocumentosXSubFase(List<DocumentosXSubFase> documentosXSubFase) {
        this.documentosXSubFase = documentosXSubFase;
    }
    
    public Boolean getShowtable() {
        return showtable;
    }

    public void setShowtable(Boolean showtable) {
        this.showtable = showtable;
    }

    public Boolean getMostrarDetalle() {
        return mostrarDetalle;
    }

    public void setMostrarDetalle(Boolean mostrarDetalle) {
        this.mostrarDetalle = mostrarDetalle;
    }

    public int getNumVisibles() {
        return numVisibles;
    }

    public void setNumVisibles(int numVisibles) {
        this.numVisibles = numVisibles;
    }

    public int getNumNoVisibles() {
        return numNoVisibles;
    }

    public void setNumNoVisibles(int numNoVisibles) {
        this.numNoVisibles = numNoVisibles;
    }
    
}
