package pe.edu.utp.incidentes.repositorio;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Repositorio generico para administrar registros del sistema
 * Permite registrar, buscar, actualizar, eliminar y filtrar
 * @author Julian
 */
public class RepositorioTickets<T> {

    // Lista que almacena los registros.
    private final List<T> registros;
    // Mapa que permite buscar registros mediante su identificador.
    private final Map<String, T> indice;
    // Cola para administrar registros pendientes de atencion.
    private final Queue<T> cola;
    // Funcion que obtiene el identificador de cada objeto.
    private final Function<T, String> obtenerId;


    //------------------- CONSTRUCTOR -------------------
    public RepositorioTickets(Function<T, String> obtenerId) {
        this.registros = new ArrayList<>();
        this.indice = new LinkedHashMap<>();
        this.cola = new ArrayDeque<>();
        this.obtenerId = obtenerId;
    }

    //------------------- REGISTRO Y BUSQUEDA -------------------
    // Registra un nuevo objeto. No permite identificadores repetidos
    public boolean registrar(T objeto) {
        if (objeto == null) {
            return false;
        }
        
        String id = obtenerId.apply(objeto);
        if (id == null || id.isBlank() || indice.containsKey(id)) {
            return false;
        }
        
        registros.add(objeto);
        indice.put(id, objeto);
        return true;
    }

    // Busca un objeto por su identificador
    public T buscarPorId(String id) {
        if (id == null) {
            return null;
        }
        return indice.get(id);
    }

    // Comprueba si existe un registro
    public boolean existe(String id) {
        return id != null && indice.containsKey(id);
    }


    //------------------- CONSULTA Y LISTADO -------------------
    // Devuelve todos los registros
    public List<T> listarTodos() {
        return new ArrayList<>(registros);
    }

    // Filtra los registros segun una condicion.
    public List<T> filtrar(Predicate<T> condicion) {
        List<T> resultado = new ArrayList<>();
        for (T registro : registros) {
            if (condicion.test(registro)) {
                resultado.add(registro);
            }
        }
        return resultado;
    }


    //------------------- ACTUALIZACION Y ELIMINACION -------------------
    // Actualiza un objeto existente. El identificador no debe cambiar
    public boolean actualizar(String id, T objetoActualizado) {
        if (id == null || objetoActualizado == null) {
            return false;
        }
        if (!indice.containsKey(id)) {
            return false;
        }
        String nuevoId = obtenerId.apply(objetoActualizado);
        if (!id.equals(nuevoId)) {
            return false;
        }
        T anterior = indice.put(id, objetoActualizado);
        int posicion = registros.indexOf(anterior);
        if (posicion >= 0) {
            registros.set(posicion, objetoActualizado);
        }
        return true;
    }

    // Elimina un objeto mediante su identificador
    public boolean eliminar(String id) {
        if (id == null) {
            return false;
        }

        T eliminado = indice.remove(id);
        if (eliminado == null) {
            return false;
        }

        registros.remove(eliminado);
        cola.remove(eliminado);
        return true;
    }


    //------------------- COLA DE ATENCION -------------------
    // Agrega un registro a la cola de atencion
    public void encolar(T objeto) {
        if (objeto != null && !cola.contains(objeto)) {
            cola.offer(objeto);
        }
    }

    // Retira y devuelve el siguiente registro de la cola
    public T desencolar() {
        return cola.poll();
    }

    // Consulta el siguiente registro sin retirarlo
    public T verSiguienteCola() {
        return cola.peek();
    }

    // Devuelve los elementos pendientes de la cola
    public List<T> listarCola() {
        return new ArrayList<>(cola);
    }

    
    //------------------- CONSULTAS GENERALES -------------------
    // Devuelve la cantidad de registros almacenados.
    public int cantidad() {
        return registros.size();
    }

    // Comprueba si el repositorio esta vacio.
    public boolean estaVacio() {
        return registros.isEmpty();
    }


    //------------------- LIMPIEZA -------------------
    // Elimina todos los registros
    public void limpiar() {
        registros.clear();
        indice.clear();
        cola.clear();
    }
}
