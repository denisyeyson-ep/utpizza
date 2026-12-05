package pe.denisyeyson.utpizza;

import org.junit.jupiter.api.Test;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.StringTemplateResolver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TelefonistaTemplateTest {
    @Test
    void javascriptSeRenderizaSinAlteraciones() throws Exception {
        String template = Files.readString(Path.of("src/main/resources/templates/telefonista/dashboard.html"));
        String script = template.substring(template.indexOf("<script>\n    (() =>"), template.lastIndexOf("</script>") + 9);
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(new StringTemplateResolver());
        String renderizado = engine.process(script, new Context());
        assertTrue(renderizado.contains("detalles[${index}].cantidad"));
        assertTrue(renderizado.contains("item.cantidad < item.stock"));
        assertTrue(renderizado.contains("/^\\d{9}$/"));
    }

    @Test
    void detallePedidoSeRenderiza() throws Exception {
        String template = Files.readString(Path.of("src/main/resources/templates/telefonista/dashboard.html"));
        String linea = template.lines().filter(line -> line.contains("${detalle.cantidad}×"))
                .findFirst().orElseThrow();
        Context context = new Context();
        context.setVariable("detalle", Map.of("cantidad", 2, "productoTamano", Map.of(
                "tamano", "Grande", "producto", Map.of("nombre", "Pizza"))));
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(new StringTemplateResolver());
        assertTrue(engine.process(linea, context).contains("2×Pizza (Grande)"));
    }
}