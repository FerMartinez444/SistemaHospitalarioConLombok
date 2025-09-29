package services;
import lombok.extern.slf4j.Slf4j;
import entities.Cita;
import entities.Medico;
import entities.Paciente;
import entities.Sala;
import exceptions.CitaException;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
@Slf4j

public class CitaManager implements CitaService {


    private final List<Cita> citas = new ArrayList<>();

    private final Map<Paciente,List<Cita>> citasPorPaciente = new ConcurrentHashMap<>();

    private final Map<Medico, List<Cita>> citasPorMedico = new ConcurrentHashMap<>();

    private final Map<Sala, List<Cita>> citasPorSala = new ConcurrentHashMap<>();

    private static final long MARGEN_HORAS_ENTRE_CITAS = 2;

    @Override
    public Cita programarCita(Paciente paciente, Medico medico, Sala sala, LocalDateTime fechaHora, BigDecimal costo) throws CitaException {
        log.info("Iniciando programación de cita: Paciente={}, Médico={}, Sala={}, Fecha={}",
                paciente != null ? paciente.getDni() : "null",
                medico != null ? medico.getDni() : "null",
                sala != null ? sala.getNumero() : "null",
                fechaHora);

        validarPatametrosEntrada(paciente, medico, sala, fechaHora, costo);

        validarReglasNegocio(fechaHora, costo);

        validarDisponibilidadMedico(medico, fechaHora);

        validarDisponibilidadSala(sala, fechaHora);

        validarCompatibilidadEspecialidades(medico, sala);
        Cita cita = new Cita(paciente, medico, sala, fechaHora, costo);

        registrarCitaEnSitema(cita);

        log.info("Cita programada exitosamente: ID={}", cita.getCodigoIdentificacion());
        return cita;
    }

    private void validarPatametrosEntrada (Paciente paciente, Medico medico, Sala sala, LocalDateTime fechaHora, BigDecimal costo) throws CitaException{
        if(paciente == null){
            throw new CitaException("El paciente no puede ser nulo");
        }
        if(medico == null) {
            throw new CitaException("El médico no puede ser nulo");
        }
        if(sala == null){
            throw new CitaException("La sala no puede ser nula");
        }
        if(fechaHora == null){
            throw new CitaException("La fecha y hora no pueden ser nulas");
        }
        if(costo == null){
            throw new CitaException("El costo no puede ser nulo");
        }
    }

    private void validarReglasNegocio(LocalDateTime fechaHora, BigDecimal costo) throws CitaException{
        if(fechaHora.isBefore(LocalDateTime.now())){
            throw new CitaException(
                    String.format("No se puede programar una cita en el pasado." + "Fecha solicitada: %s, Fecha actual: %s", fechaHora, LocalDateTime.now())
            );
        }
        if(costo.compareTo(BigDecimal.ZERO) <= 0){
            throw new CitaException(
                    String.format("El costo debe ser mayor que cero. Recibido: %s", costo));
        }
    }
    private Cita encontrarCitaConflictivaMedico(Medico medico, LocalDateTime fechaHora) {
        List<Cita> citasExistentes = citasPorMedico.get(medico);
        if (citasExistentes == null) return null;

        return citasExistentes.stream()
                .filter(cita -> cita.estaActiva())
                .filter(cita -> tienenConflictoTemporal(fechaHora, cita.getFechaHora()))
                .findFirst()
                .orElse(null);
    }

    private boolean tienenConflictoTemporal(LocalDateTime fecha1, LocalDateTime fecha2) {
        long horasDeAlerencia = Math.abs(ChronoUnit.HOURS.between(fecha1, fecha2));
        return horasDeAlerencia < MARGEN_HORAS_ENTRE_CITAS;
    }

    private void validarDisponibilidadMedico(Medico medico, LocalDateTime fechaHora) throws CitaException{
        if(!esMedicoDisponible(medico, fechaHora)){
            Cita citaConflictiva = encontrarCitaConflictivaMedico(medico, fechaHora);
            String detalleConflicto = citaConflictiva != null ? String.format("Tiene cita con %s el %s", citaConflictiva.getPaciente().getNombreCompleto(), citaConflictiva.getFechaHora()) : "Horario no dispobile";

            throw new CitaException(
                    String.format("El médico %s no está dispobile el %s. %s",
                            medico.getNombreCompleto(),
                            fechaHora, detalleConflicto)
            );
        }

    }

    private void validarDisponibilidadSala(Sala sala, LocalDateTime fechaHora) throws CitaException{
        if(!esSalaDisponible(sala, fechaHora)){
            Cita citaConflictiva = encontrarCitaConflictiva(sala, fechaHora);
            String detalleConflicto = citaConflictiva != null ?
                    String.format("Ocupada por Dr. %s atendiendo a %s el %s",
                            citaConflictiva.getMedico().getApellido(),
                            citaConflictiva.getPaciente().getNombreCompleto(),
                            citaConflictiva.getFechaHora()) : "Horario no disponible";

            throw new CitaException(
                    String.format("La sala %s no está disponible el %s, %s",
                            sala.getNumero(), fechaHora, detalleConflicto)
            );
        }
    }

    private void validarCompatibilidadEspecialidades(Medico medico, Sala sala) throws CitaException{
        if(!medico.puedeAtenderEn(sala)) {
            throw new CitaException(
                    String.format("Incompatibilidad: El médico %s (%s) no puede atender " + "en la sala %s (%s del departamento de %s)",
                            medico.getNombreCompleto(), medico.getEspecialidad().getDescripcion(), sala.getNumero(), sala.getTipo(), sala.getEspecialidad().getDescripcion())
            );
        }
    }

    private void registrarCitaEnSitema(Cita cita){
        citas.add(cita);
        actualizarIndicePaciente(cita.getPaciente(), cita);
        actualizarIndiceMedico(cita.getMedico(), cita);
        actualizarIndiceSala(cita.getSala(), cita);

        cita.getPaciente().addCita(cita);
        cita.getMedico().addCita(cita);
        cita.getSala().addCita(cita);

        log.debug("Cita registrada en todos los índices: {}", cita.getCodigoIdentificacion());
    }

    private boolean esMedicoDisponible(Medico medico, LocalDateTime fechaHora){
        List<Cita> citasExistentes = citasPorMedico.get(medico);
        if(citasExistentes == null || citasExistentes.isEmpty()){
            return true;
        }

        return citasExistentes.stream().filter(cita -> cita.estaActiva()).noneMatch(cita -> tieneConflictoTemporal(fechaHora, cita.getFechaHora()));
    }

    private boolean esSalaDisponible(Sala sala, LocalDateTime fechaHora){
        List<Cita> citasExistentes = citasPorSala.get(sala);

        if(citasExistentes == null || citasExistentes.isEmpty()){
            return true;
        }

        return citasExistentes.stream().filter(cita -> cita.estaActiva()).noneMatch(cita -> tieneConflictoTemporal(fechaHora, cita.getFechaHora()));
    }

    private boolean tieneConflictoTemporal(LocalDateTime fecha1, LocalDateTime fecha2){
        long horasDeAlerencia = Math.abs(ChronoUnit.HOURS.between(fecha1, fecha2));
        return horasDeAlerencia < MARGEN_HORAS_ENTRE_CITAS;
    }

    private Cita encontrarCitaConflictiva(Sala sala, LocalDateTime fechaHora){
        List<Cita> citasExistentes = citasPorSala.get(sala);
        if(citasExistentes == null) return null;
        return citasExistentes.stream().filter(cita -> cita.estaActiva()).
                filter(cita -> tieneConflictoTemporal(fechaHora, cita.getFechaHora())).
                findFirst().orElse(null);
    }

    private void actualizarIndicePaciente(Paciente paciente, Cita cita){
        citasPorPaciente.computeIfAbsent(paciente, k -> new ArrayList<>()).add(cita);
    }

    private void actualizarIndiceMedico(Medico medico, Cita cita){
        citasPorMedico.computeIfAbsent(medico, k -> new ArrayList<>()).add(cita);
    }

    private void actualizarIndiceSala(Sala sala, Cita cita){
        citasPorSala.computeIfAbsent(sala, k -> new ArrayList<>()).add(cita);

    }



    @Override
    public List<Cita> getCitasPorPaciente(Paciente paciente){
        if(paciente == null){
            log.warn("Intento de consulta con paciente null");
            throw new IllegalArgumentException("El paciente no puede ser null");
        }
        List<Cita> citasPaciente = citasPorPaciente.get(paciente);
        if(citasPaciente != null){
            return citasPaciente.stream().sorted((c1, c2) -> c2.getFechaHora().compareTo(c1.getFechaHora())).collect(Collectors.toList());
        } else {
            log.debug("No se encontraron citas para paciente DNI: {}", paciente.getDni());
            return Collections.emptyList();
        }
    }

    @Override
    public List<Cita> getCitasPorMedico(Medico medico){
        if (medico == null){
            log.warn("Intento de consulta con médico null");
            throw new IllegalArgumentException("El médico no puede ser null");
        }
        List<Cita> citasMedico = citasPorMedico.get(medico);
        if(citasMedico != null){
            List<Cita> resultado = citasMedico.stream().sorted((c1, c2) -> c1.getFechaHora().compareTo(c2.getFechaHora())).
                    collect(Collectors.toList());
            log.debug("Médico {} tiene {} citas registradas", medico.getNombreCompleto(), resultado.size());

            return resultado;
        } else {
            log.debug("No se encontraron citas para médico DNI: {}", medico.getDni());
            return Collections.emptyList();
        }
    }

    @Override
    public List<Cita> getCitasPorSala(Sala sala){
        if(sala == null){
            log.warn("Intento de consulta con sala null");
            throw new IllegalArgumentException("La sala no puede ser null");
        }

        List<Cita> citasSala = citasPorSala.get(sala);
        if(citasSala != null){
            List<Cita> resultado = citasSala.stream().sorted((c1, c2) -> c1.getFechaHora().compareTo(c2.getFechaHora())).collect(Collectors.toList());

            log.debug("Sala {} tiene {} citas registradas", sala.getNumero(), resultado.size());
            return resultado;
        } else{
            log.debug("No se encontraron citas para sala: {}", sala.getNumero());
            return Collections.emptyList();
        }
    }

    @Override
    public void guardarCitas(String filename) throws IOException{
        if (filename == null || filename.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre del archivo no puede ser null ni vacío");
        }
        log.info("Iniciando guardado de {} citas en archivo: {}", citas.size(), filename);

        String tempFilename = filename + ".tmp";
        File tempFile = new File(tempFilename);
        File finalFile = new File(filename);

        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(tempFile)))){
            writer.println("# Sistema de Gestión Hospitalaria - Exportación de Citas");
            writer.println("# Formato: DNI_Paciente,DNI_Medico,Numero_Sala,FechaHora,Costo,Estado,Observaciones");
            writer.println("# Fecha de exportación: " + LocalDateTime.now());

            int citasEscritas = 0;
            for (Cita cita : citas){
                try{
                    writer.println(cita.toCsvString());
                    citasEscritas++;

                    if (citasEscritas % 100 == 0){
                        log.debug("Escritas {} de {} citas", citasEscritas, citas.size());

                    }
                } catch (Exception e){
                    log.error("Error al serializar cita: {}", cita.getCodigoIdentificacion(), e);
                    throw new IOException("Error al serializar cita: " + e.getMessage(), e);
                }
            }
            writer.flush();
            log.info("Escritura completada: {} citas en archivo temporal", citasEscritas);
        } catch (IOException e){
            log.error("Error durante la escritura del archivo temporal: {}", tempFilename, e);
            if (tempFile.exists()){
                tempFile.delete();
            }
            throw e;
        }
        try {
            if (finalFile.exists()){
                log.info("Sobrescribiendo archivo existente: {}", filename);
            }
            if (!tempFile.renameTo(finalFile)){
                throw new IOException("No se pudo mover el archivo temporal al destino final");
            }
            log.info("Guardado exitoso: {} citas en archivo {}", citas.size(), filename);
        } catch (Exception e){
            log.error("Error al finalizar el guardado", e);
            if (tempFile.exists()){
                tempFile.delete();
            } throw new IOException ("Error al finalizar el guardado: "+ e.getMessage(), e);
        }
    }

    @Override
    public void cargarCitas(String filename, Map<String, Paciente> pacientes, Map<String, Medico> medicos, Map<String, Sala> salas) throws IOException, ClassNotFoundException, CitaException {
        if (filename == null || filename.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del archivo no puede ser null ni vacío");
        }
        if (pacientes == null || medicos == null || salas == null) {
            throw new IllegalArgumentException("Los mapas de lookup no pueden ser null");
        }

        File file = new File(filename);
        if (!file.exists()) {
            throw new IOException("El archivo no existe: " + filename);
        }
        if (!file.canRead()) {
            throw new IOException("No se puede leer el archivo: " + filename);
        }
        log.info("Iniciando carga de citas desde archivo: {} (tamaño: {} bytes)",
                filename, file.length());
        log.info("Mapas de lookup disponibles - Pacientes: {}, Médicos: {}, Salas: {}",
                pacientes.size(), medicos.size(), salas.size());
        limpiarEstadoActual();

        int lineasProcesadas = 0;
        int citasCargadas = 0;
        List<String> errores = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                lineasProcesadas++;
                if (linea.trim().isEmpty() || linea.trim().startsWith("#")) {
                    continue;
                }
            }
            try {
                Cita cita = Cita.fromCvsString(linea, pacientes, medicos, salas);
                registrarCitaCargada(cita);
                citasCargadas++;

                if (citasCargadas % 50 == 0) {
                    log.debug("Cargadas {} citas (línea {})", citasCargadas, lineasProcesadas);
                }
            } catch (CitaException e) {
                String error = String.format("Línea %d: %s", lineasProcesadas, e.getMessage());
                errores.add(error);
                log.warn("Error en línea {}: {}", lineasProcesadas, e.getMessage());
                if (errores.size() > 10) {
                    throw new CitaException("Demasiados errores en el archivo (>10). Primeros errores: " + errores.subList(0, 5));
                }
            }
        }catch (IOException e){
            log.error("Error de E/O durante la carga del archivo", e);
            limpiarEstadoActual();
            throw e;
        }
        if(!errores.isEmpty()){
            log.warn("Carga completada con {} errores de {} líneas procesadas", errores.size(), lineasProcesadas);
        }
        log.info("Carga exitosa: {} citas cargadas de {} líneas procesadas de {}", citasCargadas, lineasProcesadas, filename);

        validarIntegridadPostCarga();
    }

    private void limpiarEstadoActual(){
        log.debug("Limpiando estado actual - Citas: {}", citas.size());

        citas.clear();
        citasPorPaciente.clear();
        citasPorMedico.clear();
        log.debug("Estado limpiado completamente");
    }

    private void registrarCitaCargada (Cita cita) {
        citas.add(cita);
        actualizarIndicePaciente(cita.getPaciente(), cita);
        actualizarIndiceMedico(cita.getMedico(), cita);
        actualizarIndiceSala(cita.getSala(), cita);
    }

    private void validarIntegridadPostCarga(){
        int totalCitasIndices = citasPorPaciente.values().stream().mapToInt(List::size).sum();
        if (totalCitasIndices != citas.size()){
            log.error("INconsistencia detectada: Lista principal tiene {} citas, " + "índices suman {}", citas.size(), totalCitasIndices);
            throw new IllegalStateException("Estado inconsistente después de la carga");
        }
        log.debug("Validación de integridad exitosa: {} citas conistentes", citas.size());
    }

    public String getEstadisticas(){
        long citasActivas = citas.stream().filter(Cita::estaActiva).count();
        long citasCompletadas = citas.stream().filter(cita -> cita.getEstado().esEstadoFinal()).count();

        return String.format("CitaManager - Total: %d, Activas: %d, Finalizadas: %d, " +
                        "Pacientes únicos: %d, Médicos únicos: %d, Salas únicas: %d",
                citas.size(), citasActivas, citasCompletadas,
                citasPorPaciente.size(), citasPorMedico.size(), citasPorSala.size());
    }

    public int getTotalCitas(){
        return citas.size();
    }

    public boolean isEmpty(){
        return citas.isEmpty();
    }

}


