package entities;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import enums.EstadoCita;
import enums.TipoSangre;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Getter
@ToString(callSuper = true, exclude = {"hospital", "citas"})
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)

public class Paciente extends Persona{
    private final HistoriaClinica historiaClinica;
    private final String telefono;
    private final String direccion;
    @Setter
    private Hospital hospital;
    private final List<Cita> citas = new ArrayList<>();
    public Paciente(String nombre, String apellido, String dni, LocalDate fechaNacimiento, TipoSangre tipoSangre, String telefono, String direccion){
        super(nombre, apellido, dni, fechaNacimiento, tipoSangre);
        this.historiaClinica = new HistoriaClinica(this);
        this.telefono = validarString(telefono, "El teléfono del paciente no puede ser nulo ni vacío");
        this.direccion = validarString(direccion, "La dirección del paciente no puede ser nula ni vacía");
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
        return hospital != null ? hospital.getNombre() : "Sin hospital asignado";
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
        return citas.stream().filter(cita -> cita.getEstado() == EstadoCita.PROGRAMADA).min((c1, c2) -> c1.getFechaHora().compareTo(c2.getFechaHora())).orElse(null);
    }

    public boolean esAlergicoA(String sustancia){
        return historiaClinica.esAlergicoA(sustancia);
    }

    public String getResumenMedico(){
        return String.format("%s (DNI: %s) - Edad: %d - Tipo Sangre: %s, " + "Citas totales: %d, Hospital: %s",
                getNombreCompleto(),
                getDni(),
                getEdad(),
                getTipoSangre().getDescripcion(),
                getTotalCitas(),
                getNombreHospital());
    }

    private String validarString(String valor, String mensajeError){
        Objects.requireNonNull(valor, mensajeError);
        if (valor.trim().isEmpty()){
            throw new IllegalArgumentException(mensajeError);
        } return valor.trim();
    }
}
