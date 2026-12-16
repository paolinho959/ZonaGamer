package cl.duoc.gamezone.gamezone.model;
import java.time.LocalDate;

public class ArriendoConsola extends Arriendo implements Inventariable {

    private String modeloConsola;
    private int controlExtra;
    private int diasArriendo;

    public ArriendoConsola() {
        super();
    }

    public ArriendoConsola(String codigo, LocalDate fechaArriendo, String estado) {
        super(codigo, fechaArriendo, estado);
    }

    public ArriendoConsola(String codigo, LocalDate fechaArriendo, String estado, String modeloConsola, int controlExtra, int diasArriendo) {
        super(codigo, fechaArriendo, estado);
        setModeloConsola(modeloConsola);
        setControlExtra(controlExtra);
        setDiasArriendo(diasArriendo);
    }

    public String getModeloConsola() {
        return modeloConsola;
    }

    public void setModeloConsola(String modeloConsola) {
        if (modeloConsola == null ||
                (!modeloConsola.equals("PlayStation 5") &&
                        !modeloConsola.equals("Xbox Series X") &&
                        !modeloConsola.equals("Nintendo Switch"))) {
            throw new IllegalArgumentException("El modelo de consola no es válido");
        }
        this.modeloConsola = modeloConsola;
    }

    public int getControlExtra() {
        return controlExtra;
    }

    public void setControlExtra(int controlExtra) {
        if (controlExtra < 0 || controlExtra > 3) {
            throw new IllegalArgumentException("Los controles extra deben ser entre 0 y 3");
        }
        this.controlExtra = controlExtra;
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public void setDiasArriendo(int diasArriendo) {
        if (diasArriendo < 1 || diasArriendo > 7) {
            throw new IllegalArgumentException("Los días de arriendo deben ser entre 1 y 7");
        }
        this.diasArriendo = diasArriendo;
    }

    @Override
    public int calcularTotal() {
        return (12000 * diasArriendo) + (3000 * controlExtra);
    }

    @Override
    public String getTipoArriendo() {
        return "Consola";
    }

    @Override
    public String generarFichaEntrega() {
        return "FICHA DE ENTREGA GAMEZONE\n" +
                "Código: " + getCodigo() + "\n" +
                "Fecha: " + getFechaArriendo() + "\n" +
                "Equipo: " + modeloConsola + "\n" +
                "Días de arriendo: " + diasArriendo + "\n" +
                "Controles extra: " + controlExtra + "\n" +
                "Total: $" + calcularTotal();
    }

    @Override
    public String toString() {
        return "ArriendoConsola{" +
                "modeloConsola='" + modeloConsola + '\'' +
                ", controlExtra=" + controlExtra +
                ", diasArriendo=" + diasArriendo +
                '}';
    }
}
