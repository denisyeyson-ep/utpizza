package pe.denisyeyson.utpizza;

import org.junit.jupiter.api.Test;
import org.springframework.ui.ModelMap;
import pe.denisyeyson.utpizza.controller.AdminController;
import pe.denisyeyson.utpizza.service.ReporteService;
import pe.denisyeyson.utpizza.service.ZonaDeliveryService;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AdminReportesControllerTest {
    private final ReporteService reporteService = mock(ReporteService.class);
    private final ZonaDeliveryService zonaService = mock(ZonaDeliveryService.class);
    private final AdminController controller = new AdminController(zonaService, null, null, null, reporteService, null);

    @Test
    void usaRangoPredeterminadoYSinZona() {
        LocalDate hoy = LocalDate.now();
        ModelMap model = new ModelMap();
        assertEquals("/admin/reportes", controller.vistaReportes(null, null, null, model));
        assertEquals(hoy.minusDays(10), model.get("fechaInicio"));
        assertEquals(hoy, model.get("fechaFin"));
        verify(reporteService).obtenerReporteEstadistico(hoy.minusDays(10).atStartOfDay(), hoy.atTime(LocalTime.of(23, 59, 59, 999_999_000)), null);
    }

    @Test
    void aplicaFechasYZonaSeleccionadas() {
        LocalDate inicio = LocalDate.of(2025, 12, 31);
        LocalDate fin = LocalDate.of(2026, 1, 2);
        ModelMap model = new ModelMap();
        controller.vistaReportes(inicio, fin, 7L, model);
        assertEquals(inicio, model.get("fechaInicio"));
        assertEquals(fin, model.get("fechaFin"));
        assertEquals(7L, model.get("zonaId"));
        verify(reporteService).obtenerReporteEstadistico(inicio.atStartOfDay(), fin.atTime(LocalTime.of(23, 59, 59, 999_999_000)), 7L);
    }
}