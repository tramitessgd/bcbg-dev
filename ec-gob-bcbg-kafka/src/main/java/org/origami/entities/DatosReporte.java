/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.origami.entities;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author Origami
 */
public class DatosReporte implements Serializable {

    private Long fechadesde;
    private Long fechahasta;
    private String nombreArchivoPDF;
    private Map parametros;

    public Long getFechadesde() {
        return fechadesde;
    }

    public void setFechadesde(Long fechadesde) {
        this.fechadesde = fechadesde;
    }

    public Long getFechahasta() {
        return fechahasta;
    }

    public void setFechahasta(Long fechahasta) {
        this.fechahasta = fechahasta;
    }

    public Map getParametros() {
        return parametros;
    }

    public void setParametros(Map parametros) {
        this.parametros = parametros;
    }

    public String getNombreArchivoPDF() {
        return nombreArchivoPDF;
    }

    public void setNombreArchivoPDF(String nombreArchivoPDF) {
        this.nombreArchivoPDF = nombreArchivoPDF;
    }


    @Override
    public String toString() {
        return "DatosReporte{" +
                ", fechadesde=" + fechadesde +
                ", fechahasta=" + fechahasta +
                ", nombreArchivoPDF='" + nombreArchivoPDF + '\'' +
                ", parametros=" + parametros +
                '}';
    }
}
