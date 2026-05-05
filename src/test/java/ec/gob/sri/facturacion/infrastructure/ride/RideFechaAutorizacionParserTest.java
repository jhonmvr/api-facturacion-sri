package ec.gob.sri.facturacion.infrastructure.ride;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class RideFechaAutorizacionParserTest {

    @Test
    void extraeFechaAutorizacion_desdeSoapConNamespaces() {
        String soap = """
                <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
                  <soap:Body>
                    <ns:respuestaAutorizacionComprobante xmlns:ns="http://ec.gob.sri.ws.autorizacion">
                      <RespuestaAutorizacionComprobante>
                        <autorizaciones>
                          <autorizacion>
                            <estado>AUTORIZADO</estado>
                            <numeroAutorizacion>123</numeroAutorizacion>
                            <fechaAutorizacion>2026-04-19T10:15:30-05:00</fechaAutorizacion>
                            <comprobante><![CDATA[<factura/>]]></comprobante>
                          </autorizacion>
                        </autorizaciones>
                      </RespuestaAutorizacionComprobante>
                    </ns:respuestaAutorizacionComprobante>
                  </soap:Body>
                </soap:Envelope>
                """;

        Assertions.assertEquals(
                "19/04/2026 10:15:30",
                RideFechaAutorizacionParser.extraerDesdeRespuestaSoap(soap).orElseThrow()
        );
    }

    @Test
    void formatearParaRide_isoConOffset() {
        Assertions.assertEquals(
                "17/04/2026 11:41:24",
                RideFechaAutorizacionParser.formatearParaRide("2026-04-17T11:41:24-05:00")
        );
    }

    @Test
    void formatearParaRide_valorNoIso_seDevuelveIgual() {
        Assertions.assertEquals("texto-opaco", RideFechaAutorizacionParser.formatearParaRide("texto-opaco"));
    }

    @Test
    void retornaVacioCuandoNoHayFecha() {
        Assertions.assertTrue(RideFechaAutorizacionParser.extraerDesdeRespuestaSoap(null).isEmpty());
        Assertions.assertTrue(RideFechaAutorizacionParser.extraerDesdeRespuestaSoap("<a/>").isEmpty());
    }
}
