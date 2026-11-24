package com.stockly.stocklybackend.catalogo.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductoImagenStorageTest {
    @TempDir
    Path directorio;

    @Test
    void guardaCargaYEliminaUnaImagenValida() throws IOException {
        ProductoImagenStorage storage = new ProductoImagenStorage(directorio);
        MockMultipartFile archivo = new MockMultipartFile(
                "archivo", "producto.png", "image/png", pngDeUnPixel());

        String referencia = storage.guardar(archivo);

        assertTrue(Files.isRegularFile(directorio.resolve(referencia)));
        assertEquals("image/png", storage.cargar(referencia).contentType());
        storage.eliminar(referencia);
        assertFalse(Files.exists(directorio.resolve(referencia)));
    }

    @Test
    void rechazaContenidoQueNoEsImagenNiArchivoDemasiadoGrande() throws IOException {
        ProductoImagenStorage storage = new ProductoImagenStorage(directorio);
        MockMultipartFile noEsImagen = new MockMultipartFile(
                "archivo", "producto.png", "image/png", "texto".getBytes());
        MockMultipartFile demasiadoGrande = new MockMultipartFile(
                "archivo", "producto.png", "image/png", new byte[5 * 1024 * 1024 + 1]);

        assertThrows(ResponseStatusException.class, () -> storage.guardar(noEsImagen));
        assertThrows(ResponseStatusException.class, () -> storage.guardar(demasiadoGrande));
        try (Stream<Path> archivos = Files.list(directorio)) {
            assertEquals(0, archivos.count());
        }
    }

    private byte[] pngDeUnPixel() throws IOException {
        BufferedImage imagen = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        ImageIO.write(imagen, "png", salida);
        return salida.toByteArray();
    }
}
