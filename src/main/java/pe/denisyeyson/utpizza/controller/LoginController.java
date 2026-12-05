package pe.denisyeyson.utpizza.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.denisyeyson.utpizza.model.Repartidor;
import pe.denisyeyson.utpizza.model.enums.Rol;
import pe.denisyeyson.utpizza.service.RepartidorService;

import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class LoginController {

    public static final String SESSION_ROLE_ATTRIBUTE = "selectedRole";
    public static final String SESSION_REPARTIDOR_ID_ATTRIBUTE = "selectedRepartidorId";

    private final RepartidorService repartidorService;

    public LoginController(RepartidorService repartidorService) {
        this.repartidorService = repartidorService;
    }

    @Value("${config.title}")
    private String title;

    @Value("${config.message_footer}")
    private String messageFooter;

    @GetMapping("/")
    public String index(ModelMap model, HttpSession session, @RequestParam(required = false) String error) {
        Rol selectedRole = (Rol) session.getAttribute(SESSION_ROLE_ATTRIBUTE);
        if (selectedRole != null) {
            return "redirect:" + dashboardFor(selectedRole);
        }

        Calendar rightNow = Calendar.getInstance();
        String year = String.valueOf(rightNow.get(Calendar.YEAR)); // Obtener el año actual
        messageFooter = messageFooter.replace("YYYY", year);
        model.put("title", title);
        model.put("messageFooter", messageFooter);
        model.put("invalidRole", "rol".equals(error));
        model.put("invalidRepartidor", "repartidor".equals(error));
        model.put("repartidoresActivos", repartidorService.listarActivos());
        return "login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String role,
            @RequestParam(required = false) Long repartidorId,
            HttpSession session) {
        Rol currentRole = (Rol) session.getAttribute(SESSION_ROLE_ATTRIBUTE);
        if (currentRole != null) {
            return "redirect:" + dashboardFor(currentRole);
        }

        for (Rol availableRole : Rol.values()) {
            if (availableRole.name().equals(role)) {
                if (availableRole == Rol.ROL_REPARTIDOR) {
                    Repartidor repartidor = repartidorService.buscarPorId(repartidorId);
                    if (repartidor==null) {
                        return "redirect:/?error=repartidor";
                    }
                    session.setAttribute(SESSION_REPARTIDOR_ID_ATTRIBUTE, repartidor.getId());
                } else {
                    session.removeAttribute(SESSION_REPARTIDOR_ID_ATTRIBUTE);
                }
                session.setAttribute(SESSION_ROLE_ATTRIBUTE, availableRole);
                return "redirect:" + dashboardFor(availableRole);
            }
        }
        return "redirect:/?error=rol";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/acceso-denegado")
    public String accessDenied(ModelMap model, HttpSession session) {
        Rol selectedRole = (Rol) session.getAttribute(SESSION_ROLE_ATTRIBUTE);
        if (selectedRole != null) {
            model.put("dashboardUrl", dashboardFor(selectedRole));
            model.put("roleName", getRoles().get(selectedRole.name()));
        } else {
            model.put("dashboardUrl", "/");
        }
        return "acceso-denegado";
    }

    @ModelAttribute("roles")
    public Map<String, String> getRoles() {
        Map<String, String> roles = new LinkedHashMap<>();
        roles.put(Rol.ROL_ADMINISTRADOR.name(), "Administrador");
        roles.put(Rol.ROL_TELEFONISTA.name(), "Telefonista / Cajero");
        roles.put(Rol.ROL_COCINERO.name(), "Cocinero");
        roles.put(Rol.ROL_REPARTIDOR.name(), "Repartidor");
        return roles;
    }

    private String dashboardFor(Rol role) {
        return switch (role) {
            case ROL_ADMINISTRADOR -> "/admin/dashboard";
            case ROL_TELEFONISTA -> "/telefonista/dashboard";
            case ROL_COCINERO -> "/cocina/dashboard";
            case ROL_REPARTIDOR -> "/repartidor/dashboard";
        };
    }
}
