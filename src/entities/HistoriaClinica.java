package entities;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Getter
@ToString(exclude = "paciente") //Evitar referencia circular con Paciente
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class HistoriaClinica implements Serializable{
    @EqualsAndHashCode.Include
    private final String numeroHistoria;
    private final Paciente paciente;
    private final LocalDateTime fechaCreacion;
    private final List<String> diagnosticos = new ArrayList<>();
    private final List<String> tratamientos = new ArrayList<>();
    private final List<String> alergias = new ArrayList<>();

    public HistoriaClinica(Paciente paciente){
        this.paciente = Objects.requireNonNull(paciente, "El paciente no puede ser nulo");
        this.fechaCreacion = LocalDateTime.now();
        this.numeroHistoria = generarNumeroHistoria();
    }

    private String generarNumeroHistoria(){
        return String.format("HC-%s-%s", paciente.getDni(), fechaCreacion.getYear());
    }
    public void agregarDiagnostico(String diagnostico){
        if (diagnostico != null && !diagnostico.trim().isEmpty()){
            diagnosticos.add(diagnostico.trim());
        }
    }

    public void agregarTratamiento(String tratamiento){
        if (tratamiento != null && !tratamiento.trim().isEmpty()){
            tratamientos.add(tratamiento.trim());
        }
    }

    public void agregarAlergia(String alergia){
        if (alergia != null && !alergia.trim().isEmpty()){
            alergias.add(alergia.trim());
        }
    }

    public List<String> getDiagnosticos(){
        return Collections.unmodifiableList(diagnosticos);
    }

    public List<String> getTratamientos(){
        return Collections.unmodifiableList(tratamientos);
    }

    public List<String> getAlergias(){
        return Collections.unmodifiableList(alergias);
    }

    public boolean tieneAlergias(){
        return !alergias.isEmpty();
    }

    public boolean esAlergicoA(String sustancia){
        if (sustancia == null || sustancia.trim().isEmpty()){
            return false;
        }
        return alergias.stream().anyMatch(alergia -> alergia.toLowerCase().contains(sustancia.toLowerCase()));
    }

    public int getTotalEntradasMedicas(){
        return diagnosticos.size() + tratamientos.size() + alergias.size();
    }
}
