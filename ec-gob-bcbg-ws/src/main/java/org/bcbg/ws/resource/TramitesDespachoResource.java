package org.bcbg.ws.resource;

import java.util.Calendar;
import javax.validation.Valid;
import org.bcbg.ws.service.TramitesDespachoService;
import org.bcbg.ws.entities.origami.TramitesDespacho;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Map;

/**
 *
 * @author jorge.celi
 */
@RestController
@RequestMapping( "/bcbg/api/")
public class TramitesDespachoResource {
    
    @Autowired
    private TramitesDespachoService service;
    
    
        @RequestMapping(value = "reportes/pendientes/{fechaDesde}/{fechaHasta}", method = RequestMethod.GET)
    public ResponseEntity<?> TramitesPendientes(@PathVariable String fechaDesde, @PathVariable String fechaHasta) {
        return new ResponseEntity<>(service.findAllPendientes(fechaDesde, fechaHasta), HttpStatus.OK);
    }
    
            @RequestMapping(value = "reportes/pendientes_finalizados/{fechaDesde}/{fechaHasta}", method = RequestMethod.GET)
    public ResponseEntity<?> TramitesPendientesFinalizados(@PathVariable String fechaDesde, @PathVariable String fechaHasta) {
        return new ResponseEntity<>(service.findAllPendientesFinalizados(fechaDesde, fechaHasta), HttpStatus.OK);
    }
            @RequestMapping(value = "reportes/pendientes/departamento/{fechaDesde}/{fechaHasta}/{id}", method = RequestMethod.GET)
    public ResponseEntity<?> TramitesPendientesByDepartamento(@PathVariable String fechaDesde, @PathVariable String fechaHasta,@PathVariable int id) {
        return new ResponseEntity<>(service.findAllPendientesByDepartamento(fechaDesde, fechaHasta, id), HttpStatus.OK);
    }
                @RequestMapping(value = "reportes/pendientes_finalizados/departamento/{fechaDesde}/{fechaHasta}/{id}", method = RequestMethod.GET)
    public ResponseEntity<?> TramitesPendientesFinalizadosByDepartamento(@PathVariable String fechaDesde, @PathVariable String fechaHasta,@PathVariable int id) {
        return new ResponseEntity<>(service.findAllPendientesFinalizadosByDepartamento(fechaDesde, fechaHasta, id), HttpStatus.OK);
    }
    
        @RequestMapping(value = "reportes/terminados/{fechaDesde}/{fechaHasta}", method = RequestMethod.GET)
    public ResponseEntity<?> TramitesTerminados(@PathVariable String fechaDesde, @PathVariable String fechaHasta) {
        return new ResponseEntity<>(service.findAllTerminados(fechaDesde, fechaHasta), HttpStatus.OK);
    }
    
        @RequestMapping(value = "reportes/terminados/departamento/{fechaDesde}/{fechaHasta}/{id}", method = RequestMethod.GET)
    public ResponseEntity<?> TramitesTerminadosByDepartamento(@PathVariable String fechaDesde, @PathVariable String fechaHasta,@PathVariable int id) {
        return new ResponseEntity<>(service.findAllTerminadosByDepartamento(fechaDesde, fechaHasta, id), HttpStatus.OK);
    }        
   
        @RequestMapping(value = "reportes/find/", method = RequestMethod.GET)
    public ResponseEntity<?> findAll(@Valid TramitesDespacho data) {
        try {
            return new ResponseEntity<>(service.findAll(data), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }
    
    @RequestMapping(value = "reportes/findAll/", method = RequestMethod.GET)
    public ResponseEntity<?> findAll(@Valid TramitesDespacho data, Pageable pageable) {
        Map<String, List> map = service.findAll(data, pageable);
        List<String> pages = map.get("pages");
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.add("totalPages", pages.get(0));
        responseHeaders.add("rootSize", pages.get(1));
        return new ResponseEntity<>(map.get("result"), responseHeaders, HttpStatus.OK);
    }
    
    @RequestMapping(value = "reportes/find_All/{fechaDesde}/{fechaHasta}", method = RequestMethod.GET)
    public ResponseEntity<?> findAllTramite(@PathVariable String fechaDesde, @PathVariable String fechaHasta) {
        try {
            return new ResponseEntity<>(service.getAllTramites(fechaDesde, fechaHasta), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }
    
    @RequestMapping(value = "reportes/findAllTramites/", method = RequestMethod.GET)
    public ResponseEntity<?> findAllTramitesDespacho(@Valid TramitesDespacho data) {
        try {
            return new ResponseEntity<>(service.findAllTramitesDespacho(data), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }
    
    @RequestMapping(value = "reportes/departamento/{fechaDesde}/{fechaHasta}/{id}", method = RequestMethod.GET)
    public ResponseEntity<?> TramitesByDepartamento(@PathVariable String fechaDesde, @PathVariable String fechaHasta,@PathVariable int id) {
       try{
            return new ResponseEntity<>(service.findAllByDepartamento(fechaDesde, fechaHasta, id), HttpStatus.OK);
         } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
         }
    }  
    
    @RequestMapping(value = "analisis/reportes/", method = RequestMethod.GET)
    public ResponseEntity<?> TramitesPendientesTerminados() {
        return new ResponseEntity<>(service.findAllTramitesPendientesTerminados(), HttpStatus.OK);
    } 
    
    @RequestMapping(value = "reportes/detalle/terminados/departamento/{fechaDesde}/{fechaHasta}/{id}", method = RequestMethod.GET)
    public ResponseEntity<?> DetalleTramitesTerminadosByDepartamento(@PathVariable String fechaDesde, @PathVariable String fechaHasta,@PathVariable int id) {
        return new ResponseEntity<>(service.findDetalleTerminadosByDepartamento(fechaDesde, fechaHasta, id), HttpStatus.OK);
    }  
    
    @RequestMapping(value = "reportes/departamento/", method = RequestMethod.GET)
    public ResponseEntity<?> DepartamentosTramites() {
        try{
            return new ResponseEntity<>(service.getAllDepartamentoTramites(), HttpStatus.OK);
         } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
         }
    }
    
}
