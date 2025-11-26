/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.Random;

import Modelo.Proceso;
import Modelo.Archivo;
import java.io.BufferedReader;
import java.io.FileReader;



// Para manejar archivos

import java.io.FileWriter;
import java.io.PrintWriter;

import java.io.IOException;

/**
 *
 * @author alexp
 */
public class SistemaArchivos {
    private Directorio raiz;
    private Disco disco;
    private ColaProcesos colaProcesos;
    
  
    private Usuario usuarioActual;
    private boolean modoAdmin;
    private int contadorProcesos;
    private Proceso ultimoProcesoBloqueado;

    public static int getBloques_Disco() {
        return Bloques_Disco;
    }

    public static String getUsuario_Por_Defecto() {
        return Usuario_Por_Defecto;
    }

    public static int getMax_subdirectorios() {
        return Max_subdirectorios;
    }

    public static int getMax_Archivos() {
        return Max_Archivos;
    }
    
    
    private static final int Bloques_Disco=36;
    private static final String Usuario_Por_Defecto="usuario";
    private static final int Max_subdirectorios=20;
    private static final int Max_Archivos=40;

    
    
    public SistemaArchivos(){
        this.disco = new Disco(Bloques_Disco);
        this.raiz = new Directorio("root", null,Max_subdirectorios, Max_Archivos);
        this.colaProcesos = new ColaProcesos(50,disco);
        this.usuarioActual = usuarioActual;
     
        this.modoAdmin = false;
        this.contadorProcesos = 1;
        this.ultimoProcesoBloqueado = null;
        
        
    }

    public boolean puedeEjecutarProceso(Proceso proceso){
        if(modoAdmin){
            return true;
        }
        if(proceso.getArchivo()!=null){
            Archivo archivo=proceso.getArchivo();
            boolean puedeLeer=archivo.getPropietario().equals(usuarioActual)|| archivo.isPublico();
            
            if (proceso.getOperacion()==Proceso.TipoOperacion.ACTUALIZAR || proceso.getOperacion()==Proceso.TipoOperacion.ELIMINAR){
                return archivo.getPropietario().equals(usuarioActual);
            }
            return puedeLeer;
        }
        return true;
    }
    
    public boolean simularPaso(){
        Proceso siguiente=colaProcesos.obtenerSiguiente();
        if(siguiente==null){
            System.out.println("No hay procesos en la cola");
            return false;
        }
        if(!puedeEjecutarProceso(siguiente)){
            System.out.println("Usuario" + usuarioActual +"no tiene permisos para: " + siguiente);

            siguiente.setEstado(Proceso.Estado.BLOQUEADO);
            ultimoProcesoBloqueado=siguiente;
            return false;
        }

        siguiente.setEstado(Proceso.Estado.EJECUTANDO);
        boolean exito=false;

        try{
            switch(siguiente.getOperacion()){
                case CREAR:
                    exito=ejecutarCrear(siguiente);
                    break;
                case LEER:
                    exito=ejecutarLeer(siguiente);
                    break;
                case ACTUALIZAR:
                    exito=ejecutarActualizar(siguiente);
                    break;
            }
            if(siguiente.getOperacion() == Proceso.TipoOperacion.CREAR &&
                siguiente.getProgreso() >= siguiente.getArchivo().getTamanioEnBloques()){
                siguiente.setEstado(Proceso.Estado.TERMINADO);
                System.out.println("Proceso compleatdo: "+ siguiente);
                ultimoProcesoBloqueado=null;


            }if (siguiente.getOperacion() == Proceso.TipoOperacion.LEER &&
                siguiente.getProgreso() >= siguiente.getCadenaObjetivo().length) {
                siguiente.setEstado(Proceso.Estado.TERMINADO);
                System.out.println("Lectura completada: " + siguiente);
            }
            if (siguiente.getOperacion() == Proceso.TipoOperacion.ELIMINAR &&
                siguiente.getProgreso() >= siguiente.getCadenaObjetivo().length) {
                siguiente.setEstado(Proceso.Estado.TERMINADO);
                System.out.println("Eliminación completada: " + siguiente);
            }


        }catch(Exception e){
            System.out.println("Error ejecutando proceso: " + e.getMessage());
            siguiente.setEstado(Proceso.Estado.BLOQUEADO);
            exito= false;
        }
        return exito;
    
    
    }    
    private boolean ejecutarCrear(Proceso proceso){
        Archivo archivo=proceso.getArchivo();
        if (archivo == null) return false;
        
        if (proceso.getProgreso() == 0) {
            if (disco.contarLibres() < archivo.getTamanioEnBloques()) {
                System.out.println("No hay espacio para crear: " + archivo.getNombre());
                return false;
            }
            int primerBloque = disco.asignarBloquesEncadenados(archivo.getTamanioEnBloques(), archivo.getNombre());
            archivo.setPrimerBloque(primerBloque);
            proceso.setCadenaObjetivo(disco.obtenerCadenaIndices(primerBloque));
        }

        int idx = proceso.getProgreso();
        int[] cadena = proceso.getCadenaObjetivo();
        if (idx < cadena.length) {
            int bloque = cadena[idx];
            System.out.println("Asignado bloque " + bloque + " a " + archivo.getNombre());
            proceso.setProgreso(idx + 1);
            return true;
        }
        return false;
    }

            
   
    
   
    
    private boolean ejecutarLeer(Proceso proceso){
        
        if(proceso.getArchivo()!=null){
            Archivo archivo=proceso.getArchivo();
            if(archivo.getPrimerBloque()==-1){
                System.out.println("Archivo no tiene bloques asignados: " + archivo.getNombre());
                return false;
            }
            int[] bloques= disco.obtenerCadenaIndices(archivo.getPrimerBloque());
            System.out.println("letendo archivo: " + archivo.getNombre() + "desde bloques: " + java.util.Arrays.toString(bloques));
            simularRetardo();
            return true;
        }
        return false;
    }
    
    //guarda el estado 
    
   
    private String construirRutaPadre(String[] partes) {
        if (partes.length <= 1) return "root";
        
        String rutaPadre = "";
        for (int i = 0; i < partes.length - 1; i++) {
            if (i > 0) rutaPadre += "/";
            rutaPadre += partes[i];
        }
        
        return rutaPadre.isEmpty() ? "root" : rutaPadre;
    }
    //elimina un archivo o directorio por ruta completa
        
    public boolean elimnarElemento(String ruta){
        if(ruta==null || ruta.isEmpty() || ruta.equals("root")){
            System.out.println("No se puede eliminar la raiz o ruta invalida");
            return false;
        }
        
        String[] partes=dividirRuta(ruta);
        if(partes.length==0) return false;
        
        String nombreElemento=partes[partes.length -1];
        String rutaPadre=construirRutaPadre(partes);
        
        Directorio directorioPadre= buscarDirectorioPorRuta(rutaPadre);
        if(directorioPadre==null){
            System.out.println("Directorio padre no encontrado " + rutaPadre);
            return false;
        }
        
        Archivo archivo=directorioPadre.buscarArchivo(nombreElemento);
        if(archivo!=null){
            System.out.println("Elimnando archivo: " + nombreElemento);
            return directorioPadre.eliminarArchivo(nombreElemento, disco);
        }
        
        Directorio directorio=directorioPadre.buscarDirectorio(nombreElemento);
        if(directorio!=null){
            System.out.println("Eliminando directorio: " + nombreElemento);
            return directorioPadre.eliminarDirectorio(nombreElemento, disco);
        }
        System.out.println("Elemento no encontrado: "+ nombreElemento);
        return false;
       
    }
    
    private String[] dividirRuta(String ruta){
        int count=1;
        for (int i = 0; i < ruta.length(); i++) {
            if (ruta.charAt(i) == '/') count++;
            
        }
        String[] partes=new String[count];
        int start=0;
        int index=0;
        
        for (int i = 0; i < ruta.length(); i++) {
            if(ruta.charAt(i) == '/'){
                if(start <i){
                    partes[index++]=ruta.substring(start,i);
                }
                start=i+1;
            }
        }
        if(start < ruta.length()){
            partes[index++]=ruta.substring(start);
        }
        
        String[] resultado=new String[index];
        for (int i = 0; i < index; i++) {
            resultado[i]=partes[i];
            
        }
        return resultado;
    }
    
    public String obtenerTipoElemento(String ruta){
        if (ruta.equals("root")) return "directorio";
        String[] partes = dividirRuta(ruta);
        
        if (partes.length == 0) return "no encontrado";
        
        String nombreElemento = partes[partes.length - 1];
        String rutaPadre = construirRutaPadre(partes);
        
        Directorio directorioPadre = buscarDirectorioPorRuta(rutaPadre);
        if (directorioPadre == null) return "no encontrado";
        
        if(directorioPadre.buscarArchivo(nombreElemento)!=null) return "archivo";
        if(directorioPadre.buscarDirectorio(nombreElemento)!=null) return "directorio";
        return "no encontrado";
        
    }
    
    
    
    private boolean ejecutarActualizar(Proceso proceso) {
        if (proceso.getArchivo() != null) {
            Archivo archivo = proceso.getArchivo();

            // Para actualizar, necesitamos bloques existentes
            if (archivo.getPrimerBloque() == -1) {
                System.out.println("No se puede actualizar archivo sin bloques: " + archivo.getNombre());
                return false;
            }

            System.out.println("  Actualizando archivo: " + archivo.getNombre());

            // Simular tiempo de actualización
            simularRetardo();
            return true;
        }

        return false;
    
        
    }
   
     
   
    

    private void liberarBloquesDirectorio(Directorio directorio) {
        // Liberar archivos de este directorio
        Archivo[] archivos = directorio.listarArchivos();
        for (Archivo archivo : archivos) {
            if (archivo.getPrimerBloque() != -1) {
                disco.liberarCadena(archivo.getPrimerBloque());
                archivo.setPrimerBloque(-1);
            }
        }

        // Liberar recursivamente subdirectorios
        Directorio[] subdirectorios = directorio.listarSubdirectorios();
        for (Directorio subdir : subdirectorios) {
            liberarBloquesDirectorio(subdir);
        }
    }
    
    public String[] listarRutasDirectorios() {
    // Supongamos que tienes pocos directorios, máximo 10
        String[] rutas = new String[10];
        int contador = 0;
        contador = recorrerDirectorios(raiz, "", rutas, contador);
        // recortar arreglo si sobran espacios vacíos
        String[] resultado = new String[contador];
        for (int i = 0; i < contador; i++) {
            resultado[i] = rutas[i];
        }
        return resultado;
    }
    
    private int recorrerDirectorios(Directorio dir, String ruta, String[] rutas, int contador) {
        String actual = ruta.isEmpty() ? dir.getNombre() : ruta + "/" + dir.getNombre();
        rutas[contador++] = actual;
        Directorio[] subs = dir.listarSubdirectorios();
        for (int i = 0; i < subs.length; i++) {
            contador = recorrerDirectorios(subs[i], actual, rutas, contador);
        }
        return contador;
    }

    private void simularRetardo() {
        try {
            Thread.sleep(100 + new Random().nextInt(200)); // 100-300ms
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    public Directorio buscarDirectorioPorRuta(String ruta) {
    // Dividir la ruta en partes usando "/"
        if (ruta==null || ruta.isEmpty()) return raiz;
        if(ruta.equals("root")) return raiz;
        String normalizada = ruta.replace('\\', '/');
        String[] partes = normalizada.split("/");
    
        int inicio= (partes.length>0 && partes[0].equals("root"))? 1:0;
        
        Directorio actual=raiz;
        
        for (int i = inicio; i < partes.length; i++) {
            String nombre=partes[i];
            Directorio[] subdirs=actual.listarSubdirectorios();
            boolean encontrado = false;
            
            for (int j = 0; j < subdirs.length; j++) {
                if(subdirs[j].getNombre().equals(nombre)){
                    actual=subdirs[j];
                    encontrado=true;
                    break;
                }
                
            }
            if(!encontrado) return null;   
        }
        return actual;
    }   
    
    public Archivo[] obtenerTodosLosArchivos(){
      Archivo[] tempArchivos = new Archivo[Max_Archivos]; // Arreglo temporal grande
        int count = obtenerArchivosRecursivamente(raiz, tempArchivos, 0);
        
        // Crear arreglo del tamaño exacto
        Archivo[] archivos = new Archivo[count];
        for (int i = 0; i < count; i++) {
            archivos[i] = tempArchivos[i];
        }
        return archivos;  
    }
    
    private int obtenerArchivosRecursivamente(Directorio directorio, Archivo[] archivos, int index){
        // Agregar archivos de este directorio
        Archivo[] archivosDir = directorio.listarArchivos();
        for (int i = 0; i < archivosDir.length; i++) {
            if (index < archivos.length) {
                archivos[index] = archivosDir[i];
                index++;
            }
        }
        
        // Recursivamente en subdirectorios
        Directorio[] subdirs = directorio.listarSubdirectorios();
        for (int i = 0; i < subdirs.length; i++) {
            index = obtenerArchivosRecursivamente(subdirs[i], archivos, index);
        }
        
        return index;
    }
    
    public Archivo buscarArchivoPorNombre(String nombreArchivo){
         return buscarArchivoEnDirectorio(raiz, nombreArchivo);
    }
    
    public Archivo buscarArchivoEnDirectorio(Directorio directorio, String nombreArchivo){
       Archivo[] archivosDir= directorio.listarArchivos();
        for (int i = 0; i < archivosDir.length; i++) {
            if(archivosDir[i].getNombre().equals(nombreArchivo)){
                return archivosDir[i];
            }
        }
        Directorio[] subdirs=directorio.listarSubdirectorios();
        for (int i = 0; i < subdirs.length; i++) {
            Archivo encontrado=buscarArchivoEnDirectorio(subdirs[i], nombreArchivo);
            if(encontrado!=null){
                return encontrado;
            }
        }
        return null;
    }
    
   
    
    public boolean eliminarDirectorio(Directorio directorio) {
        if (!modoAdmin) {
            System.out.println(" Solo el administrador puede eliminar directorios");
            return false;
        }
        
        // Liberar bloques de todos los archivos en el directorio
        liberarBloquesDirectorio(directorio);
        
        // Remover del directorio padre
        if (directorio.getPadre() != null) {
            boolean exito = directorio.getPadre().removerDirectorio(directorio.getNombre());
            if (exito) {
                System.out.println(" Directorio eliminado: " + directorio.getNombre());
            } else {
                System.out.println(" No se pudo eliminar el directorio: " + directorio.getNombre());
            }
            return exito;
        }
        
        return false;
    }
    
    public boolean renombrarElemntos(String ruta, String nuevoNombre){
        System.out.println("Debug - renombrarElemento - ruta: " + ruta + ", Nuevo nombre: " + nuevoNombre);
        
        if(ruta == null || ruta.isEmpty() || ruta.equals("root")){
            System.out.println("No se puede renombrar la raiz o ruta invalida");
            return false;
        }
        if(nuevoNombre == null || nuevoNombre.trim().isEmpty()){
            System.out.println("El nuevo nombre no puede estar vacio");
            return false;
        }
        nuevoNombre=nuevoNombre.trim();
        
        String[] partes = dividirRuta(ruta);
        if (partes.length == 0) return false;
        
        String nombreActual = partes[partes.length - 1];
        String rutaPadre = construirRutaPadre(partes);
        
        System.out.println("DEBUG - Nombre actual: " + nombreActual);
        System.out.println("DEBUG - Ruta padre: " + rutaPadre);
        
        Directorio directorioPadre = buscarDirectorioPorRuta(rutaPadre);
        if(directorioPadre==null){
            System.out.println("Direcorio padre no encontrado: " + rutaPadre);
            return false;
        }
        Archivo archivo = directorioPadre.buscarArchivo(nombreActual);
        if(archivo != null){
            System.out.println("Renombrando archivo: " + nombreActual + " -> " + nuevoNombre);
            boolean ok=  directorioPadre.renombrarArchivo(nombreActual, nuevoNombre);
            if(ok){
                disco.actualizarNombreArchivoEnBloques(nombreActual, nuevoNombre);
            }
            return ok;
            
        }
        Directorio directorio = directorioPadre.buscarDirectorio(nombreActual);
        if(directorio!=null){
            System.out.println("Renombrando directorio: " + nombreActual + " -> " + nuevoNombre);
            return directorioPadre.renombrarDirectorio(nombreActual, nuevoNombre);
        }
        System.out.println("Elemento no encontrado: " + nombreActual);
        return false;
        
    }
    
    
    
    
    
    
    
    
    
  
    public Directorio getRaiz() {
        return raiz;
    }

    public void setRaiz(Directorio raiz) {
        this.raiz = raiz;
    }

    public Disco getDisco() {
        return disco;
    }

    public void setDisco(Disco disco) {
        this.disco = disco;
    }

    public ColaProcesos getColaProcesos() {
        return colaProcesos;
    }

    public void setColaProcesos(ColaProcesos colaProcesos) {
        this.colaProcesos = colaProcesos;
    }

   
    public boolean isModoAdmin() {
        return modoAdmin;
    }

    public void setModoAdmin(boolean modoAdmin) {
        this.modoAdmin = modoAdmin;
    }

    public int getContadorProcesos() {
        return contadorProcesos;
    }

    public void setContadorProcesos(int contadorProcesos) {
        this.contadorProcesos = contadorProcesos;
    }

    public Proceso getUltimoProcesoBloqueado() {
        return ultimoProcesoBloqueado;
    }

    public void setUltimoProcesoBloqueado(Proceso ultimoProcesoBloqueado) {
        this.ultimoProcesoBloqueado = ultimoProcesoBloqueado;
    }
    
      public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public void setUsuarioActual(Usuario usuariooActual) {
        this.usuarioActual = usuariooActual;
    }
    
    public void guardarEstadoEnTexto(String rutaArchivo) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(rutaArchivo))) {
            pw.println("# Estado del sistema de archivos");
            guardarRecursivoTXT(raiz, "root", pw); // 🔴 usa 'raiz' o getRaiz()
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    
    
    private void guardarRecursivoTXT(Directorio dir, String rutaActual, PrintWriter pw) {
        // Guardar el directorio actual
        pw.println("D;" + rutaActual + ";" + dir.getNombre());

        // Guardar archivos del directorio
        for (Archivo a : dir.listarArchivos()) {
            pw.println("F;" + rutaActual + ";" + a.getNombre());
        }

        // Guardar subdirectorios recursivamente
        for (Directorio sub : dir.listarSubdirectorios()) {
            guardarRecursivoTXT(sub, rutaActual + "/" + sub.getNombre(), pw);
        }
    }
    
  
    
  
    
  

    
    
   
    
}
