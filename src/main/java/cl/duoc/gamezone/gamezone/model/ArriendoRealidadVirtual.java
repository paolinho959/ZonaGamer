package cl.duoc.gamezone.gamezone.model;
import java.time.LocalDate;

public class ArriendoRealidadVirtual extends Arriendo implements Inventariable {

    private String tipo = "realidad virtual";
    private String modeloVisor;
    private boolean juegosExtra;


    public ArriendoRealidadVirtual(String codigo, LocalDate fechaArriendo, String estado, String modeloVisor, boolean juegosExtra, int diasArriendo) {
        super(codigo, fechaArriendo, estado,diasArriendo);
        setModeloVisor(modeloVisor);
        setJuegosExtra(juegosExtra);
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

    @Override
    public String getModeloEquipo(){
        return modeloVisor;
    }

    @Override
    public String getTipoArriendo(){
        return tipo;
    }


    @Override
    public int calcularTotal() {
        int total = 15000 * getDiasArriendo();
        if (juegosExtra) {
            total = total + 4000;
        }
        return total;
    }

    @Override
    public String generarFichaEntrega() {
        return "FICHA DE ENTREGA GAMEZONE\n" +
                "Código: " + getCodigo() + "\n" +
                "Fecha: " + getFechaArriendo() + "\n" +
                "Equipo: " + modeloVisor + "\n" +
                "Juegos extra: " + (juegosExtra ? "Sí" : "No") + "\n" +
                "Días de arriendo: " + getDiasArriendo() + "\n" +
                "Total: $" + calcularTotal();
    }

    @Override
    public String toString() {
        return "ArriendoRealidadVirtual{" +
                "modeloVisor='" + modeloVisor + '\'' +
                ", juegosExtra=" + juegosExtra +
                ", diasArriendo=" + getDiasArriendo() +
                '}';
    }
}
