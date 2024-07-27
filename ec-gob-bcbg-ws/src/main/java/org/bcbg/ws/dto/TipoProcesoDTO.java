
package org.bcbg.ws.dto;

import java.io.Serializable;

public class TipoProcesoDTO implements Serializable{

    private static long serialVersionUID = 1L;

    private Long id;
    private String descripcion;
    private Integer dias;
    private Integer horas;
    private Integer estado;
     private DepartamentoDTO departamento;
    private String respuesta;

    public TipoProcesoDTO() {
    }    


    /**
     * @return the id
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id the id to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return the descripcion
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * @param descripcion the descripcion to set
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * @return the dias
     */
    public Integer getDias() {
        return dias;
    }

    /**
     * @param dias the dias to set
     */
    public void setDias(Integer dias) {
        this.dias = dias;
    }

    /**
     * @return the horas
     */
    public Integer getHoras() {
        return horas;
    }

    /**
     * @param horas the horas to set
     */
    public void setHoras(Integer horas) {
        this.horas = horas;
    }

    /**
     * @return the estado
     */
    public Integer getEstado() {
        return estado;
    }

    /**
     * @param estado the estado to set
     */
    public void setEstado(Integer estado) {
        this.estado = estado;
    }
   /**
     * @return the respuesta
     */
    public String getRespuesta() {
        return respuesta;
    }

    /**
     * @param respuesta the respuesta to set
     */
    public void setRespuesta(String respuesta) {
        this.respuesta = respuesta;
    }
    
    public DepartamentoDTO getDepartamento() {
        return departamento;
    }

    public void setDepartamento(DepartamentoDTO departamento) {
        this.departamento = departamento;
    }

    @Override
    public String toString() {
        return "TipoProcesoDTO{" + "id=" + id + 
                ", descripcion=" + descripcion + 
                ", dias=" + dias + 
                ", horas=" + horas + 
                ", estado=" + estado + 
                ", respuesta=" + respuesta + '}';
    }
    
    
    
}
