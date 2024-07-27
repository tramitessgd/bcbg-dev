package org.bcbg.ws.resource;

import org.bcbg.ws.service.TipoProcesoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bcbg/api")
public class TipoProcesoResource {
    
    @Autowired
    private TipoProcesoService service;
    
     @RequestMapping(value = "procesos/departamento/{idDepartamento}", method = RequestMethod.GET)
      public ResponseEntity<?> buscarProcesoPorDepartamento(@PathVariable Long idDepartamento) {
          
         try{
            return new ResponseEntity<>(service.findAllByDeparatamento(idDepartamento), HttpStatus.OK);
          }catch(Exception ex){
              System.out.println("buscarProcesoPorDepartamento: "+ex);
              return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
          }
    }
}
