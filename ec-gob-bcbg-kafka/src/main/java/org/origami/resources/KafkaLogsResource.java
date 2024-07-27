package org.origami.resources;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.validation.Valid;

import org.origami.entities.DatosReporte;
import org.origami.entities.LogsInicioSesion;
import org.origami.entities.LogsTransaccionales;
import org.origami.repository.LogsInicioSesionRepository;
import org.origami.repository.LogsTransaccionalesRepository;
import org.origami.services.LogsService;
import org.origami.util.Utils;
import org.springframework.cloud.context.named.NamedContextFactory;
import org.springframework.data.domain.*;
import org.springframework.http.HttpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/bcbg/api/")
public class KafkaLogsResource {

    @Autowired
    private LogsTransaccionalesRepository logsTransaccionalesRepository;
    @Autowired
    private LogsInicioSesionRepository aclLoginRepository;
    @Autowired
    private LogsService service;

    @RequestMapping(value = "logs/guardar", method = RequestMethod.POST, consumes = {"application/json;charset=UTF-8"})
    public ResponseEntity<LogsTransaccionales> guardar(@RequestBody LogsTransaccionales logs) {
        try {
            logs.setFecha(Utils.getDate(new Date()));
            logs.setFechaCreacion(Utils.getFechaMongo());
            logs = logsTransaccionalesRepository.save(logs);
            logs.setFechaCreacion(null);
            return new ResponseEntity<>(logs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
        }
    }

    @RequestMapping(value = "logs/find", method = RequestMethod.GET)
    public ResponseEntity<List<LogsTransaccionales>> findAll(@Valid LogsTransaccionales data, Pageable pageable) {
        String desde = data.getFecha();
        String hasta = data.getFecha1() != null ? data.getFecha1() : desde;
        HttpHeaders responseHeaders = new HttpHeaders();
        if (desde == null) {
            Pageable paging = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.Direction.DESC, "_id");
            Page<LogsTransaccionales> result = logsTransaccionalesRepository.findAll(Example.of(data), paging);
            responseHeaders.add("totalPages", String.valueOf(result.getTotalPages()));
            responseHeaders.add("rootSize", String.valueOf(logsTransaccionalesRepository.count(Example.of(data))));
            return new ResponseEntity<>(result.getContent(), responseHeaders, HttpStatus.OK);
        } else {
            Integer page = pageable.getPageNumber();
            Integer size = pageable.getPageSize();
            Pageable paging = PageRequest.of(page != null ? page : 0, size != null ? size : 10, Sort.Direction.DESC, "_id");
            Date d = Utils.getFechaMongo(Utils.stringTodate(desde));
            Date h = Utils.addDays(Utils.getFechaMongo(Utils.stringTodate(hasta)), 1);


            List<LogsTransaccionales> result = logsTransaccionalesRepository.findAllByFechaCreacionBetween(d, h, paging);
            Long totalSize = logsTransaccionalesRepository.countByFechaCreacionBetween(d, h);
            double pageSize = 10.0;
            int totalPage = (int) Math.ceil(totalSize / pageSize);
            responseHeaders.add("totalPages", String.valueOf(totalPage));
            responseHeaders.add("rootSize", String.valueOf(totalSize));
            return new ResponseEntity<>(result, responseHeaders, HttpStatus.OK);
        }

    }

    @RequestMapping(value = "logsInicioSesion/guardar", method = RequestMethod.POST)
    public ResponseEntity<?> saveAsgardLogin(@RequestBody LogsInicioSesion data) {
        try {
            return new ResponseEntity<>(aclLoginRepository.save(data), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
        }
    }

    @RequestMapping(value = "aclLogin/find", method = RequestMethod.GET)
    public ResponseEntity<List<LogsInicioSesion>> findAll(@Valid LogsInicioSesion data, Pageable pageable) {
        Pageable paging = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.Direction.DESC, "_id");
        Page<LogsInicioSesion> result = aclLoginRepository.findAll(Example.of(data), paging);
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.add("totalPages", String.valueOf(result.getTotalPages()));
        responseHeaders.add("rootSize", String.valueOf(aclLoginRepository.count(Example.of(data))));
        return new ResponseEntity<>(result.getContent(), responseHeaders, HttpStatus.OK);
    }

    @RequestMapping(produces = "application/pdf", value = "reporte/transacional", method = RequestMethod.POST)
    public ResponseEntity<byte[]> generarReporteLogs(@RequestBody DatosReporte datosReporte) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "inline; filename=" + datosReporte.getNombreArchivoPDF() + ".pdf");
            return new ResponseEntity<>(service.generarReporteLogs(datosReporte), headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }


}