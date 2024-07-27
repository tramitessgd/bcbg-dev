package org.bcbg.zull.entity;

import javax.persistence.*;

@Entity
@Table(name = "equipo_autorizado", schema = "dbo")
public class EquipoAutorizado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String nombreEquipo;
    private String ip;
    private String mac;
    private String os;
    private Boolean rango;
    private Boolean excluir;

    public EquipoAutorizado() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombreEquipo() {
        return nombreEquipo;
    }

    public void setNombreEquipo(String nombreEquipo) {
        this.nombreEquipo = nombreEquipo;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public Boolean getRango() {
        return rango;
    }

    public void setRango(Boolean rango) {
        this.rango = rango;
    }

    public Boolean getExcluir() {
        return excluir;
    }

    public void setExcluir(Boolean excluir) {
        this.excluir = excluir;
    }

    public String getOs() {
        return os;
    }

    public void setOs(String os) {
        this.os = os;
    }
    
    
    
}
