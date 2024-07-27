
package org.bcbg.documental.models;

import org.bcbg.entities.Departamento;


public class TipoProceso {

    private static long serialVersionUID = 1L;

    private Long id;
    private String descripcion;
    private Integer dias;
    private Integer horas;
    private Integer estado;
    private Long departamentoId;
    private String respuesta;
    private Departamento departamento;

    public TipoProceso() {
    }
    
    public Long getId() {
        return id;
    }

    public static long getSerialVersionUID() {
        return serialVersionUID;
    }

    public static void setSerialVersionUID(long serialVersionUID) {
        TipoProceso.serialVersionUID = serialVersionUID;
    }

    public Departamento getDepartamento() {
        return departamento;
    }

    public void setDepartamento(Departamento departamento) {
        this.departamento = departamento;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getDias() {
        return dias;
    }

    public void setDias(Integer dias) {
        this.dias = dias;
    }

    public Integer getHoras() {
        return horas;
    }

    public void setHoras(Integer horas) {
        this.horas = horas;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }

    public Long getDepartamentoId() {
        return departamentoId;
    }

    public void setDepartamentoId(Long departamentoId) {
        this.departamentoId = departamentoId;
    }

    public String getRespuesta() {
        return respuesta;
    }

    public void setRespuesta(String respuesta) {
        this.respuesta = respuesta;
    }

    @Override
    public String toString() {
        return "TipoProceso{" + "id=" + id 
                + ", descripcion=" + descripcion 
                + ", dias=" + dias 
                + ", horas=" + horas 
                + ", estado=" + estado 
                + ", departamentoId=" + departamentoId 
                + ", respuesta=" + respuesta + '}';
    }   
    
}
