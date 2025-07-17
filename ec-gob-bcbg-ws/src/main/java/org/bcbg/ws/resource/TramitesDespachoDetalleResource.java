
package org.bcbg.ws.resource;

import org.bcbg.ws.service.TramitesDespachoDetalleService;
import org.bcbg.ws.service.TramitesDespachoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author jorge.celi
 */
@RestController
@RequestMapping( "/bcbg/api/")
public class TramitesDespachoDetalleResource {
    @Autowired
    private TramitesDespachoDetalleService service;
    
    
        @RequestMapping(value = "reportes/detalle/finalizados/{fechaDesde}/{fechaHasta}", method = RequestMethod.GET)
    public ResponseEntity<?> TramitesFinalizadosDetalle(@PathVariable String fechaDesde, @PathVariable String fechaHasta) {
        try {
            return new ResponseEntity<>(service.findAllTerminadosDetalle(fechaDesde, fechaHasta), HttpStatus.OK);
            } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }
        @RequestMapping(value = "reportes/detalle/pendientes/{fechaDesde}/{fechaHasta}", method = RequestMethod.GET)
    public ResponseEntity<?> TramitesPendientesDetalle(@PathVariable String fechaDesde, @PathVariable String fechaHasta) {
        try {
            return new ResponseEntity<>(service.findAllPendientesDetalle(fechaDesde, fechaHasta), HttpStatus.OK);
            } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }
    
            @RequestMapping(value = "reportes/detalle/pendientes_finalizados/{fechaDesde}/{fechaHasta}", method = RequestMethod.GET)
    public ResponseEntity<?> TramitesPendientesFinalizadosDetalle(@PathVariable String fechaDesde, @PathVariable String fechaHasta) {
        try {
            return new ResponseEntity<>(service.findAllPendientesFinalizadosDetalle(fechaDesde, fechaHasta), HttpStatus.OK);
            } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }
    
            @RequestMapping(value = "reportes/detalle/finalizados/departamento/{fechaDesde}/{fechaHasta}/{id}", method = RequestMethod.GET)
    public ResponseEntity<?> TramitesFinalizadosDetalleDepartamento(@PathVariable String fechaDesde, @PathVariable String fechaHasta,@PathVariable int id) {
        try {
            return new ResponseEntity<>(service.findAllTramitesDetalleFinalizadosByDepartamento(fechaDesde, fechaHasta, id), HttpStatus.OK);
            } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }
        @RequestMapping(value = "reportes/detalle/pendientes/departamento/{fechaDesde}/{fechaHasta}/{id}", method = RequestMethod.GET)
    public ResponseEntity<?> TramitesPendientesDetalleDepartamento(@PathVariable String fechaDesde, @PathVariable String fechaHasta,@PathVariable int id) {
        try {
            return new ResponseEntity<>(service.findAllTramitesDetallePendientesByDepartamento(fechaDesde, fechaHasta, id), HttpStatus.OK);
            } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }
            @RequestMapping(value = "reportes/detalle/pendientes_finalizados/departamento/{fechaDesde}/{fechaHasta}/{id}", method = RequestMethod.GET)
    public ResponseEntity<?> TramitesPendientesFinalizadosDetalleDepartamento(@PathVariable String fechaDesde, @PathVariable String fechaHasta,@PathVariable int id) {
        try {
            return new ResponseEntity<>(service.findAllTramitesDetallePendientesFinalizadosByDepartamento(fechaDesde, fechaHasta, id), HttpStatus.OK);
            } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }
    
        @RequestMapping(value = "reportes/detalle/findAll/{fechaDesde}/{fechaHasta}", method = RequestMethod.GET)
    public ResponseEntity<?> findAllTramite(@PathVariable String fechaDesde, @PathVariable String fechaHasta) {
        try {
            return new ResponseEntity<>(service.getAllTramites(fechaDesde, fechaHasta), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }
    
}
