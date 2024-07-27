package org.origami.conf;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class ApplicationProperties {

    @Value("${bcbg.rutaReportes}")
    private String rutaReportes;
    @Value("${bcbg.rutaImagenes}")
    private String rutaImagenes;


    public String getRutaReportes() {
        return rutaReportes;
    }

    public String getRutaImagenes() {
        return rutaImagenes;
    }

}
