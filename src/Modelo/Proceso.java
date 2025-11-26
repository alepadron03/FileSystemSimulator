/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;
import Modelo.Archivo;


/**
 *
 * @author alexp
 */
public class Proceso {

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public String getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(String solicitante) {
        this.solicitante = solicitante;
    }

    public int getProgreso() {
        return progreso;
    }

    public void setProgreso(int progreso) {
        this.progreso = progreso;
    }

    public boolean isPublico() {
        return publico;
    }

    public void setPublico(boolean publico) {
        this.publico = publico;
    }

    public int[] getCadenaObjetivo() {
        return cadenaObjetivo;
    }

    public void setCadenaObjetivo(int[] cadenaObjetivo) {
        this.cadenaObjetivo = cadenaObjetivo;
    }

   
    public enum Estado { NUEVO, LISTO, EJECUTANDO, BLOQUEADO, TERMINADO }
    public enum TipoOperacion {CREAR, LEER,ACTUALIZAR,ELIMINAR};
    private final String id;
    private String rutaDestino;
    
    private String solicitante;
    private int progreso=0;
    private boolean publico;
    private int[] cadenaObjetivo;
    
    
    public final TipoOperacion operacion;
    private Estado estado;
   
    private Directorio directorio;
   
    private int bloqueObjetivo;
    private boolean esDirectorio=false;
    
    private final String creador;
    private Archivo archivo;
    private String nombreDirectorio;
    
    
    
    public Proceso(String id,TipoOperacion operacion, String rutaDestino, String creador, Archivo archivo) {
        this.id = id;
        this.operacion=operacion;
        this.creador = creador;
        this.estado = Estado.NUEVO;
        this.bloqueObjetivo=-1;
        this.archivo=archivo;
        this.rutaDestino = (rutaDestino == null || rutaDestino.trim().isEmpty()) ? "root" : rutaDestino;
        this.directorio=null;
        this.nombreDirectorio=nombreDirectorio;
    }   

    public void setRutaDestino(String rutaDestino) {
        this.rutaDestino = rutaDestino;
    }
    
    public void setNombreDirectorio(String nombreDirectorio) {
        this.nombreDirectorio = nombreDirectorio;
    }
    
    public String getNombreDirectorio() {
        return nombreDirectorio;
    }

    public void setDirectorio(Directorio directorio) {
        this.directorio = directorio;
    }
    public void setEsDirectorio(boolean esDirectorio) {
        this.esDirectorio = esDirectorio;
    }
    
    public boolean esDirectorio() {
        return esDirectorio;
    }
    
    
    public Directorio getDirectorio() {
        return directorio;
    }

    public int getBloqueObjetivo() {
        return bloqueObjetivo;
    }
    
    public String getRutaDestino() {
        return (rutaDestino == null) ? "root" : rutaDestino;
    }

    public Archivo getArchivo() {
        return archivo;
    }

    public void setBloqueObjetivo(int bloqueObjetivo) {
        this.bloqueObjetivo = bloqueObjetivo;
    }

    public void setArchivo(Archivo archivo) {
        this.archivo = archivo;
    }

    public TipoOperacion getOperacion() {
        return operacion;
    }
     public String getId() {
        return id;
    }

    public Estado getEstado() {
        return estado;
    }

    

    public String getCreador() {
        return creador;
    }
   @Override
    public String toString() {
        return String.format("%s (%s) - %s - Archivo %s", id, estado, operacion, archivo!=null? archivo.getNombre(): "N/A"); 
    }
}
