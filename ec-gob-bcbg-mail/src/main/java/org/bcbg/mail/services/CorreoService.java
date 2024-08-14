package org.bcbg.mail.services;

import org.bcbg.mail.config.ApplicationProperties;
import org.bcbg.mail.entity.CorreoSettings;
import org.bcbg.mail.model.CorreoArchivoDTO;
import org.bcbg.mail.model.CorreoDTO;
import org.bcbg.mail.repository.CorreoSettingsRepository;
import org.bcbg.mail.utils.EmailUtils;
import org.bcbg.mail.repository.CorreoRepository;
import org.bcbg.mail.entity.Correo;
import org.bcbg.mail.entity.CorreoArchivo;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.File;
import java.io.IOException;
import java.util.*;
import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import org.bcbg.mail.model.CorreoAdjuntoDTO;

@Service
public class CorreoService {
    private String contentType = CTYPE_TEXT;

    private static final String CTYPE_TEXT = "text/html; charset=utf-8";
    @Autowired
    private ApplicationProperties applicationProperties;
    @Autowired
    private CorreoRepository repository;
    @Autowired
    private DecryptEncrypt decryptEncrypt;
    @Autowired
    private CorreoSettingsRepository correoSettingsRepository;


    public Map<String, List> findAll(Correo data, Pageable pageable) {
        Map<String, List> map = new HashMap<>();
        Page<Correo> result;
        ExampleMatcher customExampleMatcher = ExampleMatcher.matchingAny().withStringMatcher(ExampleMatcher.StringMatcher.STARTING)
                .withIgnoreCase();
        result = repository.findAll(Example.of(data), pageable);
        List<String> pages = new ArrayList<>();
        pages.add(String.valueOf(result.getTotalPages()));
        pages.add(String.valueOf(repository.count(Example.of(data))));
        map.put("result", result.getContent());
        map.put("pages", pages);
        return map;
    }

    @Async
    public void reenviarCorreo(Correo correo) {
        List<File> files = new ArrayList<>();
        File file;
        if (correo.getArchivos() != null && !correo.getArchivos().isEmpty()) {
            for (CorreoArchivo correoArchivo : correo.getArchivos()) {
                file = new File(EmailUtils.replaceRutaArchivo(correoArchivo.getRutaArchivo(), applicationProperties.getRutaArchivos()));
                if (file.exists()) {
                    files.add(file);
                } else {
                    System.out.println("archivo no encontrado :C verificar el borrado de archivos");
                }
            }
        }
        enviarCorreo(correo, files);
    }

    @Async
    public void saveCorreoAndCorreoArchivo(CorreoDTO correoDTO, Boolean enviado) {
        if (correoDTO != null) {
            Correo correo = new Correo();
            correo.setDestinatario(correoDTO.getDestinatario());
            correo.setMensaje(correoDTO.getMensaje());
            correo.setEnviado(enviado);
            correo.setAsunto(correoDTO.getAsunto());
            correo.setNumeroTramite(correoDTO.getNumeroTramite());
            correo.setRemitente(correoDTO.getRemitente());
            correo.setDestino(correoDTO.getDestino());
            correo.setFechaEnvio(EmailUtils.getFechaMongo());
            correo.setArchivos(new ArrayList<>());
            if (EmailUtils.isNotEmpty(correoDTO.getAdjuntos()) && correo.getId() != null) {
                /*for (File f : correoDTO.getAdjuntos()) {
                    CorreoArchivo correoArchivo = new CorreoArchivo();
                    correoArchivo.setNombreArchivo(f.getName());
                    correoArchivo.setRutaArchivo(f.getAbsolutePath());
                    correoArchivo.setTipoArchivo(FilenameUtils.getExtension(f.getAbsolutePath()));
                    correo.getArchivos().add(correoArchivo);
                }*/
            }
            repository.save(correo);
        }
    }

    @Async
    public void actualizarReenvio(Correo correo) {
        repository.save(correo);
    }

    @Async
    public void enviarCorreo(CorreoDTO correoDTO) {
        try {
            CorreoSettings bd = getConfiguraciones();
            String correo = bd != null ? bd.getCorreo() : applicationProperties.getCorreo();
            String correoClave = bd != null ? bd.getCorreoClave() : applicationProperties.getCorreoClave();
            String correoHost = bd != null ? bd.getCorreoHost() : applicationProperties.getCorreoHost();
            String correoPort = bd != null ? bd.getCorreoPort() : applicationProperties.getCorreoPort();
            //INGRESO DE LAS PROPIEDADES DE LA CONEXION
            Properties props = new Properties();
            props.setProperty("mail.transport.protocol", "smtp");
            props.setProperty("mail.smtp.ssl.protocols", "TLSv1.2");
            props.setProperty("mail.smtp.host", correoHost);
            props.setProperty("mail.smtp.starttls.enable", "true");
            props.setProperty("mail.smtp.port", correoPort);
            props.setProperty("mail.smtp.user", correo);
            props.setProperty("mail.smtp.auth", "true");
            //    props.setProperty("mail.smtp.socketFactory.fallback", "false");
            //   props.setProperty("mail.smtp.ssl.trust", applicationProperties.getCorreoHost());
            //  props.setProperty("mail.smtp.socketFactory.port", applicationProperties.getCorreoHost());


            //INSTANCIA DE LA SESSION
            Session session = Session.getInstance(props, null);
            //CUERPO DEL MENSAJE
            MimeMessage mimeMessage = new MimeMessage(session);
            mimeMessage.setFrom(new InternetAddress(correo, applicationProperties.getRazonSocial()));
            mimeMessage.setSubject(correoDTO.getAsunto());
            mimeMessage.setSentDate(new Date());
            mimeMessage.addRecipients(Message.RecipientType.TO, InternetAddress.parse(correoDTO.getDestinatario()));
            //TEXTO DEL MENSAJE
            MimeBodyPart texto = new MimeBodyPart();
            //texto.setText(mensaje);
            texto.setContent(correoDTO.getMensaje(), contentType);
            //CONTENEDOR DE LAS PARTES
            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(texto);
            //ADJUNTAR LOS ARCHIVO EN PARTES
            if (EmailUtils.isNotEmpty(correoDTO.getAdjuntos())) {
                MimeBodyPart file;
                /*for (File f : correoDTO.getAdjuntos()) {
                    file = new MimeBodyPart();
                    String filename = f.getName();
                    DataSource source = new FileDataSource(filename);
                    //file.attachFile(f);
                    file.setDataHandler(new DataHandler(source));
                    file.setFileName(filename);
                    multipart.addBodyPart(file);
                }*/
                for (CorreoAdjuntoDTO f : correoDTO.getAdjuntos()) {
                    file = new MimeBodyPart();
                    String filename = f.getPath();
                    DataSource source = new FileDataSource(filename);
                    //file.attachFile(f);
                    file.setDataHandler(new DataHandler(source));
                    file.setFileName(filename);
                    multipart.addBodyPart(file);
                }
            }
            //System.out.println("enviarCorreo..."+correoDTO.getAdjuntos().size());
            //AGREGAR MULTIPART EN CUERPO DEL MENSAJE
            mimeMessage.setContent(multipart);
            // ENVIAR MENSAJE
            Transport transport = session.getTransport("smtp");
            transport.connect(correo, correoClave);
            transport.sendMessage(mimeMessage, mimeMessage.getAllRecipients());
            transport.close();

            saveCorreoAndCorreoArchivo(correoDTO, Boolean.TRUE);
        } catch (MessagingException | IOException ex) {
            ex.printStackTrace();
            saveCorreoAndCorreoArchivo(correoDTO, Boolean.FALSE);
        } finally {
            if (EmailUtils.isNotEmpty(correoDTO.getArchivos())) {
                for (CorreoArchivoDTO correoArchivoDTO : correoDTO.getArchivos()) {
                    System.out.println(correoArchivoDTO.getNombreArchivo());
                    decryptEncrypt.encrypt(correoArchivoDTO.getNombreArchivo());

                }
            }
        }
    }

    @Async
    public void enviarCorreo(Correo correoBD, List<File> adjuntos) {
        try {
            CorreoSettings bd = getConfiguraciones();
            String correo = bd != null ? bd.getCorreo() : applicationProperties.getCorreo();
            String correoClave = bd != null ? bd.getCorreoClave() : applicationProperties.getCorreoClave();
            String correoHost = bd != null ? bd.getCorreoHost() : applicationProperties.getCorreoHost();
            String correoPort = bd != null ? bd.getCorreoPort() : applicationProperties.getCorreoPort();
            //INGRESO DE LAS PROPIEDADES DE LA CONEXION
            Properties props = new Properties();
            props.setProperty("mail.transport.protocol", "smtp");
            props.setProperty("mail.smtp.ssl.protocols", "TLSv1.2");
            props.setProperty("mail.smtp.host", correoHost);
            props.setProperty("mail.smtp.starttls.enable", "true");
            props.setProperty("mail.smtp.port", correoPort);
            props.setProperty("mail.smtp.user", correo);
            props.setProperty("mail.smtp.auth", "true");

            //INSTANCIA DE LA SESSION
            Session session = Session.getInstance(props, null);
            //CUERPO DEL MENSAJE
            MimeMessage mimeMessage = new MimeMessage(session);
            mimeMessage.setFrom(new InternetAddress(correo, applicationProperties.getRazonSocial()));
            mimeMessage.setSubject(correoBD.getAsunto());
            mimeMessage.setSentDate(new Date());
            mimeMessage.addRecipients(Message.RecipientType.TO, InternetAddress.parse(correoBD.getDestinatario()));
            //TEXTO DEL MENSAJE
            MimeBodyPart texto = new MimeBodyPart();
            //texto.setText(mensaje);
            texto.setContent(correoBD.getMensaje(), contentType);
            //CONTENEDOR DE LAS PARTES
            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(texto);
            //ADJUNTAR LOS ARCHIVO EN PARTES
            if (EmailUtils.isNotEmpty(adjuntos)) {
                MimeBodyPart file;
                for (File f : adjuntos) {
                    file = new MimeBodyPart();
                    file.attachFile(f);
                    multipart.addBodyPart(file);
                }
            }
            //AGREGAR MULTIPART EN CUERPO DEL MENSAJE
            mimeMessage.setContent(multipart);
            // ENVIAR MENSAJE
            Transport transport = session.getTransport("smtp");
            transport.connect(correo, correoClave);
            transport.sendMessage(mimeMessage, mimeMessage.getAllRecipients());
            transport.close();
            correoBD.setEnviado(Boolean.TRUE);
            actualizarReenvio(correoBD);
        } catch (MessagingException | IOException ex) {
            correoBD.setEnviado(Boolean.FALSE);
            actualizarReenvio(correoBD);
        }
    }


    public CorreoSettings guardarConfiguraciones(CorreoSettings correoSettings) {
        CorreoSettings bd = correoSettingsRepository.findByCorreo(correoSettings.getCorreo());
        if (bd != null)
            correoSettings.setId(bd.getId());
        correoSettingsRepository.save(correoSettings);
        return correoSettings;
    }

    public CorreoSettings getConfiguraciones() {
        return correoSettingsRepository.findFirstByOrderByIdDesc();
    }

}
