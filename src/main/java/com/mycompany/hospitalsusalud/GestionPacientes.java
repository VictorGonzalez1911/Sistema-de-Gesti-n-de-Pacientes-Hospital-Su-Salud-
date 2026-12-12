/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hospitalsusalud;
import com.mycompany.hospitalsusalud.ColaPacientes;
import com.mycompany.hospitalsusalud.Pacientes;
import java.util.Date;
/**
 *
 * @author vvictogo
 */
public class GestionPacientes {
    private ColaPacientes colaRegular;
    private ColaPacientes colaPreferencial;
    private GestorFichas gestorDeFichas;

    // Cuenta cuantos preferenciales seguidos se han atendido, para aplicar
    // la regla de 2 preferenciales : 1 regular (PB-07 a PB-09, Persona 2).
    private int preferencialesAtendidosSeguidos;

    /** Constructor de GestionPacientes. */
    public GestionPacientes() {
        this.colaRegular = new ColaPacientes();
        this.colaPreferencial = new ColaPacientes();
        this.gestorDeFichas = new GestorFichas();
        this.preferencialesAtendidosSeguidos = 0;
    }
    /**
     * Retira el primer paciente regular.
     * @return paciente retirado
     * @throws Exception si la cola esta vacia
     */
    public Pacientes retirarPacienteRegular()throws Exception{
        return colaRegular.desencolar();
    }
    /**
     * Retira el primer paciente preferencial.
     * @return paciente retirado
     * @throws Exception si la cola esta vacia
     */
    public Pacientes retirarPacientePreferencial() throws Exception{
        return colaPreferencial.desencolar();
    }
    /**
     * Asigna ficha y fecha de llegada, y encola al paciente.
     * @param paciente paciente a registrar
     */
    public void registrarPaciente(Pacientes paciente){
        paciente.setFechaLlegada(new Date());
   if (paciente.isPreferencial()) {
        String ficha = gestorDeFichas.generarFichaPreferencial();
        paciente.setNumeroFicha(ficha);
        colaPreferencial.encolar(paciente);
    } else {
        String ficha = gestorDeFichas.generarFichaRegulares();
        paciente.setNumeroFicha(ficha);
        colaRegular.encolar(paciente);
    }
}
    /** Imprime la cola de pacientes regulares. */
    public void mostrarColaRegular(){
        colaRegular.imprimirCola();
    }
    /** Imprime la cola de pacientes preferenciales. */
    public void mostrarColaPreferencia(){
        colaPreferencial.imprimirCola();
    }
    /** @return ficha del primer regular o null */
    public String seleccionarFichaRegular(){
        if (!colaRegular.estaVacia()){
            return colaRegular.getFrente().getPaciente().getNumeroFicha();

        }
        return null;
    }
    /** @return ficha del primer preferencial o null */
    public String seleccionarFichaPreferencial(){
        if (!colaPreferencial.estaVacia()){
            return colaPreferencial.getFrente().getPaciente().getNumeroFicha();

        }
        return null;
    }

    /**
     * Atiende al siguiente paciente aplicando la regla de 2 pacientes
     * preferenciales por cada 1 regular (PB-08), respetando el orden FIFO
     * dentro de cada cola (PB-07, PB-09). Logica original de Persona 2,
     * adaptada aqui para trabajar sobre las colas de Persona 1.
     *
     * @return el paciente atendido, o null si ambas colas estan vacias
     */
    public Pacientes atenderSiguiente() throws Exception {
        boolean hayPreferencial = !colaPreferencial.estaVacia();
        boolean hayRegular = !colaRegular.estaVacia();

        if (!hayPreferencial && !hayRegular) {
            return null;
        }

        Pacientes atendido;
        if (!hayPreferencial) {
            atendido = colaRegular.desencolar();
            preferencialesAtendidosSeguidos = 0;
        } else if (!hayRegular) {
            atendido = colaPreferencial.desencolar();
            preferencialesAtendidosSeguidos++;
        } else if (preferencialesAtendidosSeguidos < 2) {
            atendido = colaPreferencial.desencolar();
            preferencialesAtendidosSeguidos++;
        } else {
            atendido = colaRegular.desencolar();
            preferencialesAtendidosSeguidos = 0;
        }
        return atendido;
    }

    /**
     * Busca un paciente por numero de ficha en ambas colas y lo elimina sin
     * alterar el orden de los demas (PB-12, PB-13 - Persona 3).
     *
     * @param numeroFicha ficha del paciente que abandona la cola
     * @return el paciente eliminado, o null si la ficha no existe en ninguna cola
     */
    public Pacientes eliminarPacientePorFicha(String numeroFicha) {
        if (numeroFicha == null || numeroFicha.trim().isEmpty()) {
            return null;
        }
        Pacientes paciente = colaRegular.eliminarPorFicha(numeroFicha);
        if (paciente == null) {
            paciente = colaPreferencial.eliminarPorFicha(numeroFicha);
        }
        return paciente;
    }
    /** @return cola regular */
    public ColaPacientes getColaRegular() { return colaRegular; }
    /** Asigna cola regular. */
    public void setColaRegular(ColaPacientes colaRegular) { this.colaRegular = colaRegular; }
    /** @return cola preferencial */
    public ColaPacientes getColaPreferencial() { return colaPreferencial; }
    /** Asigna cola preferencial. */
    public void setColaPreferencial(ColaPacientes colaPreferencial) { this.colaPreferencial = colaPreferencial; }
    /** @return gestor de fichas */
    public GestorFichas getGestorDeFichas() { return gestorDeFichas; }
    /** Asigna gestor de fichas. */
    public void setGestorDeFichas(GestorFichas gestorDeFichas) { this.gestorDeFichas = gestorDeFichas; }
    /** @return preferenciales atendidos seguidos */
    public int getPreferencialesAtendidosSeguidos() { return preferencialesAtendidosSeguidos; }
    /** Asigna preferenciales atendidos seguidos. */
    public void setPreferencialesAtendidosSeguidos(int cantidad) {
        this.preferencialesAtendidosSeguidos = Math.max(0, Math.min(2, cantidad));
    }
}
