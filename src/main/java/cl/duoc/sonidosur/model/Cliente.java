package cl.duoc.sonidosur.model;

public class Cliente {
    private String rut;
    private String nombre;
    private String telefono;
    private String correo;

    public Cliente(String rut, String nombre, String telefono, String correo) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT es obligatorio.");
        }
        String rutLimpio = rut.trim();
        if (rutLimpio.length() < 8 || rutLimpio.length() > 9) {
            throw new IllegalArgumentException("El RUT debe tener entre 8 y 9 dígitos numéricos (sin puntos ni guion).");
        }
        for (int i = 0; i < rutLimpio.length(); i++) {
            if (!Character.isDigit(rutLimpio.charAt(i))) {
                throw new IllegalArgumentException("El RUT solo debe contener números.");
            }
        }
        this.rut = rutLimpio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre o razón social del cliente es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono es obligatorio.");
        }
        String telLimpio = telefono.trim();
        if (telLimpio.length() != 9) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }
        for (int i = 0; i < telLimpio.length(); i++) {
            if (!Character.isDigit(telLimpio.charAt(i))) {
                throw new IllegalArgumentException("El teléfono solo debe contener números.");
            }
        }
        this.telefono = telLimpio;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo electrónico es obligatorio.");
        }
        String correoLimpio = correo.trim();
        int indiceArroba = correoLimpio.indexOf('@');
        int indicePunto = correoLimpio.lastIndexOf('.');

        if (correoLimpio.contains(" ") || indiceArroba <= 0 || indicePunto <= indiceArroba + 1 || indicePunto == correoLimpio.length() - 1) {
            throw new IllegalArgumentException("Ingrese un correo electrónico válido (ej: contacto@dominio.cl).");
        }
        this.correo = correoLimpio;
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
