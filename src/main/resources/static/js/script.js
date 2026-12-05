document.addEventListener("DOMContentLoaded", () => {
    // Manejo de Theme Toggle (Claro / Oscuro)
    const themeToggleBtn = document.getElementById("themeToggle");
    const currentTheme = localStorage.getItem("theme") || document.body.getAttribute("data-theme") || "light";

    document.body.setAttribute("data-theme", currentTheme);

    if (themeToggleBtn) {
        themeToggleBtn.addEventListener("click", () => {
            const activeTheme = document.body.getAttribute("data-theme");
            const newTheme = activeTheme === "light" ? "dark" : "light";

            document.body.setAttribute("data-theme", newTheme);
            localStorage.setItem("theme", newTheme);
        });
    }

    const header = document.querySelector(".top-navbar");
    const sidebar = document.querySelector(".sidebar");
    const mobileSidebar = window.matchMedia("(max-width: 900px)");

    if (header && sidebar) {
        // Asegurar accesibilidad y tooltips en los enlaces del sidebar
        sidebar.querySelectorAll("nav a").forEach(link => {
            if (!link.getAttribute("title")) {
                const text = link.textContent.trim();
                if (text) link.setAttribute("title", text);
            }
        });

        const sidebarToggle = document.createElement("button");
        sidebarToggle.type = "button";
        sidebarToggle.className = "sidebar-toggle p-2 text-sm border rounded-lg";
        sidebarToggle.setAttribute("aria-controls", "appSidebar");
        sidebarToggle.setAttribute("aria-expanded", "true");
        sidebarToggle.setAttribute("aria-label", "Contraer menú");
        sidebarToggle.title = "Contraer o expandir menú";
        sidebarToggle.innerHTML = '<span aria-hidden="true">☰</span>';
        sidebar.id = "appSidebar";

        const sidebarBackdrop = document.createElement("button");
        sidebarBackdrop.type = "button";
        sidebarBackdrop.className = "sidebar-backdrop";
        sidebarBackdrop.setAttribute("aria-label", "Cerrar menú");
        document.body.appendChild(sidebarBackdrop);

        header.insertBefore(sidebarToggle, header.firstChild);

        const closeMobileSidebar = () => {
            document.body.classList.remove("sidebar-open");
            sidebarToggle.setAttribute("aria-expanded", "false");
        };

        const setSidebarMode = () => {
            if (mobileSidebar.matches) {
                document.documentElement.classList.remove("sidebar-collapsed");
                closeMobileSidebar();
                sidebarToggle.setAttribute("aria-label", "Abrir menú");
            } else {
                closeMobileSidebar();
                const collapsed = localStorage.getItem("sidebar-collapsed") === "true";
                document.documentElement.classList.toggle("sidebar-collapsed", collapsed);
                sidebarToggle.setAttribute("aria-expanded", String(!collapsed));
                sidebarToggle.setAttribute("aria-label", collapsed ? "Expandir menú" : "Contraer menú");
            }
        };

        sidebarToggle.addEventListener("click", () => {
            if (mobileSidebar.matches) {
                const isOpen = document.body.classList.toggle("sidebar-open");
                sidebarToggle.setAttribute("aria-expanded", String(isOpen));
                sidebarToggle.setAttribute("aria-label", isOpen ? "Cerrar menú" : "Abrir menú");
            } else {
                const isCollapsed = document.documentElement.classList.toggle("sidebar-collapsed");
                localStorage.setItem("sidebar-collapsed", String(isCollapsed));
                sidebarToggle.setAttribute("aria-expanded", String(!isCollapsed));
                sidebarToggle.setAttribute("aria-label", isCollapsed ? "Expandir menú" : "Contraer menú");
            }
        });

        sidebarBackdrop.addEventListener("click", closeMobileSidebar);
        sidebar.querySelectorAll("nav a").forEach(link => {
            link.addEventListener("click", () => {
                if (mobileSidebar.matches) closeMobileSidebar();
            });
        });
        document.addEventListener("keydown", event => {
            if (event.key === "Escape") closeMobileSidebar();
        });
        mobileSidebar.addEventListener("change", setSidebarMode);
        setSidebarMode();
    }
});