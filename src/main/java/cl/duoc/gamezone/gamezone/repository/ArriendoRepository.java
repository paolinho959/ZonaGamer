package cl.duoc.gamezone.gamezone.repository;

import cl.duoc.gamezone.gamezone.model.Arriendo;
import cl.duoc.gamezone.gamezone.model.ArriendoConsola;
import cl.duoc.gamezone.gamezone.model.ArriendoRealidadVirtual;
import cl.duoc.gamezone.gamezone.model.Cliente;
import cl.duoc.gamezone.gamezone.utils.Conexion;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ArriendoRepository {

    public boolean agregarArriendo(Cliente cliente, Arriendo arriendo) throws SQLException {
        guardarCliente(cliente);
        int estadoId = buscarIdEstado(arriendo.getEstado());
        String sql = "INSERT INTO arriendo (codigo, fecha_arriendo, dias_arriendo, estado_id, tipo_arriendo, "
                + "modelo_equipo, controles_extra, incluye_juegos_extra, valor_total, cliente_rut) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, arriendo.getCodigo());
            ps.setDate(2, Date.valueOf(arriendo.getFechaArriendo()));
            ps.setInt(3, arriendo.getDiasArriendo());
            ps.setInt(4, estadoId);
            ps.setString(5, arriendo.getTipoArriendo());
            ps.setString(6, arriendo.getModeloEquipo());
            asignarCamposEspecificos(ps, 7, arriendo);
            ps.setInt(9, arriendo.calcularTotal());
            ps.setString(10, cliente.getRut());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean modificarArriendo(Cliente cliente, Arriendo arriendo) throws SQLException {
        guardarCliente(cliente);
        int estadoId = buscarIdEstado(arriendo.getEstado());
        String sql = "UPDATE arriendo SET fecha_arriendo = ?, dias_arriendo = ?, estado_id = ?, tipo_arriendo = ?, "
                + "modelo_equipo = ?, controles_extra = ?, incluye_juegos_extra = ?, valor_total = ?, cliente_rut = ? "
                + "WHERE codigo = ?";
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(arriendo.getFechaArriendo()));
            ps.setInt(2, arriendo.getDiasArriendo());
            ps.setInt(3, estadoId);
            ps.setString(4, arriendo.getTipoArriendo());
            ps.setString(5, arriendo.getModeloEquipo());
            asignarCamposEspecificos(ps, 6, arriendo);
            ps.setInt(8, arriendo.calcularTotal());
            ps.setString(9, cliente.getRut());
            ps.setString(10, arriendo.getCodigo());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean eliminarArriendo(String codigo) throws SQLException {
        String sql = "DELETE FROM arriendo WHERE codigo = ?";
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Arriendo> obtenerArriendos() throws SQLException {
        List<Arriendo> arriendos = new ArrayList<>();
        String sql = "SELECT * FROM arriendo ORDER BY id";
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                arriendos.add(mapearArriendo(rs));
            }
        }
        return arriendos;
    }

    public List<Arriendo> obtenerArriendos(String estado) throws SQLException {
        List<Arriendo> arriendos = new ArrayList<>();
        int estadoId = buscarIdEstado(estado);
        String sql = "SELECT * FROM arriendo WHERE estado_id = ? ORDER BY id";
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, estadoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    arriendos.add(mapearArriendo(rs));
                }
            }
        }
        return arriendos;
    }

    public Arriendo buscarArriendo(String codigo) throws SQLException {
        String sql = "SELECT * FROM arriendo WHERE codigo = ?";
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearArriendo(rs);
                }
            }
        }
        return null;
    }

    public List<String> obtenerEstados() throws SQLException {
        List<String> estados = new ArrayList<>();
        String sql = "SELECT nombre FROM estado ORDER BY id";
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                estados.add(rs.getString("nombre"));
            }
        }
        return estados;
    }

    private Connection abrirConexion() throws SQLException {
        Connection con = new Conexion().getCone();
        if (con == null) {
            throw new SQLException("No se pudo conectar con la base de datos.");
        }
        return con;
    }

    private Cliente buscarCliente(String rut) throws SQLException {
        String sql = "SELECT * FROM cliente WHERE rut = ?";
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
                }
            }
        }
        return null;
    }

    private int buscarIdEstado(String nombre) throws SQLException {
        String sql = "SELECT id FROM estado WHERE nombre = ?";
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        throw new SQLException("El estado no existe: " + nombre);
    }

    private String buscarNombreEstado(int id) throws SQLException {
        String sql = "SELECT nombre FROM estado WHERE id = ?";
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("nombre");
                }
            }
        }
        throw new SQLException("No existe el estado con id " + id);
    }

    private void guardarCliente(Cliente cliente) throws SQLException {
        String sql;
        if (buscarCliente(cliente.getRut()) == null) {
            sql = "INSERT INTO cliente (nombre, telefono, rut) VALUES (?, ?, ?)";
        } else {
            sql = "UPDATE cliente SET nombre = ?, telefono = ? WHERE rut = ?";
        }
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getRut());
            ps.executeUpdate();
        }
    }

    private void asignarCamposEspecificos(PreparedStatement ps, int indice, Arriendo arriendo) throws SQLException {
        Integer controlesExtra = null;
        Boolean juegosExtra = null;
        if (arriendo instanceof ArriendoConsola consola) {
            controlesExtra = consola.getControlExtra();
        } else if (arriendo instanceof ArriendoRealidadVirtual realidadVirtual) {
            juegosExtra = realidadVirtual.isJuegosExtra();
        }
        ps.setObject(indice, controlesExtra, Types.INTEGER);
        ps.setObject(indice + 1, juegosExtra, Types.BOOLEAN);
    }

    private Arriendo mapearArriendo(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        LocalDate fecha = rs.getDate("fecha_arriendo").toLocalDate();
        int dias = rs.getInt("dias_arriendo");
        String estado = buscarNombreEstado(rs.getInt("estado_id"));
        String tipo = rs.getString("tipo_arriendo");
        String modelo = rs.getString("modelo_equipo");
        Arriendo arriendo;
        if (tipo.equalsIgnoreCase("Consola")) {
            arriendo = new ArriendoConsola(codigo, fecha, estado, modelo, rs.getInt("controles_extra"), dias);
        } else if (tipo.equalsIgnoreCase("Realidad Virtual")) {
            arriendo = new ArriendoRealidadVirtual(codigo, fecha, estado, modelo, rs.getBoolean("incluye_juegos_extra"), dias);
        } else {
            throw new SQLException("Tipo de arriendo desconocido: " + tipo);
        }
        arriendo.setCliente(buscarCliente(rs.getString("cliente_rut")));
        return arriendo;
    }
}
