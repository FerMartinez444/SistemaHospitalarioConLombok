package entities;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import enums.EspecialidadMedica;
import enums.EstadoCita;
import exceptions.CitaException;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;

@Getter
@ToString(exclude = {"medico", "paciente", "sala"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Cita implements Serializable{
    @EqualsAndHashCode.Include
    private final Paciente paciente;
    @EqualsAndHashCode.Include
    private final Medico medico;
    @EqualsAndHashCode.Include
    private final Sala sala;
    @EqualsAndHashCode.Include
    private final LocalDateTime fechaHora;
    private final BigDecimal costo;
    @Setter
    private EstadoCita estado;
    @Setter
    private String observaciones;

    public Cita(Paciente paciente, Medico medico, Sala sala, LocalDateTime fechaHora, BigDecimal costo){
        this.paciente = Objects.requireNonNull(paciente, "El paciente no puede ser nulo");
        this.medico = Objects.requireNonNull(medico, "El medico no puede ser nulo");
        this.sala = Objects.requireNonNull(sala, "La sala no puede ser nula");
        this.fechaHora = Objects.requireNonNull(fechaHora, "La fecha y hora no pueden ser nulas");
        this.costo = Objects.requireNonNull(costo, "El costo nu puede ser nulo");

        validarCompatibilidadEspecialidades();
        validarFechaHora();
        validarCosto();

        this.estado = EstadoCita.PROGRAMADA;
        this.observaciones = "";
    }

    public void validarCompatibilidadEspecialidades(){
        EspecialidadMedica  especialidadMedico = medico.getEspecialidad();
        EspecialidadMedica especialidadSala = sala.getEspecialidad();
        if (especialidadMedico == EspecialidadMedica.MEDICINA_GENERAL){
            return;
        }
        if(!sala.esCompatibleCon(especialidadMedico)){
            throw new IllegalArgumentException(
                    String.format("Incompatibilidad de especialidades: " +
                                    "El médico %s tiene especialidad %s, " +
                                    "pero la sala %s pertenece al departamento de %s",
                            medico.getNombreCompleto(),
                            especialidadMedico.getDescripcion(),
                            sala.getNumero(),
                            especialidadSala.getDescripcion())
            );
        }
    }

    private void validarFechaHora(){
        LocalDateTime ahora = LocalDateTime.now();
        if (fechaHora.isBefore(ahora)){
            throw new IllegalArgumentException(
                    String.format("No se puede programar una cita en el pasado. " + "Fecha solicitada: %s, Fecha Actual: %s",
                            fechaHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                            ahora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                    );
        }
        LocalDateTime unAnioAdelante = ahora.plusYears(1);
        if (fechaHora.isAfter(unAnioAdelante)) {
            throw new IllegalArgumentException(
                    String.format("No se puede programar una cita con más de un año de anticipación. " + "Fecha solicitada: %s, Fecha límite: %s",
                            fechaHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                            unAnioAdelante.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
            );
        }

        int hora = fechaHora.getHour();
        if (hora < 8 || hora >= 20){
            throw new IllegalArgumentException(
                    String.format("Las citas solo pueden programarse entre las 08:00 y las 20:00 horas. Hora solicitada: %02:%02d", hora, fechaHora.getMinute()));
        }

        int diaSemana = fechaHora.getDayOfWeek().getValue();
        if (diaSemana == 7){
            throw new IllegalArgumentException("No se pueden programar citas los domingos. " +
                    "Fecha solicitada: " + fechaHora.format(DateTimeFormatter.ofPattern("EEEE dd/MM/yyyy")));
        }
    }

    private void validarCosto(){
        if (costo.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("El costo de la cita no puede ser negativo. Costo recibido: " + costo);
        }
        if(costo.compareTo(BigDecimal.ZERO) == 0){
            throw new IllegalArgumentException("Las consultas gratuitas requieren autorizacion administrativa especial");
        }

        BigDecimal costoMaximo = new BigDecimal("500000");
        if(costo.compareTo(costoMaximo) > 0) {
            throw new IllegalArgumentException(
                    String.format("El costo excede el limite máximo permitido. " + "Recibido: %s, Limite: %s", costo, costoMaximo)
            );
        }
    }

    public void cambiarEstado(EstadoCita nuevoEstado){
        Objects.requireNonNull(nuevoEstado, "Elnuevo estado no puede ser nulo");

        EstadoCita[] estadosValidos = estado.getEstadosValidosParaTransicion();
        boolean transicionValida= false;
        for (EstadoCita estadoValido : estadosValidos){
            if(estadoValido == nuevoEstado){
                transicionValida = true;
                break;
            }
        }
        if(!transicionValida){
            throw new IllegalArgumentException(
                    String.format("Transición de estado inválida: %s -> %s." + "Estados válidos desde %s: %s",
                            estado.getDescripcion(),
                            nuevoEstado.getDescripcion(),
                            estado.getDescripcion(),
                            java.util.Arrays.toString(estadosValidos))
            );
        }
        this.estado = nuevoEstado;
    }
    public String getResumenCompleto(){
        return String.format("Cita: %s con Dr. %s (%s) - Sala %s - %s - Estado: %s - Costo: $%s",
                paciente.getNombreCompleto(),
                medico.getApellido(),
                medico.getEspecialidad().getDescripcion(),
                sala.getNumero(),
                fechaHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                estado.getDescripcion(),
                costo);
    }

    public boolean estaActiva(){
        return estado.estaActiva();
    }

    public boolean estaFinalizada(){
        return estado.esEstadoFinal();
    }

    public String toCsvString() {
        return String.format("%s,%s,%s,%s,%s,%s,%s",
                paciente.getDni(),
                medico.getDni(),
                sala.getNumero(),
                fechaHora.toString(),
                costo.toString(),
                estado.name(),
                observaciones.replaceAll(",", ";"));
    }

    public static Cita fromCvsString(String csvString, Map<String, Paciente> pacientes, Map<String, Medico> medicos, Map<String, Sala> salas) throws CitaException{
        if(csvString == null || csvString.trim().isEmpty()){
            throw new CitaException("La línea CSV no puede ser nula ni vacia");
        }

        String[] values = csvString.split(",");
        if(values.length != 7){
            throw new CitaException(
                    String.format("Formato de CSV inválido para Cita. " + "Esperados 7 campos, encontrados %d. Línea %s",
                            values.length, csvString)
            );
        }
        try {
            String dniPaciente = values[0].trim();
            String dniMedico = values[1].trim();
            String numeroSala = values[2].trim();
            LocalDateTime fechaHora = LocalDateTime.parse(values[3].trim());
            BigDecimal costo = new BigDecimal(values[4].trim());
            EstadoCita estado = EstadoCita.valueOf(values[5].trim());
            String observaciones = values[6].trim().replaceAll(";", ",");

            Paciente paciente = pacientes.get(dniPaciente);
            Medico medico = medicos.get(dniMedico);
            Sala sala = salas.get(numeroSala);

            if (paciente == null){
                throw new CitaException(String.format("No se encontró el paciente con DNI: %s en la línea: %s ", dniPaciente, csvString));
            }

            if (medico == null){
                throw new CitaException(String.format("No se encontró el médico con DNI: %s en la línea: %s ", dniMedico, csvString));
            }

            if(sala == null){
                throw new CitaException(String.format("No se encontró la sala con número: %s en la línea: %s ", numeroSala, csvString));
            }
            Cita cita = new Cita(paciente, medico, sala, fechaHora, costo);

            cita.setEstado(estado);
            cita.setObservaciones(observaciones);
            return cita;
        } catch(Exception e){
            if (e instanceof CitaException){
                throw e;
            }
            throw new CitaException(
                    String.format("Error al deserializar cita desde CSV: %s. Línea: %s " , e.getMessage(), csvString), e
            );
        }
    }

    public int getDuracionEstimadaMinutos(){
        switch (medico.getEspecialidad()){
            case MEDICINA_GENERAL : return 30;
            case PEDIATRIA:
            case DERMATOLOGIA:
            case OFTALMOLOGIA:
                return 45;
            case CARDIOLOGIA:
            case NEUROLOGIA:
            case GINELOCOGIA:
            case UROLOGIA:
            case PSIQUIATRIA:
                return 60;
            case CIRUGIA_GENERAL:
            case TRAUMATOLOGIA:
            case ANESTESIOLOGIA:
                return 120;
            default: return 45;
        }
    }

    public LocalDateTime getFechaHoraFinEstimada(){
        return fechaHora.plusMinutes(getDuracionEstimadaMinutos());
    }

    public boolean tieneConflictoTemporal(Cita otraCita){
        if (otraCita == null) return false;
        LocalDateTime inicioEsta = this.fechaHora;
        LocalDateTime finEsta = this.getFechaHoraFinEstimada().plusMinutes(15);

        LocalDateTime inicioOtra = otraCita.getFechaHora();
        LocalDateTime finOtra = otraCita.getFechaHoraFinEstimada().plusMinutes(15);

        return inicioEsta.isBefore(finOtra) && finEsta.isAfter(inicioOtra);
    }

    public String getCodigoIdentificacion(){
        String fecha = fechaHora.format(DateTimeFormatter.ofPattern("yyyMMddHHmm"));
        return String.format("%s-%s-%s", paciente.getDni(), medico.getDni(), fecha);
    }

    public boolean esDeUrgencia(){
        int hora = fechaHora.getHour();
        int diaSemana = fechaHora.getDayOfWeek().getValue();
        LocalDateTime ahora = LocalDateTime.now();

        if(hora < 8 || hora >= 18) return true;
        if(diaSemana >= 6) return true;

        if(fechaHora.isBefore(ahora.plusHours(2))) return true;

        return false;
    }
}
