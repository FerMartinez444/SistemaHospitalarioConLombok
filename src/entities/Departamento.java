package entities;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import enums.EspecialidadMedica;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Getter
@ToString(exclude = {"hospital", "medicos", "salas"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Departamento implements Serializable{
    @EqualsAndHashCode.Include
    private final String nombre;
    @EqualsAndHashCode.Include
    private final EspecialidadMedica especialidad;
    @Setter
    private Hospital hospital;
    private final List<Medico> medicos = new ArrayList<>();
    private final List<Sala> salas = new ArrayList<>();

    public Departamento(String nombre, EspecialidadMedica especialidad){
        this.nombre = validarString(nombre, "El nombre del departamento no puede ser nulo ni vacío");
        this.especialidad = Objects.requireNonNull(especialidad, "La especialidad no puede ser nula");
    }

    public void agregarMedico(Medico medico){
        if(medico != null && !medicos.contains(medico)){
            if(!medico.getEspecialidad().equals(this.especialidad)){
                throw new IllegalArgumentException(
                );
            }
        } medicos.add(medico);
        medico.setDepartamento(this);
    }

    public Sala crearSala(String numero, String tipo){
        boolean numeroExiste = salas.stream().anyMatch(sala -> sala.getNumero().equals(numero));
        if (numeroExiste){
            throw new IllegalArgumentException("Ya existe una sala con número " + numero + " en el departamento " + this.nombre);
        } Sala sala = new Sala(numero, tipo, this);
        salas.add(sala);
        return sala;
    }
    public List<Medico> getMedicos(){
        return Collections.unmodifiableList(medicos);
    }

    public List<Sala> getSalas(){
        return Collections.unmodifiableList(salas);
    }

    public Medico buscarMedicoPorDni(String dni){
        if (dni == null) return null;
        return medicos.stream().filter(medico -> medico.getDni().equals(dni)).findFirst().orElse(null);
    }

    public Sala buscarSalaPorNumero(String numero){
        if (numero == null) return null;
        return salas.stream().filter(sala -> sala.getNumero().equals(numero)).findFirst().orElse(null);
    }

    public Medico getMedicoJefe(){
        return medicos.isEmpty() ? null : medicos.get(0);
    }

    public boolean estaOperativo(){
        return !medicos.isEmpty() && !salas.isEmpty();
    }

    public String getResumen(){
        return String.format("Departamento: %s (%s) - Médicos: %d, Salas: %d", "Estado: %s",
                nombre, especialidad.getDescripcion(), medicos.size(), salas.size(), estaOperativo() ? "Operativo" : "No Operativo");
    }

    private String validarString(String valor, String mensajeError){
        Objects.requireNonNull(valor, mensajeError);
        if(valor.trim().isEmpty()){
            throw new IllegalArgumentException(mensajeError);
        } return valor.trim();
    }
}
