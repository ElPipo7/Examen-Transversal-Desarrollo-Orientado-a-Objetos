
package cl.duoc.sonidosur.controller;

import java.util.ArrayList;
import java.util.List;

import cl.duoc.sonidosur.model.*;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;


public class MainController {

    private static final int CANTIDAD_PARA_DESCUENTO = 3;
    private static final double DESCUENTO = 0.10;

    // ===================== Componentes de la vista (fx:id) =====================

    // Datos comunes del equipo
    @FXML private TextField txtCodigo, txtNombre, txtTarifa, txtDias;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private Label lblEstado;

    // Secciones propias de cada tipo
    @FXML private VBox boxSonido, boxIluminacion, boxVideo;
    @FXML private TextField txtPotencia, txtParlantes, txtFocos, txtPulgadas;
    @FXML private ComboBox<String> cmbTipoLuz, cmbResolucion;

    // Formulario de cliente
    @FXML private TextField txtRutCliente, txtNombreCliente, txtTelefonoCliente, txtCorreoCliente;

    // Tabla de equipos
    @FXML private TableView<EquipoAudiovisual> tblEquipos;
    @FXML private TableColumn<EquipoAudiovisual, String> colCodigo, colNombre, colTipo, colCliente, colEstado, colValor;
    @FXML private TableColumn<EquipoAudiovisual, Integer> colDias;

    // Tabla de clientes
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colCliRut, colCliNombre, colCliTelefono, colCliCorreo, colCliDescuento;
    @FXML private TableColumn<Cliente, Integer> colCliCantidad;

    // Mensajes
    @FXML private Label lblMensaje, lblResumenCliente;


    private final ObservableList<EquipoAudiovisual> equiposTodos = FXCollections.observableArrayList();
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();

    // Lo que muestra la tabla de equipos (todos, o solo los de un cliente)
    private final ObservableList<EquipoAudiovisual> equiposVisibles = FXCollections.observableArrayList();
    private Cliente clienteFiltrado;


    private EquipoAudiovisual equipoEnEdicion;

    // ===================== Inicio =====================


    @FXML
    public void initialize() {
        configurarTablaEquipos();
        configurarTablaClientes();

        cmbTipo.setItems(FXCollections.observableArrayList(SistemaSonido.TIPO, IluminacionEscenica.TIPO, PantallaProyeccion.TIPO));
        cmbTipoLuz.setItems(FXCollections.observableArrayList(IluminacionEscenica.TECNOLOGIAS_VALIDAS));
        cmbResolucion.setItems(FXCollections.observableArrayList(PantallaProyeccion.RESOLUCIONES_VALIDAS));
        cmbCliente.setItems(clientes);

        // El modelo pide estos datos; los textos de ayuda guían al usuario con lo que realmente se necesita
        txtNombre.setPromptText("Marca y modelo, ej: JBL PRX815");
        txtTarifa.setPromptText("Valor comercial, ej: 800000");
        txtPotencia.setPromptText("Watts, ej: 2000");
        txtParlantes.setPromptText("Activo, Pasivo o Line Array");
        txtFocos.setPromptText("Consumo en Watts, ej: 500");
        txtPulgadas.setPromptText("50 a 300");

        tblEquipos.setItems(equiposVisibles);
        tblClientes.setItems(clientes);

        // Al elegir una fila de equipos, se carga en el formulario para poder modificarla
        tblEquipos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null) {
                cargarEnFormulario(nuevo);
            }
        });
        // Al elegir un cliente, el resumen de abajo cambia
        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> actualizarResumen());

        habilitarSeccion(null);
        lblEstado.setText(EquipoAudiovisual.ESTADOS_VALIDOS[0]);
        recargarDatos();
    }

    private void configurarTablaEquipos() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoInventario()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMarca() + " " + c.getValue().getModelo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colDias.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getDiasArriendo()).asObject());
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("$%,.0f", valorFinal(c.getValue()))));
    }

    private void configurarTablaClientes() {
        colCliRut.setCellValueFactory(c -> new SimpleStringProperty(rutConGuion(c.getValue().getRut())));
        colCliNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colCliTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        colCliCorreo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCorreo()));
        colCliCantidad.setCellValueFactory(c ->
                new SimpleIntegerProperty(contarEquipos(c.getValue())).asObject());
        colCliDescuento.setCellValueFactory(c -> new SimpleStringProperty(descuentoComoTexto(c.getValue())));
    }

    private int contarEquipos(Cliente cliente) {
        int cantidad = 0;
        for (EquipoAudiovisual equipo : equiposTodos) {
            if (equipo.getCliente() == cliente) {
                cantidad++;
            }
        }
        return cantidad;
    }

    private double descuentoDe(Cliente cliente) {
        return contarEquipos(cliente) >= CANTIDAD_PARA_DESCUENTO ? DESCUENTO : 0.0;
    }

    private double valorFinal(EquipoAudiovisual equipo) {
        return equipo.calcularCostoArriendo() * (1 - descuentoDe(equipo.getCliente()));
    }

    private String descuentoComoTexto(Cliente cliente) {
        double descuento = descuentoDe(cliente);
        return descuento > 0 ? String.format("%.0f %%", descuento * 100) : "—";
    }

    // ===================== Tipo de equipo =====================


    @FXML
    private void onTipoSeleccionado() {
        habilitarSeccion(cmbTipo.getValue());
    }

    private void habilitarSeccion(String tipo) {
        boxSonido.setDisable(!SistemaSonido.TIPO.equals(tipo));
        boxIluminacion.setDisable(!IluminacionEscenica.TIPO.equals(tipo));
        boxVideo.setDisable(!PantallaProyeccion.TIPO.equals(tipo));
    }

    // ===================== Equipos =====================

    @FXML
    private void onAgregar() {
        try {

            String codigo = txtCodigo.getText().trim().toUpperCase();
            if (existeCodigo(codigo)) {
                throw new IllegalArgumentException(
                        "El código " + codigo + " ya existe. Use uno distinto, por ejemplo EQ-SON0002.");
            }
            Cliente cliente = leerCliente();
            EquipoAudiovisual nuevo = construirEquipo(codigo, cliente); // el modelo valida el resto

            equiposTodos.add(nuevo);

            recargarDatos();
            onLimpiar();
            mostrarOk("Equipo " + codigo + " agregado en estado " + EquipoAudiovisual.ESTADOS_VALIDOS[0] + ".");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void onModificar() {
        if (equipoEnEdicion == null) {
            mostrarError("Seleccione un equipo de la tabla para modificarlo.");
            return;
        }
        try {

            Cliente cliente = leerCliente();
            EquipoAudiovisual nuevo = construirEquipo(equipoEnEdicion.getCodigoInventario(), cliente);
            nuevo.setEstado(equipoEnEdicion.getEstado());

            int posicion = equiposTodos.indexOf(equipoEnEdicion);
            equiposTodos.set(posicion, nuevo);

            String codigo = nuevo.getCodigoInventario();
            recargarDatos();
            onLimpiar();
            mostrarOk("Equipo " + codigo + " modificado.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        EquipoAudiovisual seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un equipo de la tabla para eliminarlo.");
            return;
        }
        equiposTodos.remove(seleccionado);

        String codigo = seleccionado.getCodigoInventario();
        recargarDatos();
        onLimpiar();
        mostrarOk("Equipo " + codigo + " eliminado.");
    }

    @FXML
    private void onLimpiar() {
        equipoEnEdicion = null;
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        txtNombre.clear();
        txtTarifa.clear();
        txtDias.clear();
        txtPotencia.clear();
        txtParlantes.clear();
        txtFocos.clear();
        txtPulgadas.clear();
        cmbTipo.setValue(null);
        cmbCliente.setValue(null);
        cmbTipoLuz.setValue(null);
        cmbResolucion.setValue(null);
        lblEstado.setText(EquipoAudiovisual.ESTADOS_VALIDOS[0]);
        tblEquipos.getSelectionModel().clearSelection();
        habilitarSeccion(null);
    }


    @FXML
    private void onAvanzarEstado() {
        EquipoAudiovisual seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un equipo de la tabla para avanzar su estado.");
            return;
        }
        String[] estados = EquipoAudiovisual.ESTADOS_VALIDOS;
        int posicion = 0;
        for (int i = 0; i < estados.length; i++) {
            if (estados[i].equals(seleccionado.getEstado())) {
                posicion = i;
            }
        }
        if (posicion >= estados.length - 1) {
            mostrarError("El equipo " + seleccionado.getCodigoInventario() + " ya está en «"
                    + estados[estados.length - 1] + "», que es el último estado.");
            return;
        }
        seleccionado.setEstado(estados[posicion + 1]);
        lblEstado.setText(seleccionado.getEstado());
        tblEquipos.refresh();
        mostrarOk("El equipo " + seleccionado.getCodigoInventario() + " ahora está: " + seleccionado.getEstado());
    }

    @FXML
    private void onCalibrar() {
        EquipoAudiovisual seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un equipo de la tabla para calibrarlo.");
            return;
        }

        if (seleccionado instanceof ICalibrable) {
            ICalibrable calibrable = (ICalibrable) seleccionado;
            mostrarOk("Calibración de " + seleccionado.getCodigoInventario() + ": prueba técnica de "
                    + calibrable.obtenerTiempoPruebaTecnica() + " min; "
                    + (calibrable.verificarCertificacionElectrica() ? "requiere" : "no requiere")
                    + " certificación eléctrica.");
        } else {
            mostrarError("Un equipo de tipo «" + seleccionado.getTipo()
                    + "» no se puede calibrar. Solo se calibran Sistema de Sonido e Iluminación Escénica.");
        }
    }

    @FXML
    private void onAgregarCliente() {
        try {
            String rut = leerRut();
            if (existeRut(rut)) {
                throw new IllegalArgumentException("Ya existe un cliente con el RUT " + rutConGuion(rut) + ".");
            }

            Cliente nuevo = new Cliente(rut, txtNombreCliente.getText(), txtTelefonoCliente.getText(),
                    txtCorreoCliente.getText());
            clientes.add(nuevo);

            txtRutCliente.clear();
            txtNombreCliente.clear();
            txtTelefonoCliente.clear();
            txtCorreoCliente.clear();
            recargarDatos();
            mostrarOk("Cliente " + nuevo.getNombre() + " agregado.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void onEliminarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un cliente de la tabla para eliminarlo.");
            return;
        }
        int cantidad = contarEquipos(seleccionado);
        if (cantidad > 0) {
            mostrarError("No se puede eliminar a " + seleccionado.getNombre() + " porque tiene "
                    + cantidad + " equipo(s). Elimine o reasigne sus equipos primero.");
            return;
        }
        clientes.remove(seleccionado);
        if (clienteFiltrado == seleccionado) {
            clienteFiltrado = null;
        }
        recargarDatos();
        mostrarOk("Cliente eliminado.");
    }

    @FXML
    private void onVerEquiposCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un cliente de la tabla para ver sus equipos.");
            return;
        }
        clienteFiltrado = seleccionado;
        recargarDatos();
        mostrarOk("Mostrando los " + contarEquipos(seleccionado) + " equipo(s) de " + seleccionado.getNombre() + ".");
    }

    @FXML
    private void onVerTodos() {
        clienteFiltrado = null;
        recargarDatos();
        mostrarOk("Mostrando todos los equipos.");
    }


    private void recargarDatos() {
        if (clienteFiltrado == null) {
            equiposVisibles.setAll(equiposTodos);
        } else {
            List<EquipoAudiovisual> filtrados = new ArrayList<>();
            for (EquipoAudiovisual equipo : equiposTodos) {
                if (equipo.getCliente() == clienteFiltrado) {
                    filtrados.add(equipo);
                }
            }
            equiposVisibles.setAll(filtrados);
        }
        tblClientes.refresh();
        tblEquipos.refresh();
        actualizarResumen();
    }

    private void actualizarResumen() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblResumenCliente.setText("Clientes: " + clientes.size() + "  |  Equipos: " + equiposTodos.size());
        } else {
            lblResumenCliente.setText(seleccionado.getNombre() + ": " + contarEquipos(seleccionado)
                    + " equipo(s), descuento " + descuentoComoTexto(seleccionado));
        }
    }

    private void cargarEnFormulario(EquipoAudiovisual e) {
        equipoEnEdicion = e;
        txtCodigo.setText(e.getCodigoInventario());
        txtCodigo.setDisable(true); // C5: el código no se edita
        txtNombre.setText(e.getMarca() + " " + e.getModelo());
        cmbTipo.setValue(e.getTipo()); // esto también activa la sección correcta
        txtTarifa.setText(String.valueOf(e.getValorComercial()));
        txtDias.setText(String.valueOf(e.getDiasArriendo()));
        cmbCliente.setValue(e.getCliente());
        lblEstado.setText(e.getEstado());


        if (e instanceof SistemaSonido) {
            SistemaSonido s = (SistemaSonido) e;
            txtPotencia.setText(String.valueOf(s.getPotenciaWatts()));
            txtParlantes.setText(s.getTipoSistema());
        } else if (e instanceof IluminacionEscenica) {
            IluminacionEscenica i = (IluminacionEscenica) e;
            txtFocos.setText(String.valueOf(i.getConsumoElectricoWatts()));
            cmbTipoLuz.setValue(i.getTipoTecnologia());
        } else if (e instanceof PantallaProyeccion) {
            PantallaProyeccion p = (PantallaProyeccion) e;
            cmbResolucion.setValue(p.getResolucion());
            txtPulgadas.setText(String.valueOf(p.getTamanoPulgadas()));
        }
    }

    private void mostrarError(String mensaje) {
        lblMensaje.getStyleClass().setAll("mensaje", "mensaje-error");
        lblMensaje.setText(mensaje);
    }

    private void mostrarOk(String mensaje) {
        lblMensaje.getStyleClass().setAll("mensaje", "mensaje-ok");
        lblMensaje.setText(mensaje);
    }


    private boolean existeCodigo(String codigo) {
        for (EquipoAudiovisual equipo : equiposTodos) {
            if (equipo.getCodigoInventario().equals(codigo)) {
                return true;
            }
        }
        return false;
    }

    private boolean existeRut(String rutSinGuion) {
        for (Cliente cliente : clientes) {
            if (cliente.getRut().equals(rutSinGuion)) {
                return true;
            }
        }
        return false;
    }

    private EquipoAudiovisual construirEquipo(String codigo, Cliente cliente) {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione un tipo de equipo de la lista «Tipo».");
        }
        String[] marcaYModelo = leerMarcaYModelo();
        String marca = marcaYModelo[0];
        String modelo = marcaYModelo[1];
        int valorComercial = leerEntero(txtTarifa, "Valor comercial");
        int dias = leerEntero(txtDias, "Días de arriendo");

        if (SistemaSonido.TIPO.equals(tipo)) {
            int potencia = leerEntero(txtPotencia, "Potencia (W)");
            String tipoSistema = leerOpcion(txtParlantes, "Tipo de sistema", SistemaSonido.TIPOS_SISTEMA);
            return new SistemaSonido(codigo, marca, modelo, dias, valorComercial, cliente, potencia, tipoSistema);
        }
        if (IluminacionEscenica.TIPO.equals(tipo)) {
            int consumo = leerEntero(txtFocos, "Consumo eléctrico (W)");
            String tecnologia = leerLista(cmbTipoLuz, "Tipo de luz");
            return new IluminacionEscenica(codigo, marca, modelo, dias, valorComercial, cliente, tecnologia, consumo);
        }
        if (PantallaProyeccion.TIPO.equals(tipo)) {
            int pulgadas = leerEntero(txtPulgadas, "Pulgadas");
            String resolucion = leerLista(cmbResolucion, "Resolución");
            return new PantallaProyeccion(codigo, marca, modelo, dias, valorComercial, cliente, pulgadas, resolucion);
        }
        throw new IllegalArgumentException("Tipo de equipo no reconocido: " + tipo);
    }

    private String[] leerMarcaYModelo() {
        String texto = txtNombre.getText().trim();
        int espacio = texto.indexOf(' ');
        if (espacio < 0) {
            throw new IllegalArgumentException(
                    "Escriba la marca y el modelo separados por un espacio, por ejemplo: JBL PRX815.");
        }
        return new String[] {texto.substring(0, espacio), texto.substring(espacio + 1).trim()};
    }

    private int leerEntero(TextField campo, String nombreCampo) {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Complete el campo «" + nombreCampo + "», es obligatorio.");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "«" + nombreCampo + "» debe ser un número entero, sin letras, puntos ni decimales.");
        }
    }

    private String leerLista(ComboBox<String> combo, String nombreCampo) {
        if (combo.getValue() == null) {
            throw new IllegalArgumentException("Seleccione una opción de la lista «" + nombreCampo + "».");
        }
        return combo.getValue();
    }


    private String leerOpcion(TextField campo, String nombreCampo, String[] validas) {
        String texto = campo.getText().trim();
        for (String valida : validas) {
            if (valida.equalsIgnoreCase(texto)) {
                return valida;
            }
        }
        throw new IllegalArgumentException("«" + nombreCampo + "» debe ser: " + String.join(", ", validas) + ".");
    }

    private Cliente leerCliente() {
        Cliente cliente = cmbCliente.getValue();
        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Seleccione un cliente de la lista. Si no existe, créelo primero en «Nuevo cliente».");
        }
        return cliente;
    }

    private String leerRut() {
        String texto = txtRutCliente.getText().trim().toUpperCase();
        if (!texto.matches("\\d{7,8}-[0-9K]")) {
            throw new IllegalArgumentException(
                    "El RUT debe escribirse sin puntos y con guion, por ejemplo 12345678-9.");
        }
        if (texto.endsWith("K")) {
            throw new IllegalArgumentException(
                    "Por ahora el sistema solo admite RUT cuyo dígito verificador sea un número. Use otro RUT ficticio.");
        }
        return texto.replace("-", "");
    }

    private String rutConGuion(String rut) {
        return rut.substring(0, rut.length() - 1) + "-" + rut.substring(rut.length() - 1);
    }
}