package cl.duoc.gamezone.gamezone.model;
import java.time.LocalDate;

public abstract class Arriendo {

    private String codigo;
    private LocalDate fechaArriendo;
    private String estado;
    private int diasArriendo;
    private Cliente cliente;


    public Arriendo(String codigo, LocalDate fechaArriendo, String estado, int diasArriendo) {
        setCodigo(codigo);
        setFechaArriendo(fechaArriendo);
        setEstado(estado);
        setDiasArriendo(diasArriendo);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.matches("A[0-9]{3}")) {
            throw new IllegalArgumentException("El código debe tener el formato A000");
        }
        if (this.codigo != null) {
            throw new IllegalArgumentException("El código no se puede modificar");
        }
        this.codigo = codigo;
    }

    public LocalDate getFechaArriendo() {
        return fechaArriendo;
    }

    public void setFechaArriendo(LocalDate fechaArriendo) {
        if (fechaArriendo == null) {
            throw new IllegalArgumentException("La fecha es obligatoria");
        }
        this.fechaArriendo = fechaArriendo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }

        if (!estado.equals("PENDIENTE") &&
                !estado.equals("ACTIVO") &&
                !estado.equals("FINALIZADO")) {
            throw new IllegalArgumentException("El estado no es válido");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente es obligatorio");
        }
        this.cliente = cliente;
    }

    public String getRutClienteTabla() {
        if (cliente != null) {
            return cliente.getRut();
        }
        return "Sin cliente";
    }

    public String getNombreClienteTabla() {
        if (cliente != null) {
            return cliente.getNombreCompleto();
        }
        return "Sin cliente";
    }

    public String getTelefonoClienteTabla() {
        if (cliente != null) {
            return cliente.getTelefono();
        }
        return "Sin teléfono";
    }

    public String getModeloTabla() {

        return getModeloEquipo();
    }

    public String getDiasTabla() {
        return String.valueOf(diasArriendo);
    }

    public String getControlesTabla() {

        return "No aplica";
    }
    public int getDiasArriendo()  {
        return diasArriendo;
    }
    public void setDiasArriendo(int diasArriendo){
        if (diasArriendo < 1 || diasArriendo > 7){
            throw new IllegalArgumentException("los dias de arriendo deben ser entre 1 y 7");

        }
        this.diasArriendo=diasArriendo;

    }

    public String getTotal(){
        return "$"+calcularTotal();
    }

    public abstract int calcularTotal();
    public abstract String getModeloEquipo();
    public abstract String getTipoArriendo();




    @Override
    public String toString() {
        return "Arriendo{" +
                "codigo='" + codigo + '\'' +
                ", fechaArriendo=" + fechaArriendo +
                ", estado=" + estado +
                ", diasArriendo=" + diasArriendo+
                ", cliente=" + cliente +
                '}';
    }
}
