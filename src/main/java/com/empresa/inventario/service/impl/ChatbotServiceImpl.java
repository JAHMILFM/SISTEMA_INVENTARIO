package com.empresa.inventario.service.impl;

import com.empresa.inventario.dto.ChatbotRequestDTO;
import com.empresa.inventario.dto.ChatbotResponseDTO;
import com.empresa.inventario.entity.*;
import com.empresa.inventario.repository.*;
import com.empresa.inventario.service.ChatbotService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class ChatbotServiceImpl implements ChatbotService {

    private final ChatbotLogRepository chatbotLogRepository;
    private final ProductoRepository productoRepository;
    private final MovimientoRepository movimientoRepository;
    private final CategoriaRepository categoriaRepository;
    private final AlmacenRepository almacenRepository;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public ChatbotServiceImpl(ChatbotLogRepository chatbotLogRepository,
                              ProductoRepository productoRepository,
                              MovimientoRepository movimientoRepository,
                              CategoriaRepository categoriaRepository,
                              AlmacenRepository almacenRepository) {
        this.chatbotLogRepository = chatbotLogRepository;
        this.productoRepository = productoRepository;
        this.movimientoRepository = movimientoRepository;
        this.categoriaRepository = categoriaRepository;
        this.almacenRepository = almacenRepository;
    }

    @Override
    public ChatbotResponseDTO procesarPregunta(ChatbotRequestDTO request, String username) {
        String pregunta = request.getPregunta();
        String respuesta = interpretar(pregunta.toLowerCase(Locale.ROOT).trim());

        ChatbotLog log = new ChatbotLog();
        log.setPregunta(pregunta);
        log.setRespuesta(respuesta);
        log.setUsuario(username);
        log.setFecha(LocalDateTime.now());
        chatbotLogRepository.save(log);

        return new ChatbotResponseDTO(respuesta);
    }

    private String interpretar(String q) {
        // ── AYUDA / COMO USAR ────────────────────────────────────────────────
        if (contiene(q, "ayuda", "help", "que puedes", "qué puedes", "como usarte", "cómo usarte", "comandos", "opciones")) {
            return "🤖 **¿En qué puedo ayudarte?**\n\nPuedes preguntarme cosas como:\n" +
                    "• *¿Cuántos productos hay en inventario?*\n" +
                    "• *¿Qué productos tienen bajo stock?*\n" +
                    "• *¿Cuál es el stock de [nombre producto]?*\n" +
                    "• *¿Cuáles son los últimos movimientos?*\n" +
                    "• *¿Cuántas entradas hubo?*\n" +
                    "• *¿Cuál es el valor total del inventario?*\n" +
                    "• *Muéstrame los productos de categoría [nombre]*\n" +
                    "• *¿Cuántas categorías hay?*\n" +
                    "• *¿Qué almacenes existen?*";
        }

        // ── VALOR TOTAL DEL INVENTARIO ───────────────────────────────────────
        if (contiene(q, "valor", "valorización", "precio total", "costo total", "monto")) {
            BigDecimal valor = productoRepository.sumValorInventario();
            if (valor == null) valor = BigDecimal.ZERO;
            return String.format("💰 El **valor total del inventario** es: **$%.2f**", valor);
        }

        // ── TOTAL PRODUCTOS ──────────────────────────────────────────────────
        if (contiene(q, "cuantos productos", "cuántos productos", "total de productos", "total productos",
                "productos hay", "numero de productos", "número de productos")) {
            long total = productoRepository.count();
            return "📦 Hay **" + total + " productos** registrados en el inventario.";
        }

        // ── BAJO STOCK ───────────────────────────────────────────────────────
        if (contiene(q, "bajo stock", "stock bajo", "poco stock", "escasez", "agotando", "criticos", "críticos",
                "stock minimo", "stock mínimo", "urgente", "alerta")) {
            List<Producto> bajos = productoRepository.findProductosBajoStock();
            if (bajos.isEmpty()) {
                return "✅ ¡Excelente! No hay productos con **bajo stock** en este momento.";
            }
            StringBuilder sb = new StringBuilder("⚠️ **Productos con bajo stock** (" + bajos.size() + "):\n\n");
            for (Producto p : bajos) {
                sb.append(String.format("• **%s** (SKU: %s) → Stock: %d / Mínimo: %d\n",
                        p.getNombre(), p.getSku(), p.getStockActual(), p.getStockMinimo()));
            }
            return sb.toString().trim();
        }

        // ── STOCK DE PRODUCTO ESPECÍFICO ─────────────────────────────────────
        if (contiene(q, "stock de", "stock del", "cuanto tiene", "cuánto tiene", "existe", "disponible",
                "hay de", "unidades de", "cantidad de")) {
            // Intenta extraer el nombre del producto
            String termino = extraerTermino(q, "stock de", "stock del", "cuanto tiene", "cuánto tiene",
                    "hay de", "unidades de", "cantidad de", "existe", "disponible");
            if (!termino.isEmpty()) {
                List<Producto> encontrados = productoRepository.findByNombreContainingIgnoreCase(termino);
                if (encontrados.isEmpty()) {
                    // buscar por SKU
                    var porSku = productoRepository.findBySkuIgnoreCase(termino);
                    if (porSku.isPresent()) {
                        Producto p = porSku.get();
                        return formatearProducto(p);
                    }
                    return "🔍 No encontré ningún producto con el nombre **\"" + termino + "\"**. Verifica que el nombre sea correcto.";
                }
                if (encontrados.size() == 1) {
                    return formatearProducto(encontrados.get(0));
                }
                StringBuilder sb = new StringBuilder("🔍 Encontré **" + encontrados.size() + " productos** que coinciden con \"" + termino + "\":\n\n");
                for (Producto p : encontrados) {
                    sb.append(String.format("• **%s** (SKU: %s) → Stock: **%d** unidades\n",
                            p.getNombre(), p.getSku(), p.getStockActual()));
                }
                return sb.toString().trim();
            }
        }

        // ── CATEGORÍAS ───────────────────────────────────────────────────────
        if (contiene(q, "categoria", "categoría", "categorias", "categorías")) {
            // Buscar productos de una categoría específica
            String termino = extraerTermino(q, "categoria", "categoría", "categorias", "categorías",
                    "de la", "de categoria", "de categoría");
            if (!termino.isEmpty() && termino.length() > 2) {
                List<Producto> prods = productoRepository.findByCategoriaContainingIgnoreCase(termino);
                if (!prods.isEmpty()) {
                    StringBuilder sb = new StringBuilder("📂 **Productos en la categoría \"" + termino + "\"** (" + prods.size() + "):\n\n");
                    for (Producto p : prods) {
                        sb.append(String.format("• **%s** (SKU: %s) → Stock: %d\n", p.getNombre(), p.getSku(), p.getStockActual()));
                    }
                    return sb.toString().trim();
                }
            }
            // Listar todas las categorías
            List<Categoria> cats = categoriaRepository.findAll();
            if (cats.isEmpty()) return "📂 No hay categorías registradas.";
            StringBuilder sb = new StringBuilder("📂 **Categorías disponibles** (" + cats.size() + "):\n\n");
            for (Categoria c : cats) {
                sb.append("• **").append(c.getNombre()).append("**");
                if (c.getDescripcion() != null && !c.getDescripcion().isBlank()) {
                    sb.append(" — ").append(c.getDescripcion());
                }
                sb.append("\n");
            }
            return sb.toString().trim();
        }

        // ── ALMACENES ────────────────────────────────────────────────────────
        if (contiene(q, "almacen", "almacén", "almacenes", "bodega", "bodegas", "ubicacion", "ubicación")) {
            List<Almacen> almacenes = almacenRepository.findAll();
            if (almacenes.isEmpty()) return "🏭 No hay almacenes registrados.";
            StringBuilder sb = new StringBuilder("🏭 **Almacenes registrados** (" + almacenes.size() + "):\n\n");
            for (Almacen a : almacenes) {
                sb.append("• **").append(a.getNombre()).append("**");
                if (a.getUbicacion() != null && !a.getUbicacion().isBlank()) {
                    sb.append(" — ").append(a.getUbicacion());
                }
                sb.append("\n");
            }
            return sb.toString().trim();
        }

        // ── MOVIMIENTOS RECIENTES ────────────────────────────────────────────
        if (contiene(q, "movimiento", "movimientos", "reciente", "recientes", "ultimo", "último",
                "ultimos", "últimos", "historial", "registro", "actividad")) {

            // Movimientos de tipo ENTRADA
            if (contiene(q, "entrada", "entradas", "ingreso", "ingresos", "compra", "compras")) {
                return movimientosPorTipo(TipoMovimiento.ENTRADA);
            }
            // Movimientos de tipo SALIDA
            if (contiene(q, "salida", "salidas", "despacho", "despachos", "venta", "ventas")) {
                return movimientosPorTipo(TipoMovimiento.SALIDA);
            }
            // Movimientos de tipo AJUSTE
            if (contiene(q, "ajuste", "ajustes", "correccion", "corrección")) {
                return movimientosPorTipo(TipoMovimiento.AJUSTE);
            }

            // Movimientos de un producto específico
            String termino = extraerTermino(q, "movimiento", "movimientos", "de", "del producto");
            if (!termino.isEmpty() && termino.length() > 2) {
                List<Movimiento> movs = movimientoRepository.findRecentByProductoNombre(termino);
                if (!movs.isEmpty()) {
                    StringBuilder sb = new StringBuilder("📋 **Movimientos recientes de \"" + termino + "\"** (" + movs.size() + "):\n\n");
                    for (Movimiento m : movs) {
                        sb.append(String.format("• [%s] **%s** – %d unidades – %s\n",
                                m.getTipo(), m.getProducto().getNombre(), m.getCantidad(),
                                m.getFechaCreacion().format(FMT)));
                    }
                    return sb.toString().trim();
                }
            }

            // Últimos movimientos generales
            List<Movimiento> movs = movimientoRepository.findTop10ByOrderByFechaCreacionDesc();
            if (movs.isEmpty()) return "📋 No hay movimientos registrados aún.";
            StringBuilder sb = new StringBuilder("📋 **Últimos 10 movimientos**:\n\n");
            for (Movimiento m : movs) {
                String emoji = m.getTipo() == TipoMovimiento.ENTRADA ? "🟢" :
                        m.getTipo() == TipoMovimiento.SALIDA ? "🔴" : "🟡";
                sb.append(String.format("%s **%s** | %s | %d uds. | %s\n",
                        emoji, m.getProducto().getNombre(), m.getTipo(),
                        m.getCantidad(), m.getFechaCreacion().format(FMT)));
            }
            return sb.toString().trim();
        }

        // ── ENTRADAS (sin mencionar movimiento) ──────────────────────────────
        if (contiene(q, "entrada", "entradas", "cuantas entradas", "cuántas entradas")) {
            return movimientosPorTipo(TipoMovimiento.ENTRADA);
        }

        // ── SALIDAS (sin mencionar movimiento) ───────────────────────────────
        if (contiene(q, "salida", "salidas", "cuantas salidas", "cuántas salidas")) {
            return movimientosPorTipo(TipoMovimiento.SALIDA);
        }

        // ── RESUMEN GENERAL ──────────────────────────────────────────────────
        if (contiene(q, "resumen", "reporte", "informe", "estado", "dashboard", "general", "todo",
                "como esta", "cómo está", "situacion", "situación")) {
            return generarResumen();
        }

        // ── PRODUCTOS MÁS EN STOCK ───────────────────────────────────────────
        if (contiene(q, "mas stock", "más stock", "mayor stock", "productos con mas", "productos con más",
                "mas unidades", "más unidades")) {
            List<Producto> top = productoRepository.findTop5ByOrderByStockDesc();
            if (top.isEmpty()) return "📦 No hay productos registrados.";
            StringBuilder sb = new StringBuilder("🏆 **Top 5 productos con más stock**:\n\n");
            int i = 1;
            for (Producto p : top) {
                sb.append(String.format("%d. **%s** → %d unidades\n", i++, p.getNombre(), p.getStockActual()));
            }
            return sb.toString().trim();
        }

        // ── SALUDO ───────────────────────────────────────────────────────────
        if (contiene(q, "hola", "buenos dias", "buenos días", "buenas tardes", "buenas noches", "hey", "saludos")) {
            return "👋 ¡Hola! Soy el **Asistente de Inventario**. Puedo consultarte información en tiempo real sobre tus productos, stock, movimientos y más.\n\nEscribe **ayuda** para ver todo lo que puedo hacer.";
        }

        // ── GRACIAS ──────────────────────────────────────────────────────────
        if (contiene(q, "gracias", "thank", "perfecto", "excelente", "genial", "ok", "listo")) {
            return "😊 ¡De nada! ¿Hay algo más en lo que te pueda ayudar sobre el inventario?";
        }

        // ── FALLBACK ─────────────────────────────────────────────────────────
        return "🤔 No entendí tu pregunta. Puedo ayudarte con:\n" +
                "• Stock de productos\n" +
                "• Productos con bajo stock\n" +
                "• Movimientos recientes (entradas/salidas)\n" +
                "• Valor del inventario\n" +
                "• Categorías y almacenes\n\n" +
                "Escribe **ayuda** para ver más ejemplos.";
    }

    // ── HELPERS ──────────────────────────────────────────────────────────────

    private boolean contiene(String texto, String... palabras) {
        for (String p : palabras) {
            if (texto.contains(p)) return true;
        }
        return false;
    }

    private String extraerTermino(String q, String... prefijos) {
        for (String prefijo : prefijos) {
            int idx = q.indexOf(prefijo);
            if (idx != -1) {
                String resto = q.substring(idx + prefijo.length()).trim();
                // Limpiar signos y palabras vacías
                resto = resto.replaceAll("[?¿!¡.,;:]", "").trim();
                if (!resto.isBlank() && !resto.equals("el") && !resto.equals("la") && !resto.equals("los")) {
                    return resto;
                }
            }
        }
        return "";
    }

    private String formatearProducto(Producto p) {
        String estadoStock;
        String emoji;
        if (p.getStockActual() == 0) {
            estadoStock = "❌ SIN STOCK";
            emoji = "🚨";
        } else if (p.getStockActual() < p.getStockMinimo()) {
            estadoStock = "⚠️ BAJO STOCK";
            emoji = "⚠️";
        } else {
            estadoStock = "✅ OK";
            emoji = "📦";
        }
        return String.format("%s **%s** (SKU: %s)\n\n" +
                        "• Stock actual: **%d unidades** [%s]\n" +
                        "• Stock mínimo: %d\n" +
                        "• Categoría: %s\n" +
                        "• Precio venta: $%.2f\n" +
                        "• Precio compra: $%.2f",
                emoji, p.getNombre(), p.getSku(),
                p.getStockActual(), estadoStock,
                p.getStockMinimo(),
                p.getCategoria().getNombre(),
                p.getPrecioVenta(),
                p.getPrecioCompra());
    }

    private String movimientosPorTipo(TipoMovimiento tipo) {
        List<Movimiento> movs = movimientoRepository.findTop10ByTipoOrderByFechaCreacionDesc(tipo);
        Long total = movimientoRepository.countByTipo(tipo);
        Long suma = movimientoRepository.sumCantidadByTipo(tipo);
        if (suma == null) suma = 0L;

        String emoji = tipo == TipoMovimiento.ENTRADA ? "🟢" : tipo == TipoMovimiento.SALIDA ? "🔴" : "🟡";
        String nombre = tipo == TipoMovimiento.ENTRADA ? "Entradas" : tipo == TipoMovimiento.SALIDA ? "Salidas" : "Ajustes";

        if (movs.isEmpty()) {
            return emoji + " No hay **" + nombre.toLowerCase() + "** registradas.";
        }

        StringBuilder sb = new StringBuilder(emoji + " **" + nombre + "** — Total registros: " + total +
                " | Total unidades: " + suma + "\n\n**Últimas 10:**\n");
        for (Movimiento m : movs) {
            sb.append(String.format("• **%s** – %d uds. – %s\n",
                    m.getProducto().getNombre(), m.getCantidad(),
                    m.getFechaCreacion().format(FMT)));
        }
        return sb.toString().trim();
    }

    private String generarResumen() {
        long totalProductos = productoRepository.count();
        List<Producto> productos = productoRepository.findAll();
        long totalStock = productos.stream().mapToLong(Producto::getStockActual).sum();
        long bajoStock = productos.stream().filter(p -> p.getStockActual() < p.getStockMinimo()).count();
        BigDecimal valor = productoRepository.sumValorInventario();
        if (valor == null) valor = BigDecimal.ZERO;
        Long entradas = movimientoRepository.countByTipo(TipoMovimiento.ENTRADA);
        Long salidas = movimientoRepository.countByTipo(TipoMovimiento.SALIDA);
        long totalCats = categoriaRepository.count();
        long totalAlm = almacenRepository.count();

        return String.format(
                "📊 **Resumen del Inventario**\n\n" +
                        "📦 **Productos:** %d registrados | %d unidades en total\n" +
                        "⚠️ **Bajo stock:** %d productos\n" +
                        "💰 **Valor inventario:** $%.2f\n" +
                        "📂 **Categorías:** %d | 🏭 **Almacenes:** %d\n\n" +
                        "📋 **Movimientos:**\n" +
                        "🟢 Entradas: %d | 🔴 Salidas: %d",
                totalProductos, totalStock,
                bajoStock,
                valor,
                totalCats, totalAlm,
                entradas != null ? entradas : 0,
                salidas != null ? salidas : 0
        );
    }
}
