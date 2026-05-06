/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 * Descripción: Clase de Acceso a Datos (Data Access Object) para la entidad Sector.
 * Contiene toda la lógica de persistencia y se encarga exclusivamente de ejecutar
 * las sentencias SQL (INSERT, UPDATE, DELETE, SELECT) en la base de datos MySQL.
 * Proyecto: Sistema de Gestión Ambiental (EcoVida)
 * 
 * @author Gabriela Solange Gonzalez Roman
 * @version 1.0
 * @since 2026-05-05
 */
import modelo.Sector;
import utilidades.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SectorDAO {

    private Sector mapear(ResultSet rs) throws SQLException {
        Sector s = new Sector();
        s.setIdSector(rs.getInt("id_sector"));
        s.setNombreZona(rs.getString("nombre_zona"));
        s.setLatitud(rs.getString("latitud"));
        s.setLongitud(rs.getString("longitud"));
        s.setProvinciaCiudad(rs.getString("provincia_ciudad"));
        s.setNivelRiesgo(rs.getString("nivel_riesgo"));
        s.setDescripcionTerreno(rs.getString("descripcion_terreno"));
        s.setEstadoZona(rs.getString("estado_zona"));
        return s;
    }

    public void insertar(Sector s) throws SQLException {
        String sql = "INSERT INTO SECTOR (nombre_zona, latitud, longitud, provincia_ciudad, nivel_riesgo, descripcion_terreno, estado_zona) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, s.getNombreZona());
            ps.setString(2, s.getLatitud());
            ps.setString(3, s.getLongitud());
            ps.setString(4, s.getProvinciaCiudad());
            ps.setString(5, s.getNivelRiesgo());
            ps.setString(6, s.getDescripcionTerreno());
            ps.setString(7, s.getEstadoZona());
            ps.executeUpdate();

            // Recuperar el ID 
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) s.setIdSector(keys.getInt(1));
            }
        }
    }

    public void actualizar(Sector s) throws SQLException {
        String sql = "UPDATE SECTOR SET nombre_zona=?, latitud=?, longitud=?, provincia_ciudad=?, " +
                     "nivel_riesgo=?, descripcion_terreno=?, estado_zona=? WHERE id_sector=?";

        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, s.getNombreZona());
            ps.setString(2, s.getLatitud());
            ps.setString(3, s.getLongitud());
            ps.setString(4, s.getProvinciaCiudad());
            ps.setString(5, s.getNivelRiesgo());
            ps.setString(6, s.getDescripcionTerreno());
            ps.setString(7, s.getEstadoZona());
            ps.setInt(8, s.getIdSector());
            ps.executeUpdate();
        }
    }

    public boolean eliminar(int idSector) throws SQLException {
        String sql = "DELETE FROM SECTOR WHERE id_sector = ?";
        
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
             
            ps.setInt(1, idSector);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Sector> listarTodos() throws SQLException {
        String sql = "SELECT * FROM SECTOR ORDER BY id_sector DESC";
        List<Sector> lista = new ArrayList<>();

        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }
    
    public List<Sector> listarFiltrados(String busquedaTexto, String riesgo, String estado) throws SQLException {
        // 1=1 es un truco SQL para concatenar "AND" dinámicamente sin que de error
        StringBuilder sql = new StringBuilder("SELECT * FROM SECTOR WHERE 1=1 ");
        List<Object> parametros = new ArrayList<>();

        if (busquedaTexto != null && !busquedaTexto.isBlank()) {
            sql.append("AND nombre_zona LIKE ? ");
            parametros.add("%" + busquedaTexto + "%");
        }
        if (riesgo != null && !riesgo.equals("Todos")) {
            sql.append("AND nivel_riesgo = ? ");
            parametros.add(riesgo);
        }
        if (estado != null && !estado.equals("Todos")) {
            sql.append("AND estado_zona = ? ");
            parametros.add(estado);
        }

        sql.append("ORDER BY id_sector DESC");
        List<Sector> lista = new ArrayList<>();

        try (Connection cn = utilidades.ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
             
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs)); 
            }
        }
        return lista;
    }

    public Optional<Sector> buscarPorId(int idSector) throws SQLException {
        String sql = "SELECT * FROM SECTOR WHERE id_sector = ?";

        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idSector);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        }
        return Optional.empty();
    }
            public boolean tieneIniciativas(int idSector) throws SQLException {
        String sql = "SELECT COUNT(*) FROM INICIATIVA WHERE id_sector = ?";
        
        try (Connection cn = utilidades.ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
             
            ps.setInt(1, idSector);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int cantidad = rs.getInt(1);
                    return cantidad > 0; 
                }
            }
        }
        return false;
    }
}
