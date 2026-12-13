package cl.duoc.sonidosur.model;

public class IluminacionEscenica extends EquipoAudiovisual implements ICalibrable {

    public static final String TIPO = "Iluminación Escénica";
    public static final String[] TECNOLOGIAS_VALIDAS = {"LED", "Láser", "Cabeza Móvil"};

    private static final double TARIFA_BASE_DIARIA = 15000;
    private static final double RECARGO_MOVIL_LASER = 6000;
    private static final int CONSUMO_MIN = 20;
    private static final int CONSUMO_MAX = 3000;

    private String tipoTecnologia;
    private int consumoElectricoWatts;

    public IluminacionEscenica(String codigoInventario, String marca, String modelo, int diasArriendo, double valorComercial, Cliente cliente, String tipoTecnologia, int consumoElectricoWatts) {
        super(codigoInventario, marca, modelo, diasArriendo, valorComercial, cliente);
        setTipoTecnologia(tipoTecnologia);
        setConsumoElectricoWatts(consumoElectricoWatts);
    }

    public String getTipoTecnologia() {
        return tipoTecnologia;
    }

    public void setTipoTecnologia(String tipoTecnologia) {
        if (tipoTecnologia == null || tipoTecnologia.isBlank()) {
            throw new IllegalArgumentException("El tipo de tecnología no puede estar vacío.");
        }
        boolean valido = false;
        for (String tec : TECNOLOGIAS_VALIDAS) {
            if (tec.equals(tipoTecnologia.trim())) {
                this.tipoTecnologia = tec;
                valido = true;
                break;
            }
        }
        if (!valido) {
            throw new IllegalArgumentException("Tecnología inválida (LED, Láser o Cabeza Móvil).");
        }
    }

    public int getConsumoElectricoWatts() {
        return consumoElectricoWatts;
    }

    public void setConsumoElectricoWatts(int consumoElectricoWatts) {
        if (consumoElectricoWatts < CONSUMO_MIN || consumoElectricoWatts > CONSUMO_MAX) {
            throw new IllegalArgumentException("El consumo eléctrico debe estar entre " + CONSUMO_MIN + " y " + CONSUMO_MAX + " Watts.");
        }
        this.consumoElectricoWatts = consumoElectricoWatts;
    }

    @Override
    public int obtenerTiempoPruebaTecnica() {
        if ("LED".equals(tipoTecnologia)) {
            return 20;
        } else {
            return 50;
        }
    }

    @Override
    public boolean verificarCertificacionElectrica() {
        return consumoElectricoWatts > 2000;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoArriendo() {
        double tarifaDiaria = TARIFA_BASE_DIARIA;
        if ("Cabeza Móvil".equals(tipoTecnologia) || "Láser".equals(tipoTecnologia)) {
            tarifaDiaria += RECARGO_MOVIL_LASER;
        }
        return tarifaDiaria * getDiasArriendo();
    }

}
