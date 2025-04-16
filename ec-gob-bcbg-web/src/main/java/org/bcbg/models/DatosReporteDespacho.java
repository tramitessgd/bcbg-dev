
package org.bcbg.models;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import org.bcbg.reports.ReportField;
import org.bcbg.reports.ReportFieldDet;
/**
 *
 * @author jorge.celi
 */
public class DatosReporteDespacho {

    private String departamento;
    private Long fechadesde;
    private Long fechahasta;
    private Map parametros;
    private String nombreArchivo;
    private List<ReportFieldDet> campos;
    
    
    public DatosReporteDespacho() {
    }

    /**
     * @return the departamento
     */
    public String getDepartamento() {
        return departamento;
    }

    /**
     * @param departamento the departamento to set
     */
    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    /**
     * @return the fechadesde
     */
    public Long getFechadesde() {
        return fechadesde;
    }

    /**
     * @param fechadesde the fechadesde to set
     */
    public void setFechadesde(Long fechadesde) {
        this.fechadesde = fechadesde;
    }

    /**
     * @return the fechahasta
     */
    public Long getFechahasta() {
        return fechahasta;
    }

    /**
     * @param fechahasta the fechahasta to set
     */
    public void setFechahasta(Long fechahasta) {
        this.fechahasta = fechahasta;
    }

    /**
     * @return the parametros
     */
    public Map getParametros() {
        return parametros;
    }

    /**
     * @param parametros the parametros to set
     */
    public void setParametros(Map parametros) {
        this.parametros = parametros;
    }

    /**
     * @return the campos
     */
    public List<ReportFieldDet> getCampos() {
        return campos;
    }

    /**
     * @param campos the campos to set
     */
    public void setCampos(List<ReportFieldDet> campos) {
        this.campos = campos;
    }

    /**
     * @return the nombreArchivo
     */
    public String getNombreArchivo() {
        return nombreArchivo;
    }

    /**
     * @param nombreArchivo the nombreArchivoPDF to set
     */
    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }
    
}
