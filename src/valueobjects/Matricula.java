package valueobjects;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.io.Serializable;
import java.util.Objects;

@Getter
@EqualsAndHashCode
@ToString

public class Matricula implements Serializable {
    private final String numero;
    private static final String PATRON_MATRICULA = "MP-\\d{4,6}";

    public Matricula(String numero){
        this.numero = validarMatricula(numero);
    }

    private String validarMatricula(String numero){
        Objects.requireNonNull(numero, "El número de matricula no puede ser nulo");
        if (!numero.matches(PATRON_MATRICULA)){
            String.format("Formato de matrícula inválido: '%s'. " + "Debe seguir el patrón MP-XXXXX (donde X son 4-6 dígitos). " + "Ejemplos válidos: MP-1234, MP-567890", numero);
        } return numero;
    }

    public String getNumeroSinPrefijo(){
        return numero.substring(3);
    }

    public boolean esValidaParaEspecialidad(){
        return true;
    }
}

