package org.bcbg.ws.resource;

import org.bcbg.ws.entities.origami.SolicitudDepartamento;
import org.bcbg.ws.service.DepartamentoService;
import org.bcbg.ws.service.SolicitudDepartamentoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;

@RestController
@RequestMapping("/bcbg/api/")
public class SolicitudDepartamentoResource {

    @Autowired
    private SolicitudDepartamentoService service;
    @Autowired
    private DepartamentoService departamentoService;

    @RequestMapping(value = "solicitudDepartamentos/find", method = RequestMethod.GET)
    public ResponseEntity<?> find(@Valid SolicitudDepartamento data) {
        return new ResponseEntity<>(service.find(data), HttpStatus.OK);
    }
    
    @RequestMapping(value = "solicitudDepartamentos/findBySolicitud_id/{idSolicitud}", method = RequestMethod.GET)
    public ResponseEntity<?> findBySolicitud_id(@PathVariable Long idSolicitud) {
        try {
            return new ResponseEntity<>(service.findBySolicitud_id(idSolicitud), HttpStatus.OK);
        } catch (Exception e) {
            System.out.println(e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }   
    
    @RequestMapping(value = "solicitudDepartamentos/findAllPage", method = RequestMethod.GET)
    public ResponseEntity<?> findAll(@Valid SolicitudDepartamento data, Pageable pageable) {
        Map<String, List> map = service.find(data, pageable);
        List<String> pages = map.get("pages");
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.add("totalPages", pages.get(0));
        responseHeaders.add("rootSize", pages.get(1));
        return new ResponseEntity<>(map.get("result"), responseHeaders, HttpStatus.OK);
    }

    @RequestMapping(value = "solicitudDepartamentos/guardar", method = RequestMethod.POST)
    public ResponseEntity<?> registrar(@RequestBody SolicitudDepartamento data) {
        try {
            return new ResponseEntity<>(service.registrar(data), HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.OK);
        }
    }

    @RequestMapping(value = "solicitudDepartamentos/actualizarList", method = RequestMethod.PUT)
    public ResponseEntity<?> actualizar(@RequestBody List<SolicitudDepartamento> data) {
        try {
            return new ResponseEntity<>(service.actualizarList(data), HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.OK);
        }
    }

    @RequestMapping(value = "solicitudDepartamentos/actualizar", method = RequestMethod.PUT)
    public ResponseEntity<?> actualizar(@RequestBody SolicitudDepartamento data) {
        try {
            return new ResponseEntity<>(service.actualizar(data), HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.OK);
        }
    }

    @RequestMapping(value = "departamentoNombre/find/{codigo}", method = RequestMethod.GET)
    public ResponseEntity<?> getDeparatamentoNombre(@PathVariable String codigo) {
        try {
            return new ResponseEntity<>(departamentoService.getDepartamentoNombre(codigo), HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.BAD_GATEWAY);
        }
    }
}
