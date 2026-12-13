package cl.duoc.sonidosur.model;

/**
 * SistemaSonido.
 * <p>
 * Costo del arriendo: base diaria de $25.000; se suman $8.000 diarios si la potencia supera los 1.500 W
 * y $10.000 diarios adicionales si es de tipo Line Array.
 */
public class SistemaSonido extends EquipoAudiovisual implements ICalibrable {

    public static final String TIPO = "Sistema de Sonido";
    public static final String[] TIPOS_SISTEMA = {"Activo", "Pasivo", "Line Array"};

    private static final double TARIFA_BASE_DIARIA = 25000;
    private static final double RECARGO_ALTA_POTENCIA = 8000;
    private static final double RECARGO_LINE_ARRAY = 10000;
    private static final int POTENCIA_MIN = 100;
    private static final int POTENCIA_MAX = 10000;

    private int potenciaWatts;
    private String tipoSistema;

    public SistemaSonido(String codigoInventario, String marca, String modelo, int diasArriendo, double valorComercial, Cliente cliente, int potenciaWatts, String tipoSistema) {
        super(codigoInventario, marca, modelo, diasArriendo, valorComercial, cliente);
        setPotenciaWatts(potenciaWatts);
        setTipoSistema(tipoSistema);
    }

    public int getPotenciaWatts() {
        return potenciaWatts;
    }

    public void setPotenciaWatts(int potenciaWatts) {
        if (potenciaWatts < POTENCIA_MIN || potenciaWatts > POTENCIA_MAX) {
            throw new IllegalArgumentException("La potencia debe estar entre " + POTENCIA_MIN + " y " + POTENCIA_MAX + " Watts.");
        }
        this.potenciaWatts = potenciaWatts;
    }

    public String getTipoSistema() {
        return tipoSistema;
    }

    public void setTipoSistema(String tipoSistema) {
        if (tipoSistema == null || tipoSistema.isBlank()) {
            throw new IllegalArgumentException("El tipo de sistema no puede estar vacío.");
        }
        boolean valido = false;
        for (String t : TIPOS_SISTEMA) {
            if (t.equals(tipoSistema.trim())) {
                this.tipoSistema = t;
                valido = true;
                break;
            }
        }
        if (!valido) {
            throw new IllegalArgumentException("Tipo de sistema inválido (Activo, Pasivo o Line Array).");
        }
    }

    @Override
    public int obtenerTiempoPruebaTecnica() {
        return "Line Array".equals(tipoSistema) ? 90 : 40;
    }

    @Override
    public boolean verificarCertificacionElectrica() {
        return potenciaWatts > 3500;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoArriendo() {
        double tarifaDiaria = TARIFA_BASE_DIARIA;
        if (potenciaWatts > 1500) {
            tarifaDiaria += RECARGO_ALTA_POTENCIA;
        }
        if ("Line Array".equals(tipoSistema)) {
            tarifaDiaria += RECARGO_LINE_ARRAY;
        }
        return tarifaDiaria * getDiasArriendo();
    }
}
