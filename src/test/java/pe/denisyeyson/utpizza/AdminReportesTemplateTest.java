package pe.denisyeyson.utpizza;

import org.junit.jupiter.api.Test;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.StringTemplateResolver;
import pe.denisyeyson.utpizza.model.dto.ReporteEstadisticoDto;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminReportesTemplateTest {
    @Test
    void graficosRecibenDatosDelModelo() throws Exception {
        String template = Files.readString(Path.of("src/main/resources/templates/admin/reportes.html"));
        String script = template.substring(template.indexOf("<script th:inline=\"javascript\">"), template.lastIndexOf("</script>") + 9);
        Context context = new Context();
        context.setVariable("reporteEstadistico", new ReporteEstadisticoDto(BigDecimal.ZERO, 0, BigDecimal.ZERO,
                List.of(new ReporteEstadisticoDto.MontoPorDia("2026-12-01", new BigDecimal("100.00"))),
                List.of(new ReporteEstadisticoDto.EntregasRepartidor("Carlos \"Junior\"", 10L))));
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(new StringTemplateResolver());
        String renderizado = engine.process(script, context);
        assertTrue(renderizado.contains("const dias = [\"2026-12-01\"]"));
        assertTrue(renderizado.contains("labels: dias"));
        assertTrue(renderizado.contains("const montos = [100.00]"));
        assertTrue(renderizado.contains("Carlos \\\"Junior\\\""));
        assertTrue(renderizado.contains("const entregas = [10]"));
    }
}