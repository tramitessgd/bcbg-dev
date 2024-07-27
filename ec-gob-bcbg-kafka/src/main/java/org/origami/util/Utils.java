package org.origami.util;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class Utils {

    public static String getDate(Date fecha) {
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        return dateFormat.format(fecha);
    }

    public static String dateFormatPattern(String pattern, Date fechaFin) {
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        return sdf.format(fechaFin);
    }

    public static Map getUrlsImagenes(String rutaImagenes) {
        Map map = new HashMap();
        map.put("HEADER_URL", rutaImagenes + "cabecera.png");
        map.put("WATERMARK_URL", rutaImagenes + "marca_agua.png");
        map.put("FOOTER_URL", rutaImagenes + "pie_pagina.png");
        return map;
    }

    public static String armarRutaJasper(String nombre, String rutaReporte) {
        return rutaReporte + nombre + ".jasper";
    }

    /*
    A la fecha actual se le restan 5 hora para que en mongo se guarden bien
     */

    public static Date getFechaMongo() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date()); // Configuramos la fecha DE HOY
        calendar.add(Calendar.HOUR, -5);  // numero de horas a añadir, o restar en caso de horas<0
        return calendar.getTime(); // Devuelve el objeto Date con las nuevas horas añadidas
    }

    public static Date getFechaMongo(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date); // Configuramos la fecha DE HOY
        calendar.add(Calendar.HOUR, -5);  // numero de horas a añadir, o restar en caso de horas<0
        return calendar.getTime(); // Devuelve el objeto Date con las nuevas horas añadidas
    }

    public static Date stringTodate(String s) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(s);
        } catch (Exception e) {
            e.printStackTrace();
            return new Date();
        }
    }

    public static Date addDays(Date date, int days) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE, days); //minus number would decrement the days
        return cal.getTime();
    }
    
    
    public static boolean isEmptyString(String l) {
        return l == null || l.trim().isEmpty();
    }

    public static boolean isNotEmptyString(String l) {
        return !Utils.isEmptyString(l);
    }


}
