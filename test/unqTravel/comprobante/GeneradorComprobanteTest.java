package unqTravel.comprobante;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import unqTravel.SetUpTest;
import unqTravel.reserva.Estado;
import unqTravel.reserva.Reserva;

class GeneradorComprobanteTest extends SetUpTest {

    private GeneradorComprobante generador;
    private Reserva reservaMock;
    private Estado estadoAnteriorMock;

    @BeforeEach
    void setUpLocal() {
        generador = new GeneradorComprobante();

        reservaMock = mock(Reserva.class);
        estadoAnteriorMock = mock(Estado.class);

        // Configuramos datos básicos de la reserva mock para que no fallen al crear Factura/Voucher
        when(reservaMock.getCliente()).thenReturn(cliente);
        when(reservaMock.getNumeroReserva()).thenReturn("RES-999");
        when(reservaMock.getCostoTotal()).thenReturn(25000.0);
        when(reservaMock.getItemsReserva()).thenReturn(List.of(itemHotel));
    }

    @Test
    void alFinalizarLaReservaGeneraFacturaYVoucher() {
        generador.reservaFinalizada(reservaMock, estadoAnteriorMock);

        // Verificamos que se hayan agregado EXACTAMENTE dos comprobantes a la reserva (Factura y Voucher)
        ArgumentCaptor<Comprobante> comprobantes = ArgumentCaptor.forClass(Comprobante.class);
        verify(reservaMock, times(2)).addComprobante(comprobantes.capture());
        assertTrue(comprobantes.getAllValues().get(0) instanceof Factura);
        assertTrue(comprobantes.getAllValues().get(1) instanceof Voucher);
        comprobantes.getAllValues().forEach(c -> {
            assertEquals(25000.0, c.getMonto(), 0.001);
            assertEquals(cliente, c.getCliente());
        });

        // Verificamos que se consultaron los datos básicos de la reserva necesarios para la generación
        verify(reservaMock, atLeastOnce()).getCliente();
        verify(reservaMock, atLeastOnce()).getNumeroReserva();
        verify(reservaMock, atLeastOnce()).getCostoTotal();
        verify(reservaMock, atLeastOnce()).getItemsReserva();
    }
 
    @Test
    void losCodigosDeLosComprobantesSalenDelNumeroDeReserva() {
        generador.reservaFinalizada(reservaMock, estadoAnteriorMock);

        ArgumentCaptor<Comprobante> comprobantes = ArgumentCaptor.forClass(Comprobante.class);
        verify(reservaMock, times(2)).addComprobante(comprobantes.capture());
        assertEquals("FACRES-999", comprobantes.getAllValues().get(0).codigo);
        assertEquals("VOURES-999", comprobantes.getAllValues().get(1).codigo);
    } 

}
