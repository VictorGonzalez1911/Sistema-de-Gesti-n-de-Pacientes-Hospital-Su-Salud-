package com.mycompany.hospitalsusalud;

/** Genera consecutivos independientes para pacientes regulares y preferenciales. */
public class GestorFichas {
    private int contadorPreferenciales;
    private int contadorRegulares;

    /** Inicializa los dos consecutivos en cero. */
    public GestorFichas() {
        contadorPreferenciales = 0;
        contadorRegulares = 0;
    }

    /** Genera la siguiente ficha preferencial con formato P1, P2, P3... */
    public String generarFichaPreferencial() {
        contadorPreferenciales++;
        return "P" + contadorPreferenciales;
    }

    /** Genera la siguiente ficha regular con formato R1, R2, R3... */
    public String generarFichaRegulares() {
        contadorRegulares++;
        return "R" + contadorRegulares;
    }

    /** @return contador preferenciales */
    public int getContadorPreferenciales() { return contadorPreferenciales; }
    /** Asigna contador preferenciales. */
    public void setContadorPreferenciales(int valor) { contadorPreferenciales = Math.max(0, valor); }
    /** @return contador regulares */
    public int getContadorRegulares() { return contadorRegulares; }
    /** Asigna contador regulares. */
    public void setContadorRegulares(int valor) { contadorRegulares = Math.max(0, valor); }
}
