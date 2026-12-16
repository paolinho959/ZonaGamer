package cl.duoc.gamezone.gamezone.model;
import java.time.LocalDate;

public class ArriendoRealidadVirtual extends Arriendo implements Inventariable {

    private String modeloVisor;
    private boolean juegosExtra;
    private int diasArriendo;

    public ArriendoRealidadVirtual() {
        super();
    }

    public ArriendoRealidadVirtual(String codigo, LocalDate fechaArriendo, String estado, String modeloVisor, boolean juegosExtra, int diasArriendo) {
        super(codigo, fechaArriendo, estado);
        setModeloVisor(modeloVisor);
        setJuegosExtra(juegosExtra);
        setDiasArriendo(diasArriendo);
    }

    public String getModeloVisor() {
        return modeloVisor;
    }

    public void setModeloVisor(String modeloVisor) {
        if (modeloVisor == null ||
                (!modeloVisor.equals("Meta Quest 3") &&
                        !modeloVisor.equals("PlayStation VR2"))) {
            throw new IllegalArgumentException("El modelo de visor no es válido");
        }
        this.modeloVisor = modeloVisor;
    }

    public boolean isJuegosExtra() {
        return juegosExtra;
    }

    public void setJuegosExtra(boolean juegosExtra) {
        this.juegosExtra = juegosExtra;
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
        int total = 15000 * diasArriendo;
        if (juegosExtra) {
            total = total + 4000;
        }
        return total;
    }

    @Override
    public String getTipoArriendo() {
        return "Realidad Virtual";
    }

    @Override
    public String generarFichaEntrega() {
        return "FICHA DE ENTREGA GAMEZONE\n" +
                "Código: " + getCodigo() + "\n" +
                "Fecha: " + getFechaArriendo() + "\n" +
                "Equipo: " + modeloVisor + "\n" +
                "Juegos extra: " + (juegosExtra ? "Sí" : "No") + "\n" +
                "Días de arriendo: " + diasArriendo + "\n" +
                "Total: $" + calcularTotal();
    }

    @Override
    public String toString() {
        return "ArriendoRealidadVirtual{" +
                "modeloVisor='" + modeloVisor + '\'' +
                ", juegosExtra=" + juegosExtra +
                ", diasArriendo=" + diasArriendo +
                '}';
    }
}
