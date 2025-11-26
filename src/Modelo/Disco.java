/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author alexp
 */
public class Disco {

   
    private final Bloque[] bloques;
    private int cabezal;
    private boolean direccion;
    private Disco disco;

   
    
    public Disco(int cantidadBloques) {
        this.bloques = new Bloque[cantidadBloques];
        for (int i = 0; i < cantidadBloques; i++) bloques[i] = new Bloque(i);
        this.cabezal = 0;
        this.direccion = true;
        this.disco = disco;
    }

    public Disco getDisco() {
        return disco;
    }

    public void setDisco(Disco disco) {
        this.disco = disco;
    }
    
    public String getArchivoEnBloque(int numeroBloque) {
        if (numeroBloque < 0 || numeroBloque >= bloques.length) {
            return null;
        }
        Bloque bloque = bloques[numeroBloque];
        if (bloque.isOcupado()) {
            return bloque.getReferencia();
        }
        return null;
    }
    
    public String obtenerCadenaBloques(int primerBloque) {
        if (primerBloque == -1) return "No asignado";
        
        int[] indices = obtenerCadenaIndices(primerBloque);
        if (indices.length == 0) return "No asignado";
        
        StringBuilder cadena = new StringBuilder();
        for (int i = 0; i < indices.length; i++) {
            if (i > 0) cadena.append(" -> ");
            cadena.append(indices[i]);
        }
        return cadena.toString();
    }
    
    public int[] getBloquesDeArchivo(String nombreArchivo) {
        // Contar cuántos bloques tiene el archivo
        int count = 0;
        for (int i = 0; i < bloques.length; i++) {
            Bloque bloque = bloques[i];
            if (bloque.isOcupado() && nombreArchivo.equals(bloque.getReferencia())) {
                count++;
            }
        }
        
        // Crear arreglo con los bloques
        int[] bloquesArchivo = new int[count];
        int index = 0;
        for (int i = 0; i < bloques.length; i++) {
            Bloque bloque = bloques[i];
            if (bloque.isOcupado() && nombreArchivo.equals(bloque.getReferencia())) {
                bloquesArchivo[index++] = i;
            }
        }
        
        return bloquesArchivo;
    }
    
    public int getTotalBloques() {
        return bloques.length;
    }
    
    public int contarLibres() {
        int c = 0;
        for (int i = 0; i < bloques.length; i++) if (!bloques[i].isOcupado()) c++;
        return c;
    }
    
    public int getBloquesLibres() {
        int libres = 0;
        for (int i = 0; i < bloques.length; i++) {
            if(!bloques[i].isOcupado()){
                libres++;
            }
            
        }
        return libres;
    }
    
    
    
    public int getBloquesOcupados() {
        return bloques.length - getBloquesLibres();
    }
    
    public int asignarBloquesEncadenados(int n, String referencia) {
        if (n <= 0) return -1;
        if (contarLibres() < n) return -1;

        int[] encontrados = new int[n];
        int found = 0;
        for (int i = 0; i < bloques.length && found < n; i++) {
            if (!bloques[i].isOcupado()) encontrados[found++] = i;
        }

        for (int i = 0; i < found; i++) {
            int idx = encontrados[i];
            Bloque b = bloques[idx];
            b.setOcupado(true);
            b.setReferencia(referencia);
            int siguiente = (i == found - 1) ? -1 : encontrados[i + 1];
            b.setSiguiente(siguiente);
        }

        return encontrados[0];
    }
    
    public void liberarCadena(int primerBloque) {
        int idx = primerBloque;
        while (idx != -1 && idx >= 0 && idx < bloques.length) {
            Bloque b = bloques[idx];
            int sig = b.getSiguiente();
            b.setOcupado(false);
            b.setReferencia(null);
            b.setSiguiente(-1);
            idx = sig;
        }
    }
    
     // retorna un arreglo de índices de la cadena; el tamaño devuelto puede ser menor que capacity
    public int[] obtenerCadenaIndices(int primer) {
        if (primer < 0 || primer >= bloques.length) return new int[0];
        int[] temp = new int[bloques.length];
        int count = 0;
        int idx = primer;
        while (idx != -1 && idx >= 0 && idx < bloques.length) {
            temp[count++] = idx;
            idx = bloques[idx].getSiguiente();
        }
        int[] res = new int[count];
        for (int i = 0; i < count; i++) res[i] = temp[i];
        return res;
    }
    
    public void actualizarNombreArchivoEnBloques(String nombreViejo, String nombreNuevo) {
        for (int i = 0; i < bloques.length; i++) {
            Bloque b = bloques[i];
            if (b.isOcupado() && nombreViejo.equals(b.getReferencia())) {
                b.setReferencia(nombreNuevo);
            }
        }
    }
    
    
    public Bloque[] getBloques() {
        return bloques;
    }
    
    public int getCantidadBloques(){
        return bloques.length;
    }

    public int getCabezal() {
        return cabezal;
    }

    public boolean isDireccion() {
        return direccion;
    }

    public void setCabezal(int cabezal) {
        this.cabezal = cabezal;
    }

    public void setDireccion(boolean direccion) {
        this.direccion = direccion;
    }
    
    public boolean getDireccion() { return direccion; }
    
}
