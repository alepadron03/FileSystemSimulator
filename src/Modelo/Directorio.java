/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;
import Modelo.Archivo;
import java.awt.Color;
import java.util.HashSet;
import java.util.Set;
import Modelo.SistemaArchivos;
import Modelo.Disco;
/**
 *
 * @author alexp
 */
public class Directorio {

    
    private String nombre;
    private Directorio padre;
    
    private final Directorio[] subdirectorios;
    private final Archivo[] archivos;
    private int subCount = 0;
    private int fileCount = 0;
    
    public Directorio(String nombre, Directorio padre, int maxSubdirs, int maxArchivos) {
        this.nombre = nombre;
        this.padre = padre;
        this.subdirectorios = new Directorio[maxSubdirs];
        this.archivos = new Archivo[maxArchivos];
    }
    
    public boolean agregarDirectorio(Directorio d) {
       if (d == null) return false;
        if (subCount >= subdirectorios.length) return false;
        // evitar duplicados por nombre
        if (buscarSubdirectorio(d.getNombre()) != null) return false;
        subdirectorios[subCount++] = d;
        d.padre = this;
        return true;
    }
    
    public boolean removerDirectorio(String nombre) {
       if (nombre == null) return false;
        for (int i = 0; i < subCount; i++) {
            if (subdirectorios[i] != null && subdirectorios[i].getNombre().equals(nombre)) {
                // eliminar recursivamente contenido del subdirectorio antes de remover
                subdirectorios[i].eliminarContenidoRecursivo();
                for (int j = i; j < subCount - 1; j++) subdirectorios[j] = subdirectorios[j + 1];
                subdirectorios[--subCount] = null;
                return true;
            }
        }
        return false;
    }
    
    public boolean agregarArchivo(Archivo a) {
       if (a == null) return false;
        if (fileCount >= archivos.length) return false;
        if (buscarArchivo(a.getNombre()) != null) return false;
        archivos[fileCount++] = a;
        return true;
    }
    
    public boolean removerArchivo(String nombre) {
         if (nombre == null) return false;
        for (int i = 0; i < fileCount; i++) {
            if (archivos[i] != null && archivos[i].getNombre().equals(nombre)) {
                for (int j = i; j < fileCount - 1; j++) archivos[j] = archivos[j + 1];
                archivos[--fileCount] = null;
                return true;
            }
        }
        return false;
    }
    
    
     public Directorio buscarSubdirectorio(String nombre) {
       if (nombre == null) return null;
        for (int i = 0; i < subCount; i++) {
            if (subdirectorios[i] != null && subdirectorios[i].getNombre().equals(nombre)) return subdirectorios[i];
        }
        return null;
    }
     public Archivo buscarArchivo(String nombre) {
       if (nombre == null) return null;
        for (int i = 0; i < fileCount; i++) {
            if (archivos[i] != null && archivos[i].getNombre().equals(nombre)) return archivos[i];
        }
        return null;
    }
    public void eliminarContenidoRecursivo() {
        // eliminar archivos
        for (int i = 0; i < fileCount; i++) archivos[i] = null;
        fileCount = 0;
        // eliminar subdirectorios recursivamente
        for (int i = 0; i < subCount; i++) {
            if (subdirectorios[i] != null) {
                subdirectorios[i].eliminarContenidoRecursivo();
                subdirectorios[i] = null;
            }
        }
        subCount = 0;
    }
    
    public boolean existeArchivo(String nombre) {
        for (Archivo archivo : archivos) {
            if (archivo.getNombre().equals(nombre)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean existeDirectorio(String nombre) {
        for (Directorio subdir : subdirectorios) {
            if (subdir.getNombre().equals(nombre)) {
                return true;
            }
        }
        return false;
    }   
    
    // Devuelve copia de los archivos presentes en este directorio (nivel actual)
    public Archivo[] listarArchivos() {
        Archivo[] res = new Archivo[fileCount];
        if (fileCount > 0) {
            System.arraycopy(archivos, 0, res, 0, fileCount);
        }
        return res;
    }
    
    // Devuelve copia de los subdirectorios presentes en este directorio (nivel actual)
    public Directorio[] listarSubdirectorios() {
        Directorio[] res = new Directorio[subCount];
        if (subCount > 0) {
            System.arraycopy(subdirectorios, 0, res, 0, subCount);
        }
        return res;
    }
    public boolean renombrarArchivo(String nombreActual, String nuevoNombre){
        if(buscarArchivo(nuevoNombre) != null || buscarDirectorio(nuevoNombre) != null){
            return false;
        }
        
        for (int i = 0; i < fileCount; i++) {
            if(archivos[i]!=null && archivos[i].getNombre().equals(nombreActual)){
                Color colorOriginal=archivos[i].getColor();
                
                System.out.println("DEBUG - Renombrando archivo:");
                System.out.println("  Nombre actual: " + archivos[i].getNombre());
                
                System.out.println("  Nuevo nombre: " + nuevoNombre);
                System.out.println("  Color original: " + colorOriginal);
                System.out.println("  Primer bloque: " + archivos[i].getPrimerBloque());
                
                
                archivos[i].setNombre(nuevoNombre);
                archivos[i].setColor(colorOriginal);
                
                
                System.out.println("  Color después: " + archivos[i].getColor());
                
                return true;
            }
        }
        return false;
    }
    
    
    
    public boolean renombrarDirectorio(String nombreActual, String nuevoNombre){
        if(buscarArchivo(nuevoNombre) != null || buscarDirectorio(nuevoNombre) != null){
            return false;
        }
        for (int i = 0; i < subCount; i++) {
            if(subdirectorios[i] != null && subdirectorios[i].getNombre().equals(nombreActual )){
                subdirectorios[i].setNombre(nuevoNombre);
                return true;
            }
            
        }
        return false;
    }
    
   
    
    //para eliminar
    
    public boolean eliminarArchivo(String nombreArchivo, Disco disco) {
        for (int i = 0; i < fileCount; i++) {
            if (archivos[i] != null && archivos[i].getNombre().equals(nombreArchivo)) {
                // Liberar bloques del archivo
                if (archivos[i].getPrimerBloque() != -1) {
                    disco.liberarCadena(archivos[i].getPrimerBloque());
                }
                // Eliminar archivo del array
                for (int j = i; j < fileCount - 1; j++) {
                    archivos[j] = archivos[j + 1];
                }
                archivos[--fileCount] = null;
                return true;
            }
        }
        return false;
    }
    
    //elimina directorios
    public boolean eliminarDirectorio(String nombreDirectorio, Disco disco) {
        for (int i = 0; i < subCount; i++) {
            if (subdirectorios[i] != null && subdirectorios[i].getNombre().equals(nombreDirectorio)) {
                // Eliminar recursivamente el contenido del directorio
                subdirectorios[i].eliminarContenidoRecursivo(disco);
                // Eliminar directorio del array
                for (int j = i; j < subCount - 1; j++) {
                    subdirectorios[j] = subdirectorios[j + 1];
                }
                subdirectorios[--subCount] = null;
                return true;
            }
        }
        return false;
    }
    
    //elimina el contenido del directorio recursivamente
    public void eliminarContenidoRecursivo(Disco disco) {
        // Eliminar todos los archivos
        for (int i = 0; i < fileCount; i++) {
            if (archivos[i] != null && archivos[i].getPrimerBloque() != -1) {
                disco.liberarCadena(archivos[i].getPrimerBloque());
            }
            archivos[i] = null;
        }
        fileCount = 0;
        
        // Eliminar recursivamente todos los subdirectorios
        for (int i = 0; i < subCount; i++) {
            if (subdirectorios[i] != null) {
                subdirectorios[i].eliminarContenidoRecursivo(disco);
                subdirectorios[i] = null;
            }
        }
        subCount = 0;
    }
    
    public Directorio buscarDirectorio(String nombre) {
        for (int i = 0; i < subCount; i++) {
            if (subdirectorios[i] != null && subdirectorios[i].getNombre().equals(nombre)) {
                return subdirectorios[i];
            }
        }
        return null;
    }
    
    /**
     * //Busca un archivo por nombre en este nivel
     */
    public Archivo buscarArchivos(String nombre){
        for (int i = 0; i < fileCount; i++) {
            if(archivos[i]!=null && archivos[i].getNombre().equals(nombre)){
                return archivos[i];
            }
            
        }
        return null;
        
    }
    
    
    
    
    
    
    @Override
    public String toString() { return nombre; }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setPadre(Directorio padre) {
        this.padre = padre;
    }

    public void setSubCount(int subCount) {
        this.subCount = subCount;
    }

    public void setFileCount(int fileCount) {
        this.fileCount = fileCount;
    }
    
    public String getNombre() {
        return nombre;
    }

    public Directorio getPadre() {
        return padre;
    }

    public int getSubCount() {
        return subCount;
    }

    public int getFileCount() {
        return fileCount;
    }
    
}
