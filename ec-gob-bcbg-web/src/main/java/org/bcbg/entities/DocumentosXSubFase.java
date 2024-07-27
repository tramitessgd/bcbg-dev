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
public class DocumentosXSubFase implements Serializable {
    private int id;
    private String subfase;
    private List<SolicitudDocumentos> documentos;
    private Boolean showtable;
    private Boolean btndetalle;
    private Boolean btndetalle2;
    private Boolean btnvisible;
    private int numVisibles;
    private int numNoVisibles;

    public DocumentosXSubFase(int id, String subfase, List<SolicitudDocumentos> documentos, Boolean showtable, Boolean btnvisible, int numVisibles, int numNoVisibles, Boolean btndetalle, Boolean btndetalle2) {
        this.id = id;
        this.subfase = subfase;
        this.documentos = documentos;
        this.showtable = showtable;
        this.btndetalle = btndetalle;
        this.btndetalle2 = btndetalle2;
        this.btnvisible = btnvisible;
        this.numVisibles = numVisibles;
        this.numNoVisibles = numNoVisibles;
    }

    public void enabletable() {
            this.showtable = !this.showtable;
            this.btndetalle = this.showtable;
            if(!this.showtable){
                this.btndetalle = false;
                this.btndetalle2 = false;
            }else if(this.btndetalle)
                this.btndetalle2 = !this.btndetalle;
    }
        
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getSubfase() {
        return subfase;
    }

    public void setSubfase(String subfase) {
        this.subfase = subfase;
    }

    public List<SolicitudDocumentos> getDocumentos() {
        return documentos;
    }

    public void setDocumentos(List<SolicitudDocumentos> documentos) {
        this.documentos = documentos;
    }

    public Boolean getShowtable() {
        return showtable;
    }

    public void setShowtable(Boolean showtable) {
        this.showtable = showtable;
    }

    public Boolean getBtndetalle() {
        return btndetalle;
    }

    public void setBtndetalle(Boolean btndetalle) {
        this.btndetalle = btndetalle;
    }

    public Boolean getBtndetalle2() {
        return btndetalle2;
    }

    public void setBtndetalle2(Boolean btndetalle2) {
        this.btndetalle2 = btndetalle2;
    }

    public Boolean getBtnvisible() {
        return btnvisible;
    }

    public void setBtnvisible(Boolean btnvisible) {
        this.btnvisible = btnvisible;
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
