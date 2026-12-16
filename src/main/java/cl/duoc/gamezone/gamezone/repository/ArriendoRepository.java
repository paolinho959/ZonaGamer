package cl.duoc.gamezone.gamezone.repository;
import cl.duoc.gamezone.gamezone.model.*;
import cl.duoc.gamezone.gamezone.utils.Conexion;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class ArriendoRepository {
    private Connection coneLocal;

    public ArriendoRepository() {
    }

    public boolean agregarArriendo(Cliente c, Arriendo a) throws SQLException {
        boolean resp = false;
        try {
            coneLocal = new Conexion().getCone();
            if (coneLocal == null) {
                throw new SQLException("No se pudo conectar con la base de datos.");
            }
            String sqlCliente = "INSERT INTO cliente(rut, nombre, telefono)\n" +
                                "VALUES (?, ?, ?)\n" +
                                "ON DUPLICATE KEY UPDATE nombre=?, telefono=?\n";
            PreparedStatement psCliente = coneLocal.prepareStatement(sqlCliente);
            psCliente.setString(1, c.getRut());
            psCliente.setString(2, c.getNombreCompleto());
            psCliente.setString(3, c.getTelefono());
            psCliente.setString(4, c.getNombreCompleto());
            psCliente.setString(5, c.getTelefono());
            psCliente.executeUpdate();
            String sqlArriendo = """
                    INSERT INTO arriendo
                    (codigo, fecha_arriendo, dias_arriendo, estado,
                    tipo_arriendo, valor_total, cliente_rut)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """;
            PreparedStatement psArriendo = coneLocal.prepareStatement(sqlArriendo);
            psArriendo.setString(1, a.getCodigo());
            psArriendo.setDate(2, Date.valueOf(a.getFechaArriendo()));
            int dias;
            String tipo;
            if (a instanceof ArriendoConsola) {
                ArriendoConsola ac = (ArriendoConsola) a;
                dias = ac.getDiasArriendo();
                tipo = "Consola";
            }else{
                ArriendoRealidadVirtual arv = (ArriendoRealidadVirtual) a;
                dias = arv.getDiasArriendo();
                tipo = "Realidad Virtual";
            }
            psArriendo.setInt(3, dias);
            psArriendo.setString(4, a.getEstado());
            psArriendo.setString(5, tipo);
            psArriendo.setInt(6, a.calcularTotal());
            psArriendo.setString(7, c.getRut());
            int i = psArriendo.executeUpdate();
            if (i == 1) {
                String sqlBuscar = "SELECT id FROM arriendo WHERE codigo=?";
                PreparedStatement psBuscar = coneLocal.prepareStatement(sqlBuscar);
                psBuscar.setString(1, a.getCodigo());
                ResultSet rs = psBuscar.executeQuery();
                if (rs.next()) {
                    int id = rs.getInt(1);
                    if (a instanceof ArriendoConsola) {
                        ArriendoConsola ac = (ArriendoConsola) a;
                        String sqlConsola = """
                                INSERT INTO arriendo_consola
                                (arriendoC_id, modelo_consola, controles_extra)
                                VALUES (?, ?, ?)
                                """;
                        PreparedStatement psConsola = coneLocal.prepareStatement(sqlConsola);
                        psConsola.setInt(1, id);
                        psConsola.setString(2, ac.getModeloConsola());
                        psConsola.setInt(3, ac.getControlExtra());
                        psConsola.executeUpdate();
                    }else{
                        ArriendoRealidadVirtual arv = (ArriendoRealidadVirtual) a;
                        String sqlVirtual = """
                                INSERT INTO arriendo_virtual
                                (arriendoV_id, modelo_visor, incluye_juegos_extra)
                                VALUES (?, ?, ?)
                                """;
                        PreparedStatement psVirtual = coneLocal.prepareStatement(sqlVirtual);
                        psVirtual.setInt(1, id);
                        psVirtual.setString(2, arv.getModeloVisor());
                        psVirtual.setBoolean(3, arv.isJuegosExtra());
                        psVirtual.executeUpdate();
                    }
                    resp = true;
                }
            }
        }finally{
            if (coneLocal != null) {
                coneLocal.close();
            }
        }
        return resp;
    }

    public boolean modificarArriendo(Cliente c, Arriendo a) throws SQLException {
        boolean resp = false;
        try {
            coneLocal = new Conexion().getCone();
            if (coneLocal == null) {
                throw new SQLException("No se pudo conectar con la base de datos.");
            }
            String sqlCliente = """
                    INSERT INTO cliente(rut, nombre, telefono)
                    VALUES (?, ?, ?)
                    ON DUPLICATE KEY UPDATE nombre=?, telefono=?
                    """;
            PreparedStatement psCliente = coneLocal.prepareStatement(sqlCliente);
            psCliente.setString(1, c.getRut());
            psCliente.setString(2, c.getNombreCompleto());
            psCliente.setString(3, c.getTelefono());
            psCliente.setString(4, c.getNombreCompleto());
            psCliente.setString(5, c.getTelefono());
            psCliente.executeUpdate();
            String sqlBuscar = """
                            SELECT id FROM arriendo 
                            WHERE codigo=?
                            """;
            PreparedStatement psBuscar = coneLocal.prepareStatement(sqlBuscar);
            psBuscar.setString(1, a.getCodigo());
            ResultSet rs = psBuscar.executeQuery();
            if (rs.next()) {
                int id = rs.getInt(1);
                int dias;
                String tipo;
                if (a instanceof ArriendoConsola) {
                    ArriendoConsola ac = (ArriendoConsola) a;
                    dias = ac.getDiasArriendo();
                    tipo = "Consola";
                }else{
                    ArriendoRealidadVirtual arv = (ArriendoRealidadVirtual) a;
                    dias = arv.getDiasArriendo();
                    tipo = "Realidad Virtual";
                }

                String sqlArriendo = """
                        UPDATE arriendo
                        SET fecha_arriendo=?, dias_arriendo=?, estado=?,tipo_arriendo=?, valor_total=?, cliente_rut=?
                        WHERE codigo=?
                        """;
                PreparedStatement psArriendo = coneLocal.prepareStatement(sqlArriendo);
                psArriendo.setDate(1, Date.valueOf(a.getFechaArriendo()));
                psArriendo.setInt(2, dias);
                psArriendo.setString(3, a.getEstado());
                psArriendo.setString(4, tipo);
                psArriendo.setInt(5, a.calcularTotal());
                psArriendo.setString(6, c.getRut());
                psArriendo.setString(7, a.getCodigo());
                int i = psArriendo.executeUpdate();
                if (i == 1) {
                    String sqlEliminarConsola ="""
                                    DELETE FROM arriendo_consola 
                                    WHERE arriendoC_id=?
                                    """;
                    PreparedStatement psEliminarConsola = coneLocal.prepareStatement(sqlEliminarConsola);
                    psEliminarConsola.setInt(1, id);
                    psEliminarConsola.executeUpdate();
                    String sqlEliminarVirtual ="""
                            DELETE FROM arriendo_virtual 
                            WHERE arriendoV_id=?
                            """;
                    PreparedStatement psEliminarVirtual = coneLocal.prepareStatement(sqlEliminarVirtual);
                    psEliminarVirtual.setInt(1, id);
                    psEliminarVirtual.executeUpdate();

                    if (a instanceof ArriendoConsola) {
                        ArriendoConsola ac = (ArriendoConsola) a;
                        String sqlConsola = """
                                INSERT INTO arriendo_consola
                                (arriendoC_id, modelo_consola, controles_extra)
                                VALUES (?, ?, ?)
                                """;
                        PreparedStatement psConsola = coneLocal.prepareStatement(sqlConsola);
                        psConsola.setInt(1, id);
                        psConsola.setString(2, ac.getModeloConsola());
                        psConsola.setInt(3, ac.getControlExtra());
                        psConsola.executeUpdate();

                    }else{
                        ArriendoRealidadVirtual arv = (ArriendoRealidadVirtual) a;
                        String sqlVirtual = """
                                INSERT INTO arriendo_virtual
                                (arriendoV_id, modelo_visor, incluye_juegos_extra)
                                VALUES (?, ?, ?)
                                """;
                        PreparedStatement psVirtual = coneLocal.prepareStatement(sqlVirtual);
                        psVirtual.setInt(1, id);
                        psVirtual.setString(2, arv.getModeloVisor());
                        psVirtual.setBoolean(3, arv.isJuegosExtra());
                        psVirtual.executeUpdate();
                    }
                    resp = true;
                }
            }
        }finally{
            if (coneLocal != null) {
                coneLocal.close();
            }
        }
        return resp;
    }

    public boolean eliminarArriendo(String codigo) throws SQLException {
        boolean resp = false;
        try {
            coneLocal = new Conexion().getCone();
            if (coneLocal == null) {
                throw new SQLException("No se pudo conectar con la base de datos.");
            }
            String sqlBuscar = """
                            SELECT id FROM arriendo
                            WHERE codigo=?""";
            PreparedStatement psBuscar = coneLocal.prepareStatement(sqlBuscar);
            psBuscar.setString(1, codigo);
            ResultSet rs = psBuscar.executeQuery();
            if (rs.next()) {
                int id = rs.getInt(1);
                String sqlConsola = """
                        DELETE FROM arriendo_consola 
                        WHERE arriendoC_id=?
                        """;
                PreparedStatement psConsola = coneLocal.prepareStatement(sqlConsola);
                psConsola.setInt(1, id);
                psConsola.executeUpdate();
                String sqlVirtual = """
                                    DELETE FROM arriendo_virtual 
                                    WHERE arriendoV_id=?
                                    """;
                PreparedStatement psVirtual = coneLocal.prepareStatement(sqlVirtual);
                psVirtual.setInt(1, id);
                psVirtual.executeUpdate();
                String sqlArriendo = """
                        DELETE FROM arriendo 
                        WHERE codigo=?
                        """;
                PreparedStatement psArriendo = coneLocal.prepareStatement(sqlArriendo);
                psArriendo.setString(1, codigo);
                int i = psArriendo.executeUpdate();
                if (i == 1) {
                    resp = true;
                }
            }
        }finally{
            if (coneLocal != null) {
                coneLocal.close();
            }
        }
        return resp;
    }

    public ArrayList<Arriendo> obtenerArriendos() throws SQLException {
        ArrayList<Arriendo> arriendos = new ArrayList<>();
        try {
            coneLocal = new Conexion().getCone();
            if (coneLocal == null) {
                throw new SQLException("No se pudo conectar con la base de datos.");
            }
            String sql = "SELECT * FROM arriendo";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt(1);
                String codigo = rs.getString(2);
                LocalDate fecha = rs.getDate(3).toLocalDate();
                int dias = rs.getInt(4);
                String estado = rs.getString(5);
                String tipo = rs.getString(6);
                String rut = rs.getString(8);
                Arriendo a = null;
                if (tipo.equals("Consola")) {
                    String sqlConsola = """
                            SELECT * FROM arriendo_consola
                            WHERE arriendoC_id=?
                            """;
                    PreparedStatement psConsola = coneLocal.prepareStatement(sqlConsola);
                    psConsola.setInt(1, id);
                    ResultSet rsConsola = psConsola.executeQuery();
                    if (rsConsola.next()) {
                        String modelo = rsConsola.getString(2);
                        int controles = rsConsola.getInt(3);
                        a = new ArriendoConsola(codigo, fecha, estado, modelo, controles, dias);
                    }
                }else{
                    String sqlVirtual = """
                            SELECT * FROM arriendo_virtual
                            WHERE arriendoV_id=?
                            """;
                    PreparedStatement psVirtual = coneLocal.prepareStatement(sqlVirtual);
                    psVirtual.setInt(1, id);
                    ResultSet rsVirtual = psVirtual.executeQuery();
                    if (rsVirtual.next()) {
                        String modelo = rsVirtual.getString(2);
                        boolean juegos = rsVirtual.getBoolean(3);
                        a = new ArriendoRealidadVirtual(codigo, fecha, estado, modelo, juegos, dias);
                    }
                }

                if (a != null) {
                    String sqlCliente = "SELECT * FROM cliente WHERE rut=?";
                    PreparedStatement psCliente = coneLocal.prepareStatement(sqlCliente);
                    psCliente.setString(1, rut);
                    ResultSet rsCliente = psCliente.executeQuery();
                    if (rsCliente.next()) {
                        String nombre = rsCliente.getString(2);
                        String telefono = rsCliente.getString(3);
                        Cliente cliente = new Cliente(rut, nombre, telefono);
                        a.setCliente(cliente);
                    }
                    arriendos.add(a);
                }
            }
        }finally{
            if (coneLocal != null) {
                coneLocal.close();
            }
        }
        return arriendos;
    }

    public Arriendo obtenerArriendo(String codigo) throws SQLException {
        Arriendo a = null;
        try {
            coneLocal = new Conexion().getCone();
            if (coneLocal == null) {
                throw new SQLException("No se pudo conectar con la base de datos.");
            }
            String sql = """
                    SELECT * FROM arriendo
                    WHERE codigo=?
                    """;
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int id = rs.getInt(1);
                LocalDate fecha = rs.getDate(3).toLocalDate();
                int dias = rs.getInt(4);
                String estado = rs.getString(5);
                String tipo = rs.getString(6);
                String rut = rs.getString(8);
                if (tipo.equals("Consola")) {
                    String sqlConsola = """
                            SELECT * FROM arriendo_consola
                            WHERE arriendoC_id=?
                            """;
                    PreparedStatement psConsola = coneLocal.prepareStatement(sqlConsola);
                    psConsola.setInt(1, id);
                    ResultSet rsConsola = psConsola.executeQuery();
                    if (rsConsola.next()) {
                        String modelo = rsConsola.getString(2);
                        int controles = rsConsola.getInt(3);
                        a = new ArriendoConsola(codigo, fecha, estado, modelo, controles, dias);
                    }
                }else{
                    String sqlVirtual = """
                            SELECT * FROM arriendo_virtual
                            WHERE arriendoV_id=?
                            """;
                    PreparedStatement psVirtual = coneLocal.prepareStatement(sqlVirtual);
                    psVirtual.setInt(1, id);
                    ResultSet rsVirtual = psVirtual.executeQuery();
                    if (rsVirtual.next()) {
                        String modelo = rsVirtual.getString(2);
                        boolean juegos = rsVirtual.getBoolean(3);
                        a = new ArriendoRealidadVirtual(codigo, fecha, estado, modelo, juegos, dias);
                    }
                }
                if (a != null) {
                    String sqlCliente = """
                            SELECT * FROM cliente
                            WHERE rut=?
                            """;
                    PreparedStatement psCliente = coneLocal.prepareStatement(sqlCliente);
                    psCliente.setString(1, rut);
                    ResultSet rsCliente = psCliente.executeQuery();
                    if (rsCliente.next()) {
                        String nombre = rsCliente.getString(2);
                        String telefono = rsCliente.getString(3);
                        Cliente cliente = new Cliente(rut, nombre, telefono);
                        a.setCliente(cliente);
                    }
                }
            }
        } finally {
            if (coneLocal != null) {
                coneLocal.close();
            }
        }
        return a;
    }

    public Arriendo buscarArriendo(String codigo) throws SQLException {
        return obtenerArriendo(codigo);
    }
}
