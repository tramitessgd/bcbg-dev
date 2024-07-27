package org.origami.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;

@Document(collection = "logInicioSesion")
public class LogsInicioSesion implements Serializable {
    @Id
    public String _id;
    private String ipUserSession;
    private String macClient;
    private String osClient;
    private String fechaDoLogin;
    private String fechaDoLogout;
    private String userSessionName;
    private String nombres;
    private Long userSessionId;
    private String evento;
    private String app;

    public LogsInicioSesion() {
    }

    public LogsInicioSesion(String _id) {
        this._id = _id;
    }

    /**
     * @return String return the app
     */
    public String getApp() {
        return app;
    }

    /**
     * @param app the app to set
     */
    public void setApp(String app) {
        this.app = app;
    }

    /**
     * @return Long return the _id
     */
    public String get_id() {
        return _id;
    }

    /**
     * @param _id the id to set
     */


    public void set_id(String _id) {
        this._id = _id;
    }

    /**
     * @return String return the ipUserSession
     */
    public String getIpUserSession() {
        return ipUserSession;
    }

    /**
     * @param ipUserSession the ipUserSession to set
     */
    public void setIpUserSession(String ipUserSession) {
        this.ipUserSession = ipUserSession;
    }

    /**
     * @return String return the macClient
     */
    public String getMacClient() {
        return macClient;
    }

    /**
     * @param macClient the macClient to set
     */
    public void setMacClient(String macClient) {
        this.macClient = macClient;
    }

    /**
     * @return String return the fechaDoLogin
     */
    public String getFechaDoLogin() {
        return fechaDoLogin;
    }

    /**
     * @param fechaDoLogin the fechaDoLogin to set
     */
    public void setFechaDoLogin(String fechaDoLogin) {
        this.fechaDoLogin = fechaDoLogin;
    }

    /**
     * @return String return the fechaDoLogout
     */
    public String getFechaDoLogout() {
        return fechaDoLogout;
    }

    /**
     * @param fechaDoLogout the fechaDoLogout to set
     */
    public void setFechaDoLogout(String fechaDoLogout) {
        this.fechaDoLogout = fechaDoLogout;
    }

    /**
     * @return String return the userSessionName
     */
    public String getUserSessionName() {
        return userSessionName;
    }

    /**
     * @param userSessionName the userSessionName to set
     */
    public void setUserSessionName(String userSessionName) {
        this.userSessionName = userSessionName;
    }

    /**
     * @return Long return the userSessionId
     */
    public Long getUserSessionId() {
        return userSessionId;
    }

    /**
     * @param userSessionId the userSessionId to set
     */
    public void setUserSessionId(Long userSessionId) {
        this.userSessionId = userSessionId;
    }

    /**
     * @return String return the evento
     */
    public String getEvento() {
        return evento;
    }

    /**
     * @param evento the evento to set
     */
    public void setEvento(String evento) {
        this.evento = evento;
    }

    /**
     * @return String return the nombres
     */
    public String getNombres() {
        return nombres;
    }

    /**
     * @param nombres the nombres to set
     */
    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getOsClient() {
        return osClient;
    }

    public void setOsClient(String osClient) {
        this.osClient = osClient;
    }

    @Override
    public String toString() {
        return "LogsInicioSesion{" +
                "_id='" + _id + '\'' +
                ", ipUserSession='" + ipUserSession + '\'' +
                ", macClient='" + macClient + '\'' +
                ", osClient='" + osClient + '\'' +
                ", fechaDoLogin='" + fechaDoLogin + '\'' +
                ", fechaDoLogout='" + fechaDoLogout + '\'' +
                ", userSessionName='" + userSessionName + '\'' +
                ", nombres='" + nombres + '\'' +
                ", userSessionId=" + userSessionId +
                ", evento='" + evento + '\'' +
                ", app='" + app + '\'' +
                '}';
    }
}
