/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

/**
 * Descripción: Clase de servicio que implementa la lógica de negocio para los sectores.
 * Actúa como intermediario entre el Controlador y el DAO, tomando decisiones
 * operativas y procesando los datos antes de que interactúen con la base de datos.
 * Proyecto: Sistema de Gestión Ambiental (EcoVida)
 * 
 * @author Gabriela Solange Gonzalez Roman
 * @version 1.0
 * @since 2026-05-05
 */

import dao.SectorDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import modelo.Sector;
import java.sql.SQLException;
import java.util.List;

public class SectorService {

    private final SectorDAO sectorDAO = new SectorDAO();

    public List<Sector> listarSectores() throws SQLException {
        return sectorDAO.listarTodos();
    }

    public void guardarSector(Sector sector) throws SQLException {

        if (sector.getIdSector() == 0) {
            sectorDAO.insertar(sector);
        } else {
            sectorDAO.actualizar(sector);
        }
    }

    public List<Sector> listarFiltrados(String busquedaTexto, String riesgo, String estado) throws java.sql.SQLException {
        return sectorDAO.listarFiltrados(busquedaTexto, riesgo, estado);
    }
    
    public void eliminarSector(int idSector) throws SQLException {
        if (idSector <= 0) {
            throw new IllegalArgumentException("ID de sector inválido para eliminar.");
        }
        
        if (sectorDAO.tieneIniciativas(idSector)) {
            throw new IllegalArgumentException("Restricción de seguridad: No se puede eliminar este sector porque tiene iniciativas ambientales asociadas en curso o registradas.");
        }
                boolean eliminado = sectorDAO.eliminar(idSector);
        if (!eliminado) {
            throw new IllegalArgumentException("No se encontró el sector a eliminar en la base de datos.");
        }
    }
    

}
