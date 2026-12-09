package duocuc.cl.ruta_limpia.dao;

import duocuc.cl.ruta_limpia.conexion.ConexionBD;
import duocuc.cl.ruta_limpia.exception.PersistenciaException;
import duocuc.cl.ruta_limpia.model.Contratante;
import duocuc.cl.ruta_limpia.model.LimpiezaTapices;
import duocuc.cl.ruta_limpia.model.LimpiezaVidrios;
import duocuc.cl.ruta_limpia.model.OrdenLimpieza;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrdenLimpiezaMySQLDAO implements OrdenLimpiezaDAO {

    @Override
    public List<OrdenLimpieza> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT o.codigo, o.descripcion, o.cantidad_visitas, o.estado, "
                + "c.codigo AS cod_contratante, c.nombre, c.correo, "
                + "v.metros_cuadrados, v.acceso, t.material, t.tratamiento "
                + "FROM orden_limpieza o "
                + "JOIN contratante c ON o.codigo_contratante = c.codigo "
                + "LEFT JOIN limpieza_vidrios v ON o.codigo = v.codigo "
                + "LEFT JOIN limpieza_tapices t ON o.codigo = t.codigo "
                + "ORDER BY o.codigo";
        List<OrdenLimpieza> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible leer las solicitudes de la base de datos", e);
        }
        return lista;
    }

    @Override
    public void insertar(OrdenLimpieza orden) throws PersistenciaException {
        String sqlOrden = "INSERT INTO orden_limpieza (codigo, descripcion, cantidad_visitas, estado, codigo_contratante) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sqlOrden)) {
            ps.setString(1, orden.getCodigo());
            ps.setString(2, orden.getDescripcion());
            ps.setInt(3, orden.getCantidadVisitas());
            ps.setString(4, orden.getEstado());
            ps.setString(5, orden.getContratante().getCodigo());
            ps.executeUpdate();
            insertarDetalle(cn, orden);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible guardar la solicitud " + orden.getCodigo(), e);
        }
    }


    private void insertarDetalle(Connection cn, OrdenLimpieza orden) throws SQLException {
        if (orden instanceof LimpiezaVidrios v) {
            String sql = "INSERT INTO limpieza_vidrios (codigo, metros_cuadrados, acceso) VALUES (?, ?, ?)";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, v.getCodigo());
                ps.setDouble(2, v.getMetrosCuadrados());
                ps.setString(3, v.getAcceso());
                ps.executeUpdate();
            }
        } else if (orden instanceof LimpiezaTapices t) {
            String sql = "INSERT INTO limpieza_tapices (codigo, material, tratamiento) VALUES (?, ?, ?)";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, t.getCodigo());
                ps.setString(2, t.getMaterial());
                ps.setString(3, t.getTratamiento());
                ps.executeUpdate();
            }
        }
    }

    @Override
    public void actualizar(OrdenLimpieza orden) throws PersistenciaException {
        String sqlOrden = "UPDATE orden_limpieza SET descripcion = ?, cantidad_visitas = ?, estado = ?, "
                + "codigo_contratante = ? WHERE codigo = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sqlOrden)) {
            ps.setString(1, orden.getDescripcion());
            ps.setInt(2, orden.getCantidadVisitas());
            ps.setString(3, orden.getEstado());
            ps.setString(4, orden.getContratante().getCodigo());
            ps.setString(5, orden.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe la solicitud " + orden.getCodigo());
            }
            actualizarDetalle(cn, orden);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la solicitud " + orden.getCodigo(), e);
        }
    }

    private void actualizarDetalle(Connection cn, OrdenLimpieza orden) throws SQLException {
        if (orden instanceof LimpiezaVidrios v) {
            String sql = "UPDATE limpieza_vidrios SET metros_cuadrados = ?, acceso = ? WHERE codigo = ?";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setDouble(1, v.getMetrosCuadrados());
                ps.setString(2, v.getAcceso());
                ps.setString(3, v.getCodigo());
                ps.executeUpdate();
            }
        } else if (orden instanceof LimpiezaTapices t) {
            String sql = "UPDATE limpieza_tapices SET material = ?, tratamiento = ? WHERE codigo = ?";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, t.getMaterial());
                ps.setString(2, t.getTratamiento());
                ps.setString(3, t.getCodigo());
                ps.executeUpdate();
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConnection()) {

            borrar(cn, "DELETE FROM limpieza_vidrios WHERE codigo = ?", codigo);
            borrar(cn, "DELETE FROM limpieza_tapices WHERE codigo = ?", codigo);
            if (borrar(cn, "DELETE FROM orden_limpieza WHERE codigo = ?", codigo) == 0) {
                throw new PersistenciaException("No existe la solicitud " + codigo);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la solicitud " + codigo, e);
        }
    }

    private int borrar(Connection cn, String sql, String codigo) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate();
        }
    }


    private OrdenLimpieza mapear(ResultSet rs) throws SQLException {
        Contratante contratante = new Contratante(
                rs.getString("cod_contratante"),
                rs.getString("nombre"),
                rs.getString("correo"));


        if (rs.getString("acceso") != null) {
            return new LimpiezaVidrios(
                    rs.getString("codigo"),
                    rs.getString("descripcion"),
                    rs.getInt("cantidad_visitas"),
                    rs.getString("estado"),
                    contratante,
                    rs.getInt("metros_cuadrados"),
                    rs.getString("acceso"));
        }
        return new LimpiezaTapices(
                rs.getString("codigo"),
                rs.getString("descripcion"),
                rs.getInt("cantidad_visitas"),
                rs.getString("estado"),
                contratante,
                rs.getString("material"),
                rs.getString("tratamiento"));
    }
}