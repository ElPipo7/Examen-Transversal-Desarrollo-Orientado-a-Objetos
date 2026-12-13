package cl.duoc.sonidosur.model;

public class PantallaProyeccion extends EquipoAudiovisual {

    public static final String TIPO = "Pantalla / Proyección";
    public static final String[] RESOLUCIONES_VALIDAS = {"Full HD", "4K", "8K"};

    private static final double TARIFA_BASE_DIARIA = 30000;
    private static final double RECARGO_GRAN_FORMATO = 12000;
    private static final double RECARGO_ALTA_RESOLUCION = 5000;
    private static final int PULGADAS_MIN = 50;
    private static final int PULGADAS_MAX = 300;

    private int tamanoPulgadas;
    private String resolucion;

    public PantallaProyeccion(String codigoInventario, String marca, String modelo, int diasArriendo, double valorComercial, Cliente cliente, int tamanoPulgadas, String resolucion) {
        super(codigoInventario, marca, modelo, diasArriendo, valorComercial, cliente);
        setTamanoPulgadas(tamanoPulgadas);
        setResolucion(resolucion);
    }

    public int getTamanoPulgadas() {
        return tamanoPulgadas;
    }

    public void setTamanoPulgadas(int tamanoPulgadas) {
        if (tamanoPulgadas < PULGADAS_MIN || tamanoPulgadas > PULGADAS_MAX) {
            throw new IllegalArgumentException("El tamaño debe estar entre " + PULGADAS_MIN + " y " + PULGADAS_MAX + " pulgadas.");
        }
        this.tamanoPulgadas = tamanoPulgadas;
    }

    public String getResolucion() {
        return resolucion;
    }

    public void setResolucion(String resolucion) {
        if (resolucion == null || resolucion.isBlank()) {
            throw new IllegalArgumentException("La resolución no puede estar vacía.");
        }
        boolean valido = false;
        for (String res : RESOLUCIONES_VALIDAS) {
            if (res.equals(resolucion.trim())) {
                this.resolucion = res;
                valido = true;
                break;
            }
        }
        if (!valido) {
            throw new IllegalArgumentException("Resolución inválida (Full HD, 4K u 8K).");
        }
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoArriendo() {
        double tarifaDiaria = TARIFA_BASE_DIARIA;
        if (tamanoPulgadas > 100) {
            tarifaDiaria += RECARGO_GRAN_FORMATO;
        }
        if ("4K".equals(resolucion) || "8K".equals(resolucion)) {
            tarifaDiaria += RECARGO_ALTA_RESOLUCION;
        }
        return tarifaDiaria * getDiasArriendo();
    }
}
