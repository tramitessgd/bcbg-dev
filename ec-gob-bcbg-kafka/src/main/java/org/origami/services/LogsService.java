package org.origami.services;

import java.io.File;
import java.io.IOException;
import java.util.*;

import com.google.gson.Gson;

import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.origami.conf.ApplicationProperties;
import org.origami.entities.DatosReporte;
import org.origami.entities.LogsTransaccionales;
import org.origami.repository.LogsTransaccionalesRepository;
import org.origami.util.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.util.ResourceUtils;

@Service
public class LogsService {
    @Autowired
    private ApplicationProperties appProps;
    private final Logger logger = LoggerFactory.getLogger(LogsService.class);

    @Autowired
    private LogsTransaccionalesRepository logsTransaccionalesRepository;

    @KafkaListener(topics = "#{'${spring.kafka.consumer.topic}'.split(',')[0]}", groupId = "#{'${spring.kafka.consumer.group-id}'}")
    public void logFiles(String message) throws IOException {
        logger.info(String.format("#### -> logFiles -> %s", message));

    }

    @KafkaListener(topics = "#{'${spring.kafka.consumer.topic}'.split(',')[1]}", groupId = "#{'${spring.kafka.consumer.group-id}'}")
    public void logsOrigamiGT(String log) throws IOException {
        logger.info(String.format("#### -> logsOrigamiGT -> %s", log));
        LogsTransaccionales t = new Gson().fromJson(log, LogsTransaccionales.class);
        t.setFechaCreacion(Utils.getFechaMongo());
        logsTransaccionalesRepository.save(t);
    }


    public byte[] generarReporteLogs(DatosReporte data) {
        try {
            Date d = Utils.getFechaMongo(new Date(data.getFechadesde()));
            Date h = Utils.addDays(Utils.getFechaMongo(new Date(data.getFechahasta())), 1);

            List<LogsTransaccionales> list = logsTransaccionalesRepository.findAllByFechaCreacionBetween(d, h);
            data.getParametros().putAll(Utils.getUrlsImagenes(appProps.getRutaImagenes()));
            return this.generarPDF(Utils.armarRutaJasper("reporteLogs", appProps.getRutaReportes()),
                    list, data.getParametros());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public byte[] generarPDF(String resourceLocation, List dataSource, Map parameters) {
        try {
            JRBeanCollectionDataSource jrBeanCollectionDataSource = new JRBeanCollectionDataSource(dataSource);
            JasperPrint jasperPrint;
            File file = ResourceUtils.getFile(resourceLocation);
            jasperPrint = JasperFillManager.fillReport(file.getAbsolutePath(), parameters, jrBeanCollectionDataSource);
            return JasperExportManager.exportReportToPdf(jasperPrint);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


}
