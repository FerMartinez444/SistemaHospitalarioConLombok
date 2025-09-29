package enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor

public enum EstadoCita {
    PROGRAMADA("Programada"),
    EN_CURSO("En Curso"),
    COMPLETADA("Completada"),
    CANCELADA("Cancelada"),
    NO_ASISTIO("No Asistió");

    private final String descripcion;

    public boolean esEstadoFinal(){
        return this == COMPLETADA || this == CANCELADA || this == NO_ASISTIO;
    }

    public boolean estaActiva(){
        return this == PROGRAMADA || this == EN_CURSO;
    }

    public EstadoCita[] getEstadosValidosParaTransicion(){
        switch (this) {
            case PROGRAMADA:
                return new EstadoCita[]{EN_CURSO, CANCELADA, NO_ASISTIO};
            case EN_CURSO:
                return new EstadoCita[]{COMPLETADA};
            default:
                return new EstadoCita[]{};
        }
    }
}
