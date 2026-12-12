package com.mycompany.hospitalsusalud;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Carga expedientes desde el JSON del profesor. Acepta el formato oficial
 * (arreglo raiz con CEDULA, NOMBRE, EDAD, GENERO, CITAS[FECHA, MEDICO, DIAGNOSTICO],
 * MEDICAMENTOS[FECHA, MEDICAMENTO]) y tambien este formato alterno:
 * {"pacientes":[{"cedula":"...","nombre":"...","edad":30,"genero":"...",
 * "citas":[{"fecha":"2026-01-01 10:00:00","doctor":"...","diagnostico":"..."}],
 * "medicamentos":[{"fechaPrescripcion":"2026-01-01 10:00:00","nombre":"..."}]}]}
 *
 * El lector procesa objetos enlazados mediante String y no utiliza arreglos,
 * mapas ni listas de colecciones de Java.
 */
public class JsonExpedienteLoader {

    /** Constructor del lector de expedientes JSON. */
    public JsonExpedienteLoader() { }

    /**
     * Lee el archivo y agrega al ABB los expedientes y sus historiales.
     * @param ruta ruta del archivo JSON
     * @param arbol ABB donde se insertan los expedientes
     * @return cantidad de pacientes cargados
     * @throws IOException si el archivo no se puede leer
     */
    public int cargar(String ruta, ArbolExpedientes arbol) throws IOException {
        if (ruta == null || ruta.trim().isEmpty()) throw new IllegalArgumentException("Indique la ruta del JSON.");
        if (arbol == null) throw new IllegalArgumentException("El ABB es obligatorio.");
        StringBuilder contenido = new StringBuilder();
        try (BufferedReader lector = new BufferedReader(new FileReader(ruta, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) contenido.append(linea);
        }
        String json = contenido.toString();
        String pacientes = extraerContenidoArreglo(json, "pacientes");
        // Formato oficial del profesor: el archivo es directamente un arreglo [ {...}, {...} ]
        if (pacientes.isEmpty()) {
            int inicio = json.indexOf('[');
            int fin = json.lastIndexOf(']');
            if (inicio >= 0 && fin > inicio) {
                pacientes = json.substring(inicio + 1, fin);
            }
        }
        int cargados = 0;
        int posicion = 0;
        String objeto;
        while ((objeto = siguienteObjeto(pacientes, posicion)) != null) {
            posicion = posicionDespuesDeObjeto(pacientes, posicion);
            String cedula = campo(objeto, "cedula");
            String nombre = campo(objeto, "nombre");
            String genero = campo(objeto, "genero");
            String edadTexto = campo(objeto, "edad");
            if (cedula == null || nombre == null || edadTexto == null) continue;
            int edad;
            try { edad = Integer.parseInt(edadTexto); }
            catch (NumberFormatException ex) { continue; }
            Expediente expediente = new Expediente(cedula, nombre, edad, genero == null ? "No especificado" : genero);
            cargarCitas(objeto, expediente);
            cargarMedicamentos(objeto, expediente);
            arbol.insertar(expediente);
            cargados++;
        }
        return cargados;
    }

    private void cargarCitas(String paciente, Expediente expediente) {
        String arreglo = extraerContenidoArreglo(paciente, "citas");
        if (arreglo.isEmpty()) arreglo = extraerContenidoArreglo(paciente, "historicoCitas");
        int posicion = 0;
        String objeto;
        while ((objeto = siguienteObjeto(arreglo, posicion)) != null) {
            posicion = posicionDespuesDeObjeto(arreglo, posicion);
            String fecha = campo(objeto, "fecha");
            String doctor = campo(objeto, "doctor");
            if (doctor == null) doctor = campo(objeto, "medico");
            String diagnostico = campo(objeto, "diagnostico");
            if (doctor != null && diagnostico != null) {
                expediente.getHistoricoCitas().insertar(new Cita(fecha(fecha), doctor, diagnostico));
            }
        }
    }

    private void cargarMedicamentos(String paciente, Expediente expediente) {
        String arreglo = extraerContenidoArreglo(paciente, "medicamentos");
        if (arreglo.isEmpty()) arreglo = extraerContenidoArreglo(paciente, "historicoMedicamentos");
        int posicion = 0;
        String objeto;
        while ((objeto = siguienteObjeto(arreglo, posicion)) != null) {
            posicion = posicionDespuesDeObjeto(arreglo, posicion);
            String fecha = campo(objeto, "fechaPrescripcion");
            if (fecha == null) fecha = campo(objeto, "fecha");
            String nombre = campo(objeto, "nombre");
            if (nombre == null) nombre = campo(objeto, "medicamento");
            if (nombre != null) {
                expediente.getHistoricoMedicamentos().insertar(new Medicamento(fecha(fecha), nombre));
            }
        }
    }

    private Timestamp fecha(String valor) {
        if (valor == null || valor.trim().isEmpty()) return new Timestamp(System.currentTimeMillis());
        String normalizada = valor.trim().replace('T', ' ');
        if (normalizada.endsWith("Z")) normalizada = normalizada.substring(0, normalizada.length() - 1);
        try { return Timestamp.valueOf(normalizada); }
        catch (IllegalArgumentException ex) {
            try { return Timestamp.valueOf(normalizada.substring(0, 19)); }
            catch (RuntimeException otra) { return new Timestamp(System.currentTimeMillis()); }
        }
    }

    private String campo(String objeto, String nombre) {
        Pattern patron = Pattern.compile("\"" + Pattern.quote(nombre) + "\"\\s*:\\s*(\"((?:\\\\.|[^\"])*)\"|[^,}\\s]+)",
                Pattern.CASE_INSENSITIVE);
        Matcher matcher = patron.matcher(objeto);
        if (!matcher.find()) return null;
        String valor = matcher.group(2) != null ? matcher.group(2) : matcher.group(1);
        if (valor.startsWith("\"") && valor.endsWith("\"")) valor = valor.substring(1, valor.length() - 1);
        return valor.replace("\\\"", "\"").replace("\\n", "\n").replace("\\\\", "\\");
    }

    private String extraerContenidoArreglo(String texto, String clave) {
        Pattern patron = Pattern.compile("\"" + Pattern.quote(clave) + "\"\\s*:\\s*\\[", Pattern.CASE_INSENSITIVE);
        Matcher matcher = patron.matcher(texto);
        if (!matcher.find()) return "";
        int inicio = matcher.end();
        int profundidad = 1;
        boolean comillas = false;
        boolean escape = false;
        int i = inicio;
        while (i < texto.length()) {
            char c = texto.charAt(i);
            if (escape) escape = false;
            else if (c == '\\' && comillas) escape = true;
            else if (c == '"') comillas = !comillas;
            else if (!comillas && c == '[') profundidad++;
            else if (!comillas && c == ']' && --profundidad == 0) return texto.substring(inicio, i);
            i++;
        }
        return "";
    }

    private String siguienteObjeto(String texto, int desde) {
        int inicio = texto.indexOf('{', desde);
        if (inicio < 0) return null;
        int profundidad = 0;
        boolean comillas = false;
        boolean escape = false;
        for (int i = inicio; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (escape) escape = false;
            else if (c == '\\' && comillas) escape = true;
            else if (c == '"') comillas = !comillas;
            else if (!comillas && c == '{') profundidad++;
            else if (!comillas && c == '}' && --profundidad == 0) return texto.substring(inicio, i + 1);
        }
        return null;
    }

    private int posicionDespuesDeObjeto(String texto, int desde) {
        int inicio = texto.indexOf('{', desde);
        if (inicio < 0) return texto.length();
        int profundidad = 0;
        boolean comillas = false;
        boolean escape = false;
        for (int i = inicio; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (escape) escape = false;
            else if (c == '\\' && comillas) escape = true;
            else if (c == '"') comillas = !comillas;
            else if (!comillas && c == '{') profundidad++;
            else if (!comillas && c == '}' && --profundidad == 0) return i + 1;
        }
        return texto.length();
    }
}
