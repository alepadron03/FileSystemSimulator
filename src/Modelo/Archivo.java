/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;
import java.awt.Color;

/**
 *
 * @author alexp
 */
public class Archivo {
    private String nombre;
    private int tamanioEnBloques;
    private int primerBloque; // índice del primer bloque en el disco, -1 si no ha sido  asignado
    private String propietario;
    private boolean publico;
    private boolean esDirectorio;

    public boolean isEsDirectorio() {
        return esDirectorio;
    }

    public void setEsDirectorio(boolean esDirectorio) {
        this.esDirectorio = esDirectorio;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public static int getIndiceColor() {
        return indiceColor;
    }

    public static void setIndiceColor(int indiceColor) {
        Archivo.indiceColor = indiceColor;
    }
    private Color color;
    private static final Color[] COLORES_PREDEFINIDOS={
        new Color(255,150,150), //ROJO CLARO
        new Color(150,255,150), // VERDE CLARO
        new Color(150,150,255), //AZUL CLARO
        new Color(255,255,150), //AMARILLO CLARO
        new Color(150, 255, 255), // ROSA CLARO
        new Color(150,255, 255), // CIAN CLARO
        new Color(200,200,255), //LILA CLARO
        new Color(255,200,150) //NARANJA CLARO
    };
    private static int indiceColor = 0;
   
    public Archivo(String nombre, int tamanioEnBloques, String propietario, boolean publico) {
        this.nombre = nombre;
        this.tamanioEnBloques = tamanioEnBloques;
        this.propietario = propietario;
        this.publico = publico;
        this.primerBloque = -1;
        this.color=obtenerSiguienteColor();
    }
    
    private Color obtenerSiguienteColor() {
        Color color = COLORES_PREDEFINIDOS[indiceColor % COLORES_PREDEFINIDOS.length];
        indiceColor++;
        return color;
    }
    
    
    public boolean esDirectorio() {
        return esDirectorio; // o como se llame tu flag interno
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setTamanioEnBloques(int tamanioEnBloques) {
        this.tamanioEnBloques = tamanioEnBloques;
    }

    public void setPrimerBloque(int primerBloque) {
        this.primerBloque = primerBloque;
    }

    public void setPropietario(String propietario) {
        this.propietario = propietario;
    }

    public void setPublico(boolean publico) {
        this.publico = publico;
    }

    public String getNombre() {
        return nombre;
    }

    public int getTamanioEnBloques() {
        return tamanioEnBloques;
    }

    public int getPrimerBloque() {
        return primerBloque;
    }

    public String getPropietario() {
        return propietario;
    }

    public boolean isPublico() {
        return publico;
    }
    
    
     @Override
    public String toString() {
        return nombre + " (" + tamanioEnBloques + "b)";
    }
    
    public boolean tieneBloques() {
    return primerBloque >= 0;
}
    
    
    
    
}
