package asistente.aplicacion.puerto.salida;

import asistente.dominio.modelo.OpcionRespuesta;
import asistente.dominio.modelo.PreguntaGuia;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Puerto de salida hacia la base de datos. Acceso al árbol de decisión de preguntas guiadas.
 * <p>
 * Lo implementa el adaptador {@code PreguntaGuiaDAO}.
 */
public interface PreguntaGuiaRepositorio {

    PreguntaGuia buscarInicial(Connection cn) throws SQLException;

    PreguntaGuia buscarPorId(Connection cn, int id) throws SQLException;

    List<PreguntaGuia> listarTodas(Connection cn) throws SQLException;

    OpcionRespuesta buscarOpcion(Connection cn, int idOpcion) throws SQLException;

    int insertarPregunta(Connection cn, String texto, boolean inicial) throws SQLException;

    void actualizarPregunta(Connection cn, int id, String texto) throws SQLException;

    void eliminarPregunta(Connection cn, int id) throws SQLException;

    void insertarOpcion(Connection cn, OpcionRespuesta o) throws SQLException;

    void eliminarOpcion(Connection cn, int idOpcion) throws SQLException;
}
