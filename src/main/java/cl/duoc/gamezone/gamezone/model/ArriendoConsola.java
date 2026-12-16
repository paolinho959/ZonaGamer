package cl.duoc.gamezone.gamezone.model;
import java.time.LocalDate;

public class ArriendoConsola extends Arriendo implements Inventariable {

    private String tipo = "consola";
    private String modeloConsola;
    private int controlExtra;

    public ArriendoConsola(String codigo, LocalDate fechaArriendo, String estado, String modeloConsola, int controlExtra, int diasArriendo) {
        super(codigo, fechaArriendo, estado,diasArriendo);
        setModeloConsola(modeloConsola);
        setControlExtra(controlExtra);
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
    @Override
    public String getModeloEquipo(){
        return modeloConsola;
    }
    @Override
    public String getTipoArriendo(){
        return tipo;
    }

    @Override
    public int calcularTotal() {
        return (12000 * getDiasArriendo()) + (3000 * controlExtra);
    }
    @Override
    public String getControlesTabla(){
        return String.valueOf(controlExtra);
    }

    @Override
    public String generarFichaEntrega() {
        return "FICHA DE ENTREGA GAMEZONE\n" +
                "Código: " + getCodigo() + "\n" +
                "Fecha: " + getFechaArriendo() + "\n" +
                "Equipo: " + modeloConsola + "\n" +
                "Días de arriendo: " + getDiasArriendo() + "\n" +
                "Controles extra: " + controlExtra + "\n" +
                "Total: $" + calcularTotal();
    }

    @Override
    public String toString() {
        return "ArriendoConsola{" +
                "modeloConsola='" + modeloConsola + '\'' +
                ", controlExtra=" + controlExtra +
                ", diasArriendo=" + getDiasArriendo() +
                '}';
    }
}
