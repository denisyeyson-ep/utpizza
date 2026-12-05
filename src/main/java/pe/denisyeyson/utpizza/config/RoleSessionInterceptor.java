package pe.denisyeyson.utpizza.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.ServletException;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import pe.denisyeyson.utpizza.controller.LoginController;
import pe.denisyeyson.utpizza.model.enums.Rol;

import java.io.IOException;
import java.util.Map;

@Component
public class RoleSessionInterceptor implements HandlerInterceptor {

    private static final Map<String, Rol> ROLE_BY_PATH = Map.of(
            "/admin", Rol.ROL_ADMINISTRADOR,
            "/telefonista", Rol.ROL_TELEFONISTA,
            "/cocina", Rol.ROL_COCINERO,
            "/repartidor", Rol.ROL_REPARTIDOR
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException, ServletException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        Rol requiredRole = ROLE_BY_PATH.entrySet().stream()
                .filter(entry -> path.equals(entry.getKey()) || path.startsWith(entry.getKey() + "/"))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);

        if (requiredRole == null) {
            return true;
        }

        HttpSession session = request.getSession(false);
        Object selectedRole = session == null
                ? null
                : session.getAttribute(LoginController.SESSION_ROLE_ATTRIBUTE);
        if (requiredRole.equals(selectedRole)) {
            return true;
        }

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.getRequestDispatcher("/acceso-denegado").forward(request, response);
        return false;
    }
}
