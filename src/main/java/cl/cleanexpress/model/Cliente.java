package cl.cleanexpress.model;
import cl.cleanexpress.model.enums.EstadoOrden;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Cliente {

    private final String rut;
    private String nombreCompleto;
    private String telefono;
    private String direccion;
    private final List<OrdenLavado> ordenes;

    public Cliente(String rut, String nombreCompleto, String telefono, String direccion) {
        if (!esRutValido(rut)) {
            throw new IllegalArgumentException("El RUT ingresado no tiene un formato o dígito verificador válido.");
        }
        this.rut = rut.trim().toUpperCase();
        this.ordenes = new ArrayList<>();
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setDireccion(direccion);
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del cliente es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono de contacto debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        if (direccion == null || direccion.trim().isEmpty()) {
            this.direccion = null;
        } else {
            this.direccion = direccion.trim();
        }
    }

    public int contarOrdenesActivas() {
        int activas = 0;
        for (OrdenLavado orden: this.ordenes) {
            if (orden.getEstado() != EstadoOrden.ENTREGADO) {
                activas++;
            }
        }
        return activas;
    }

    public void agregarOrden(OrdenLavado nuevaOrden) {
        if (nuevaOrden == null) {
            throw new IllegalArgumentException("La orden no puede ser nula.");
        }
        if (contarOrdenesActivas() >= 5) {
            throw new IllegalStateException("El cliente ya alcanzó el límite máximo de 5 órdenes activas.");
        }
        this.ordenes.add(nuevaOrden);
    }

    public List<OrdenLavado> getOrdenes() {
        return Collections.unmodifiableList(this.ordenes);
    }

    public boolean esRutValido(String rut) {
        if (rut == null) return false;

        String rutLimpio = rut.replace(".","").replace("-","").trim().toUpperCase();

        if (!rutLimpio.matches("^\\d{7,8}[0-9K]$")) {
            return false;
        }

        int cuerpo = Integer.parseInt(rutLimpio.substring(0, rutLimpio.length() - 1));
        char dvIngresado = rutLimpio.charAt(rutLimpio.length() - 1);

        int suma = 0;
        int multiplicador = 2;

        while (cuerpo > 0) {
            suma += (cuerpo % 10) * multiplicador;
            cuerpo /= 10;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }

        int resto = 11 - (suma % 11);
        char dvCalculado = (resto == 11) ? '0' : (resto == 10) ? 'K' : (char) (resto + '0');

        return dvIngresado == dvCalculado;
    }
}
