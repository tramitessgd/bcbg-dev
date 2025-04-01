package org.bcbg.ws.service;

import java.util.ArrayList;
import java.util.HashMap;
import org.bcbg.ws.entities.origami.Persona;
import org.bcbg.ws.entities.origami.SolicitudDepartamento;
import org.bcbg.ws.entities.origami.SolicitudDocumentos;
import org.bcbg.ws.entities.origami.SolicitudServicios;
import org.bcbg.ws.repository.origami.ObservacionRepository;
import org.bcbg.ws.repository.origami.SolicitudDepartamentoRepository;
import org.bcbg.ws.util.BcbgUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class SolicitudDepartamentoService {

    @Autowired
    private SolicitudDepartamentoRepository repository;
    @Autowired
    private SolicitudServiciosService serviciosService;
    @Autowired
    private SolicitudDocumentosService docsService;
    @Autowired
    private ObservacionRepository observacionRepository;

    public List<SolicitudDepartamento> find(SolicitudDepartamento data) {
        List<SolicitudDepartamento> list = repository.findAll(Example.of(data));
        return list;
    }
    
    public Map<String, List> find(SolicitudDepartamento data, Pageable pageable) {
        Map<String, List> map = new HashMap<>();
        Page<SolicitudDepartamento> result;
//        ExampleMatcher customExampleMatcher = ExampleMatcher.matchingAny().withStringMatcher(ExampleMatcher.StringMatcher.STARTING)
//                .withIgnoreCase();
        result = repository.findAll(Example.of(data), pageable);
        List<String> pages = new ArrayList<>();
        pages.add(String.valueOf(result.getTotalPages()));
        pages.add(String.valueOf(repository.count(Example.of(data))));
        map.put("result", result.getContent());
        map.put("pages", pages);
        return map;
    }
    

    public SolicitudDepartamento registrar(SolicitudDepartamento data) {
        try {
            Boolean estado = data.getEstado();
            if (data.getSolicitud().getId() == null) {
                List<SolicitudDocumentos> documentos = data.getSolicitud().getDocumentos();
                SolicitudServicios servicios = serviciosService.registrar(data.getSolicitud());
                if (BcbgUtil.isNotEmpty(documentos)) {
                    documentos.stream().forEach((docs) -> docs.setSolicitud(servicios));
                    docsService.guardar(documentos);
                }
                servicios.setDocumentos(null);
                data.setSolicitud(servicios);
            }
            if (estado == null) {
                estado = true;
                System.out.println("entro");
            }
            data.setEstado(estado);
            System.out.println("solciitud dpto:" + data.toString());
            return repository.save(data);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<SolicitudDepartamento> actualizarList(List<SolicitudDepartamento> solicitudDepartamentos) {
        return repository.saveAll(solicitudDepartamentos);
    }

    public SolicitudDepartamento actualizar(SolicitudDepartamento solicitudDepartamentos) {
        return repository.save(solicitudDepartamentos);
    }
    
    public SolicitudDepartamento findBySolicitud_id(Long idSolicitud) {
        return repository.findBySolicitud_id(idSolicitud);
    }
    
    

}
