package org.bcbg.ws.service;

import org.bcbg.ws.entities.origami.TramitesDespacho;
import org.bcbg.ws.repository.origami.TramitesDespachoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.text.SimpleDateFormat;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;
import javax.validation.Valid;
import org.springframework.data.domain.Sort;

/**
 *
 * @author jorge.celi
 */
@Service
public class TramitesDespachoService {
    @Autowired
    private TramitesDespachoRepository repository;
    private Boolean encontrado = false;
    private final SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    
    public List<TramitesDespacho> findAllTerminados(String fechaDesde, String fechaHasta) {
        try {
            List<TramitesDespacho> terminados = repository.getTramitesFinalizados(format.parse(fechaDesde + " 00:00:00.000"),
                            format.parse(fechaHasta + " 23:59:59.000"));
                return  terminados;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
        }
    }
    
    public List<TramitesDespacho> findAllTerminadosByDepartamento(String fechaDesde, String fechaHasta,int id) {
        try {
            List<TramitesDespacho> terminados = repository.getTramitesFinalizadosByDepartamento(format.parse(fechaDesde + " 00:00:00.000"),
                            format.parse(fechaHasta + " 23:59:59.000"),id);
                return  terminados;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
        }
    }
    
    public List<TramitesDespacho> findAllPendientes(String fechaDesde, String fechaHasta) {
        try {
            List<TramitesDespacho> pendientes = repository.getTramitesPendientes(format.parse(fechaDesde + " 00:00:00.000"),
                    format.parse(fechaHasta + " 23:59:59.000"));
                return  pendientes;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
        }
    }
    
        public List<TramitesDespacho> findAllPendientesFinalizados(String fechaDesde, String fechaHasta) {
        try {
            List<TramitesDespacho> pendientesFinalizados = repository.getTramitesPendientesFinalizados(format.parse(fechaDesde + " 00:00:00.000"),
                    format.parse(fechaHasta + " 23:59:59.000"));
                return  pendientesFinalizados;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
        }
    }
    
    public List<TramitesDespacho> findAllPendientesByDepartamento(String fechaDesde, String fechaHasta,int id) {
        try {
            List<TramitesDespacho> pendientes = repository.getTramitesPendientesByDepartamento(format.parse(fechaDesde + " 00:00:00.000"),
                    format.parse(fechaHasta + " 23:59:59.000"),id);
                return  pendientes;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
        }
    }
    
        public List<TramitesDespacho> findAllPendientesFinalizadosByDepartamento(String fechaDesde, String fechaHasta,int id) {
        try {
            List<TramitesDespacho> pendientes_finalizados = repository.getTramitesPendientesFinalizadosByDepartamento(format.parse(fechaDesde + " 00:00:00.000"),
                    format.parse(fechaHasta + " 23:59:59.000"),id);
                return  pendientes_finalizados;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
        }
    }
    
    public List<TramitesDespacho> findAll(TramitesDespacho data) {
        ExampleMatcher matcher = ExampleMatcher.matchingAny().withStringMatcher(ExampleMatcher.StringMatcher.STARTING);
        return repository.findAll(Example.of(data, matcher));
    }
    
    public Map<String, List> findAll(TramitesDespacho data, Pageable pageable) {
        Map<String, List> map = new HashMap<>();

        ExampleMatcher matcher = ExampleMatcher.matchingAll().withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING).withIgnoreCase();

        Page<TramitesDespacho> result = repository.findAll(Example.of(data, matcher), pageable);
        List<String> pages = new ArrayList<>();
        pages.add(String.valueOf(result.getTotalPages()));
        pages.add(String.valueOf(repository.count(Example.of(data, matcher))));
        map.put("result", result.getContent());
        map.put("pages", pages);
        return map;
    }
    
    public List<TramitesDespacho> findAllTramites() {
        return repository.findAllTramites();
    }
    
    public List<TramitesDespacho> getAllTramites(String fechaDesde, String fechaHasta) {
        try{
            List<TramitesDespacho> tramites = repository.getAllTramites(format.parse(fechaDesde + " 00:00:00.000"),
                    format.parse(fechaHasta + " 23:59:59.000"));
         return tramites;
        }catch (Exception e) {
                e.printStackTrace();
                return null;
        }    
    }
    
    public List<TramitesDespacho> findAllTramitesDespacho(@Valid TramitesDespacho data){
        return repository.findAll(Example.of(data), Sort.by(Sort.Direction.ASC, "id"));
    }
    
    public TramitesDespacho findAllByDepartamento(String fechaDesde, String fechaHasta,int id) {
        try {
            TramitesDespacho terminados = new TramitesDespacho();
            TramitesDespacho pendientes = new TramitesDespacho();
            
             pendientes = repository.findCustomerTramitesPendientes(format.parse(fechaDesde + " 00:00:00.000"),
                    format.parse(fechaHasta + " 23:59:59.000"),id);
             
             terminados = repository.findCustomerTramitesTerminados(format.parse(fechaDesde + " 00:00:00.000"),
                    format.parse(fechaHasta + " 23:59:59.000"),id);
            
            TramitesDespacho data = new TramitesDespacho();
            //data.setPendientes(0L);
            //data.setTerminados(0L);
            
            data.setTerminados(terminados.getValue() != null ? terminados.getValue() : 0L);
            data.setPendientes(pendientes.getValue() != null ? pendientes.getValue() : 0L);
        
            return data;
            
            } catch (Exception e) {
                e.printStackTrace();
                return null;
        }
    }
    
        public TramitesDespacho findAllTramitesPendientesTerminados() {
        try {
            TramitesDespacho terminados = new TramitesDespacho();
            TramitesDespacho pendientes = new TramitesDespacho();
            
            pendientes = repository.findAllCustomerTramitesPendientes();             
            terminados = repository.findAllCustomerTramitesTerminados();
            
            TramitesDespacho data = new TramitesDespacho();
            //data.setPendientes(0L);
            //data.setTerminados(0L);
            
            data.setTerminados(data.getTerminados() + (terminados.getValue() != null ? terminados.getValue() : 0L));        
            data.setPendientes(data.getPendientes() + (pendientes.getValue() != null ? pendientes.getValue() : 0L));
            
            return data;
            
            } catch (Exception e) {
                e.printStackTrace();
                return null;
        }
    }
        
    
    private List<TramitesDespacho> customerTramitesDespacho(List<TramitesDespacho> terminados, List<TramitesDespacho> pendientes) {
        List<TramitesDespacho> data = new ArrayList<>();
        if (!terminados.isEmpty() && !pendientes.isEmpty()) {
            terminados.forEach(t -> {
                TramitesDespacho tramites = new TramitesDespacho();
                tramites.setTerminados(t.getValue() != null ? t.getValue() : 0L);
                tramites.setPendientes(0L);
                data.add(tramites);
            });
            pendientes.forEach(p -> {
                TramitesDespacho tramites = new TramitesDespacho();
                tramites.setPendientes(p.getValue() != null ? p.getValue() : 0L);
                tramites.setTerminados(0L);
                data.add(tramites);
            });
        } else if (terminados.isEmpty() && !pendientes.isEmpty()) {
            pendientes.forEach(p -> {
                p.setPendientes(p.getValue());
                p.setTerminados(0L);
                data.add(p);
            });
        } else if (!terminados.isEmpty()) {
            terminados.forEach(t -> {
                t.setTerminados(t.getValue());
                t.setPendientes(0L);
                data.add(t);
            });
        }
        return data;
    }
    public List<TramitesDespacho> findDetalleTerminadosByDepartamento(String fechaDesde, String fechaHasta,int id) {
        try {
            List<TramitesDespacho> terminados = repository.getDetalleTramitesFinalizadosByDepartamento(format.parse(fechaDesde + " 00:00:00.000"),
                            format.parse(fechaHasta + " 23:59:59.000"),id);
                return  terminados;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
        }
    }
    
    public List<TramitesDespacho> getAllDepartamentoTramites() {
        try{
            List<TramitesDespacho> tramites = repository.getAllDepartamentoTramites(Year.now().getValue());           
            return tramites;
        }catch (Exception e) {
                e.printStackTrace();
                return null;
        }    
    }

}
