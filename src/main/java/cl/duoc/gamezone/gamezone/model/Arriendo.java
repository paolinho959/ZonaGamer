package cl.duoc.gamezone.gamezone.model;
import java.time.LocalDate;

public abstract class Arriendo {

    private String codigo;
    private LocalDate fechaArriendo;
    private String estado;
    private Cliente cliente;

    public Arriendo() {
    }

    public Arriendo(String codigo, LocalDate fechaArriendo, String estado) {
        setCodigo(codigo);
        setFechaArriendo(fechaArriendo);
        setEstado(estado);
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
        if (this instanceof ArriendoConsola) {
            ArriendoConsola consola = (ArriendoConsola) this;
            return consola.getModeloConsola();
        } else if (this instanceof ArriendoRealidadVirtual) {
            ArriendoRealidadVirtual realidadVirtual =
                    (ArriendoRealidadVirtual) this;
            return realidadVirtual.getModeloVisor();
        }
        return "Sin modelo";
    }

    public String getDiasTabla() {
        if (this instanceof ArriendoConsola) {
            ArriendoConsola consola = (ArriendoConsola) this;
            return String.valueOf(consola.getDiasArriendo());
        } else if (this instanceof ArriendoRealidadVirtual) {
            ArriendoRealidadVirtual realidadVirtual =
                    (ArriendoRealidadVirtual) this;
            return String.valueOf(realidadVirtual.getDiasArriendo());
        }
        return "0";
    }

    public String getControlesTabla() {
        if (this instanceof ArriendoConsola) {
            ArriendoConsola consola = (ArriendoConsola) this;
            return String.valueOf(consola.getControlExtra());
        }
        return "No aplica";
    }

    public abstract int calcularTotal();

    public String getTipoArriendo() {
        return "Arriendo";
    }

    public String getTotal() {
        return "$" + calcularTotal();
    }

    @Override
    public String toString() {
        return "Arriendo{" +
                "codigo='" + codigo + '\'' +
                ", fechaArriendo=" + fechaArriendo +
                ", estado=" + estado +
                ", cliente=" + cliente +
                '}';
    }
}
