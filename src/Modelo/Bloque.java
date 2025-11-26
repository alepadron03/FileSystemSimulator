/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author alexp
 */
public class Bloque {

    
    private final int id;
    private boolean ocupado;
    private int siguiente; // -1 si fin
    private String referencia; 

    
    
    public Bloque(int id) {
        this.id = id;
        this.ocupado = false;
        this.siguiente = -1;
        this.referencia = null;
    }
    
    @Override
    public String toString() {
        return "B" + id + (ocupado ? "[X]" : "[ ]");
    }
    
    public int getId() {
        return id;
    }

    public boolean isOcupado() {
        return ocupado;
    }

    public int getSiguiente() {
        return siguiente;
    }

    public String getReferencia() {
        return referencia;
    }
    
    public void setOcupado(boolean ocupado) {
        this.ocupado = ocupado;
    }

    public void setSiguiente(int siguiente) {
        this.siguiente = siguiente;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }
}
