package com.uniajc.dao;

import com.uniajc.config.ConexionPostgresDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AdministracionDAO {
    public enum Registro {
        CLIENTE("cliente", "cliente", "id_cliente"),
        PROVEEDOR("proveedor", "proveedor", "id_proveedor"),
        PRODUCTO("producto", "producto", "id_producto"),
        USUARIO("usuario", "usuario", "id_usuario"),
        ROL("rol", "rol", "id_rol"),
        ENTREGA("entrega", "entrega", "id_entrega"),
        MOVIMIENTO("movimiento", "movimiento_inventario", "id_movimiento"),
        VENTA("venta", "venta", "id_venta"),
        PAGO("pago", "pago", "id_pago");

        public final String nombre;
        private final String tabla;
        private final String clave;

        Registro(String nombre, String tabla, String clave) {
            this.nombre = nombre;
            this.tabla = tabla;
            this.clave = clave;
        }
    }

    public boolean eliminar(int administrador, Registro registro, int id) throws SQLException {
        return ejecutarComoAdministrador(administrador, conn -> {
            if (registro == Registro.USUARIO && id == administrador) {
                throw new IllegalArgumentException("No puedes eliminar la cuenta con la que iniciaste sesión.");
            }
            if (registro == Registro.ROL && esRolDelSistema(id)) {
                throw new IllegalArgumentException("Este rol forma parte de los permisos del sistema.");
            }
            return switch (registro) {
                case VENTA -> eliminarVenta(conn, id);
                case MOVIMIENTO -> eliminarMovimiento(conn, id);
                case PAGO -> eliminarPago(conn, id);
                default -> borrar(conn, registro, id);
            };
        });
    }

    public boolean guardarRol(int administrador, int id, String nombre, String descripcion) throws SQLException {
        return ejecutarComoAdministrador(administrador, conn -> {
            if (id == 0) {
                return ejecutar(conn, "INSERT INTO public.rol (nombre_rol, descripcion) VALUES (?, ?)",
                        nombre, descripcion) == 1;
            }
            if (esRolDelSistema(id)) {
                return ejecutar(conn, "UPDATE public.rol SET descripcion = ? WHERE id_rol = ?",
                        descripcion, id) == 1;
            }
            return ejecutar(conn, "UPDATE public.rol SET nombre_rol = ?, descripcion = ? WHERE id_rol = ?",
                    nombre, descripcion, id) == 1;
        });
    }

    public static boolean esRolDelSistema(int id) {
        // Los permisos y los procedimientos almacenados dependen de estos perfiles.
        return id == 1 || id == 2 || id == 4;
    }

    public boolean actualizarCliente(int administrador, int id, String documento, String nombre,
                                     String apellido, String telefono, String correo, String direccion) throws SQLException {
        return ejecutarComoAdministrador(administrador, conn -> ejecutar(conn, """
                UPDATE public.cliente SET documento = ?, nombre = ?, apellido = ?,
                    telefono = ?, correo = ?, direccion = ?
                WHERE id_cliente = ?
                """, documento, nombre, apellido, telefono, correo, direccion, id) == 1);
    }

    private boolean eliminarVenta(Connection conn, int id) throws SQLException {
        if (!bloquearVenta(conn, id)) return false;
        // Los pagos y las entregas tienen su propia acción. Las claves foráneas protegen
        // la venta si todavía existen y la transacción revierte cualquier ajuste de stock.
        try (var ps = preparar(conn, """
                WITH eliminados AS (
                    DELETE FROM public.movimiento_inventario m
                    USING public.detalle_venta d
                    WHERE m.id_detalle_venta = d.id_detalle_venta AND d.id_venta = ?
                    RETURNING m.id_producto, m.stock_anterior, m.stock_nuevo, m.cantidad,
                        m.id_est_movimiento, m.id_tipo_movimiento
                )
                SELECT id_producto,
                    coalesce(sum(stock_anterior - stock_nuevo) FILTER (WHERE id_est_movimiento = 2), 0),
                    coalesce(sum(cantidad) FILTER (WHERE id_est_movimiento = 1 AND id_tipo_movimiento = 4), 0),
                    count(*) FILTER (WHERE id_est_movimiento = 2 AND stock_anterior IS NULL)
                FROM eliminados GROUP BY id_producto ORDER BY id_producto
                """, id); var rows = ps.executeQuery()) {
            while (rows.next()) {
                if (rows.getLong(4) > 0) {
                    throw new IllegalStateException("La venta tiene movimientos autorizados sin saldos de stock para revertirlos.");
                }
                ajustarStock(conn, rows.getInt(1), rows.getLong(2), rows.getLong(3));
            }
        }
        ejecutar(conn, "DELETE FROM public.detalle_venta WHERE id_venta = ?", id);
        return borrar(conn, Registro.VENTA, id);
    }

    private boolean eliminarMovimiento(Connection conn, int id) throws SQLException {
        try (var ps = preparar(conn, """
                SELECT id_producto, id_detalle_venta, id_est_movimiento, stock_anterior, stock_nuevo
                FROM public.movimiento_inventario WHERE id_movimiento = ? FOR UPDATE
                """, id); var rows = ps.executeQuery()) {
            if (!rows.next()) return false;
            if (rows.getObject("id_detalle_venta") != null) {
                throw new IllegalStateException("Este movimiento pertenece a una venta. Elimina la venta desde Ventas y Pagos.");
            }
            if (rows.getInt("id_est_movimiento") == 2) {
                if (rows.getObject("stock_anterior") == null || rows.getObject("stock_nuevo") == null) {
                    throw new IllegalStateException("El movimiento no tiene saldos de stock para revertirlo.");
                }
                ajustarStock(conn, rows.getInt("id_producto"),
                        rows.getLong("stock_anterior") - rows.getLong("stock_nuevo"), 0);
            }
        }
        return borrar(conn, Registro.MOVIMIENTO, id);
    }

    private void ajustarStock(Connection conn, int producto, long cambio, long liberarReserva) throws SQLException {
        if (cambio == 0 && liberarReserva == 0) return;
        // El catálogo real de Neon usa Activo (1), Inactivo (2) y Agotado (3).
        int actualizados = ejecutar(conn, """
                UPDATE public.producto
                SET stock_actual = stock_actual + ?, stock_reservado = stock_reservado - ?,
                    id_est_producto = CASE
                        WHEN id_est_producto = 2 THEN 2
                        WHEN stock_actual + ? = 0 THEN 3 ELSE 1 END
                WHERE id_producto = ? AND stock_reservado >= ?
                    AND stock_actual + ? BETWEEN stock_reservado - ? AND 2147483647
                """, cambio, liberarReserva, cambio, producto, liberarReserva, cambio, liberarReserva);
        if (actualizados == 0) {
            throw new IllegalStateException("La operación dejaría un saldo de inventario inválido. Revisa el stock y las reservas del producto #" + producto + ".");
        }
    }

    private boolean eliminarPago(Connection conn, int id) throws SQLException {
        int idVenta;
        try (var ps = preparar(conn, "SELECT id_venta FROM public.pago WHERE id_pago = ?", id);
             var rows = ps.executeQuery()) {
            if (!rows.next()) return false;
            idVenta = rows.getInt(1);
        }
        if (!bloquearVenta(conn, idVenta)) return false;
        try (var ps = preparar(conn, """
                WITH eliminado AS (
                    DELETE FROM public.pago WHERE id_pago = ? AND id_venta = ?
                    RETURNING monto_pago, id_venta
                )
                UPDATE public.venta v
                SET saldo_pendiente = v.saldo_pendiente + e.monto_pago,
                    id_est_venta = CASE WHEN v.id_est_venta = 3 THEN 2 ELSE v.id_est_venta END
                FROM eliminado e WHERE v.id_venta = e.id_venta
                """, id, idVenta)) {
            return ps.executeUpdate() == 1;
        }
    }

    private boolean bloquearVenta(Connection conn, int id) throws SQLException {
        try (var ps = preparar(conn, "SELECT id_venta FROM public.venta WHERE id_venta = ? FOR UPDATE", id);
             var rows = ps.executeQuery()) {
            return rows.next();
        }
    }

    private boolean borrar(Connection conn, Registro registro, int id) throws SQLException {
        return ejecutar(conn, "DELETE FROM public." + registro.tabla + " WHERE " + registro.clave + " = ?", id) == 1;
    }

    private boolean ejecutarComoAdministrador(int administrador, Operacion operacion) throws SQLException {
        try (Connection conn = ConexionPostgresDatabase.getInstancia().abrirConexion()) {
            conn.setAutoCommit(false);
            try {
                try (var ps = preparar(conn, """
                        SELECT 1 FROM public.usuario u JOIN public.rol r ON r.id_rol = u.id_rol
                        WHERE u.id_usuario = ? AND u.id_est_usuario = 1
                            AND upper(r.nombre_rol) LIKE '%ADMINISTRADOR%'
                        FOR SHARE OF u, r
                        """, administrador); var rows = ps.executeQuery()) {
                    if (!rows.next()) throw new SecurityException("Esta acción requiere una cuenta de administrador activa.");
                }
                boolean resultado = operacion.ejecutar(conn);
                conn.commit();
                return resultado;
            } catch (SQLException | RuntimeException ex) {
                try {
                    conn.rollback();
                } catch (SQLException errorRollback) {
                    ex.addSuppressed(errorRollback);
                }
                throw ex;
            }
        }
    }

    private int ejecutar(Connection conn, String sql, Object... parametros) throws SQLException {
        try (var ps = preparar(conn, sql, parametros)) {
            return ps.executeUpdate();
        }
    }

    private PreparedStatement preparar(Connection conn, String sql, Object... parametros) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        try {
            for (int i = 0; i < parametros.length; i++) ps.setObject(i + 1, parametros[i]);
            return ps;
        } catch (SQLException ex) {
            ps.close();
            throw ex;
        }
    }

    @FunctionalInterface
    private interface Operacion {
        boolean ejecutar(Connection conn) throws SQLException;
    }
}
