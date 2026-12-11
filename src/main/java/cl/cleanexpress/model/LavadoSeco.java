package cl.cleanexpress.model;
import cl.cleanexpress.model.enums.NivelSuciedad;
import cl.cleanexpress.model.enums.TipoPrenda;
import java.time.LocalDate;

public class LavadoSeco extends OrdenLavado {

    private TipoPrenda tipoPrenda;
    private int cantidadPiezas;

    public LavadoSeco(String codigo, LocalDate fechaIngreso, double pesoKg, NivelSuciedad nivelSuciedad, Cliente cliente, TipoPrenda tipoPrenda, int cantidadPiezas) {
        super(codigo, fechaIngreso, pesoKg, nivelSuciedad, cliente);
        setTipoPrenda(tipoPrenda);
        setCantidadPiezas(cantidadPiezas);
    }

    public TipoPrenda getTipoPrenda() {
        return tipoPrenda;
    }

    public void setTipoPrenda(TipoPrenda tipoPrenda) {
        if (tipoPrenda == null) {
            throw new IllegalArgumentException("El tipo de prenda es obligatorio.");
        }
        this.tipoPrenda = tipoPrenda;
    }

    public int getCantidadPiezas() {
        return cantidadPiezas;
    }

    public void setCantidadPiezas(int cantidadPiezas) {
        if (cantidadPiezas < 1 || cantidadPiezas > 15) {
            throw new IllegalArgumentException("La cantidad de piezas debe estar entre 1 y 15 unidades.");
        }
        this.cantidadPiezas = cantidadPiezas;
    }

    @Override
    public int calcularCostoTotal() {

        int costoPorPieza = 6000;

        if (this.tipoPrenda == TipoPrenda.VESTIDO_DE_FIESTA || this.tipoPrenda == TipoPrenda.ABRIGO ) {
            costoPorPieza += 3000;
        }
        return costoPorPieza * this.cantidadPiezas;
    }
}
