/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hospitalsusalud;
import java.util.*;
import java.util.Date;

/**
 *
 * @author vvictogo
 */
public class Pacientes {

    private String numeroFicha;
    private String cedula;
    private String nombre;
    private Date fechaLlegada;
    private boolean preferencial;

    /** Constructor de Pacientes. */
    public Pacientes() {
    }

    /** Constructor de Pacientes. */
    public Pacientes(String numeroFicha, String cedula, String nombre, Date fechaLlegada, boolean preferencial) {
        this.numeroFicha = numeroFicha;
        this.cedula = cedula;
        this.nombre = nombre;
        this.fechaLlegada = fechaLlegada;
        this.preferencial = preferencial;
    }

    /** @return numero ficha */
    public String getNumeroFicha() {
        return numeroFicha;
    }

    /** @return fecha llegada */
    public Date getFechaLlegada() {
        return fechaLlegada;
    }

    /** @return cedula */
    public String getCedula() {
        return cedula;
    }

    /** @return nombre */
    public String getNombre() {
        return nombre;
    }

    /** @return true si preferencial */
    public boolean isPreferencial() {
        return preferencial;
    }

    /** Asigna nombre. */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** Asigna cedula. */
    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    /** Asigna numero ficha. */
    public void setNumeroFicha(String numeroFicha) {
        this.numeroFicha = numeroFicha;
    }

    /** Asigna fecha llegada. */
    public void setFechaLlegada(Date fechaLlegada) {
        this.fechaLlegada = fechaLlegada;
    }

    /** Asigna preferencial. */
    public void setPreferencial(boolean preferencial) {
        this.preferencial = preferencial;
    }

}
