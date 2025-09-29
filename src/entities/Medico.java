package entities;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import enums.EspecialidadMedica;
import enums.EstadoCita;
import enums.TipoSangre;
import valueobjects.Matricula;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Getter
@ToString(callSuper = true, exclude = {"hospital", "citas"})
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class Medico extends Persona{
    private final Matricula matricula;
    private final EspecialidadMedica especialidad;
    @Setter
    private Departamento departamento;
    private final List<Cita> citas = new ArrayList<>();

    public Medico(String nombre, String apellido, String dni, LocalDate fechaNacimiento, TipoSangre tipoSangre, String numeroMatricula,EspecialidadMedica especialidad){
        super(nombre,apellido, dni, fechaNacimiento, tipoSangre);
        this.matricula = new Matricula(numeroMatricula);
        this.especialidad = Objects.requireNonNull(especialidad, "La especialidad no puede ser nula");
    }

    public void addCita(Cita cita){
        if (cita != null && !citas.contains(cita)){
            citas.add(cita);
        }
    }

    public List<Cita> getCitas(){
        return Collections.unmodifiableList(new ArrayList<>(citas));
    }

    public String getNombreHospital(){
        if (departamento != null && departamento.getHospital() != null){
            return departamento.getHospital().getNombre();
        } return "Sin hospital asignado";
    }

    public String getNombreDepartamento(){
        return departamento != null ? departamento.getNombre() : "Sin departamento asignado";
    }

    public int getTotalCitas(){
        return citas.size();
    }

    public List<Cita> getCitasProgramadas(){
        return citas.stream().filter(cita -> cita.getEstado() == EstadoCita.PROGRAMADA).collect(Collectors.toList());
    }

    public List<Cita> getCitasCompletadas(){
        return citas.stream().filter(cita -> cita.getEstado() == EstadoCita.COMPLETADA).collect(Collectors.toList());
    }

    public boolean tieneCitasPendientes(){
        return citas.stream().anyMatch(cita -> cita.getEstado() == EstadoCita.PROGRAMADA || cita.getEstado() == EstadoCita.EN_CURSO);
    }

    public Cita getProximaCita(){
        return citas.stream()
                .filter(cita -> cita.getEstado() == EstadoCita.PROGRAMADA)
                .min((c1, c2) -> c1.getFechaHora().compareTo(c2.getFechaHora()))
                .orElse(null);
    }

    public boolean estaAtendiendo(){
        return citas.stream().anyMatch(cita -> cita.getEstado() == EstadoCita.EN_CURSO);
    }

    public boolean puedeAtenderEn(Sala sala){
        if (sala == null) return false;
        if (departamento != null && sala.getDepartamento().equals(departamento)){
            return true;
        }
        return sala.esCompatibleCon(this.especialidad);
    }

    public String getEstadisticasProductividad() {
        long citasCompletadas = getCitasCompletadas().size();
        long citasProgramadas = getCitasProgramadas().size();
        long citasCanceladas = citas.stream()
                .filter(cita -> cita.getEstado() == EstadoCita.CANCELADA)
                .count();
        long noAsistieron = citas.stream()
                .filter(cita -> cita.getEstado() == EstadoCita.NO_ASISTIO)
                .count();

        return String.format("Dr. %s - Completadas: %d, Programadas: %d, Canceladas: %d, No asistieron: %d",
                getApellido(),
                citasCompletadas,
                citasProgramadas,
                citasCanceladas,
                noAsistieron);
    }

    public String getResumenProfesional() {
        return String.format("Dr. %s %s - %s (Matrícula: %s) - Edad: %d años - " +
                        "Departamento: %s - Hospital: %s - Total citas: %d",
                getNombre(),
                getApellido(),
                especialidad.getDescripcion(),
                matricula.getNumero(),
                getEdad(),
                getNombreDepartamento(),
                getNombreHospital(),
                getTotalCitas());
    }

    public boolean estaHabilitado(){
        return matricula != null && matricula.esValidaParaEspecialidad() && departamento != null && esMayorDeEdad();
    }

    public String getNivelExperiencia(){
        int edad = getEdad();
        int totalCitas = getTotalCitas();
        if (edad >= 40 && totalCitas >= 500){
            return "Experto";
        } else if(edad >= 35 && totalCitas >= 100){
            return "Avanzado";
        } else {
            return "Principiante";
        }
    }

    public boolean esJefeDepartamento(){
        if(departamento == null) return false;
        Medico jefe = departamento.getMedicoJefe();
        return this.equals(jefe);
    }

    private Cita encontrarCitaConflictivaMedico(Medico medico, LocalDateTime fechaHora) {
        ClassValue<Medico> citasPorMedico = null;
        List<Cita> citasExistentes = Collections.singletonList(citasPorMedico.get(medico.getClass()).getProximaCita());
        if (citasExistentes == null) return null;

        return citasExistentes.stream()
                .filter(cita -> cita.estaActiva())
                .filter(cita -> tieneConflictoTemporal(fechaHora, cita.getFechaHora()))
                .findFirst()
                .orElse(null);
    }

    private boolean tieneConflictoTemporal(LocalDateTime fechaHora, LocalDateTime fechaHora1) {
    return true;}

}
