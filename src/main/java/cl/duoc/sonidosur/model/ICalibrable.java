package cl.duoc.sonidosur.model;

/**
 * Contrato para equipos audiovisuales que requieren calibración técnica
 * y verificación de carga eléctrica antes de un evento.
 */
public interface ICalibrable {

    int obtenerTiempoPruebaTecnica();

    boolean verificarCertificacionElectrica();
}

