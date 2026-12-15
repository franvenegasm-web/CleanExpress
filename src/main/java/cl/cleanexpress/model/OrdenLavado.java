package cl.cleanexpress.model;
import cl.cleanexpress.model.enums.EstadoOrden;
import cl.cleanexpress.model.enums.NivelSuciedad;

import java.time.LocalDate;

public abstract class OrdenLavado {

    private final String codigo;
    private LocalDate fechaIngreso;
    private double pesoKg;
    private NivelSuciedad nivelSuciedad;
    private EstadoOrden estado;
    private Cliente cliente;

    public OrdenLavado(String codigo, LocalDate fechaIngreso, double pesoKg, NivelSuciedad nivelSuciedad, Cliente cliente) {

        if (codigo == null || !codigo.matches("^ORD-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener el formato ORD-0000 (ej. ORD-0145).");
        }
        this.codigo = codigo;
        setFechaIngreso(fechaIngreso);
        setPesoKg(pesoKg);
        setNivelSuciedad(nivelSuciedad);
        setCliente(cliente);
        this.estado = EstadoOrden.RECIBIDO;
    }

    public String getCodigo() {
        return codigo;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        if (fechaIngreso == null) {
            throw new IllegalArgumentException("La fecha de ingreso es obligatoria.");
        }
        this.fechaIngreso = fechaIngreso;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if (pesoKg < 0.5 || pesoKg > 50.0) {
            throw new IllegalArgumentException("El peso estimado debe estar entre 0,5 y 50,0 kg.");
        }
        this.pesoKg = pesoKg;
    }

    public NivelSuciedad getNivelSuciedad() {
        return nivelSuciedad;
    }

    public void setNivelSuciedad(NivelSuciedad nivelSuciedad) {
        if (nivelSuciedad == null) {
            throw new IllegalArgumentException("El nivel de suciedad es obligatorio.");
        }
        this.nivelSuciedad = nivelSuciedad;
    }

    public void setEstado(EstadoOrden estado) {
        if (estado != null) {
            this.estado = estado;
        }
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("La orden debe estar asociada a un cliente válido.");
        }
        this.cliente = cliente;
    }

    public abstract int calcularCostoTotal();

    public void avanzarEstado() {
        switch (this.estado) {
            case RECIBIDO -> this.estado = EstadoOrden.EN_PROCESO;
            case EN_PROCESO -> this.estado = EstadoOrden.LISTO_PARA_RETIRO;
            case LISTO_PARA_RETIRO -> this.estado = EstadoOrden.ENTREGADO;
            case ENTREGADO -> throw new IllegalStateException("La orden ya fue entregada y no puede cambiar de estado.");
        }
    }
}
