package cl.cleanexpress.model;
import cl.cleanexpress.model.enums.NivelSuciedad;
import cl.cleanexpress.model.enums.TipoSecado;
import java.time.LocalDate;

public class LavadoComun extends OrdenLavado implements Sanitizable {

    private TipoSecado tipoSecado;
    private boolean incluyeDoblado;

    public LavadoComun(String codigo, LocalDate fechaIngreso, double pesoKg, NivelSuciedad nivelSuciedad, Cliente cliente, TipoSecado tipoSecado, boolean incluyeDoblado) {
        super(codigo, fechaIngreso, pesoKg, nivelSuciedad, cliente);
        setTipoSecado(tipoSecado);
        this.incluyeDoblado = incluyeDoblado;
    }

    public TipoSecado getTipoSecado() {
        return tipoSecado;
    }

    public void setTipoSecado(TipoSecado tipoSecado) {
        if (tipoSecado == null) {
            throw new IllegalArgumentException("El tipo de secado es obligatorio.");
        }
        this.tipoSecado = tipoSecado;
    }

    public boolean isIncluyeDoblado() {
        return incluyeDoblado;
    }

    @Override
    public int calcularCostoTotal() {

        double total = getPesoKg() * 2500;
        if (this.incluyeDoblado) {
            total += 1500;
        }
        if (getNivelSuciedad() == NivelSuciedad.EXTREMA) {
            total += 1000;
        }
        return (int) Math.round(total);
    }

    @Override
    public String aplicarDesinfeccionTermica() {
        return "Orden " + getCodigo() +
                " | Protocolo: vapor a alta temperatura para carga general" +
                " | Estado: Sanitización completada";
    }
}
