package pe.denisyeyson.utpizza;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pe.denisyeyson.utpizza.controller.TelefonistaController;
import pe.denisyeyson.utpizza.model.Cliente;
import pe.denisyeyson.utpizza.model.dto.PedidoDto;
import pe.denisyeyson.utpizza.service.ClienteService;
import pe.denisyeyson.utpizza.service.PedidoService;
import pe.denisyeyson.utpizza.service.ProductoService;
import pe.denisyeyson.utpizza.service.RepartidorService;
import pe.denisyeyson.utpizza.service.ZonaDeliveryService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TelefonistaControllerTest {
    private final PedidoService pedidos = mock(PedidoService.class);
    private final ClienteService clientes = mock(ClienteService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new TelefonistaController(
            pedidos, mock(ProductoService.class), mock(ZonaDeliveryService.class), clientes,
            mock(RepartidorService.class))).build();

    @Test
    void cancelarPedidoRedirigeAlDashboard() throws Exception {
        mvc.perform(post("/telefonista/pedidos/7/cancelar"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/telefonista/dashboard"))
                .andExpect(flash().attributeExists("mensajePedido"));
        verify(pedidos).cancelar(7L);
    }

    @Test
    void errorAlCancelarSeMuestraEnElDashboard() throws Exception {
        doThrow(new IllegalStateException("No se puede cancelar")).when(pedidos).cancelar(7L);
        mvc.perform(post("/telefonista/pedidos/7/cancelar"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("errorPedido", "No se puede cancelar"));
    }

    @Test
    void guardarEnlazaLosProductosYLasCantidades() throws Exception {
        mvc.perform(post("/telefonista/pedidos")
                        .param("clienteNombre", "Ana").param("clienteCelular", "999999999")
                        .param("tipoAtencion", "SALON").param("numeroMesa", "3").param("estado", "false")
                        .param("detalles[0].productoTamanoId", "7").param("detalles[0].cantidad", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("mensajePedido"));
        var pedido = org.mockito.ArgumentCaptor.forClass(PedidoDto.class);
        verify(pedidos).registrar(pedido.capture());
        assertEquals(7L, pedido.getValue().detalles().getFirst().productoTamanoId());
        assertEquals(2, pedido.getValue().detalles().getFirst().cantidad());
    }

    @Test
    void errorAlGuardarSeMuestraEnElDashboard() throws Exception {
        when(pedidos.registrar(any())).thenThrow(new IllegalStateException("Stock insuficiente"));
        mvc.perform(post("/telefonista/pedidos").param("estado", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("errorPedido", "Stock insuficiente"));
    }

    @Test
    void buscarClientePorCelular() throws Exception {
        when(clientes.buscarPorCelular("999999999")).thenReturn(new Cliente("Ana", "999999999", null));
        mvc.perform(get("/telefonista/clientes/buscar").param("celular", "999999999"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Ana"));
        mvc.perform(get("/telefonista/clientes/buscar").param("celular", "988888888"))
                .andExpect(status().isNotFound());
    }
}