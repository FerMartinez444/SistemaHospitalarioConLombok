package entities;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import enums.TipoSangre;
import java.io.Serializable;
import java.util.Objects;
import java.time.LocalDate;
import java.time.Period;

@Getter
@EqualsAndHashCode
@ToString

public abstract class Persona implements Serializable {
    protected final String nombre;
    protected final String apellido;
    protected final String dni;
    protected final LocalDate fechaNacimiento;
    protected final TipoSangre tipoSangre;

    public Persona(String nombre, String apellido, String dni, LocalDate fechaNacimiento, TipoSangre tipoSangre){
        this.nombre = validarString(nombre, "El nombre no puede ser nulo ni vacío");
        this.apellido = validarString(apellido, "El apellido no puede ser nulo ni vacío");
        this.dni = validarDNI(dni);
        this.fechaNacimiento = validarFechaNacimiento(fechaNacimiento);
        this.tipoSangre = Objects.requireNonNull(tipoSangre, "El tipo ed sangre no puede ser nulo");
    }

    public String getNombreCompleto(){
        return nombre + " " + apellido;
    }

    public int getEdad(){
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    public boolean esMayorDeEdad(){
        return getEdad() >= 18;
    }

    public char getInicialNombre(){
        return nombre.charAt(0);
    }

    private String validarString(String valor, String mensajeError){
        Objects.requireNonNull(valor, mensajeError);
        if (valor.trim().isEmpty()){
            throw new IllegalArgumentException(mensajeError);
        } return valor.trim();
    }

    private String validarDNI(String dni){
        Objects.requireNonNull(dni, "El DNI no puede ser nulo");

        if(!dni.matches("\\d{7,8}")){
            throw new IllegalArgumentException("El DNI debe contener entre 7 y 8 dígitos numéricos, DNI recibido: " + dni);
        }  if (dni.startsWith("0")){
            throw new IllegalArgumentException("El DNI no puede comenzar con cero, DNI recibido: " + dni);
        } return dni;
    }

    private LocalDate validarFechaNacimiento(LocalDate fechaNacimiento){
        Objects.requireNonNull(fechaNacimiento, "La fecha de nacimiento no puede ser nula");

        LocalDate hoy = LocalDate.now();
        if (fechaNacimiento.isAfter(hoy)){
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser en el futuro. " + "Recibido: " + fechaNacimiento + ", Hoy: " + hoy);

        }
        LocalDate fechaMinima = hoy.minusYears(120);
        if (fechaNacimiento.isBefore(fechaMinima)){
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser anterior a " + fechaMinima + ". Recibido: " + fechaNacimiento);
        } return fechaNacimiento;
    }
}
