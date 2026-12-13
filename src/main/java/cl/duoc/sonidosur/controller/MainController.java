package cl.duoc.sonidosur.controller;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import cl.duoc.sonidosur.dao.ClienteDAO;
import cl.duoc.sonidosur.dao.EquipoDAO;
import cl.duoc.sonidosur.model.Cliente;
import cl.duoc.sonidosur.model.EquipoAudiovisual;
import cl.duoc.sonidosur.model.ICalibrable;
import cl.duoc.sonidosur.model.IluminacionEscenica;
import cl.duoc.sonidosur.model.PantallaProyeccion;
import cl.duoc.sonidosur.model.SistemaSonido;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class MainController {

    private static final int CANTIDAD_PARA_DESCUENTO = 3;
    private static final double DESCUENTO = 0.10;

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final EquipoDAO equipoDAO = new EquipoDAO();

    @FXML private TextField txtCodigo, txtMarca, txtModelo, txtDias;

    @FXML private TextField txtBuscar;

    @FXML private ComboBox<String> cmbTipo;

    @FXML private ComboBox<Cliente> cmbCliente;

    @FXML private ComboBox<String> cmbEstado;

    @FXML private VBox boxSonido, boxIluminacion, boxVideo;

    @FXML private TextField txtPotencia, txtConsumoLuz, txtPulgadas;

    @FXML private ComboBox<String> cmbTipoSistema, cmbTipoLuz, cmbResolucion;

    @FXML private TextField txtRutCliente, txtNombreCliente, txtTelefonoCliente, txtCorreoCliente;

    @FXML private TableView<EquipoAudiovisual> tblEquipos;

    @FXML private TableColumn<EquipoAudiovisual, String> colCodigo, colMarca, colModelo, colTipo, colCliente, colEstado, colValor;

    @FXML private TableColumn<EquipoAudiovisual, Integer> colDias;

    @FXML private TableView<Cliente> tblClientes;

    @FXML private TableColumn<Cliente, String> colCliRut, colCliNombre, colCliTelefono, colCliCorreo, colCliDescuento;

    @FXML private TableColumn<Cliente, Integer> colCliCantidad;

    @FXML private Label lblMensaje, lblResumenCliente;

    private final ObservableList<EquipoAudiovisual> equiposTodos = FXCollections.observableArrayList();

    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();

    private final ObservableList<EquipoAudiovisual> equiposVisibles = FXCollections.observableArrayList();

    private Cliente clienteFiltrado;

    private EquipoAudiovisual equipoEnEdicion;


    // INICIAR
    @FXML
    public void initialize() {
        configurarTablaEquipos();
        configurarTablaClientes();

        cmbTipo.setItems(FXCollections.observableArrayList(SistemaSonido.TIPO, IluminacionEscenica.TIPO, PantallaProyeccion.TIPO));
        cmbTipoLuz.setItems(FXCollections.observableArrayList(IluminacionEscenica.TECNOLOGIAS_VALIDAS));
        cmbResolucion.setItems(FXCollections.observableArrayList(PantallaProyeccion.RESOLUCIONES_VALIDAS));
        cmbCliente.setItems(clientes);
        txtPotencia.setPromptText("Watts, ej: 2000");
        cmbTipoSistema.setItems(FXCollections.observableArrayList(SistemaSonido.TIPOS_SISTEMA));
        txtConsumoLuz.setPromptText("Consumo en Watts, ej: 500");
        txtPulgadas.setPromptText("50 a 300");

        tblEquipos.setItems(equiposVisibles);
        tblClientes.setItems(clientes);
        tblEquipos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null) {
                cargarEnFormulario(nuevo);
            }
        });
        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> actualizarResumen());
        txtBuscar.textProperty().addListener((obs, anterior, textoNuevo) -> { filtrarEquipos(textoNuevo);});
        habilitarSeccion(null);
        cmbEstado.setItems(FXCollections.observableArrayList(EquipoAudiovisual.ESTADOS_VALIDOS));
        cmbEstado.setValue(EquipoAudiovisual.ESTADOS_VALIDOS[0]);
        cmbEstado.setDisable(true);

        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            actualizarResumen();
            if (nuevo != null) {
                txtRutCliente.setText(rutConGuion(nuevo.getRut()));
                txtRutCliente.setDisable(true);
                txtNombreCliente.setText(nuevo.getNombre());
                txtTelefonoCliente.setText(nuevo.getTelefono());
                txtCorreoCliente.setText(nuevo.getCorreo());
            }
        });

        cargarDesdeBaseDeDatos();
    }

    // CONECTAR Y CARGAR
    private void cargarDesdeBaseDeDatos() {
        try {
            clientes.setAll(clienteDAO.listarTodos());
            equiposTodos.setAll(equipoDAO.listarTodos());
            recargarDatos();
        } catch (SQLException ex) {
            mostrarError("Error al conectar con MySQL: " + ex.getMessage());
        }
    }

    private void configurarTablaEquipos() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoInventario()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colModelo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModelo()));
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
        if (cliente == null) {
            return 0;
        }
        int cantidad = 0;
        for (EquipoAudiovisual equipo : equiposTodos) {
            if (equipo.getCliente() != null && equipo.getCliente().getRut().equals(cliente.getRut())) {
                cantidad++;
            }
        }
        return cantidad;
    }

    private double descuentoDe(Cliente cliente) {
        if (contarEquipos(cliente) >= CANTIDAD_PARA_DESCUENTO) {
            return DESCUENTO;
        } else {
            return 0.0;
        }
    }

    private double valorFinal(EquipoAudiovisual equipo) {
        return equipo.calcularCostoArriendo() * (1 - descuentoDe(equipo.getCliente()));
    }

    private String descuentoComoTexto(Cliente cliente) {
        double descuento = descuentoDe(cliente);
        if (descuento > 0) {
            int porcentaje = (int) (descuento * 100);
            return porcentaje + " %";
        } else {
            return "—";
        }
    }

    @FXML
    private void onTipoSeleccionado() {
        habilitarSeccion(cmbTipo.getValue());
    }

    private void habilitarSeccion(String tipo) {
        boxSonido.setDisable(!SistemaSonido.TIPO.equals(tipo));
        boxIluminacion.setDisable(!IluminacionEscenica.TIPO.equals(tipo));
        boxVideo.setDisable(!PantallaProyeccion.TIPO.equals(tipo));
    }

    // BOTONES
    @FXML
    private void Agregar() {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            if (equipoDAO.existeCodigo(codigo)) {
                throw new IllegalArgumentException(
                        "El código " + codigo + " ya existe en la base de datos. Use uno distinto, ej: EQ-SON0002.");
            }
            Cliente cliente = leerCliente();
            EquipoAudiovisual nuevo = construirEquipo(codigo, cliente);

            equipoDAO.insertar(nuevo);
            cargarDesdeBaseDeDatos();
            Limpiar();
            mostrarOk("Equipo " + codigo + " guardado en base de datos en estado " + EquipoAudiovisual.ESTADOS_VALIDOS[0] + ".");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error de base de datos al guardar equipo: " + ex.getMessage());
        }
    }

    @FXML
    private void Modificar() {
        if (equipoEnEdicion == null) {
            mostrarError("Seleccione un equipo de la tabla para modificarlo.");
            return;
        }
        try {
            Cliente cliente = leerCliente();
            EquipoAudiovisual actualizado = construirEquipo(equipoEnEdicion.getCodigoInventario(), cliente);
            actualizado.setEstado(cmbEstado.getValue());

            equipoDAO.actualizar(actualizado);
            String codigo = actualizado.getCodigoInventario();

            cargarDesdeBaseDeDatos();
            Limpiar();
            mostrarOk("Equipo " + codigo + " modificado y actualizado en MySQL.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error de base de datos al modificar equipo: " + ex.getMessage());
        }
    }

    @FXML
    private void Eliminar() {
        EquipoAudiovisual seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un equipo de la tabla para eliminarlo.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText("¿Está seguro de eliminar el equipo " + seleccionado.getCodigoInventario() + "?");
        alerta.setContentText("Se eliminará de la base de datos y se recalcularán los descuentos.");

        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            String codigo = seleccionado.getCodigoInventario();
            equipoDAO.eliminar(codigo);

            cargarDesdeBaseDeDatos();
            Limpiar();
            mostrarOk("Equipo " + codigo + " eliminado de la base de datos.");
        } catch (SQLException ex) {
            mostrarError("Error de base de datos al eliminar equipo: " + ex.getMessage());
        }
    }

    @FXML
    private void Limpiar() {
        equipoEnEdicion = null;
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        txtMarca.clear();
        txtModelo.clear();
        txtDias.clear();
        txtPotencia.clear();
        cmbTipoSistema.setValue(null);
        txtConsumoLuz.clear();
        txtPulgadas.clear();
        cmbTipo.setValue(null);
        cmbCliente.setValue(null);
        cmbTipoLuz.setValue(null);
        cmbResolucion.setValue(null);
        cmbEstado.setValue(EquipoAudiovisual.ESTADOS_VALIDOS[0]);
        cmbEstado.setDisable(true);
        tblEquipos.getSelectionModel().clearSelection();
        habilitarSeccion(null);
    }


    @FXML
    private void Calibrar() {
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
    private void AgregarCliente() {
        try {
            String rut = leerRut();
            if (clienteDAO.existeRut(rut)) {
                throw new IllegalArgumentException("Ya existe un cliente con el RUT " + rutConGuion(rut) + ".");
            }

            Cliente nuevo = new Cliente(rut, txtNombreCliente.getText(), txtTelefonoCliente.getText(),
                    txtCorreoCliente.getText());
            clienteDAO.insertar(nuevo);

            txtRutCliente.clear();
            txtNombreCliente.clear();
            txtTelefonoCliente.clear();
            txtCorreoCliente.clear();
            cargarDesdeBaseDeDatos();
            mostrarOk("Cliente " + nuevo.getNombre() + " guardado en MySQL.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error de base de datos al guardar cliente: " + ex.getMessage());
        }
    }

    @FXML
    private void EliminarCliente() {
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

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText("¿Eliminar al cliente " + seleccionado.getNombre() + "?");
        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            clienteDAO.eliminar(seleccionado.getRut());
            if (clienteFiltrado != null && clienteFiltrado.getRut().equals(seleccionado.getRut())) {
                clienteFiltrado = null;
            }
            cargarDesdeBaseDeDatos();
            mostrarOk("Cliente eliminado de la base de datos.");
        } catch (SQLException ex) {
            mostrarError("Error de base de datos al eliminar cliente: " + ex.getMessage());
        }
    }

    @FXML
    private void EditarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un cliente de la tabla para editarlo.");
            return;
        }
        try {
            Cliente actualizado = new Cliente(
                    seleccionado.getRut(),
                    txtNombreCliente.getText(),
                    txtTelefonoCliente.getText(),
                    txtCorreoCliente.getText()
            );
            clienteDAO.actualizar(actualizado);

            limpiarFormularioCliente();
            cargarDesdeBaseDeDatos();
            mostrarOk("Cliente " + actualizado.getNombre() + " actualizado en MySQL.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error de base de datos al actualizar cliente: " + ex.getMessage());
        }
    }

    private void limpiarFormularioCliente() {
        txtRutCliente.clear();
        txtRutCliente.setDisable(false);
        txtNombreCliente.clear();
        txtTelefonoCliente.clear();
        txtCorreoCliente.clear();
        tblClientes.getSelectionModel().clearSelection();
    }

    @FXML
    private void VerEquiposCliente() {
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
    private void VerTodos() {
        clienteFiltrado = null;
        txtBuscar.clear();
        recargarDatos();
        mostrarOk("Mostrando todos los equipos.");
    }


    private void recargarDatos() {
        if (clienteFiltrado == null) {
            equiposVisibles.setAll(equiposTodos);
        } else {
            List<EquipoAudiovisual> filtrados = new ArrayList<>();
            for (EquipoAudiovisual equipo : equiposTodos) {
                if (equipo.getCliente().getRut().equals(clienteFiltrado.getRut())) {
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

    private void filtrarEquipos(String textoBusqueda) {
        if (textoBusqueda == null || textoBusqueda.isBlank()) {
            recargarDatos();
            return;
        }
        String filtro = textoBusqueda.trim().toLowerCase();
        List<EquipoAudiovisual> resultados = new ArrayList<>();
        for (EquipoAudiovisual equipo : equiposTodos) {
            boolean coincideModelo = equipo.getModelo().toLowerCase().contains(filtro);
            boolean coincideCodigo = equipo.getCodigoInventario().toLowerCase().contains(filtro);
            boolean coincideCliente = equipo.getCliente().getNombre().toLowerCase().contains(filtro)
                    || equipo.getCliente().getRut().contains(filtro);
            if (coincideModelo || coincideCodigo || coincideCliente) {
                resultados.add(equipo);
            }
        }

        equiposVisibles.setAll(resultados);
        tblEquipos.refresh();
    }


    private void cargarEnFormulario(EquipoAudiovisual e) {
        equipoEnEdicion = e;
        txtCodigo.setText(e.getCodigoInventario());
        txtCodigo.setDisable(true);
        txtMarca.setText(e.getMarca());
        txtModelo.setText(e.getModelo());
        cmbTipo.setValue(e.getTipo());
        habilitarSeccion(e.getTipo());
        txtDias.setText(String.valueOf(e.getDiasArriendo()));

        for (Cliente c : clientes) {
            if (c.getRut().equals(e.getCliente().getRut())) {
                cmbCliente.setValue(c);
                break;
            }
        }
        cmbEstado.setValue(e.getEstado());
        cmbEstado.setDisable(false);
        if (e instanceof SistemaSonido) {
            SistemaSonido s = (SistemaSonido) e;
            txtPotencia.setText(String.valueOf(s.getPotenciaWatts()));
            cmbTipoSistema.setValue(s.getTipoSistema());
        } else if (e instanceof IluminacionEscenica) {
            IluminacionEscenica i = (IluminacionEscenica) e;
            txtConsumoLuz.setText(String.valueOf(i.getConsumoElectricoWatts()));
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

    private EquipoAudiovisual construirEquipo(String codigo, Cliente cliente) {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione un tipo de equipo de la lista «Tipo».");
        }
        String marca = txtMarca.getText().trim();
        String modelo = txtModelo.getText().trim();
        int dias = leerEntero(txtDias, "Días de arriendo");

        if (SistemaSonido.TIPO.equals(tipo)) {
            int potencia = leerEntero(txtPotencia, "Potencia (W)");
            String tipoSistema = leerLista(cmbTipoSistema, "Tipo de sistema");
            return new SistemaSonido(codigo, marca, modelo, dias, cliente, potencia, tipoSistema);
        }
        if (IluminacionEscenica.TIPO.equals(tipo)) {
            int consumo = leerEntero(txtConsumoLuz, "Consumo eléctrico (W)");
            String tecnologia = leerLista(cmbTipoLuz, "Tipo de luz");
            return new IluminacionEscenica(codigo, marca, modelo, dias, cliente, tecnologia, consumo);
        }
        if (PantallaProyeccion.TIPO.equals(tipo)) {
            int pulgadas = leerEntero(txtPulgadas, "Pulgadas");
            String resolucion = leerLista(cmbResolucion, "Resolución");
            return new PantallaProyeccion(codigo, marca, modelo, dias, cliente, pulgadas, resolucion);
        }
        throw new IllegalArgumentException("Tipo de equipo no reconocido: " + tipo);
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
        int guion = texto.indexOf('-');
        if (guion < 7 || guion > 8 || guion != texto.length() - 2) {
            throw new IllegalArgumentException(
                    "El RUT debe escribirse sin puntos y con guion, por ejemplo 12345678-9.");
        }
        String cuerpo = texto.substring(0, guion);
        for (int i = 0; i < cuerpo.length(); i++) {
            if (!Character.isDigit(cuerpo.charAt(i))) {
                throw new IllegalArgumentException("El RUT antes del guion solo debe contener números.");
            }
        }
        char dv = texto.charAt(texto.length() - 1);
        if (dv == 'K') {
            throw new IllegalArgumentException(
                    "El sistema solo admite RUT con el digito verificador siendo un número, cambie el ultimo digito.");
        }
        if (!Character.isDigit(dv)) {
            throw new IllegalArgumentException("El dígito verificador del RUT debe ser un número.");
        }
        return cuerpo + dv;
    }

    private String rutConGuion(String rut) {
        return rut.substring(0, rut.length() - 1) + "-" + rut.substring(rut.length() - 1);
    }
}
