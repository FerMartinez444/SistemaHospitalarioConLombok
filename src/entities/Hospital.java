package entities;

import enums.EspecialidadMedica;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Getter
@ToString(exclude = {"depertamentos", "pacientes"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Hospital implements Serializable{
    @EqualsAndHashCode.Include
    private final String nombre;
    private final String direccion;
    private final String telefono;
    private final List<Departamento> departamentos = new ArrayList<>();
    private final List<Paciente> pacientes = new ArrayList<>();

    public Hospital(String nombre, String direccion, String telefono){
        this.nombre = validarString(nombre, "El nombre del hospital no puede ser nulo ni vacío");
        this.direccion = validarString(direccion, "La dirección del hospital no puede ser nula ni vacía");
        this.telefono = validarString(telefono, "El teléfono del hospital no puede ser nulo ni vacío");
    }

    public void agregarDepartamento(Departamento departamento) {
        if (departamento != null && !departamentos.contains(departamento)){
            boolean especialidadExiste = departamentos.stream().anyMatch(dept -> dept.getEspecialidad().equals(departamento.getEspecialidad()));

            if(especialidadExiste){
                throw new IllegalArgumentException(
                        "Ya existe un departamento de " + departamento.getEspecialidad().getDescripcion() + " en el hospital " + this.nombre);
            }
        } departamentos.add(departamento);
        departamento.setHospital(this);
    }

    public void agregarPaciente(Paciente paciente){
        if (paciente != null && !pacientes.contains(paciente)){
            boolean dniExiste = pacientes.stream().anyMatch(p -> p.getDni().equals(paciente.getDni()));
            if (dniExiste){
                throw new IllegalArgumentException(
                        "Ya existe un paciente con DNI " + paciente.getDni() + " en el hospital " + this.nombre);
            }
        }pacientes.add(paciente);
        paciente.setHospital(this);
    }

    public List<Paciente> getPacientes(){
        return Collections.unmodifiableList(pacientes);
    }

    List<Departamento> getInternalDepartamentos(){
        return departamentos;
    }

    List<Paciente> getInternalPacientes(){
        return pacientes;
    }

    public Departamento buscarDepartamentoPorEspecialidad(EspecialidadMedica especialidad){
        return departamentos.stream().filter(dept -> dept.getEspecialidad().equals(especialidad)).findFirst().orElse(null);
    }

    public Paciente buscarPacientePorDni(String dni){
        if (dni == null) return null;
        return pacientes.stream().filter(paciente -> paciente.getDni().equals(dni)).findFirst().orElse(null);
    }

    public int getTotalMedicos(){
        return departamentos.stream().mapToInt(dept -> dept.getMedicos().size()).sum();
    }

    public int getTotalSalas(){
        return departamentos.stream().mapToInt(dept -> dept.getSalas().size()).sum();
    }

    public String getResumenCapacidad(){
        return String.format("Hospital %s: %d departamentos, %d médicos, %d salas, %d pacientes",
                nombre,
                departamentos.size(),
                getTotalMedicos(),
                getTotalSalas(),
                pacientes.size());
    }

    public List<EspecialidadMedica> getEspecialidadesDisponibles(){
        return departamentos.stream().map(Departamento::getEspecialidad).collect(Collectors.toList());
    }

    private String validarString(String valor, String mensajeError){
        Objects.requireNonNull(valor, mensajeError);
        if (valor.trim().isEmpty()){
            throw new IllegalArgumentException(mensajeError);
        } return valor.trim();
    }


}
