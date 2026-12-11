package cl.cleanexpress.model;
import cl.cleanexpress.model.enums.NivelSuciedad;
import cl.cleanexpress.model.enums.Tamano;
import cl.cleanexpress.model.enums.TipoArticulo;
import java.time.LocalDate;

public class LavadoVolumen extends OrdenLavado implements Sanitizable {

    private TipoArticulo tipoArticulo;
    private Tamano tamano;

    public LavadoVolumen(String codigo, LocalDate fechaIngreso, double pesoKg, NivelSuciedad nivelSuciedad, Cliente cliente, TipoArticulo tipoArticulo, Tamano tamano) {
        super(codigo, fechaIngreso, pesoKg, nivelSuciedad, cliente);
        setTipoArticulo(tipoArticulo);
        setTamano(tamano);
    }

    public TipoArticulo getTipoArticulo() {
        return tipoArticulo;
    }

    public void setTipoArticulo(TipoArticulo tipoArticulo) {
        if (tipoArticulo == null) {
            throw new IllegalArgumentException("El tipo de artículo es obligatorio.");
        }
        this.tipoArticulo = tipoArticulo;
    }

    public Tamano getTamano() {
        return tamano;
    }

    public void setTamano(Tamano tamano) {
        if (tamano == null) {
            throw new IllegalArgumentException("El tamaño del artículo es obligatorio.");
        }
        this.tamano = tamano;
    }

    @Override
    public int calcularCostoTotal() {
        int total = switch (tamano) {
            case UNA_PLAZA -> 8000;
            case DOS_PLAZAS -> 11000;
            case KING -> 14000;
        };

        if (this.tipoArticulo == TipoArticulo.PLUMON || this.tipoArticulo == TipoArticulo.ALFOMBRA_PEQUENA) {
            total += 2000;
        }
        return  total;
    }

    @Override
    public String aplicarDesinfeccionTermica() {
        return "Orden " + getCodigo() +
                " | Protocolo: ciclo térmico extendido para volumen" +
                " | Estado: Sanitización completada";
    }
}
