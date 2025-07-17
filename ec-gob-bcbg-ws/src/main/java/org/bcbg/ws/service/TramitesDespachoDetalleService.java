package org.bcbg.ws.service;

import java.text.SimpleDateFormat;
import java.util.List;
import org.bcbg.ws.entities.origami.TramitesDespachoDetalle;
import org.bcbg.ws.repository.origami.TramitesDespachoDetalleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author jorge.celi
 */
@Service
public class TramitesDespachoDetalleService {
    @Autowired
    private TramitesDespachoDetalleRepository repository;
    private Boolean encontrado = false;
    private final SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    
    public List<TramitesDespachoDetalle> findAllTerminadosDetalle(String fechaDesde, String fechaHasta) {
        try {
            List<TramitesDespachoDetalle> terminados = repository.getTramitesDetalleFinalizados(format.parse(fechaDesde + " 00:00:00.000"),
                            format.parse(fechaHasta + " 23:59:59.000"));
                return  terminados;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
        }
    }
        
    public List<TramitesDespachoDetalle> findAllPendientesDetalle(String fechaDesde, String fechaHasta) {
        try {
            List<TramitesDespachoDetalle> pendientes = repository.getTramitesDetallePendientes(format.parse(fechaDesde + " 00:00:00.000"),
                    format.parse(fechaHasta + " 23:59:59.000"));
                return  pendientes;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
        }
    }
    
        public List<TramitesDespachoDetalle> findAllPendientesFinalizadosDetalle(String fechaDesde, String fechaHasta) {
        try {
            List<TramitesDespachoDetalle> pendientesFinalizados = repository.getTramitesDetallePendientesFinalizados(format.parse(fechaDesde + " 00:00:00.000"),
                    format.parse(fechaHasta + " 23:59:59.000"));
                return  pendientesFinalizados;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
        }
    }
    
    public List<TramitesDespachoDetalle> findAllTramitesDetalleFinalizadosByDepartamento(String fechaDesde, String fechaHasta,int id) {
        try {
            List<TramitesDespachoDetalle> terminados = repository.getTramitesDetalleFinalizadosByDepartamento(format.parse(fechaDesde + " 00:00:00.000"),
                            format.parse(fechaHasta + " 23:59:59.000"),id);
                return  terminados;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
        }
    }
        
    public List<TramitesDespachoDetalle> findAllTramitesDetallePendientesByDepartamento(String fechaDesde, String fechaHasta,int id) {
        try {
            List<TramitesDespachoDetalle> pendientes = repository.getTramitesDetallePendientesByDepartamento(format.parse(fechaDesde + " 00:00:00.000"),
                    format.parse(fechaHasta + " 23:59:59.000"),id);
                return  pendientes;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
        }
    }
    
        public List<TramitesDespachoDetalle> findAllTramitesDetallePendientesFinalizadosByDepartamento(String fechaDesde, String fechaHasta,int id) {
        try {
            List<TramitesDespachoDetalle> pendientesFinalizados = repository.getTramitesDetallePendientesFinalizadosByDepartamento(format.parse(fechaDesde + " 00:00:00.000"),
                    format.parse(fechaHasta + " 23:59:59.000"),id);
                return  pendientesFinalizados;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
        }
    }
    
    public List<TramitesDespachoDetalle> getAllTramites(String fechaDesde, String fechaHasta) {
        try{
            List<TramitesDespachoDetalle> tramites = repository.getAllTramites(format.parse(fechaDesde + " 00:00:00.000"),
                    format.parse(fechaHasta + " 23:59:59.000"));
         return tramites;
        }catch (Exception e) {
                e.printStackTrace();
                return null;
        }    
    }
    
}
