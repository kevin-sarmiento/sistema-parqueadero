package gui.controllers;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfDocument;
import com.itextpdf.text.pdf.PdfWriter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import modelo.Registro;
import modelo.Usuario;
import modelo.enums.Rol;
import modelo.enums.TipoVehiculo;
import servicio.RegistroService;
import servicio.ReporteService;
import servicio.UsuarioService;
import util.CalculadoraTarifa;
import util.LectorPlacas;
import util.SessionManager;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Font;
import com.itextpdf.text.Font.FontFamily;
import com.itextpdf.text.Element;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfWriter;



public class AdminDashboardController {

    // Tab Operaciones (igual que operario)
    @FXML private TextField txtPlaca;
    @FXML private ComboBox<TipoVehiculo> cmbTipoVehiculo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtPropietario;
    @FXML private TableView<Registro> tableVehiculosDentro;
    @FXML private TableColumn<Registro, String> colPlaca;
    @FXML private TableColumn<Registro, String> colTipo;
    @FXML private TableColumn<Registro, String> colMarca;
    @FXML private TableColumn<Registro, String> colPropietario;
    @FXML private TableColumn<Registro, String> colHoraEntrada;
    @FXML private TableColumn<Registro, String> colTiempoTranscurrido;

    // Tab Estadísticas
    @FXML private Label lblOcupacionActual;
    @FXML private Label lblPorcentajeOcupacion;
    @FXML private Label lblIngresosTotales;
    @FXML private Label lblIngresosHoy;
    @FXML private Label lblTotalVehiculos;
    @FXML private Label lblPromedioPermnanencia;



    // Tab Histórico
    @FXML private TableView<Registro> tableHistorico;
    @FXML private TableColumn<Registro, String> colHistPlaca;
    @FXML private TableColumn<Registro, String> colHistTipo;
    @FXML private TableColumn<Registro, String> colHistPropietario;
    @FXML private TableColumn<Registro, String> colHistEntrada;
    @FXML private TableColumn<Registro, String> colHistSalida;
    @FXML private TableColumn<Registro, String> colHistTiempo;
    @FXML private TableColumn<Registro, Double> colHistCobro;

    // Tab Usuarios
    @FXML private TableView<Usuario> tableUsuarios;
    @FXML private TableColumn<Usuario, Long> colUserId;
    @FXML private TableColumn<Usuario, String> colUserUsername;
    @FXML private TableColumn<Usuario, String> colUserNombre;
    @FXML private TableColumn<Usuario, String> colUserRol;
    @FXML private TableColumn<Usuario, Boolean> colUserActivo;

    @FXML private TextField txtNewUsername;
    @FXML private PasswordField txtNewPassword;
    @FXML private ComboBox<Rol> cmbNewRol;
    @FXML private TextField txtNewNombre;

    // Labels generales
    @FXML private Label lblUsuario;
    @FXML private Label lblMensaje;
    @FXML private Label lblMensajeUsuarios;

    private RegistroService registroService;
    private UsuarioService usuarioService;
    private ObservableList<Registro> listaVehiculos;
    private ObservableList<Registro> listaHistorico;
    private ObservableList<Usuario> listaUsuarios;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    public void initialize() {
        registroService = new RegistroService();
        usuarioService = new UsuarioService();
        listaVehiculos = FXCollections.observableArrayList();
        listaHistorico = FXCollections.observableArrayList();
        listaUsuarios = FXCollections.observableArrayList();

        configurarTablas();
        configurarComboBoxes();
        cargarDatos();
        cargarEstadisticas();
        cargarHistorico();
        cargarUsuarios();
        mostrarInformacionUsuario();

        iniciarActualizacionAutomatica();
    }

    private void configurarTablas() {
        // Tabla vehículos dentro
        colPlaca.setCellValueFactory(new PropertyValueFactory<>("placa"));
        colTipo.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getTipoVehiculo().getNombre()
                )
        );
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colPropietario.setCellValueFactory(new PropertyValueFactory<>("nombrePropietario"));
        colHoraEntrada.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getFechaHoraEntrada().format(formatter)
                )
        );
        colTiempoTranscurrido.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        CalculadoraTarifa.formatearTiempo(cellData.getValue().calcularTiempoTranscurrido())
                )
        );
        tableVehiculosDentro.setItems(listaVehiculos);

        // Tabla histórico
        colHistPlaca.setCellValueFactory(new PropertyValueFactory<>("placa"));
        colHistTipo.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getTipoVehiculo().getNombre()
                )
        );
        colHistPropietario.setCellValueFactory(new PropertyValueFactory<>("nombrePropietario"));
        colHistEntrada.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getFechaHoraEntrada().format(formatter)
                )
        );
        colHistSalida.setCellValueFactory(cellData -> {
            if (cellData.getValue().getFechaHoraSalida() != null) {
                return new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getFechaHoraSalida().format(formatter)
                );
            }
            return new javafx.beans.property.SimpleStringProperty("--");
        });
        colHistTiempo.setCellValueFactory(cellData -> {
            Long minutos = cellData.getValue().getTiempoPermanenciaMinutos();
            if (minutos != null) {
                return new javafx.beans.property.SimpleStringProperty(
                        CalculadoraTarifa.formatearTiempo(minutos)
                );
            }
            return new javafx.beans.property.SimpleStringProperty("--");
        });
        colHistCobro.setCellValueFactory(new PropertyValueFactory<>("montoCobrado"));
        tableHistorico.setItems(listaHistorico);

        // Tabla usuarios
        colUserId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUserUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colUserNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colUserRol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getRol().getDescripcion()
                )
        );
        colUserActivo.setCellValueFactory(new PropertyValueFactory<>("activo"));
        tableUsuarios.setItems(listaUsuarios);
    }

    private void configurarComboBoxes() {
        cmbTipoVehiculo.setItems(FXCollections.observableArrayList(TipoVehiculo.values()));
        cmbNewRol.setItems(FXCollections.observableArrayList(Rol.values()));
    }

    private void mostrarInformacionUsuario() {
        SessionManager session = SessionManager.getInstance();
        lblUsuario.setText("Usuario: " + session.getNombreUsuario() + " (ADMINISTRADOR)");
    }

    // ===== OPERACIONES (igual que operario) =====

    @FXML
    private void handleRegistrarEntrada() {
        try {
            String placa = txtPlaca.getText().trim().toUpperCase();
            TipoVehiculo tipo = cmbTipoVehiculo.getValue();
            String marca = txtMarca.getText().trim();
            String propietario = txtPropietario.getText().trim();
            Long usuarioId = SessionManager.getInstance().getUsuarioId();

            Registro registro = registroService.registrarEntrada(placa, tipo, marca, propietario, usuarioId);

            mostrarExito("✓ Vehículo registrado exitosamente. Placa: " + registro.getPlaca());
            limpiarFormulario();
            cargarDatos();
            cargarEstadisticas();

            // Generar PDF del recibo y abrirlo automáticamente
            generarReciboEntradaPDF(registro);

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (Exception e) {
            mostrarError("Error al registrar entrada: " + e.getMessage());
            e.printStackTrace();
        }
    }


    @FXML
    private void handleRegistrarSalida() {
        Registro registroSeleccionado = tableVehiculosDentro.getSelectionModel().getSelectedItem();

        if (registroSeleccionado == null) {
            mostrarError("Seleccione un vehículo de la tabla");
            return;
        }

        try {
            Long usuarioId = SessionManager.getInstance().getUsuarioId();
            Registro registroActualizado = registroService.registrarSalida(
                    registroSeleccionado.getPlaca(),
                    usuarioId
            );

            mostrarDialogoCobro(registroActualizado);
            cargarDatos();
            cargarEstadisticas();
            cargarHistorico();

        } catch (Exception e) {
            mostrarError("Error al registrar salida: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void mostrarDialogoCobro(Registro registro) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Resumen de Cobro");
        alert.setHeaderText("Vehículo: " + registro.getPlaca());

        String contenido = String.format(
                "Tipo: %s\n" +
                        "Propietario: %s\n\n" +
                        "Hora de Entrada: %s\n" +
                        "Hora de Salida: %s\n\n" +
                        "Tiempo de Permanencia: %s\n" +
                        "Tarifa por Hora: %s\n\n" +
                        "═══════════════════════════\n" +
                        "TOTAL COBRADO: %s\n" +
                        "═══════════════════════════",
                registro.getTipoVehiculo().getNombre(),
                registro.getNombrePropietario(),
                registro.getFechaHoraEntrada().format(formatter),
                registro.getFechaHoraSalida().format(formatter),
                CalculadoraTarifa.formatearTiempo(registro.getTiempoPermanenciaMinutos()),
                CalculadoraTarifa.formatearDinero(registro.getTarifaPorHora()),
                CalculadoraTarifa.formatearDinero(registro.getMontoCobrado())
        );

        alert.setContentText(contenido);
        alert.showAndWait();
    }

    @FXML
    private void handleAnular() {
        Registro registroSeleccionado = tableVehiculosDentro.getSelectionModel().getSelectedItem();

        if (registroSeleccionado == null) {
            mostrarError("Seleccione un vehículo de la tabla");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Anulación");
        confirmacion.setHeaderText("¿Está seguro de anular el registro?");
        confirmacion.setContentText("Placa: " + registroSeleccionado.getPlaca());

        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Motivo de Anulación");
            dialog.setHeaderText("Ingrese el motivo de la anulación:");
            dialog.setContentText("Motivo:");

            Optional<String> observacion = dialog.showAndWait();

            if (observacion.isPresent()) {
                registroService.anularRegistro(registroSeleccionado.getId(), observacion.get());
                mostrarExito("✓ Registro anulado exitosamente");
                cargarDatos();
            }
        }
    }

    @FXML
    private void handleLimpiar() {
        limpiarFormulario();
    }

    @FXML
    private void handleRefrescar() {
        cargarDatos();
        cargarEstadisticas();
        cargarHistorico();
        mostrarInfo("Datos actualizados");
    }

    // ===== GESTIÓN DE USUARIOS =====

    @FXML
    private void handleCrearUsuario() {
        try {
            String username = txtNewUsername.getText().trim();
            String password = txtNewPassword.getText();
            Rol rol = cmbNewRol.getValue();
            String nombreCompleto = txtNewNombre.getText().trim();

            usuarioService.crearUsuario(username, password, rol, nombreCompleto);

            mostrarExitoUsuarios("✓ Usuario creado exitosamente");
            limpiarFormularioUsuarios();
            cargarUsuarios();

        } catch (IllegalArgumentException e) {
            mostrarErrorUsuarios(e.getMessage());
        } catch (Exception e) {
            mostrarErrorUsuarios("Error al crear usuario: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCambiarPassword() {
        Usuario usuarioSeleccionado = tableUsuarios.getSelectionModel().getSelectedItem();

        if (usuarioSeleccionado == null) {
            mostrarErrorUsuarios("Seleccione un usuario de la tabla");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Cambiar Contraseña");
        dialog.setHeaderText("Usuario: " + usuarioSeleccionado.getUsername());
        dialog.setContentText("Nueva contraseña:");

        Optional<String> resultado = dialog.showAndWait();

        if (resultado.isPresent()) {
            try {
                usuarioService.cambiarContrasena(usuarioSeleccionado.getId(), resultado.get());
                mostrarExitoUsuarios("✓ Contraseña actualizada exitosamente");
            } catch (Exception e) {
                mostrarErrorUsuarios("Error al cambiar contraseña: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleToggleEstadoUsuario() {
        Usuario usuarioSeleccionado = tableUsuarios.getSelectionModel().getSelectedItem();

        if (usuarioSeleccionado == null) {
            mostrarErrorUsuarios("Seleccione un usuario de la tabla");
            return;
        }

        if (usuarioSeleccionado.isActivo()) {
            usuarioService.desactivarUsuario(usuarioSeleccionado.getId());
            mostrarExitoUsuarios("✓ Usuario desactivado");
        } else {
            usuarioService.activarUsuario(usuarioSeleccionado.getId());
            mostrarExitoUsuarios("✓ Usuario activado");
        }

        cargarUsuarios();
    }

    @FXML
    private void handleCerrarSesion() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Cerrar Sesión");
        confirmacion.setHeaderText("¿Está seguro de cerrar sesión?");
        confirmacion.setContentText("Se cerrará su sesión actual y volverá al inicio de sesión.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            // Cerrar sesión (por ejemplo, limpiar datos del usuario logueado)
            SessionManager.getInstance().cerrarSesion();

            try {
                // Cargar la vista de login
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/views/login.fxml"));
                Parent root = loader.load();

                // Crear una nueva escena para el login
                Stage stage = new Stage();
                stage.setTitle("Iniciar Sesión");
                stage.setScene(new Scene(root));
                stage.show();

                // Cerrar la ventana actual
                Stage currentStage = (Stage) lblUsuario.getScene().getWindow();
                currentStage.close();

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    // ===== MÉTODOS AUXILIARES =====

    private void cargarDatos() {
        listaVehiculos.clear();
        listaVehiculos.addAll(registroService.obtenerVehiculosDentro());
    }

    private void cargarEstadisticas() {
        long ocupados = registroService.contarEspaciosOcupados();
        int capacidad = registroService.getCapacidadMaxima();
        double porcentaje = registroService.calcularPorcentajeOcupacion();
        double ingresosTotales = registroService.calcularIngresosTotales();
        double ingresosHoy = registroService.calcularIngresosDelDia();
        int totalVehiculos = registroService.contarTotalVehiculos();
        double promedioMinutos = registroService.calcularPromedioPermnanencia();


        lblOcupacionActual.setText(String.format("%d / %d espacios", ocupados, capacidad));
        lblPorcentajeOcupacion.setText(String.format("%.1f%%", porcentaje));
        lblIngresosTotales.setText(CalculadoraTarifa.formatearDinero(ingresosTotales));
        lblIngresosHoy.setText(CalculadoraTarifa.formatearDinero(ingresosHoy));
        lblTotalVehiculos.setText(String.valueOf(totalVehiculos));
        lblPromedioPermnanencia.setText(CalculadoraTarifa.formatearTiempo((long) promedioMinutos));



    }

    private void cargarHistorico() {
        listaHistorico.clear();
        listaHistorico.addAll(registroService.obtenerHistorico());
    }

    private void cargarUsuarios() {
        listaUsuarios.clear();
        listaUsuarios.addAll(usuarioService.obtenerTodosLosUsuarios());
    }

    private void limpiarFormulario() {
        txtPlaca.clear();
        cmbTipoVehiculo.setValue(null);
        txtMarca.clear();
        txtPropietario.clear();
        txtPlaca.requestFocus();
    }

    private void limpiarFormularioUsuarios() {
        txtNewUsername.clear();
        txtNewPassword.clear();
        cmbNewRol.setValue(null);
        txtNewNombre.clear();
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
    }

    private void mostrarInfo(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
    }

    private void mostrarExitoUsuarios(String mensaje) {
        lblMensajeUsuarios.setText(mensaje);
        lblMensajeUsuarios.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
    }

    private void mostrarErrorUsuarios(String mensaje) {
        lblMensajeUsuarios.setText(mensaje);
        lblMensajeUsuarios.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
    }

    private void iniciarActualizacionAutomatica() {
        Thread thread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(30000);
                    javafx.application.Platform.runLater(() -> {
                        cargarDatos();
                        cargarEstadisticas();
                    });
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
    @FXML
    private void handleExportarExcel() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Guardar Reporte Excel");
        fileChooser.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("Archivos Excel (*.xlsx)", "*.xlsx")
        );

        java.io.File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            try {
                String rutaArchivo = file.getAbsolutePath();
                if (!rutaArchivo.toLowerCase().endsWith(".xlsx")) {
                    rutaArchivo += ".xlsx"; // Asegurar extensión
                }

                ReporteService reporte = new ReporteService(new RegistroService());
                reporte.exportarEstadisticasExcel(rutaArchivo);

                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
                alert.setTitle("Exportación Exitosa");
                alert.setHeaderText("Reporte generado correctamente");
                alert.setContentText("El archivo se guardó en:\n" + rutaArchivo);
                alert.showAndWait();

            } catch (Exception e) {
                e.printStackTrace();
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Error al exportar Excel");
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        }
    }


    @FXML
    private void handleExportarPDF() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar Reporte PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos PDF", "*.pdf"));
        File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            try {
                ReporteService reporte = new ReporteService(new RegistroService());
                reporte.exportarEstadisticasPDF(file.getAbsolutePath());
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Exportación Exitosa");
                alert.setHeaderText(null);
                alert.setContentText("El reporte se guardó en:\n" + file.getAbsolutePath());
                alert.showAndWait();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }



    private void generarReciboEntradaPDF(Registro registro) {
        try {
            // Crear archivo temporal para el ticket
            File file = File.createTempFile("recibo_" + registro.getPlaca(), ".pdf");
            file.deleteOnExit(); // se eliminará al cerrar la aplicación

            // ===== CONFIGURACIÓN DE TICKET =====
            int numLineas = 7; // líneas que vamos a imprimir
            int alturaLinea = 15; // altura de cada línea en puntos
            int alturaTotal = numLineas * alturaLinea + 20; // +20 para márgenes
            Rectangle ticketSize = new Rectangle(200, alturaTotal); // ancho x alto

            Document document = new Document(ticketSize, 5, 5, 5, 5); // márgenes reducidos
            PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();

            // Fuente pequeña para ticket
            Font font = new Font(Font.FontFamily.COURIER, 9, Font.NORMAL);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            // ===== CONTENIDO DEL TICKET =====
            Paragraph titulo = new Paragraph("=== RECIBO DE ENTRADA ===", font);
            titulo.setAlignment(Element.ALIGN_CENTER);
            document.add(titulo);

            document.add(new Paragraph("Placa: " + registro.getPlaca(), font));
            document.add(new Paragraph("Tipo: " + registro.getTipoVehiculo().getNombre(), font));
            document.add(new Paragraph("Marca: " + registro.getMarca(), font));
            document.add(new Paragraph("Propietario: " + registro.getNombrePropietario(), font));
            document.add(new Paragraph("Hora Entrada: " + registro.getFechaHoraEntrada().format(formatter), font));

            Paragraph footer = new Paragraph("=========================", font);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();

            // Abrir PDF automáticamente
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }

        } catch (Exception e) {
            e.printStackTrace();
            mostrarError("Error al generar el recibo PDF: " + e.getMessage());
        }
    }
    @FXML
    private void handleCargarFoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar foto de la placa");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg")
        );

        File archivo = fileChooser.showOpenDialog(null);

        if (archivo != null) {
            String ruta = archivo.getAbsolutePath();

            LectorPlacas lector = new LectorPlacas();
            String placaLeida = lector.leerPlaca(ruta);

            txtPlaca.setText(placaLeida);
            lblMensaje.setText("Placa detectada: " + placaLeida);
            lblMensaje.setStyle("-fx-text-fill: blue;");
        }
    }







}