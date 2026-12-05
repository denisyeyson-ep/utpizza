package pe.denisyeyson.utpizza;

import org.junit.jupiter.api.Test;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.StringTemplateResolver;
import pe.denisyeyson.utpizza.model.dto.ReporteDashboardDto;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminDashboardTemplateTest {
    @Test
    void graficosRecibenDatosDelModelo() throws Exception {
        String template = Files.readString(Path.of("src/main/resources/templates/admin/dashboard.html"));
        String script = template.substring(template.indexOf("<script th:inline=\"javascript\">"), template.lastIndexOf("</script>") + 9);
        Context context = new Context();
        context.setVariable("datosDashboard", new ReporteDashboardDto(BigDecimal.ZERO, 0, 0, 0, 0,
                List.of(new ReporteDashboardDto.VentaHora(8, new BigDecimal("50.00"))),
                List.of(new ReporteDashboardDto.TopProductos("Pizza \"especial\"", 15))));
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(new StringTemplateResolver());
        String renderizado = engine.process(script, context);
        assertTrue(renderizado.contains("const horas = [8]"));
        assertTrue(renderizado.contains("const valoresHoras = [50.00]"));
        assertTrue(renderizado.contains("Pizza \\\"especial\\\""));
        assertTrue(renderizado.contains("const valoresProductos = [15]"));
    }
}