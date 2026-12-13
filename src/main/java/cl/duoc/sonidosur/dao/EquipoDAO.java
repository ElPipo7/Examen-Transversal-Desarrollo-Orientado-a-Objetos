package cl.duoc.sonidosur.dao;

import cl.duoc.sonidosur.conexion.ConexionDB;
import cl.duoc.sonidosur.model.Cliente;
import cl.duoc.sonidosur.model.EquipoAudiovisual;
import cl.duoc.sonidosur.model.IluminacionEscenica;
import cl.duoc.sonidosur.model.PantallaProyeccion;
import cl.duoc.sonidosur.model.SistemaSonido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class EquipoDAO {

    private int obtenerIdTipo(EquipoAudiovisual equipo) {
        if (equipo instanceof SistemaSonido) return 1;
        if (equipo instanceof IluminacionEscenica) return 2;
        if (equipo instanceof PantallaProyeccion) return 3;
        throw new IllegalArgumentException("Tipo de equipo no soportado.");
    }

    public void insertar(EquipoAudiovisual equipo) throws SQLException {
        String sql = "INSERT INTO EQUIPO_AUDIOVISUAL (" +
                "codigo_inventario, id_tipo, marca, modelo, dias_arriendo, estado, rut_cliente, " +
                "potencia_watts, tipo_sistema, tipo_tecnologia, consumo_electrico_watts, tamano_pulgadas, resolucion" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, equipo.getCodigoInventario());
            ps.setInt(2, obtenerIdTipo(equipo));
            ps.setString(3, equipo.getMarca());
            ps.setString(4, equipo.getModelo());
            ps.setInt(5, equipo.getDiasArriendo());
            ps.setString(6, equipo.getEstado());
            ps.setString(7, equipo.getCliente().getRut());

            cargarParametrosEspecificos(ps, equipo, 8);
            ps.executeUpdate();
        }
    }

    public void actualizar(EquipoAudiovisual equipo) throws SQLException {
        String sql = "UPDATE EQUIPO_AUDIOVISUAL SET " +
                "id_tipo = ?, marca = ?, modelo = ?, dias_arriendo = ?, estado = ?, rut_cliente = ?, " +
                "potencia_watts = ?, tipo_sistema = ?, tipo_tecnologia = ?, consumo_electrico_watts = ?, tamano_pulgadas = ?, resolucion = ? " +
                "WHERE codigo_inventario = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, obtenerIdTipo(equipo));
            ps.setString(2, equipo.getMarca());
            ps.setString(3, equipo.getModelo());
            ps.setInt(4, equipo.getDiasArriendo());
            ps.setString(5, equipo.getEstado());
            ps.setString(6, equipo.getCliente().getRut());

            cargarParametrosEspecificos(ps, equipo, 7);
            ps.setString(14, equipo.getCodigoInventario());
            ps.executeUpdate();
        }
    }

    private void cargarParametrosEspecificos(PreparedStatement ps, EquipoAudiovisual equipo, int indiceInicio) throws SQLException {
        ps.setNull(indiceInicio, Types.INTEGER);
        ps.setNull(indiceInicio + 1, Types.VARCHAR);
        ps.setNull(indiceInicio + 2, Types.VARCHAR);
        ps.setNull(indiceInicio + 3, Types.INTEGER);
        ps.setNull(indiceInicio + 4, Types.INTEGER);
        ps.setNull(indiceInicio + 5, Types.VARCHAR);

        if (equipo instanceof SistemaSonido) {
            SistemaSonido s = (SistemaSonido) equipo;
            ps.setInt(indiceInicio, s.getPotenciaWatts());
            ps.setString(indiceInicio + 1, s.getTipoSistema());
        } else if (equipo instanceof IluminacionEscenica) {
            IluminacionEscenica i = (IluminacionEscenica) equipo;
            ps.setString(indiceInicio + 2, i.getTipoTecnologia());
            ps.setInt(indiceInicio + 3, i.getConsumoElectricoWatts());
        } else if (equipo instanceof PantallaProyeccion) {
            PantallaProyeccion p = (PantallaProyeccion) equipo;
            ps.setInt(indiceInicio + 4, p.getTamanoPulgadas());
            ps.setString(indiceInicio + 5, p.getResolucion());
        }
    }

    public List<EquipoAudiovisual> listarTodos() throws SQLException {
        List<EquipoAudiovisual> lista = new ArrayList<>();
        String sql = "SELECT e.*, t.descripcion AS tipo_desc, c.nombre, c.telefono, c.correo " +
                "FROM EQUIPO_AUDIOVISUAL e " +
                "JOIN TIPO_EQUIPO t ON e.id_tipo = t.id_tipo " +
                "JOIN CLIENTE c ON e.rut_cliente = c.rut " +
                "ORDER BY e.codigo_inventario";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut_cliente"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                );

                String codigo = rs.getString("codigo_inventario");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                int dias = rs.getInt("dias_arriendo");
                String estado = rs.getString("estado");
                String tipoDesc = rs.getString("tipo_desc");

                EquipoAudiovisual equipo;
                if (SistemaSonido.TIPO.equals(tipoDesc)) {
                    equipo = new SistemaSonido(codigo, marca, modelo, dias, cliente,
                            rs.getInt("potencia_watts"),
                            rs.getString("tipo_sistema")
                    );
                } else if (IluminacionEscenica.TIPO.equals(tipoDesc)) {
                    equipo = new IluminacionEscenica(codigo, marca, modelo, dias, cliente,
                            rs.getString("tipo_tecnologia"),
                            rs.getInt("consumo_electrico_watts")
                    );
                } else if (PantallaProyeccion.TIPO.equals(tipoDesc)) {
                    equipo = new PantallaProyeccion(codigo, marca, modelo, dias, cliente,
                            rs.getInt("tamano_pulgadas"),
                            rs.getString("resolucion")
                    );
                } else {
                    continue;
                }
                equipo.setEstado(estado);
                lista.add(equipo);
            }
        }
        return lista;
    }

    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT 1 FROM EQUIPO_AUDIOVISUAL WHERE codigo_inventario = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void eliminar(String codigoInventario) throws SQLException {
        String sql = "DELETE FROM EQUIPO_AUDIOVISUAL WHERE codigo_inventario = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoInventario);
            ps.executeUpdate();
        }
    }
}
