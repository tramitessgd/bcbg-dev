
package org.bcbg.ws.entities.origami;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

/**
 *
 * @author jorge.celi
 */
@Entity
@Table(schema = "dbo", name = "tramite_despacho_detalle")
public class TramitesDespachoDetalle implements Serializable{
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Long id;
    @Column(name = "codigo")
    private String codigo;
    @Column(name = "descripcion")
    private String descripcion;
    @Column(name = "dias")
    private int dias;
    @Column(name = "nombre")
    private String nombre;
    @Column(name = "ASSIGNEE_")
    private String asignado;
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "START_TIME_")
    private Date fechaIngreso;
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "END_TIME_")
    private Date fechaEntrega;
    @Column(name = "terminado")
    private String terminado;
    @Column(name = "duracion")
    private int  duracion = 0;
    @Column(name = "departamento_id")
    private int departamento_id;
    
    //PARA OBTENER EL VALOR DE LOS TERMINADOS O PENDIENTES
    @Transient
    private Long value;
    @Transient
    private Long pendientes;
    @Transient
    private Long terminados;
    
    public TramitesDespachoDetalle(){}
    
    public TramitesDespachoDetalle( Long value) {
        this.value = value;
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
     * @return the codigo
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * @param codigo the codigo to set
     */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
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
    public int getDias() {
        return dias;
    }

    /**
     * @param dias the dias to set
     */
    public void setDias(int dias) {
        this.dias = dias;
    }

    /**
     * @return the nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * @param nombre the nombre to set
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * @return the asignado
     */
    public String getAsignado() {
        return asignado;
    }

    /**
     * @param asignado the asignado to set
     */
    public void setAsignado(String asignado) {
        this.asignado = asignado;
    }

    /**
     * @return the fechaIngreso
     */
    public Date getFechaIngreso() {
        return fechaIngreso;
    }

    /**
     * @param fechaIngreso the fechaIngreso to set
     */
    public void setFechaIngreso(Date fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    /**
     * @return the fechaEntrega
     */
    public Date getFechaEntrega() {
        return fechaEntrega;
    }

    /**
     * @param fechaEntrega the fechaEntrega to set
     */
    public void setFechaEntrega(Date fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    /**
     * @return the terminado
     */
    public String getTerminado() {
        return terminado;
    }

    /**
     * @param terminado the terminado to set
     */
    public void setTerminado(String terminado) {
        this.terminado = terminado;
    }

    /**
     * @return the duracion
     */
    public int getDuracion() {
        return duracion;
    }

    /**
     * @param duracion the duracion to set
     */
    public void setDuracion(int duracion) {
        this.duracion = duracion;
    }

    /**
     * @return the value
     */
    public Long getValue() {
        return value;
    }

    /**
     * @param value the value to set
     */
    public void setValue(Long value) {
        this.value = value;
    }

    /**
     * @return the pendientes
     */
    public Long getPendientes() {
        return pendientes;
    }

    /**
     * @param pendientes the pendientes to set
     */
    public void setPendientes(Long pendientes) {
        this.pendientes = pendientes;
    }

    /**
     * @return the terminados
     */
    public Long getTerminados() {
        return terminados;
    }

    /**
     * @param terminados the terminados to set
     */
    public void setTerminados(Long terminados) {
        this.terminados = terminados;
    }

    /**
     * @return the departamento_id
     */
    public int getDepartamento_id() {
        return departamento_id;
    }

    /**
     * @param departamento_id the departamento_id to set
     */
    public void setDepartamento_id(int departamento_id) {
        this.departamento_id = departamento_id;
    }
    
    
}
