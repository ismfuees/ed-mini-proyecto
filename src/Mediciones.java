import java.util.*;

public final class Mediciones {
    /** Almacenamiento estático común: un tiempo por método y estructura durante esta sesión. */
    public static final Map<Estado.Tipo,EnumMap<Flujo.Metodo,Long>> TIEMPOS=new EnumMap<>(Estado.Tipo.class);
    static { for(Estado.Tipo t:Estado.Tipo.values())TIEMPOS.put(t,new EnumMap<>(Flujo.Metodo.class)); }
    public interface Trabajo { Object ejecutar(); }
    public static final class Medicion {
        public final Object resultado;
        public final Long nanosegundos;
        public Medicion(Object resultado,Long nanosegundos) { this.resultado=resultado;this.nanosegundos=nanosegundos; }
    }
    public static Medicion medir(Trabajo trabajo) {
        // CAMBIO (TODO TIEMPO resuelto): inicio con System.nanoTime(), el trabajo se ejecuta exactamente
        // una vez, fin con System.nanoTime(). Si el trabajo lanza una excepción se propaga sin medición.
        long inicio=System.nanoTime();
        Object resultado=trabajo.ejecutar();
        long fin=System.nanoTime();
        return new Medicion(resultado,fin-inicio);
    }
    public static void registrar(Estado.Tipo tipo,Flujo.Metodo metodo,long nanosegundos) {
        // CAMBIO (TODO REGISTRO resuelto): se rechaza un tiempo negativo y solo se guarda el PRIMER tiempo
        // del método en esa estructura (putIfAbsent: no suma ni reemplaza; no toca otros métodos/estructuras).
        if(nanosegundos<0)throw new IllegalArgumentException("Tiempo negativo: "+nanosegundos);
        TIEMPOS.get(tipo).putIfAbsent(metodo,nanosegundos);
    }
    public static void reiniciar() { for(Map<Flujo.Metodo,Long> tiempos:TIEMPOS.values())tiempos.clear(); }
}
