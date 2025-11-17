package servicio;

import dao.RegistroDAO;
import modelo.Configuracion;
import modelo.Registro;
import modelo.enums.TipoVehiculo;

import java.util.List;
import java.util.Optional;


public class RegistroService {
    private final RegistroDAO registroDAO;
    private final Configuracion configuracion;

    public RegistroService(Configuracion configuracion) {
        this.registroDAO = new RegistroDAO();
        this.configuracion = configuracion;
    }

    public RegistroService() {
        this.registroDAO = new RegistroDAO();
        this.configuracion = new Configuracion();
        configuracion.setCapacidadMotos(25);
        configuracion.setCapacidadCarros(25);
    }

    public Registro registrarEntrada(String placa, TipoVehiculo tipoVehiculo, String marca,
                                     String nombrePropietario, Long usuarioId) {

        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa no puede estar vacía");
        }
        if (tipoVehiculo == null) {
            throw new IllegalArgumentException("Debe seleccionar un tipo de vehículo");
        }
        if (nombrePropietario == null || nombrePropietario.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del propietario no puede estar vacío");
        }

        String placaLimpia = placa.trim().toUpperCase();
        if (!placaLimpia.matches("^[A-Z0-9]{5,7}$")) {
            throw new IllegalArgumentException("Formato de placa inválido. Debe tener 5-7 caracteres alfanuméricos");
        }

        // Verificar que la placa no esté ya dentro
        if (registroDAO.estaPlacaDentro(placaLimpia)) {
            throw new IllegalArgumentException("La placa " + placaLimpia + " ya está registrada como DENTRO");
        }

        // Validar capacidad por tipo de vehículo
        long ocupadosMotos = registroDAO.contarPorTipo(TipoVehiculo.MOTO);
        long ocupadosCarros = registroDAO.contarPorTipo(TipoVehiculo.CARRO);

        if (tipoVehiculo == TipoVehiculo.MOTO && ocupadosMotos >= configuracion.getCapacidadMotos()) {
            throw new IllegalArgumentException("Zona de motos llena. Capacidad máxima: " + configuracion.getCapacidadMotos());
        }
        if (tipoVehiculo == TipoVehiculo.CARRO && ocupadosCarros >= configuracion.getCapacidadCarros()) {
            throw new IllegalArgumentException("Zona de carros llena. Capacidad máxima: " + configuracion.getCapacidadCarros());
        }

        // Crear y guardar registro
        Registro registro = new Registro(placaLimpia, tipoVehiculo, marca, nombrePropietario, usuarioId);
        registro.setId(registroDAO.obtenerNuevoId());
        registroDAO.crear(registro);

        return registro;
    }

    public Registro registrarSalida(String placa, Long usuarioSalidaId) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa no puede estar vacía");
        }

        String placaLimpia = placa.trim().toUpperCase();
        Optional<Registro> registroOpt = registroDAO.buscarRegistroActivoPorPlaca(placaLimpia);

        if (!registroOpt.isPresent()) {
            throw new IllegalArgumentException("La placa " + placaLimpia + " no está registrada como DENTRO");
        }

        Registro registro = registroOpt.get();
        registro.registrarSalida(usuarioSalidaId);
        registroDAO.actualizar(registro);

        return registro;
    }

    // ----------- Métodos auxiliares -----------

    public List<Registro> obtenerVehiculosDentro() {
        return registroDAO.obtenerVehiculosDentro();
    }

    public List<Registro> obtenerHistorico() {
        return registroDAO.obtenerHistorico();
    }

    public List<Registro> obtenerRegistrosDelDia() {
        return registroDAO.obtenerRegistrosDelDia();
    }

    public boolean anularRegistro(Long registroId, String observacion) {
        Optional<Registro> registroOpt = registroDAO.leer(registroId);
        if (registroOpt.isPresent()) {
            Registro registro = registroOpt.get();
            registro.setEstado("ANULADO");
            registro.setObservaciones(observacion);
            registroDAO.actualizar(registro);
            return true;
        }
        return false;
    }

    // ----------- Estadísticas y cupos -----------

    public long contarEspaciosOcupados() {
        return registroDAO.contarEspaciosOcupados();
    }

    public long contarOcupadosPorTipo(TipoVehiculo tipo) {
        return registroDAO.contarPorTipo(tipo);
    }

    public double calcularPorcentajeOcupacionMotos() {
        return (contarOcupadosPorTipo(TipoVehiculo.MOTO) * 100.0) / configuracion.getCapacidadMotos();
    }

    public double calcularPorcentajeOcupacionCarros() {
        return (contarOcupadosPorTipo(TipoVehiculo.CARRO) * 100.0) / configuracion.getCapacidadCarros();
    }

    public double calcularIngresosTotales() {
        return registroDAO.calcularIngresosTotales();
    }

    public double calcularIngresosDelDia() {
        return registroDAO.calcularIngresosDelDia();
    }

    public double calcularPromedioPermnanencia() {
        return registroDAO.calcularPromedioPermnanencia();
    }

    public int contarTotalVehiculos() {
        return registroDAO.leerTodos().size();
    }
    public double calcularPorcentajeOcupacion() {
        int capacidadTotal = getCapacidadMaxima();
        if (capacidadTotal == 0) return 0.0;
        return (contarEspaciosOcupados() * 100.0) / capacidadTotal;
    }

    // ----------- Métodos de Configuración -----------

    public void actualizarCapacidadMotos(int nuevaCapacidad) {
        configuracion.setCapacidadMotos(nuevaCapacidad);
    }

    public void actualizarCapacidadCarros(int nuevaCapacidad) {
        configuracion.setCapacidadCarros(nuevaCapacidad);
    }

    public Configuracion getConfiguracion() {
        return configuracion;
    }
    public int getCapacidadMaxima() {
        return configuracion.getCapacidadCarros() + configuracion.getCapacidadMotos();
    }

}
