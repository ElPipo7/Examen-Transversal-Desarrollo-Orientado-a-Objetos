package cl.duoc.sonidosur.model;

public abstract class EquipoAudiovisual {
    public static final String[] ESTADOS_VALIDOS = {
            "Reservado",
            "En despacho / Montaje",
            "En evento",
            "Devuelto y revisado"
    };

    private final String codigoInventario;
    private String marca;
    private String modelo;
    private int diasArriendo;
    private double valorComercial;
    private String estado;
    private Cliente cliente;

    public EquipoAudiovisual(String codigoInventario, String marca, String modelo, int diasArriendo, double valorComercial, Cliente cliente) {

        validarCodigo(codigoInventario);
        this.codigoInventario = codigoInventario.trim();
        setMarca(marca);
        setModelo(modelo);
        setDiasArriendo(diasArriendo);
        setValorComercial(valorComercial);
        setCliente(cliente);
        this.estado = "Reservado";
    }

    private void validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de inventario no puede estar vacío.");
        }
        String codLimpio = codigo.trim();
        if (codLimpio.length() != 10 || !codLimpio.startsWith("EQ-")) {
            throw new IllegalArgumentException("El código debe tener 10 caracteres y comenzar con 'EQ-' (ej: EQ-JBL1024).");
        }
        for (int i = 3; i < 6; i++) {
            char c = codLimpio.charAt(i);
            if (!Character.isLetter(c) || !Character.isUpperCase(c)) {
                throw new IllegalArgumentException("Después de 'EQ-' deben ir 3 letras mayúsculas (ej: EQ-JBL1024).");
            }
        }
        for (int i = 6; i < 10; i++) {
            if (!Character.isDigit(codLimpio.charAt(i))) {
                throw new IllegalArgumentException("Los últimos 4 caracteres del código deben ser números (ej: EQ-JBL1024).");
            }
        }
    }
    public abstract double calcularCostoArriendo();

    public abstract String getTipo();

    public String getCodigoInventario() {
        return codigoInventario;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca del equipo es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo del equipo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public void setDiasArriendo(int diasArriendo) {
        if (diasArriendo < 1 || diasArriendo > 30) {
            throw new IllegalArgumentException("Los días de arriendo deben estar entre 1 y 30.");
        }
        this.diasArriendo = diasArriendo;
    }

    public double getValorComercial() {
        return valorComercial;
    }

    public void setValorComercial(double valorComercial) {
        if (valorComercial < 50000 || valorComercial > 15000000) {
            throw new IllegalArgumentException("El valor comercial debe estar entre $50.000 y $15.000.000.");
        }
        this.valorComercial = valorComercial;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado != null) {
            for (String valido : ESTADOS_VALIDOS) {
                if (valido.equals(estado)) {
                    this.estado = estado;
                    return;
                }
            }
        }
        throw new IllegalArgumentException("Estado no válido");
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar un cliente válido al equipo.");
        }
        this.cliente = cliente;
    }
}
