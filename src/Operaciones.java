import java.util.*;

/**
 * ArrayList ya funcionaba en la base. CAMBIO: se implementan las tres alternativas elegidas por el grupo de trabajo:
 * LinkedList (lista enlazada), HashSet (conjunto con hash) y HashMap (mapa con hash).
 * TreeSet y TreeMap NO fueron elegidos y conservan el TODO original (UnsupportedOperationException).
 * Justificación de LinkedList: alternativa de contraste de diseño frente a ArrayList (nodos enlazados frente a
 * arreglo contiguo) y coherente con el temario visto durante estas semanas de clases. 
 * No se eligió por rendimiento: cada operación debe localizar primero el elemento (O(n) en ambas listas). 
 * Regla común: cada rama usa SOLO la colección del tipo activo en las tres entidades, sin crear
 * colecciones principales nuevas ni convertir a mapa para evitar recorridos.
 */
public final class Operaciones {
    private Operaciones() {}
    private static UnsupportedOperationException pendiente(Estado e,String metodo) {
        return new UnsupportedOperationException("TODO: "+metodo+" para "+e.tipo);
    }
    private static boolean codigoInvalido(String codigo,String actividad) {
        return codigo==null || codigo.trim().isEmpty() || !Datos.ACTIVIDADES.contains(actividad);
    }
    public static Persona buscarPersona(Estado e,String id) {
        if(e.tipo==Estado.Tipo.ArrayList) {
            for(Persona p:e.personas.lista)if(p.id.equals(id))return p;
            return null;
        }
        // CAMBIO LinkedList: recorrido secuencial con iterador (evita get(i), que sería O(n) por llamada).
        if(e.tipo==Estado.Tipo.LinkedList) {
            for(Persona p:e.personas.lista)if(p.id.equals(id))return p;
            return null;
        }
        // CAMBIO HashSet: un Set no permite obtener el elemento almacenado; se recorre comparando el ID.
        if(e.tipo==Estado.Tipo.HashSet) {
            if(id==null)return null;
            for(Persona p:e.personas.conjunto)if(p.id.equals(id))return p;
            return null;
        }
        // CAMBIO HashMap: acceso directo por clave (ID de persona), O(1) promedio. get(null) devuelve null.
        if(e.tipo==Estado.Tipo.HashMap) {
            return e.personas.mapa.get(id);
        }
        // TODO (TreeSet / TreeMap no elegidos): resolver con la estructura activa. Devolver null si no existe.
        throw pendiente(e,"buscarPersona");
    }
    public static boolean corregirPais(Estado e,String idPersona,String codigoPais) {
        if(e.tipo==Estado.Tipo.ArrayList) {
            boolean existePais=false;
            for(Pais p:e.paises.lista)if(p.id.equals(codigoPais)){existePais=true;break;}
            if(!existePais)return false;
            for(int i=0;i<e.personas.lista.size();i++) {
                Persona p=e.personas.lista.get(i);
                if(p.id.equals(idPersona)) {
                    if(p.codigoPais.equals(codigoPais))return false;
                    e.personas.lista.set(i,new Persona(p.id,p.nombre,codigoPais));return true;
                }
            }
            return false;
        }
        // CAMBIO LinkedList: ListIterator.set reemplaza en la posición actual sin reindexar (get(i) sería O(n)).
        if(e.tipo==Estado.Tipo.LinkedList) {
            boolean existePais=false;
            for(Pais p:e.paises.lista)if(p.id.equals(codigoPais)){existePais=true;break;}
            if(!existePais)return false;
            ListIterator<Persona> it=e.personas.lista.listIterator();
            while(it.hasNext()) {
                Persona p=it.next();
                if(p.id.equals(idPersona)) {
                    if(p.codigoPais.equals(codigoPais))return false;
                    it.set(new Persona(p.id,p.nombre,codigoPais));return true;
                }
            }
            return false;
        }
        // CAMBIO HashSet: contains valida el país en O(1) (equals/hashCode por código). La persona se localiza
        // recorriendo; luego se RETIRA la versión anterior ANTES de agregar la actualizada (si no, add se ignora).
        if(e.tipo==Estado.Tipo.HashSet) {
            if(idPersona==null || codigoPais==null || !e.paises.conjunto.contains(new Pais(codigoPais,"")))return false;
            Persona actual=null;
            for(Persona p:e.personas.conjunto)if(p.id.equals(idPersona)){actual=p;break;}
            if(actual==null || actual.codigoPais.equals(codigoPais))return false;
            e.personas.conjunto.remove(actual);
            e.personas.conjunto.add(new Persona(actual.id,actual.nombre,codigoPais));
            return true;
        }
        // CAMBIO HashMap: containsKey/get por clave; put con la misma clave reemplaza la persona anterior.
        if(e.tipo==Estado.Tipo.HashMap) {
            if(codigoPais==null || !e.paises.mapa.containsKey(codigoPais))return false;
            Persona actual=e.personas.mapa.get(idPersona);
            if(actual==null || actual.codigoPais.equals(codigoPais))return false;
            e.personas.mapa.put(actual.id,new Persona(actual.id,actual.nombre,codigoPais));
            return true;
        }
        // TODO (TreeSet / TreeMap no elegidos): validar país/persona y reemplazar la persona manteniendo su identidad.
        throw pendiente(e,"corregirPais");
    }
    public static boolean registrarInscripcion(Estado e,String codigo,String idPersona,String actividad) {
        if(e.tipo==Estado.Tipo.ArrayList) {
            if(codigo==null || codigo.trim().isEmpty() || !Datos.ACTIVIDADES.contains(actividad))return false;
            if(buscarPersona(e,idPersona)==null)return false;
            for(Inscripcion i:e.inscripciones.lista)
                if(i.id.equals(codigo) || (i.idPersona.equals(idPersona) && i.actividad.equals(actividad)))return false;
            e.inscripciones.lista.add(new Inscripcion(codigo,idPersona,actividad));return true;
        }
        // CAMBIO LinkedList: mismas validaciones; add(...) agrega al final en O(1).
        if(e.tipo==Estado.Tipo.LinkedList) {
            if(codigoInvalido(codigo,actividad))return false;
            if(buscarPersona(e,idPersona)==null)return false;
            for(Inscripcion i:e.inscripciones.lista)
                if(i.id.equals(codigo) || (i.idPersona.equals(idPersona) && i.actividad.equals(actividad)))return false;
            e.inscripciones.lista.add(new Inscripcion(codigo,idPersona,actividad));return true;
        }
        // CAMBIO HashSet: el código único se comprueba con contains (O(1)); la combinación persona/actividad
        // exige recorrer el conjunto. Un único add: no se duplica Persona ni Pais.
        if(e.tipo==Estado.Tipo.HashSet) {
            if(codigoInvalido(codigo,actividad))return false;
            if(buscarPersona(e,idPersona)==null)return false;
            if(e.inscripciones.conjunto.contains(new Inscripcion(codigo,"","")))return false;
            for(Inscripcion i:e.inscripciones.conjunto)
                if(i.idPersona.equals(idPersona) && i.actividad.equals(actividad))return false;
            return e.inscripciones.conjunto.add(new Inscripcion(codigo,idPersona,actividad));
        }
        // CAMBIO HashMap: persona y código único por clave (O(1)); persona/actividad recorriendo values().
        if(e.tipo==Estado.Tipo.HashMap) {
            if(codigoInvalido(codigo,actividad))return false;
            if(buscarPersona(e,idPersona)==null)return false;
            if(e.inscripciones.mapa.containsKey(codigo))return false;
            for(Inscripcion i:e.inscripciones.mapa.values())
                if(i.idPersona.equals(idPersona) && i.actividad.equals(actividad))return false;
            e.inscripciones.mapa.put(codigo,new Inscripcion(codigo,idPersona,actividad));return true;
        }
        // TODO (TreeSet / TreeMap no elegidos): validar persona, código único, actividad válida y combinación única.
        throw pendiente(e,"registrarInscripcion");
    }
    public static boolean cancelarInscripcion(Estado e,String codigo) {
        if(e.tipo==Estado.Tipo.ArrayList) {
            Iterator<Inscripcion> it=e.inscripciones.lista.iterator();
            while(it.hasNext())if(it.next().id.equals(codigo)){it.remove();return true;}
            return false;
        }
        // CAMBIO LinkedList: Iterator.remove elimina el nodo en O(1) una vez localizado.
        if(e.tipo==Estado.Tipo.LinkedList) {
            Iterator<Inscripcion> it=e.inscripciones.lista.iterator();
            while(it.hasNext())if(it.next().id.equals(codigo)){it.remove();return true;}
            return false;
        }
        // CAMBIO HashSet: remove usa equals/hashCode por código (O(1)); solo se elimina la inscripción.
        if(e.tipo==Estado.Tipo.HashSet) {
            return codigo!=null && e.inscripciones.conjunto.remove(new Inscripcion(codigo,"",""));
        }
        // CAMBIO HashMap: remove por clave devuelve la inscripción eliminada o null si no existía.
        if(e.tipo==Estado.Tipo.HashMap) {
            return e.inscripciones.mapa.remove(codigo)!=null;
        }
        // TODO (TreeSet / TreeMap no elegidos): eliminar solo la inscripción. Conservar persona y país.
        throw pendiente(e,"cancelarInscripcion");
    }
    public static Map<String,Integer> contarPersonasPorPais(Estado e) {
        if(e.tipo==Estado.Tipo.ArrayList) {
            Map<String,Integer> resultado=new TreeMap<>();
            for(Pais pais:e.paises.lista)resultado.put(pais.id,0);
            for(Persona persona:e.personas.lista)
                resultado.put(persona.codigoPais,resultado.get(persona.codigoPais)+1);
            return resultado;
        }
        // CAMBIO: las tres alternativas recorren valores() una vez por colección (paises y personas); el mapa
        // resultado es una salida auxiliar. Cada persona se cuenta una sola vez, tenga o no inscripciones.
        if(e.tipo==Estado.Tipo.LinkedList || e.tipo==Estado.Tipo.HashSet || e.tipo==Estado.Tipo.HashMap) {
            Map<String,Integer> resultado=new TreeMap<>();
            for(Pais pais:e.paises.valores())resultado.put(pais.id,0);
            for(Persona persona:e.personas.valores())
                resultado.put(persona.codigoPais,resultado.get(persona.codigoPais)+1);
            return resultado;
        }
        // TODO (TreeSet / TreeMap no elegidos): contar PERSONAS únicas por país; incluir quienes no tengan inscripción.
        throw pendiente(e,"contarPersonasPorPais");
    }
}
