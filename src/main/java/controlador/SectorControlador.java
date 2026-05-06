/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

/**
 * Descripción: Controlador principal del módulo de Sectores.
 * Es el "director de orquesta" que escucha los eventos de la interfaz gráfica (Vista)
 * y delega las operaciones de guardado, eliminación y búsqueda a la capa de Servicio.
 * Además, gestiona la generación de reportes en PDF.
 * Proyecto: Sistema de Gestión Ambiental (EcoVida)
 * 
 * @author Gabriela Solange Gonzalez Roman
 * @version 1.0
 * @since 2026-05-05
 */

import modelo.Sector;
import vista.SectoresPnl;
import service.SectorService;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import javax.swing.JFileChooser;
import java.io.FileOutputStream;

public class SectorControlador {

    private final SectorService sectorService = new SectorService();
    private final SectoresPnl panel;
    
    private List<Sector> sectoresActuales;

    public SectorControlador(SectoresPnl panel) {
        this.panel = panel;
        iniciarEventos();
        cargarTabla();
    }

    private void iniciarEventos() {
        panel.getBtnGuardar().addActionListener(e -> guardar());
        panel.getBtnActualizar().addActionListener(e -> guardar()); // Usa el mismo método
        panel.getBtnLimpiar().addActionListener(e -> panel.limpiarFormulario());
        panel.getBtnEliminar().addActionListener(e -> eliminar());
        panel.getBtnBuscar().addActionListener(e -> buscarConFiltros());
        panel.getBtnExportarPDF().addActionListener(e -> exportarAPDF());

        panel.getTablaSectores().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int filaSeleccionada = panel.getTablaSectores().getSelectedRow();
                if (filaSeleccionada >= 0) {
                    Sector sectorSeleccionado = sectoresActuales.get(filaSeleccionada);
                    panel.cargarSectorEnFormulario(sectorSeleccionado);
                }
            }
        });
    }

    private void cargarTabla() {
        try {
            sectoresActuales = sectorService.listarSectores();
            panel.cargarDatosTabla(sectoresActuales);
        } catch (SQLException e) {
            panel.mostrarError("Error al cargar los sectores desde la base de datos:\n" + e.getMessage());
        }
    }

    private void guardar() {
        try {
            Sector sector = panel.getSectorDelFormulario();

            
            sectorService.guardarSector(sector);

            panel.mostrarMensaje("Sector guardado correctamente.");
            panel.limpiarFormulario();
            cargarTabla();

        } catch (IllegalArgumentException e) {
            panel.mostrarError("Error de validación:\n" + e.getMessage());
        } catch (SQLException e) {
            panel.mostrarError("Error crítico al guardar en la base de datos:\n" + e.getMessage());
        }
    }
    
    private void buscarConFiltros() {
        try {
            String texto = panel.getTxtBusqueda().getText();
            String riesgo = panel.getCmbFiltroRiesgo().getSelectedItem().toString();
            String estado = panel.getCmbFiltroEstado().getSelectedItem().toString();

            sectoresActuales = sectorService.listarFiltrados(texto, riesgo, estado);
            
            if (sectoresActuales.isEmpty()) {
                panel.cargarDatosTabla(sectoresActuales); // Limpia la tabla
                panel.mostrarMensaje("No se encontraron sectores registrados bajo estos parámetros.");
            } else {
                panel.cargarDatosTabla(sectoresActuales);
            }
        } catch (SQLException e) {
            panel.mostrarError("Error en la consulta: " + e.getMessage());
        }
    }

    private void eliminar() {
        try {
            Sector sector = panel.getSectorDelFormulario();
            if (sector.getIdSector() == 0) {
                panel.mostrarError("Seleccione un sector de la tabla para eliminar.");
                return;
            }

            int confirmacion = javax.swing.JOptionPane.showConfirmDialog(panel, 
                    "¿Está seguro de eliminar el sector '" + sector.getNombreZona() + "'?", 
                    "Confirmar Eliminación", 
                    javax.swing.JOptionPane.YES_NO_OPTION);

            if (confirmacion == javax.swing.JOptionPane.YES_OPTION) {
                sectorService.eliminarSector(sector.getIdSector());
                panel.mostrarMensaje("Sector eliminado correctamente.");
                panel.limpiarFormulario();
                cargarTabla();
            }

        } catch (IllegalArgumentException e) {
            panel.mostrarError(e.getMessage());
        } catch (SQLException e) {
            panel.mostrarError("No se puede eliminar el sector porque está siendo utilizado en otras operaciones.\nDetalle técnico: " + e.getMessage());
        }
    }
    
    private void exportarAPDF() {
        if (sectoresActuales == null || sectoresActuales.isEmpty()) {
            panel.mostrarError("No hay datos en la tabla para exportar.");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Reporte PDF");
        fileChooser.setSelectedFile(new java.io.File("Reporte_Sectores_EcoVida.pdf"));

        int userSelection = fileChooser.showSaveDialog(panel);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File archivoGuardar = fileChooser.getSelectedFile();
            String rutaDestino = archivoGuardar.getAbsolutePath();
            
            if (!rutaDestino.toLowerCase().endsWith(".pdf")) {
                rutaDestino += ".pdf";
            }

            Document documento = new Document() {};
            try {
                PdfWriter.getInstance(documento, new FileOutputStream(rutaDestino));
                documento.open();

                com.itextpdf.text.Font fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
                Paragraph titulo = new Paragraph("Reporte de Sectores - EcoVida", fuenteTitulo);
                titulo.setAlignment(Paragraph.ALIGN_CENTER);
                titulo.setSpacingAfter(20);
                documento.add(titulo);

                String filtroRiesgo = panel.getCmbFiltroRiesgo().getSelectedItem().toString();
                String filtroEstado = panel.getCmbFiltroEstado().getSelectedItem().toString();
                Paragraph filtros = new Paragraph("Filtros aplicados = Riesgo: " + filtroRiesgo + " | Estado: " + filtroEstado);
                filtros.setSpacingAfter(15);
                documento.add(filtros);

                // Crear tabla pdf
                PdfPTable tablaPDF = new PdfPTable(4);
                tablaPDF.setWidthPercentage(100);
                tablaPDF.setWidths(new float[]{1f, 1.5f, 1f, 1f}); 

                // Encabezados de la tabla
                tablaPDF.addCell(new Paragraph("Zona", FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
                tablaPDF.addCell(new Paragraph("Provincia / Ciudad", FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
                tablaPDF.addCell(new Paragraph("Riesgo", FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
                tablaPDF.addCell(new Paragraph("Estado", FontFactory.getFont(FontFactory.HELVETICA_BOLD)));

                //Datos
                for (Sector s : sectoresActuales) {
                    tablaPDF.addCell(s.getNombreZona());
                    tablaPDF.addCell(s.getProvinciaCiudad());
                    tablaPDF.addCell(s.getNivelRiesgo());
                    tablaPDF.addCell(s.getEstadoZona());
                }

                documento.add(tablaPDF);
                documento.close();

                panel.mostrarMensaje("¡Reporte PDF generado y guardado con éxito!");

            } catch (DocumentException | java.io.FileNotFoundException e) {
                panel.mostrarError("Error al generar el documento PDF: " + e.getMessage());
            }
        }
    }
}
