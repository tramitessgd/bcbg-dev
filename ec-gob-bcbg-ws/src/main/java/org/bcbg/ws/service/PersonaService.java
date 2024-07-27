/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.bcbg.ws.service;

import java.util.logging.Level;
import java.util.logging.Logger;
import org.bcbg.ws.entities.origami.Persona;
import org.bcbg.ws.repository.origami.PersonaRepository;
import org.springframework.stereotype.Service;

/**
 *
 * @author Administrador
 */
@Service
public class PersonaService {
    private static final Logger LOG = Logger.getLogger(PersonaService.class.getName());
    private final PersonaRepository repository;
    
    public PersonaService(PersonaRepository repository) {
        this.repository = repository;
    }
    
     public Persona save(Persona data) {
        return repository.save(data);
    }

}
