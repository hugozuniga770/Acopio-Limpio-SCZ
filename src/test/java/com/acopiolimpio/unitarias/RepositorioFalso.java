package com.acopiolimpio.unitarias;

import com.acopiolimpio.modelo.SolicitudPiloto;
import com.acopiolimpio.repositorio.PilotoRepositorio;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Repositorio en memoria para las pruebas unitarias: hace lo mismo que el de verdad pero sin base,
 * y deja ver qué se guardó.
 */
class RepositorioFalso extends PilotoRepositorio {

    final Map<Integer, SolicitudPiloto> filas = new LinkedHashMap<>();
    final Map<Integer, String> huellas = new LinkedHashMap<>();
    int llamadasInsertar;
    private int siguienteId = 1;

    RepositorioFalso() {
        super(null);
    }

    @Override
    public int insertar(String nombre, String rol, String condominio, Integer viviendas, String whatsapp,
            String comentario, String huellaCodigo) {
        llamadasInsertar++;
        int id = siguienteId++;
        filas.put(id, new SolicitudPiloto(id, nombre, rol, condominio, viviendas, whatsapp, comentario, true, null, null));
        huellas.put(id, huellaCodigo == null ? "" : huellaCodigo);
        return id;
    }

    @Override
    public ArrayList<SolicitudPiloto> listar() {
        ArrayList<SolicitudPiloto> lista = new ArrayList<>(filas.values());
        java.util.Collections.reverse(lista);
        return lista;
    }

    @Override
    public Optional<String> huellaDelCodigo(int id) {
        return Optional.ofNullable(huellas.get(id));
    }

    @Override
    public boolean borrar(int id) {
        huellas.remove(id);
        return filas.remove(id) != null;
    }

    @Override
    public int contar() {
        return filas.size();
    }

    SolicitudPiloto ultima() {
        return filas.get(siguienteId - 1);
    }
}
