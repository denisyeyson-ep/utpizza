package pe.denisyeyson.utpizza.service;

import pe.denisyeyson.utpizza.model.dto.ReporteDashboardDto;
import pe.denisyeyson.utpizza.model.dto.ReporteEstadisticoDto;

import java.time.LocalDateTime;

public interface ReporteService {

    ReporteDashboardDto obtenerReporteDashboard();

    ReporteEstadisticoDto obtenerReporteEstadistico(LocalDateTime inicio, LocalDateTime fin, Long zonaId);
}
