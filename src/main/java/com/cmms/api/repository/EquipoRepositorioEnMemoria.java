package com.cmms.api.repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;

import com.cmms.api.entity.Equipo;

public class EquipoRepositorioEnMemoria implements BaseRepository<Equipo, String> {
    private final Map<String, Equipo> equipos = new HashMap<>();

    @Override
    public Equipo save(Equipo entidad) {
        if(entidad == null){
            throw new IllegalArgumentException("La entidad no puede ser nula");
        }
        equipos.put(entidad.getCodigo(), entidad);
        return entidad;
    }

    @Override
    public Optional<Equipo> findById(String id) {
        return Optional.ofNullable(equipos.get(id));
    }

    @Override
    public List<Equipo> findAll() {
        return new ArrayList<>(equipos.values());
    }

    @Override
    public void deleteById(String id) {
        equipos.remove(id);
    }
}
