package entities;
import enums.EspecialidadMedica;
import enums.EstadoCita;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Getter
@ToString(exclude = {"departamento", "citas"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Sala implements Serializable{
    @EqualsAndHashCode.Include
    private final String numero;
    private final String tipo;
    private final Departamento departamento;
    private final List<Cita> citas = new ArrayList();

    public Sala(String numero, String tipo, Departamento departamento){
        this.numero = validarString(numero, "El número de sala no puede ser nulo ni vacío");
        this.tipo = validarString(tipo, "El tipo de sala no puede ser nulo ni vacío");
        this.departamento = Objects.requireNonNull(departamento, "El departamento no puede ser nulo");
    }

    public void addCita(Cita cita){
        if (cita != null) {
            this.citas.add(cita);
        }
    }

    public List<Cita> getCitas(){
        return Collections.unmodifiableList(new ArrayList<>(citas));
    }

    public EspecialidadMedica getEspecialidad(){
        return departamento.getEspecialidad();
    }

    public String getNombreHospital(){
        return departamento.getHospital() != null ?
        departamento.getHospital().getNombre() : "Hospital no asignado";
    }

    public String getDescripcionCompleta(){
        return String.format("%s (%s - %s)", numero, tipo, getEspecialidad().getDescripcion());
    }

    public int getTotalCitas(){
        return citas.size();
    }

    public boolean estaEnUso(){
        return citas.stream().anyMatch(cita -> cita.getEstado() == EstadoCita.EN_CURSO);
    }

    public boolean esCompatibleCon(EspecialidadMedica especialidad){
        if(getEspecialidad().equals(especialidad)){
            return true;
        } String tipoLower = tipo.toLowerCase();
        return tipoLower.contains("general") || tipoLower.contains("multiusos") || tipoLower.contains("polivalente");
    }

    public String getResumenEstadistico(){
        long citasCompletadas = citas.stream().filter(cita -> cita.getEstado() == EstadoCita.COMPLETADA).count();
        long citasProgramadas = citas.stream().filter(cita -> cita.getEstado() == EstadoCita.PROGRAMADA).count();
        return String.format("Sala %s - Total: %d citas, Completadas: %d, Programadas: %d", numero, getTotalCitas(), citasCompletadas, citasProgramadas);
    }

    public boolean puedeSerUsadaPor(Medico medico){
        if (medico == null) return false;

        if(medico.getDepartamento() != null && medico.getDepartamento().equals(this.departamento)){
            return true;
        } return esCompatibleCon(medico.getEspecialidad());
    }

    private String validarString(String valor, String mensajeError){
        Objects.requireNonNull(valor, mensajeError);
        if (valor.trim().isEmpty()){
            throw new IllegalArgumentException(mensajeError);
        } return valor.trim();
    }



}
