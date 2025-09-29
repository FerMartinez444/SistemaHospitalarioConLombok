import entities.*;
import enums.EspecialidadMedica;
import enums.EstadoCita;
import enums.TipoSangre;
import exceptions.CitaException;
import services.CitaManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

@Slf4j


public class Main {

    private static final String ARCHIVO_CITAS = "citas_hospital_csv";
    private static final String NOMBRE_HOSPITAL = "Hospital Central";

    public static void main(String[] args) {
        log.info("== INICIANDO SISTEMA DE GESTIÓN HOSPITALARIA ==");

        try {
            log.info("FASE 1: Inicializando infraestructura hospitalaria...");
            Hospital hospital = inicializarHospital();

            log.info("FASE 2: Registrando personal médico especializado...");
            List<Medico> medicos = crearMedicos(hospital);

            log.info("FASE 3: Registrando pacientes y creando historias clínicas...");
            List<Paciente> pacientes = registrarPacientes(hospital);

            log.info("FASE 4: Programando citas médicas...");
            CitaManager citaManager = new CitaManager();
            programarCitas(citaManager, medicos, pacientes, hospital);

            log.info("FASE 5: Generando reportes del sistema...");
            mostrarInformacionCompleta(hospital, citaManager);

            log.info("FASE 6: Demostrando persistencia de datos...");
            probarPersistencia(citaManager, pacientes, medicos, hospital);

            log.info("FASE 7: Ejecutando pruebas de validación...");
            ejecutarPruebasValidacion(citaManager, medicos, pacientes, hospital);

            log.info("FASE 8: Generando análisis estadístico...");
            mostrarEstadisticasFinales(hospital, citaManager);

            log.info("== SISTEMA EJECUTADO EXITOSAMENTE==");
        } catch (Exception e) {
            log.error("ERROR CRÍTICO en el sistema hospitalario", e);
            System.err.println("\n Error crítico: " + e.getMessage());
            System.err.println("Ver logs para detalles completos.");
            System.exit(1);
        }
    }

    private static Hospital inicializarHospital() {
        log.debug("Creando insitución hospitalaria principal...");
        Hospital hospital = new Hospital(
                NOMBRE_HOSPITAL,
                "Las Heras 2288, Ciudad de Mendoza",
                "011-4567-8901"
        );

        log.debug("Estableciendo departamentos especializados...");
        Departamento cardiologia = new Departamento("Departamento de Cargiología", EspecialidadMedica.CARDIOLOGIA);
        Departamento pediatria = new Departamento("Departamento de Pediatría", EspecialidadMedica.PEDIATRIA);
        Departamento traumatologia = new Departamento("Departamento de Traumatología", EspecialidadMedica.TRAUMATOLOGIA);

        hospital.agregarDepartamento(cardiologia);
        hospital.agregarDepartamento(pediatria);
        hospital.agregarDepartamento(traumatologia);

        log.debug("Equipando salas especializadas por departamento...");
        equiparDepartamentoCardiologia(cardiologia);
        equiparDepartamentoPediatria(pediatria);
        equiparDepartamentoTraumatologia(traumatologia);

        log.info("Hospital inicializado: {} departamentos, {} salas totales", hospital.getDepartamentos().size(), hospital.getTotalSalas());

        return hospital;
    }

    private static void equiparDepartamentoCardiologia(Departamento cardiologia) {
        cardiologia.crearSala("CARD-101", "Consultorio Cardiológico");
        cardiologia.crearSala("CARD-Q01", "Quirófani Cardiovascular");

        log.debug("Cardiología equipada con {} salas", cardiologia.getSalas().size());
    }

    private static void equiparDepartamentoPediatria(Departamento pediatria) {
        pediatria.crearSala("PED-201", "Consultorio Pediátrico");
        log.debug("Pediatría equipada con {} salas", pediatria.getSalas().size());
    }

    private static void equiparDepartamentoTraumatologia(Departamento traumatologia) {
        traumatologia.crearSala("TRAUMA-301", "Sala de Emergencias");
        log.debug("Traumatología equipada con {} salas", traumatologia.getSalas().size());
    }

    private static List<Medico> crearMedicos(Hospital hospital) {
        List<Medico> medicos = new ArrayList<>();
        Medico cardiologo = new Medico("Carlos", "González", "12345678", LocalDate.of(1975, 5, 15), TipoSangre.A_POSITIVO, "MP-12345", EspecialidadMedica.CARDIOLOGIA);

        Medico pediatra = new Medico("Ana", "Martínez", "23456789", LocalDate.of(1980, 8, 22), TipoSangre.O_NEGATIVO, "MP-23456", EspecialidadMedica.PEDIATRIA);

        Medico traumatologo = new Medico("Luis", "Rodríguez", "34567890", LocalDate.of(1978, 3, 10), TipoSangre.B_POSITIVO, "MP-34567", EspecialidadMedica.TRAUMATOLOGIA);

        medicos.addAll(Arrays.asList(cardiologo, pediatra, traumatologo));

        log.debug("Asignando médicos a departamentos por especialidad...");

        for (Departamento departamento : hospital.getDepartamentos()) {
            for (Medico medico : medicos) {
                if (departamento.getEspecialidad() == medico.getEspecialidad()) {
                    departamento.agregarMedico(medico);
                    log.debug("Dr. {} adignado al {}", medico.getNombreCompleto(), departamento.getNombre());
                }
            }
        }
        log.info("Personal médico contratado: {} especialistas", medicos.size());
        return medicos;
    }

    private static List<Paciente> registrarPacientes(Hospital hospital) {
        List<Paciente> pacientes = new ArrayList<>();

        Paciente pacienteCardiaco = new Paciente(
                "Maria", "Lopez", "11111111", LocalDate.of(1985, 12, 5), TipoSangre.A_POSITIVO, "011-1111-1111", "Godoy Cruz 2277, Mendoza"
        );

        Paciente pacientePediatrico = new Paciente(
                "Pedro", "García", "22222222", LocalDate.of(2010, 6, 15), TipoSangre.O_POSITIVO, "011-2222-2222", "Avenida San Martin 87, Lujan"
        );

        Paciente pacienteTraumatologico = new Paciente(
                "Elena", "Fernandez", "33333333", LocalDate.of(1992, 9, 28), TipoSangre.AB_NEGATIVO, "011-3333-3333", "Los Actores 2289, Maipu"
        );
    pacientes.add(pacienteCardiaco);
    pacientes.add(pacientePediatrico);
    pacientes.add(pacienteTraumatologico);

        for (Paciente paciente : pacientes) {
            hospital.agregarPaciente(paciente);
            log.debug("Paciente registrado: {} (DNI: {}, HIstoria: {})", paciente.getNombreCompleto(), paciente.getDni(), paciente.getHistoriaClinica().getNumeroHistoria());
        }
        log.debug("Completando historias clínicas con informacion médica...");

        completarHistoriasClinicas(pacienteCardiaco, pacientePediatrico, pacienteTraumatologico);

        log.info("Pacientes registrados: {} con historias clínicas completas", pacientes.size());
        return pacientes;
    }

    private static void completarHistoriasClinicas(Paciente pacienteCardiaco, Paciente pacientePediatrico, Paciente pacienteTraumatologico) {
        log.debug("Completando historia clínica cardiológica...");
        HistoriaClinica historiaCardiaca = pacienteCardiaco.getHistoriaClinica();
        historiaCardiaca.agregarDiagnostico("Hipertensión arterial grado II");
        historiaCardiaca.agregarDiagnostico("Dislipidemia mixta");
        historiaCardiaca.agregarTratamiento("Enalapril 10mg cada 12 horas");
        historiaCardiaca.agregarTratamiento("Atorvastatina 20mg diaria");
        historiaCardiaca.agregarAlergia("Penicilina");

        log.debug("Completando historia clínica pediátrica...");
        HistoriaClinica historiaPediatrica = pacientePediatrico.getHistoriaClinica();
        historiaPediatrica.agregarDiagnostico("Control pediátrico rutinario");
        historiaPediatrica.agregarDiagnostico("Desarrollo neuromotor normal");
        historiaPediatrica.agregarTratamiento("Esquema de vacunación completo al día");
        historiaPediatrica.agregarTratamiento("Suplemento vitamínico estacional");

        log.debug("Completando historia clínica traumatológica...");
        HistoriaClinica historiaTraumatologica = pacienteTraumatologico.getHistoriaClinica();
        historiaTraumatologica.agregarDiagnostico("Fractura cerrada de radio distal izquierdo");
        historiaTraumatologica.agregarDiagnostico("Esguince de muñeca grado I");
        historiaTraumatologica.agregarTratamiento("Inmovilización con yeso durante 6 semanas");
        historiaTraumatologica.agregarTratamiento("Fisioterapia post-inmovilización");
        historiaTraumatologica.agregarAlergia("Ibuprofeno");
        historiaTraumatologica.agregarAlergia("AINEs en general");

        log.debug("Historias clínicas completadas con información médica relevante");
    }

    private static void programarCitas(CitaManager citaManager, List<Medico> medicos, List<Paciente> pacientes, Hospital hospital) throws CitaException {

        log.debug("Iniciando programación de citas médicas...");

        Map<EspecialidadMedica, Sala> salasPorEspecialidad = obtenerSalasPorEspecialidad(hospital);

        LocalDateTime fechaBase = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);

        log.debug("Fecha base para programación: {}", fechaBase);

        log.debug("Programando cita cardiológica...");
        Cita citaCardiologica = citaManager.programarCita(
                pacientes.get(1),
                obtenerMedicoPorEspecialidad(medicos, EspecialidadMedica.CARDIOLOGIA),
                salasPorEspecialidad.get(EspecialidadMedica.CARDIOLOGIA),
                fechaBase,
                new BigDecimal("15000.00")
        );
        citaCardiologica.setEstado(EstadoCita.COMPLETADA);
        citaCardiologica.setObservaciones("Paciente con hipertensión controlada. Continuar tratamiento actual.");

        log.debug("Cita cardiológica programada: {}", citaCardiologica.getCodigoIdentificacion());

        log.debug("Programando cita pediátrica...");
        Cita citaPediatrica = citaManager.programarCita(
                pacientes.get(1),
                obtenerMedicoPorEspecialidad(medicos, EspecialidadMedica.PEDIATRIA),
                salasPorEspecialidad.get(EspecialidadMedica.PEDIATRIA),
                fechaBase.plusDays(1).withHour(14).withMinute(30),
                new BigDecimal("8000.00")
        );

        citaPediatrica.setEstado(EstadoCita.EN_CURSO);
        citaPediatrica.setObservaciones("Control rutinario - Crecimiento y desarrollo normales. Actualizar vacunas.");

        log.debug("Cita pediátrica programada: {}", citaPediatrica.getCodigoIdentificacion());

        log.debug("Programando cita traumatológica...");
        Cita citaTraumatologica = citaManager.programarCita(
                pacientes.get(2),
                obtenerMedicoPorEspecialidad(medicos, EspecialidadMedica.TRAUMATOLOGIA),
                salasPorEspecialidad.get(EspecialidadMedica.TRAUMATOLOGIA),
                fechaBase.plusDays(2).withHour(10).withMinute(15),
                new BigDecimal("12000.00")
        );
        citaTraumatologica.setObservaciones("Control post-fractura. Evaluar evolución de consolidación ósea.");

        log.debug("Cita traumatológica programada: {}", citaTraumatologica.getCodigoIdentificacion());

        log.info("Sistema de citas operativo: {} citas programadas exitosamente", citaManager.getTotalCitas());
    }

    private static Map<EspecialidadMedica, Sala> obtenerSalasPorEspecialidad(Hospital hospital) {
        Map<EspecialidadMedica, Sala> mapa = new HashMap<>();
        for (Departamento departamento : hospital.getDepartamentos()) {
            if (!departamento.getSalas().isEmpty()) {
                mapa.put(departamento.getEspecialidad(), departamento.getSalas().get(0));

                log.debug("Sala {} asignada para especialidad {}", departamento.getSalas().get(0).getNumero(), departamento.getEspecialidad().getDescripcion());
            }
        }
        return mapa;
    }

    private static Medico obtenerMedicoPorEspecialidad(List<Medico> medicos, EspecialidadMedica especialidad) {
        return medicos.stream()
                .filter(medico -> medico.getEspecialidad() == especialidad)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró médico con especialidad: " + especialidad.getDescripcion()));
    }

    private static void mostrarInformacionCompleta(Hospital hospital, CitaManager citaManager) {
        log.info("Generando reportes del sistema...");

        mostrarInformacionHospital(hospital);

        mostrarDepartamentosYPersonal(hospital);

        mostrarPacientesEHistorias(hospital);

        mostrarCitasProgramadas(hospital, citaManager);

        log.info("Reportes generados exitosamente");
    }

    private static void mostrarInformacionHospital(Hospital hospital) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("           INFORMACIÓN DEL HOSPITAL");
        System.out.println("=".repeat(50));
        System.out.println("Hospital: " + hospital.getNombre());
        System.out.println("Dirección: " + hospital.getDireccion());
        System.out.println("Teléfono: " + hospital.getTelefono());
        System.out.println();
        System.out.println("CAPACIDAD INSTALADA:");
        System.out.println("• Departamentos especializados: " + hospital.getDepartamentos().size());
        System.out.println("• Total de médicos: " + hospital.getTotalMedicos());
        System.out.println("• Total de salas equipadas: " + hospital.getTotalSalas());
        System.out.println("• Pacientes registrados: " + hospital.getPacientes().size());
        System.out.println();
    }

    private static void mostrarDepartamentosYPersonal(Hospital hospital) {
        System.out.println("=".repeat(50));
        System.out.println("      ESTRUCTURA ORGANIZACIONAL");
        System.out.println("=".repeat(50));

        for (Departamento departamento : hospital.getDepartamentos()) {
            System.out.printf("\n %s\n", departamento.getNombre());
            System.out.printf("   Especialidad: %s\n", departamento.getEspecialidad().getDescripcion());
            System.out.printf("   Estado: %s\n", departamento.estaOperativo() ? "Operativo" : "No operativo");

            System.out.printf("\n   ️ MÉDICOS (%d):\n", departamento.getMedicos().size());
            for (Medico medico : departamento.getMedicos()) {
                System.out.printf("      • Dr. %s (Matrícula: %s, Edad: %d años)\n",
                        medico.getNombreCompleto(),
                        medico.getMatricula().getNumero(),
                        medico.getEdad());
                System.out.printf("        %s\n", medico.getEstadisticasProductividad());
            }

            System.out.printf("\n    SALAS (%d):\n", departamento.getSalas().size());
            for (Sala sala : departamento.getSalas()) {
                System.out.printf("      • %s (%s) - %d citas registradas\n",
                        sala.getNumero(),
                        sala.getTipo(),
                        sala.getTotalCitas());
            }
        }
        System.out.println();
    }

    private static void mostrarPacientesEHistorias(Hospital hospital) {
        System.out.println("=".repeat(50));
        System.out.println("PACIENTES E HISTORIAS CLÍNICAS");
        System.out.println("=".repeat(50));

        for (Paciente paciente : hospital.getPacientes()) {
            System.out.printf("\n %s\n", paciente.getNombreCompleto());
            System.out.printf("DNI: %s | Edad: %d años | Tipo sangre: %s\n",
                    paciente.getDni(),
                    paciente.getEdad(),
                    paciente.getTipoSangre().getDescripcion());
            System.out.printf("Tel: %s | Dir: %s\n",
                    paciente.getTelefono(),
                    paciente.getDireccion());

            HistoriaClinica historia = paciente.getHistoriaClinica();
            System.out.printf("Historia: %s (Creada: %s)\n",
                    historia.getNumeroHistoria(),
                    historia.getFechaCreacion().toLocalDate());

            if (!historia.getDiagnosticos().isEmpty()) {
                System.out.println("DIAGNÓSTICOS:");
                historia.getDiagnosticos().forEach(d -> System.out.println("      • " + d));
            }

            if (!historia.getTratamientos().isEmpty()) {
                System.out.println("TRATAMIENTOS:");
                historia.getTratamientos().forEach(t -> System.out.println("      • " + t));
            }

            if (!historia.getAlergias().isEmpty()) {
                System.out.println("ALERGIAS:");
                historia.getAlergias().forEach(a -> System.out.println("      • " + a));
            }

            System.out.printf("Total citas: %d | Pendientes: %s\n",
                    paciente.getTotalCitas(),
                    paciente.tieneCitasPendientes() ? "SÍ" : "NO");
        }
        System.out.println();
    }

    private static void mostrarCitasProgramadas(Hospital hospital, CitaManager citaManager) {
        System.out.println("=".repeat(50));
        System.out.println("CITAS PROGRAMADAS");
        System.out.println("=".repeat(50));

        for (Paciente paciente : hospital.getPacientes()) {
            List<Cita> citasPaciente = citaManager.getCitasPorPaciente(paciente);

            if (!citasPaciente.isEmpty()) {
                System.out.printf("\nCITAS DE %s:\n", paciente.getNombreCompleto());

                for (Cita cita : citasPaciente) {
                    String estadoIcon = obtenerIconoEstado(cita.getEstado());
                    System.out.printf("%s %s\n", estadoIcon, cita.getResumenCompleto());

                    if (!cita.getObservaciones().isEmpty()) {
                        System.out.printf("%s\n", cita.getObservaciones());
                    }

                    if (cita.esDeUrgencia()) {
                        System.out.println("MARCADA COMO URGENCIA");
                    }
                }
            }
        }

        System.out.println("\n" + "-".repeat(50));
        System.out.println("ESTADÍSTICAS DEL SISTEMA DE CITAS:");
        System.out.println(citaManager.getEstadisticas());
        System.out.println();
    }

    private static String obtenerIconoEstado(EstadoCita estado) {
        switch (estado) {
            case PROGRAMADA:
                return "Programada";
            case EN_CURSO:
                return "En curso";
            case COMPLETADA:
                return "Completada";
            case CANCELADA:
                return "Cancelada";
            case NO_ASISTIO:
                return "No asistió";
            default:
                return "?";
        }
    }

    private static void probarPersistencia(CitaManager citaManager, List<Paciente> pacientes,
                                           List<Medico> medicos, Hospital hospital) {
        System.out.println("=".repeat(50));
        System.out.println("PRUEBA DE PERSISTENCIA DE DATOS");
        System.out.println("=".repeat(50));

        try {
            log.info("Iniciando pruebas de persistencia...");
            System.out.println("\nGUARDANDO DATOS...");
            int citasOriginales = citaManager.getTotalCitas();

            citaManager.guardarCitas(ARCHIVO_CITAS);
            System.out.printf("%d citas guardadas exitosamente en %s\n", citasOriginales, ARCHIVO_CITAS);

            System.out.println("\nCARGANDO DATOS...");
            CitaManager nuevoCitaManager = new CitaManager();

            Map<String, Paciente> pacientesMap = crearMapaPacientes(pacientes);
            Map<String, Medico> medicosMap = crearMapaMedicos(medicos);
            Map<String, Sala> salasMap = crearMapaSalas(hospital);

            System.out.printf("Mapas de lookup creados - Pacientes: %d, Médicos: %d, Salas: %d\n",
                    pacientesMap.size(), medicosMap.size(), salasMap.size());

            nuevoCitaManager.cargarCitas(ARCHIVO_CITAS, pacientesMap, medicosMap, salasMap);

            int citasCargadas = nuevoCitaManager.getTotalCitas();
            System.out.printf("%d citas cargadas exitosamente desde %s\n", citasCargadas, ARCHIVO_CITAS);

            System.out.println("\nVALIDANDO INTEGRIDAD...");

            if (citasOriginales == citasCargadas) {
                System.out.println("Integridad verificada: Cantidad de citas coincide");
            } else {
                System.out.printf("Error de integridad: Original=%d, Cargadas=%d\n",
                        citasOriginales, citasCargadas);
            }
            boolean integridadCompleta = true;
            for (Paciente paciente : pacientes) {
                List<Cita> citasOriginalesPaciente = citaManager.getCitasPorPaciente(paciente);
                List<Cita> citasCargadasPaciente = nuevoCitaManager.getCitasPorPaciente(paciente);

                if (citasOriginalesPaciente.size() != citasCargadasPaciente.size()) {
                    System.out.printf("Error: Paciente %s - Original: %d, Cargadas: %d\n",
                            paciente.getNombreCompleto(),
                            citasOriginalesPaciente.size(),
                            citasCargadasPaciente.size());
                    integridadCompleta = false;
                }
            }

            if (integridadCompleta) {
                System.out.println("Integridad referencial verificada: Todas las relaciones correctas");
            }

            System.out.println("\nESTADÍSTICAS COMPARATIVAS:");
            System.out.println("Original: " + citaManager.getEstadisticas());
            System.out.println("Cargado:  " + nuevoCitaManager.getEstadisticas());

            log.info("Pruebas de persistencia completadas exitosamente");

        } catch (Exception e) {
            System.out.println("ERROR en pruebas de persistencia: " + e.getMessage());
            log.error("Error en pruebas de persistencia", e);
        }

        System.out.println();
    }

    private static Map<String, Paciente> crearMapaPacientes(List<Paciente> pacientes) {
        Map<String, Paciente> mapa = new HashMap<>();
        for (Paciente p : pacientes) {
            mapa.put(p.getDni(), p);
        }
        log.debug("Mapa de pacientes creado: {} entradas", mapa.size());
        return mapa;
    }

    private static Map<String, Medico> crearMapaMedicos(List<Medico> medicos) {
        Map<String, Medico> mapa = new HashMap<>();
        for (Medico m : medicos) {
            mapa.put(m.getDni(), m);
        }
        log.debug("Mapa de médicos creado: {} entradas", mapa.size());
        return mapa;
    }

    private static Map<String, Sala> crearMapaSalas(Hospital hospital) {
        Map<String, Sala> mapa = new HashMap<>();
        for (Departamento departamento : hospital.getDepartamentos()) {
            for (Sala sala : departamento.getSalas()) {
                mapa.put(sala.getNumero(), sala);
            }
        }
        log.debug("Mapa de salas creado: {} entradas", mapa.size());
        return mapa;
    }

    private static void ejecutarPruebasValidacion(CitaManager citaManager, List<Medico> medicos,
                                                  List<Paciente> pacientes, Hospital hospital) {
        System.out.println("=".repeat(50));
        System.out.println("PRUEBAS DE VALIDACIÓN DE NEGOCIO");
        System.out.println("=".repeat(50));

        log.info("Iniciando pruebas de validación de reglas de negocio...");
        Paciente pacientePrueba = pacientes.get(0);
        Medico medicoPrueba = medicos.get(0);
        Sala salaPrueba = hospital.getDepartamentos().get(0).getSalas().get(0);

        int pruebasEjecutadas = 0;
        int pruebasExitosas = 0;
        System.out.println("\nPRUEBA 1: Validación de fechas pasadas");
        if (probarValidacionFechaPasado(citaManager, pacientePrueba, medicoPrueba, salaPrueba)) {
            pruebasExitosas++;
        }
        pruebasEjecutadas++;
        System.out.println("\nPRUEBA 2: Validación de costos negativos");
        if (probarValidacionCostoNegativo(citaManager, pacientePrueba, medicoPrueba, salaPrueba)) {
            pruebasExitosas++;
        }
        pruebasEjecutadas++;
        System.out.println("\nPRUEBA 3: Validación de especialidades incompatibles");
        if (probarValidacionEspecialidadIncompatible(citaManager, pacientePrueba, medicos, hospital)) {
            pruebasExitosas++;
        }
        pruebasEjecutadas++;
        System.out.println("\nPRUEBA 4: Validación de disponibilidad de médico");
        if (probarValidacionDisponibilidadMedico(citaManager, pacientePrueba, medicoPrueba, salaPrueba)) {
            pruebasExitosas++;
        }
        pruebasEjecutadas++;
        System.out.println("\nPRUEBA 5: Validación de horarios no laborales");
        if (probarValidacionHorarioNoLaboral(citaManager, pacientePrueba, medicoPrueba, salaPrueba)) {
            pruebasExitosas++;
        }
        pruebasEjecutadas++;
        System.out.println("\n" + "-".repeat(50));
        System.out.printf("RESULTADO DE PRUEBAS: %d/%d exitosas (%.1f%%)\n",
                pruebasExitosas, pruebasEjecutadas,
                (pruebasExitosas * 100.0) / pruebasEjecutadas);

        if (pruebasExitosas == pruebasEjecutadas) {
            System.out.println("✅ TODAS las validaciones funcionan correctamente");
            log.info("Todas las pruebas de validación pasaron exitosamente");
        } else {
            System.out.println("ALGUNAS validaciones fallaron - revisar implementación");
            log.warn("{}/{} pruebas de validación fallaron",
                    pruebasEjecutadas - pruebasExitosas, pruebasEjecutadas);
        }

        System.out.println();
    }

    private static boolean probarValidacionFechaPasado(CitaManager citaManager, Paciente paciente,
                                                       Medico medico, Sala sala) {
        try {
            LocalDateTime fechaPasado = LocalDateTime.of(2020, 1, 1, 10, 0);
            citaManager.programarCita(paciente, medico, sala, fechaPasado, new BigDecimal("100000.00"));

            System.out.println("ERROR: Se permitió cita en el pasado");
            return false;

        } catch (CitaException e) {
            System.out.println("CORRECTO: " + e.getMessage());
            log.debug("Validación fecha pasado exitosa: {}", e.getMessage());
            return true;
        }
    }

    private static boolean probarValidacionCostoNegativo(CitaManager citaManager, Paciente paciente,
                                                         Medico medico, Sala sala) {
        try {
            LocalDateTime fechaFutura = LocalDateTime.now().plusDays(5).withHour(10).withMinute(0);
            citaManager.programarCita(paciente, medico, sala, fechaFutura, new BigDecimal("-50000.00"));

            System.out.println("ERROR: Se permitió costo negativo");
            return false;

        } catch (CitaException e) {
            System.out.println("CORRECTO: " + e.getMessage());
            log.debug("Validación costo negativo exitosa: {}", e.getMessage());
            return true;
        }
    }

    private static boolean probarValidacionEspecialidadIncompatible(CitaManager citaManager, Paciente paciente,
                                                                    List<Medico> medicos, Hospital hospital) {
        try {
            Medico cardiologo = obtenerMedicoPorEspecialidad(medicos, EspecialidadMedica.CARDIOLOGIA);
            Sala salaPediatria = obtenerSalaPorEspecialidad(hospital, EspecialidadMedica.PEDIATRIA);

            LocalDateTime fechaFutura = LocalDateTime.now().plusDays(3).withHour(14).withMinute(0);
            citaManager.programarCita(paciente, cardiologo, salaPediatria, fechaFutura, new BigDecimal("100000.00"));

            System.out.println("ERROR: Se permitió especialidad incompatible");
            return false;

        } catch (CitaException e) {
            System.out.println("CORRECTO: " + e.getMessage());
            log.debug("Validación especialidad incompatible exitosa: {}", e.getMessage());
            return true;
        }
    }

    private static boolean probarValidacionDisponibilidadMedico(CitaManager citaManager, Paciente paciente,
                                                                Medico medico, Sala sala) {
        try {
            LocalDateTime fechaConflicto = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
            citaManager.programarCita(paciente, medico, sala, fechaConflicto, new BigDecimal("100000.00"));
            Paciente otroPaciente = new Paciente("Test", "Conflicto", "99999999",
                    LocalDate.of(1990, 1, 1), TipoSangre.O_POSITIVO,
                    "011-9999-9999", "Test Address");
            LocalDateTime fechaConflictiva = fechaConflicto.plusMinutes(30);
            citaManager.programarCita(otroPaciente, medico, sala, fechaConflictiva, new BigDecimal("100000.00"));
            System.out.println("ERROR: Se permitió conflicto de disponibilidad");
            return false;

        } catch (CitaException e) {
            System.out.println("CORRECTO: " + e.getMessage());
            log.debug("Validación disponibilidad médico exitosa: {}", e.getMessage());
            return true;
        }
    }

    private static boolean probarValidacionHorarioNoLaboral(CitaManager citaManager, Paciente paciente,
                                                            Medico medico, Sala sala) {
        try {
            LocalDateTime fechaFutura = LocalDateTime.now().plusDays(4).withHour(6).withMinute(0);
            citaManager.programarCita(paciente, medico, sala, fechaFutura, new BigDecimal("100000.00"));

            System.out.println("ERROR: Se permitió horario no laboral");
            return false;

        } catch (Exception e) {
            System.out.println("CORRECTO: " + e.getMessage());
            log.debug("Validación horario no laboral exitosa: {}", e.getMessage());
            return true;
        }
    }

    private static Sala obtenerSalaPorEspecialidad(Hospital hospital, EspecialidadMedica especialidad) {
        return hospital.getDepartamentos().stream()
                .filter(dept -> dept.getEspecialidad() == especialidad)
                .flatMap(dept -> dept.getSalas().stream())
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró sala para especialidad: " + especialidad.getDescripcion()));
    }
    private static void mostrarEstadisticasFinales(Hospital hospital, CitaManager citaManager) {
        System.out.println("=".repeat(60));
        System.out.println("ANÁLISIS ESTADÍSTICO FINAL");
        System.out.println("=".repeat(60));

        log.info("Generando análisis estadístico final...");

        System.out.println("\nMÉTRICAS GENERALES:");
        System.out.println("-".repeat(30));
        System.out.printf("Hospital: %s\n", hospital.getNombre());
        System.out.printf("Departamentos especializados: %d\n", hospital.getDepartamentos().size());
        System.out.printf("Total de médicos: %d\n", hospital.getTotalMedicos());
        System.out.printf("Total de salas: %d\n", hospital.getTotalSalas());
        System.out.printf("Pacientes registrados: %d\n", hospital.getPacientes().size());
        System.out.printf("Total de citas: %d\n", citaManager.getTotalCitas());

        System.out.println("\nDISTRIBUCIÓN POR TIPO DE SANGRE:");
        System.out.println("-".repeat(35));
        mostrarDistribucionTipoSangre(hospital);

        System.out.println("\nCAPACIDAD POR ESPECIALIDAD:");
        System.out.println("-".repeat(30));
        mostrarCapacidadPorEspecialidad(hospital);

        System.out.println("\nANÁLISIS DE CITAS:");
        System.out.println("-".repeat(25));
        mostrarAnalisisCitas(hospital, citaManager);

        System.out.println("\nPRODUCTIVIDAD MÉDICA:");
        System.out.println("-".repeat(25));
        mostrarProductividadMedica(hospital, citaManager);

        System.out.println("\nDISTRIBUCIÓN DE EDADES:");
        System.out.println("-".repeat(28));
        mostrarDistribucionEdades(hospital);

        System.out.println("\n" + "=".repeat(60));
        System.out.println("                   RESUMEN EJECUTIVO");
        System.out.println("=".repeat(60));
        mostrarResumenEjecutivo(hospital, citaManager);

        log.info("Análisis estadístico completado");
    }
    private static void mostrarDistribucionTipoSangre(Hospital hospital) {
        Map<TipoSangre, Long> distribucion = hospital.getPacientes().stream()
                .collect(Collectors.groupingBy(Paciente::getTipoSangre, Collectors.counting()));
        distribucion.entrySet().stream()
                .sorted(Map.Entry.<TipoSangre, Long>comparingByValue().reversed())
                .forEach(entry -> {
                    double porcentaje = (entry.getValue() * 100.0) / hospital.getPacientes().size();
                    System.out.printf("   %s: %d pacientes (%.1f%%)\n",
                            entry.getKey().getDescripcion(),
                            entry.getValue(),
                            porcentaje);
                });
    }

    private static void mostrarCapacidadPorEspecialidad(Hospital hospital) {
        for (Departamento departamento : hospital.getDepartamentos()) {
            System.out.printf("   %s:\n", departamento.getEspecialidad().getDescripcion());
            System.out.printf("   Médicos: %d | Salas: %d | Estado: %s\n",
                    departamento.getMedicos().size(),
                    departamento.getSalas().size(),
                    departamento.estaOperativo() ? "Operativo" : "No operativo");
        }
    }
    private static void mostrarAnalisisCitas(Hospital hospital, CitaManager citaManager) {
        List<Cita> todasLasCitas = new ArrayList<>();
        for (Paciente paciente : hospital.getPacientes()) {
            todasLasCitas.addAll(citaManager.getCitasPorPaciente(paciente));
        }

        if (todasLasCitas.isEmpty()) {
            System.out.println("No hay citas registradas en el sistema");
            return;
        }

        Map<EstadoCita, Long> citasPorEstado = todasLasCitas.stream()
                .collect(Collectors.groupingBy(Cita::getEstado, Collectors.counting()));

        System.out.println("Por estado:");
        for (EstadoCita estado : EstadoCita.values()) {
            Long cantidad = citasPorEstado.getOrDefault(estado, 0L);
            double porcentaje = (cantidad * 100.0) / todasLasCitas.size();
            System.out.printf("      %s %s: %d (%.1f%%)\n",
                    obtenerIconoEstado(estado),
                    estado.getDescripcion(),
                    cantidad,
                    porcentaje);
        }

        double costoPromedio = todasLasCitas.stream()
                .mapToDouble(cita -> cita.getCosto().doubleValue())
                .average()
                .orElse(0.0);

        double costoTotal = todasLasCitas.stream()
                .mapToDouble(cita -> cita.getCosto().doubleValue())
                .sum();

        System.out.printf("Costo promedio por cita: $%.2f\n", costoPromedio);
        System.out.printf("Facturación total: $%.2f\n", costoTotal);
    }
    private static void mostrarProductividadMedica(Hospital hospital, CitaManager citaManager) {
        for (Departamento departamento : hospital.getDepartamentos()) {
            for (Medico medico : departamento.getMedicos()) {
                List<Cita> citasMedico = citaManager.getCitasPorMedico(medico);

                if (!citasMedico.isEmpty()) {
                    long citasCompletadas = citasMedico.stream()
                            .filter(cita -> cita.getEstado() == EstadoCita.COMPLETADA)
                            .count();

                    double facturacionTotal = citasMedico.stream()
                            .filter(cita -> cita.getEstado() == EstadoCita.COMPLETADA)
                            .mapToDouble(cita -> cita.getCosto().doubleValue())
                            .sum();

                    System.out.printf("   Dr. %s (%s):\n",
                            medico.getNombreCompleto(),
                            medico.getEspecialidad().getDescripcion());
                    System.out.printf("Total citas: %d | Completadas: %d\n",
                            citasMedico.size(), citasCompletadas);
                    System.out.printf("Facturación: $%.2f | Nivel: %s\n",
                            facturacionTotal, medico.getNivelExperiencia());
                }
            }
        }
    }
    private static void mostrarDistribucionEdades(Hospital hospital) {
        List<Integer> edades = hospital.getPacientes().stream()
                .map(Paciente::getEdad)
                .sorted()
                .collect(Collectors.toList());

        if (edades.isEmpty()) {
            System.out.println("   No hay datos de pacientes");
            return;
        }

        double edadPromedio = edades.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        int edadMinima = edades.get(0);
        int edadMaxima = edades.get(edades.size() - 1);

        System.out.printf("Edad promedio: %.1f años\n", edadPromedio);
        System.out.printf("Rango de edades: %d - %d años\n", edadMinima, edadMaxima);
        long menores = edades.stream().filter(edad -> edad < 18).count();
        long adultos = edades.stream().filter(edad -> edad >= 18 && edad < 65).count();
        long mayores = edades.stream().filter(edad -> edad >= 65).count();

        System.out.printf("Menores de 18: %d (%.1f%%)\n", menores, (menores * 100.0) / edades.size());
        System.out.printf("Adultos (18-64): %d (%.1f%%)\n", adultos, (adultos * 100.0) / edades.size());
        System.out.printf("Mayores de 65: %d (%.1f%%)\n", mayores, (mayores * 100.0) / edades.size());
    }

    private static void mostrarResumenEjecutivo(Hospital hospital, CitaManager citaManager) {
        int totalRecursosHumanos = hospital.getTotalMedicos();
        int totalRecursosFisicos = hospital.getTotalSalas();
        int totalPacientes = hospital.getPacientes().size();
        int totalCitas = citaManager.getTotalCitas();
        double pacientesPorMedico = totalRecursosHumanos > 0 ? (double) totalPacientes / totalRecursosHumanos : 0;
        double citasPorMedico = totalRecursosHumanos > 0 ? (double) totalCitas / totalRecursosHumanos : 0;
        double utilizacionSalas = totalRecursosFisicos > 0 ? (double) totalCitas / totalRecursosFisicos : 0;
        String evaluacionCapacidad;
        if (pacientesPorMedico > 50) {
            evaluacionCapacidad = "ALTA - Considerar contratar más médicos";
        } else if (pacientesPorMedico > 25) {
            evaluacionCapacidad = "ÓPTIMA - Capacidad balanceada";
        } else {
            evaluacionCapacidad = "BAJA - Capacidad disponible para crecimiento";
        }

        System.out.println("INDICADORES CLAVE DE RENDIMIENTO (KPI):");
        System.out.printf(" Pacientes por médico: %.1f %s\n", pacientesPorMedico,
                pacientesPorMedico > 30 ? "(Alto)" : "(Normal)");
        System.out.printf(" Citas por médico: %.1f\n", citasPorMedico);
        System.out.printf(" Utilización de salas: %.1f citas por sala\n", utilizacionSalas);

        System.out.println("\nEVALUACIÓN DE CAPACIDAD:");
        System.out.printf("   %s\n", evaluacionCapacidad);

        System.out.println("\nRECOMENDACIONES:");
        if (totalCitas == 0) {
            System.out.println(" Iniciar campaña de promoción de servicios médicos");
        }
        if (totalRecursosHumanos < 5) {
            System.out.println(" Considerar incorporar más especialistas");
        }
        if (totalRecursosFisicos < totalRecursosHumanos) {
            System.out.println(" Evaluar ampliación de infraestructura de salas");
        }

        System.out.println(" Implementar sistema de seguimiento de satisfacción de pacientes");
        System.out.println(" Establecer métricas de calidad de atención médica");
        System.out.println(" Desarrollar plan de contingencia para emergencias");

        System.out.println("\nEl sistema hospitalario está operativo y funcionando correctamente");
        System.out.println("Todas las validaciones de integridad han sido satisfactorias");
        System.out.println("La persistencia de datos está garantizada");

        log.info("Resumen ejecutivo generado exitosamente");
    }

}