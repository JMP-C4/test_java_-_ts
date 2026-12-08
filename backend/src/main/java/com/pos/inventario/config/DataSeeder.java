package com.pos.inventario.config;

import com.pos.inventario.entity.Categoria;
import com.pos.inventario.entity.MovimientoInventario;
import com.pos.inventario.entity.Producto;
import com.pos.inventario.entity.Usuario;
import com.pos.inventario.entity.enums.Rol;
import com.pos.inventario.entity.enums.TipoMovimiento;
import com.pos.inventario.repository.CategoriaRepository;
import com.pos.inventario.repository.MovimientoInventarioRepository;
import com.pos.inventario.repository.ProductoRepository;
import com.pos.inventario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

	private final UsuarioRepository usuarioRepository;
	private final CategoriaRepository categoriaRepository;
	private final ProductoRepository productoRepository;
	private final MovimientoInventarioRepository movimientoRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	@Transactional
	public void run(String... args) {
		if (usuarioRepository.count() > 0) {
			return;
		}

		Usuario admin = usuarioRepository.save(new Usuario("admin",
				passwordEncoder.encode("admin123"), "Administrador", Rol.ADMIN));
		usuarioRepository.save(new Usuario("cajero",
				passwordEncoder.encode("cajero123"), "Cajero de mostrador", Rol.CAJERO));

		Categoria bebidas = categoriaRepository.save(new Categoria("Bebidas",
				"Aguas, gaseosas y jugos"));
		Categoria snacks = categoriaRepository.save(new Categoria("Snacks",
				"Mecato y pasabocas"));
		Categoria abarrotes = categoriaRepository.save(new Categoria("Abarrotes",
				"Granos, aceites y despensa"));
		Categoria limpieza = categoriaRepository.save(new Categoria("Limpieza",
				"Aseo personal y del hogar"));

		producto("7702001000011", "Agua Cristal 600 ml", "Botella sin gas", "1200", "2000",
				48, 12, bebidas, admin);
		producto("7702001000028", "Gaseosa Coca-Cola 400 ml", "Botella personal", "1800", "3000",
				36, 12, bebidas, admin);
		producto("7702001000035", "Jugo Hit Mora 500 ml", "Néctar de mora", "2200", "3500",
				24, 8, bebidas, admin);
		producto("7702001000042", "Gatorade Mandarina 500 ml", "Bebida isotónica", "2800", "4500",
				18, 6, bebidas, admin);

		producto("7702002000010", "Papas Margarita Pollo 45 g", "Snack de papa", "1600", "2500",
				40, 10, snacks, admin);
		producto("7702002000027", "Chocorramo 65 g", "Ponqué con chocolate", "1200", "2000",
				30, 10, snacks, admin);
		producto("7702002000034", "Maní La Especial 55 g", "Maní salado", "1000", "1800",
				25, 8, snacks, admin);
		producto("7702002000041", "Galletas Festival 12 u", "Galleta dulce", "2000", "3200",
				20, 6, snacks, admin);

		producto("7702003000019", "Arroz Diana 1 kg", "Arroz blanco", "3200", "4500",
				30, 10, abarrotes, admin);
		producto("7702003000026", "Aceite Premier 1 L", "Aceite vegetal", "7200", "9500",
				18, 6, abarrotes, admin);
		producto("7702003000033", "Panela San Carlos 500 g", "Panela pulverizada", "1600", "2500",
				22, 8, abarrotes, admin);
		producto("7702003000040", "Café Sello Rojo 500 g", "Café molido", "9800", "13500",
				12, 4, abarrotes, admin);

		producto("7702004000018", "Jabón Rey 300 g", "Jabón de lavar", "1900", "3000",
				16, 5, limpieza, admin);
		producto("7702004000025", "Detergente Ariel 800 g", "Detergente en polvo", "6200", "8500",
				3, 4, limpieza, admin);
		producto("7702004000032", "Limpiavidrios Windex 500 ml", "Limpiador de vidrios", "4500", "6800",
				8, 3, limpieza, admin);
	}

	private void producto(String codigo, String nombre, String descripcion, String compra,
			String venta, int stock, int stockMinimo, Categoria categoria, Usuario admin) {
		Producto producto = new Producto();
		producto.setCodigoBarras(codigo);
		producto.setNombre(nombre);
		producto.setDescripcion(descripcion);
		producto.setPrecioCompra(new BigDecimal(compra));
		producto.setPrecioVenta(new BigDecimal(venta));
		producto.setStock(stock);
		producto.setStockMinimo(stockMinimo);
		producto.setCategoria(categoria);
		productoRepository.save(producto);

		movimientoRepository.save(new MovimientoInventario(producto, TipoMovimiento.ENTRADA,
				stock, 0, stock, "Stock inicial", admin));
	}
}
