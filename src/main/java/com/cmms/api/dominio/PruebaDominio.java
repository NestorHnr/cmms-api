package com.cmms.api.dominio;

import com.cmms.api.entity.*;
import com.cmms.api.repository.BaseRepository;
import com.cmms.api.repository.EquipoRepositorioEnMemoria;

import java.util.HashSet;
import java.util.Set;
import java.time.LocalDate;
import java.util.List;

public class PruebaDominio {
    public static void main(String[] args) {
        
        Equipo motor = new EquipoElectrico("1234567890", "Motor", LocalDate.now(), "Sala de maquinas", 220, 10);
        Equipo bomba = new EquipoMecanico("12345678", "Bomba", LocalDate.now(), "Sala de maquinas", 100, "Aceite");
        System.out.println(motor);
        System.out.println(bomba);

        Equipo duplicado = new EquipoElectrico("1234567890", "Motor", LocalDate.now(), "Sala de maquinas", 220, 10);
        Set<Equipo> equipos = new HashSet<>();
        equipos.add(motor);
        equipos.add(bomba);
        equipos.add(duplicado);
        System.out.println(equipos);
        System.out.println("Tamaño del set: " + equipos.size());
        System.out.println("Motor duplicado: " + equipos.contains(duplicado));

        probarInvalido("codigo vacio", () -> new EquipoElectrico("", "Motor", LocalDate.now(), "Sala de maquinas", 220, 10));
        probarInvalido("codigo null", () -> new EquipoElectrico(null, "Motor", LocalDate.now(), "Sala de maquinas", 220, 10));
        
        System.out.println("Dias entre mantenimientos: "+ motor.diasEntreMantenimientos());
        System.out.println("Dias entre mantenimientos: " +bomba.diasEntreMantenimientos());


        //listas mantenible
        List<Mantenible> mantenibles = List.of(motor, bomba);
        for(Mantenible equipo : mantenibles){
            System.out.println(equipo.proximoMantenimiento(LocalDate.now()));
        }
        


        EquipoMecanico mecanico = (EquipoMecanico) bomba;
        probarInvalido("lubricante vacio por setters", () -> mecanico.setTipoLubricante(""));

        probarRepositorio();
    }

    // CP3: repositorio generico en memoria
    private static void probarRepositorio() {
        System.out.println("\n--- Repositorio en memoria ---");

        // La variable se declara con el tipo de la interfaz, no con el de la clase
        BaseRepository<Equipo, String> repo = new EquipoRepositorioEnMemoria();

        repo.save(new EquipoElectrico("EL-001", "Motor", LocalDate.now(), "Sala de maquinas", 220, 10));
        repo.save(new EquipoMecanico("ME-001", "Bomba", LocalDate.now(), "Sala de bombas", 100, "Aceite"));
        repo.save(new EquipoElectrico("EL-002", "Generador", LocalDate.now(), "Patio", 440, 25));

        System.out.println("Listar todos (" + repo.findAll().size() + "):");
        repo.findAll().forEach(System.out::println);

        System.out.println("Buscar EL-001: " + repo.findById("EL-001")
                .map(Equipo::getNombre)
                .orElse("no existe"));
        System.out.println("Buscar XX-999: " + repo.findById("XX-999")
                .map(Equipo::getNombre)
                .orElse("no existe"));

        repo.deleteById("ME-001");
        System.out.println("Despues de eliminar ME-001 (" + repo.findAll().size() + "):");
        repo.findAll().forEach(System.out::println);

        probarInvalido("save(null)", () -> repo.save(null));
    }
    private static void probarInvalido(String mensaje, Runnable accion) {
        try{
            accion.run();
            System.out.println("FALLO "+mensaje+" no lanzo ninguna excepcion");
        } catch (IllegalArgumentException e) {
            System.out.println("OK "+mensaje+" lanzo una excepcion: "+e.getMessage());
        }
    }

    
    
}
