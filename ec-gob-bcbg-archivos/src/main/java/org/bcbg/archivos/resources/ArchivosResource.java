package org.bcbg.archivos.resources;

import org.apache.pdfbox.io.IOUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.tools.imageio.ImageIOUtil;
import org.bcbg.archivos.config.AppProps;
import org.bcbg.archivos.model.Imagenes;
import org.bcbg.archivos.service.DecryptEncrypt;
import org.bcbg.archivos.util.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.servlet.http.HttpServletResponse;
import org.springframework.core.io.FileSystemResource;
import org.springframework.util.StreamUtils;

@RestController
@RequestMapping("/bcbg/api/")
public class ArchivosResource {

    @Autowired
    private AppProps appProp;
    @Autowired
    private DecryptEncrypt decryptEncrypt;
    @Autowired
    private Utils utils;

    @RequestMapping(value = "/resource/image/{ruta}", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
    public @ResponseBody
    byte[] getImage(@PathVariable String ruta) throws IOException {
        String archivo = utils.replaceRutaArchivo(ruta);
        System.out.println("archivo: " + archivo);
        //decryptEncrypt.decrypt(archivo);
        File initialFile = new File(archivo);
        InputStream targetStream = new FileInputStream(initialFile);
        byte[] bytes = IOUtils.toByteArray(targetStream);
        targetStream.close();
        //decryptEncrypt.encrypt(archivo);
        return bytes;
    }

    /**
     * Se medoifica a que solo devuelva una sola pagina por motivos de que
     * cuando es un documento demasiado grande genera errores
     *
     * @param archivo ruta del archivo a firmar
     * @param pagina numero de la pagina que se firma
     * @return lista d imagenes del documento en pdf
     */
    @RequestMapping(value = "/resource/pdfImagenes/{archivo}/pagina/{pagina}", method = RequestMethod.GET)
    public List<Imagenes> pdfToImagen(@PathVariable String archivo, @PathVariable Integer pagina) {

        String pathFile = utils.replaceRutaArchivo(archivo);
        List<Imagenes> files = new ArrayList<>();
        if (pathFile != null) {
            //decryptEncrypt.decrypt(pathFile);
            String fileName, tempName;
            BufferedImage bim;

            File file = new File(pathFile);
            String nameFile = "imgtemp_" + file.getName().replace(".pdf", "_");
            fileName = appProp.getImagenes() + file.getName().replace(".pdf", "_");

            String url = appProp.getUrlResource() + "resource/image/" + nameFile;
            try (final PDDocument document = PDDocument.load(file)) {
                PDFRenderer pdfRenderer = new PDFRenderer(document);
                //for (int page = 0; page < document.getNumberOfPages(); ++page) {
                Integer page = pagina - 1;//SE RESTA PORQUE CUANDO SE LEE EMPIEZA DESDE CERO
                System.out.println("page: " + pagina);
                PDPage page1 = document.getPage(page);

                bim = pdfRenderer.renderImageWithDPI(page, 50, ImageType.RGB);
                bim = utils.resize(bim, Float.valueOf(page1.getMediaBox().getWidth()).intValue(), Float.valueOf(page1.getMediaBox().getHeight()).intValue());
                tempName = fileName + page + ".png";
                files.add(new Imagenes("Pagina # " + page, url + page + ".png", tempName));
                ImageIOUtil.writeImage(bim, tempName, 50);
                //decryptEncrypt.encrypt(tempName);
                //}
            } catch (IOException e) {
                files.add(new Imagenes("Pagina # 1", appProp.getUrlResource() + "resource/image/sin_resultados.png"));
                e.printStackTrace();
            }
            //decryptEncrypt.encrypt(pathFile);
        } else {
            files.add(new Imagenes("Pagina # 1", appProp.getUrlResource() + "resource/image/sin_resultados.png"));
        }
        return files;
    }

    /**
     * Metodos de verificación para archivos
     *
     * @param archivo ruta = ar_Users-OrigamiEC-Documents-grafi.pdf
     * @return Byte[] pdf
     */
    @RequestMapping(value = "resource/pdf/{archivo}/descarga/{descarga}", method = RequestMethod.GET, produces = "application/pdf")
    public ResponseEntity<byte[]> downloadPDFFile(@PathVariable String archivo, @PathVariable String descarga) {
        System.out.println("archivo: " + archivo);
        String filename = utils.replaceRutaArchivo(archivo);
        System.out.println("filename: " + filename);
        if (!archivo.contains("MANUAL_DE_USUARIO_VENTANILLA_INTELIGENTE")) {
            //decryptEncrypt.decrypt(filename);
            System.out.println("archivo descarga->decrypt: " + filename);
        }
        File file = new File(filename);

        byte[] pdfContents = null;
        try {
            String[] nombreArchivo = archivo.split("_");
            StringBuilder archivoDescarga = new StringBuilder();
            for (int i = 2; i < nombreArchivo.length; i++) {
                archivoDescarga.append(" ").append(nombreArchivo[i]);
            }
            Date dt = new Date();
            System.out.println(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(dt)+" archivoDescarga:"+archivoDescarga);
            System.out.println("path: " + file.getPath());
            pdfContents = Files.readAllBytes(file.toPath());
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", (descarga.equals("DOWNLOAD") ? "attachment" : "inline") + "; filename=" + archivoDescarga);
            System.out.println("Headers: " + headers.toString());
            if (!archivo.contains("MANUAL_DE_USUARIO_VENTANILLA_INTELIGENTE")) {
                //decryptEncrypt.encrypt(filename);
                System.out.println("archivo descarga->encrypt: " + filename);
            }
            return new ResponseEntity<>(pdfContents, headers, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequestMapping(value = "resource/docs/{archivo}/descarga/{descarga}", method = RequestMethod.GET, produces = "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
    public ResponseEntity<byte[]> downloadOfficeFile(@PathVariable String archivo, @PathVariable String descarga) {
        String filename = utils.replaceRutaArchivo(archivo);
        //decryptEncrypt.decrypt(filename);
        File file = new File(filename);
        byte[] pdfContents = null;
        try {
            String[] nombreArchivo = archivo.split("_");
            StringBuilder archivoDescarga = new StringBuilder();
            for (int i = 2; i < nombreArchivo.length; i++) {
                archivoDescarga.append(" ").append(nombreArchivo[i]);
            }
            System.out.println("path " + file.getPath());
            pdfContents = Files.readAllBytes(file.toPath());
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", (descarga.equals("DOWNLOAD") ? "attachment" : "inline") + "; filename=" + archivoDescarga);
            //decryptEncrypt.encrypt(filename);
            return new ResponseEntity<>(pdfContents, headers, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequestMapping(value = "resource/xlxs/{archivo}", method = RequestMethod.GET)
    public ResponseEntity<byte[]> downloadXlxFile(@PathVariable String archivo) {
        String filename = utils.replaceRutaArchivo(archivo);
        //decryptEncrypt.decrypt(filename);
        File file = new File(filename);
        byte[] pdfContents = null;
        try {
            System.out.println("path " + file.getPath());
            pdfContents = Files.readAllBytes(file.toPath());
            HttpHeaders headers = new HttpHeaders();
            System.out.println(file.getName());
            headers.add("Content-Disposition", "attachment" + "; filename=" + file.getName());
            //decryptEncrypt.encrypt(filename);
            return new ResponseEntity<>(pdfContents, headers, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequestMapping(value = "resource/pdf/{archivo}", method = RequestMethod.GET, produces = "application/pdf")
    public ResponseEntity<byte[]> downloadPDFFile(@PathVariable String archivo) {
        String filename = utils.replaceRutaArchivo(archivo);
        //decryptEncrypt.decrypt(filename);
        System.out.println("downloadPDFFile -> decrypt" + filename);
        File file = new File(filename);
        byte[] pdfContents = null;
        try {
            String[] nombreArchivo = archivo.split("_");
            StringBuilder archivoDescarga = new StringBuilder();
            for (int i = 2; i < nombreArchivo.length; i++) {
                archivoDescarga.append(" ").append(nombreArchivo[i]);
            }
            System.out.println("path " + file.getPath());
            pdfContents = Files.readAllBytes(file.toPath());
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "inline" + "; filename=" + archivoDescarga);
           //decryptEncrypt.encrypt(filename);
           System.out.println("downloadPDFFile -> encrypt" + filename);
            return new ResponseEntity<>(pdfContents, headers, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequestMapping(value = "/resource/descargarImage/{ruta}", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<byte[]> descargarImage(@PathVariable String ruta) throws IOException {
        String archivo = utils.replaceRutaArchivo(ruta);
        //decryptEncrypt.decrypt(archivo);
        File initialFile = new File(archivo);
        InputStream targetStream = new FileInputStream(initialFile);
        byte[] bytes = IOUtils.toByteArray(targetStream);
        targetStream.close();
        //decryptEncrypt.encrypt(archivo);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment" + "; filename=" + initialFile.getName());

        return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
    }

    @GetMapping(value = "/resource/zip/{ruta}", produces = "application/zip")
    public ResponseEntity<byte[]> zipDownload(@PathVariable String ruta, HttpServletResponse response) throws IOException {
        String archivo = utils.replaceRutaArchivo(ruta);
        //decryptEncrypt.decrypt(archivo);
        File file = new File(archivo);
        byte[] pdfContents = null;
        try {
            System.out.println("path " + file.getPath());
            pdfContents = Files.readAllBytes(file.toPath());
            HttpHeaders headers = new HttpHeaders();
            System.out.println(file.getName());
            headers.add("Content-Disposition", "attachment" + "; filename=" + file.getName());
            //decryptEncrypt.encrypt(archivo);
            return new ResponseEntity<>(pdfContents, headers, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping(value = "/resource/zip2/{ruta}", produces = "application/zip")
    public ResponseEntity<byte[]> zipDownload2(@PathVariable String ruta, HttpServletResponse response) throws IOException {
        String archivo = utils.replaceRutaArchivo(ruta);
        //decryptEncrypt.decrypt(archivo);
        File file = new File(archivo);
        byte[] pdfContents = null;
        try {
            System.out.println("path " + file.getPath());
            pdfContents = Files.readAllBytes(file.toPath());
            HttpHeaders headers = new HttpHeaders();
            System.out.println(file.getName());
            headers.add("Content-Disposition", "attachment" + "; filename=" + file.getName());
            //decryptEncrypt.encrypt(archivo);
            return new ResponseEntity<>(pdfContents, headers, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
