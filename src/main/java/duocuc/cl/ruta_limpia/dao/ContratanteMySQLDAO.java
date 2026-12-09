package duocuc.cl.ruta_limpia.dao;

import duocuc.cl.ruta_limpia.conexion.ConexionBD;
import duocuc.cl.ruta_limpia.exception.PersistenciaException;
import duocuc.cl.ruta_limpia.model.Contratante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ContratanteMySQLDAO implements ContratanteDAO {

    @Override
    public List<Contratante> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT codigo, nombre, correo FROM contratante ORDER BY codigo";
        List<Contratante> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Contratante(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible leer los contratantes de la base de datos", e);
        }
        return lista;
    }




    @Override
    public void insertar(Contratante c) throws PersistenciaException {
        String sql = "INSERT INTO contratante (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getCorreo());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo guardar el contratante " + c.getCodigo());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible guardar el contratante " + c.getCodigo(), e);
        }
    }
}