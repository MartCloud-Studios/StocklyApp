package com.stockly.stocklybackend.catalogo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class ProductoImagenStorage {
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final long MAX_PIXELS = 30_000_000L;
    private static final Map<String, String> CONTENT_TYPES = Map.of(
            "jpeg", "image/jpeg",
            "png", "image/png",
            "gif", "image/gif",
            "bmp", "image/bmp"
    );

    private final Path directorio;

    public ProductoImagenStorage(
            @Value("${app.upload.product-images-dir:uploads/productos}") Path directorio) {
        this.directorio = directorio.toAbsolutePath().normalize();
    }

    public String guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty() || archivo.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La imagen debe tener contenido y pesar como máximo 5 MB");
        }

        Path destino = null;
        try {
            byte[] contenido = archivo.getBytes();
            if (contenido.length == 0 || contenido.length > MAX_BYTES) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La imagen debe tener contenido y pesar como máximo 5 MB");
            }
            String formato = validarImagen(contenido, archivo.getContentType());
            String extension = formato.equals("jpeg") ? "jpg" : formato;
            String referencia = UUID.randomUUID() + "." + extension;
            Files.createDirectories(directorio);
            destino = resolver(referencia);
            Files.write(destino, contenido, StandardOpenOption.CREATE_NEW);
            return referencia;
        } catch (ResponseStatusException error) {
            throw error;
        } catch (IOException error) {
            if (destino != null) {
                try {
                    Files.deleteIfExists(destino);
                } catch (IOException cleanupError) {
                    error.addSuppressed(cleanupError);
                }
            }
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No se pudo leer o almacenar la imagen", error);
        }
    }

    public StoredImage cargar(String referencia) {
        Path ruta = resolver(referencia);
        if (!Files.isRegularFile(ruta)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada");
        }
        String extension = extension(referencia);
        String contentType = CONTENT_TYPES.get(extension.equals("jpg") ? "jpeg" : extension);
        if (contentType == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada");
        }
        return new StoredImage(ruta, contentType);
    }

    public void eliminar(String referencia) {
        try {
            Files.deleteIfExists(resolver(referencia));
        } catch (IOException error) {
            throw new IllegalStateException("No se pudo eliminar la imagen almacenada", error);
        }
    }

    private String validarImagen(byte[] contenido, String contentType) throws IOException {
        try (ImageInputStream entrada = ImageIO.createImageInputStream(
                new ByteArrayInputStream(contenido))) {
            if (entrada == null) {
                throw imagenInvalida();
            }
            Iterator<ImageReader> lectores = ImageIO.getImageReaders(entrada);
            if (!lectores.hasNext()) {
                throw imagenInvalida();
            }
            ImageReader lector = lectores.next();
            try {
                lector.setInput(entrada, true, true);
                String formato = lector.getFormatName().toLowerCase(Locale.ROOT);
                if (!CONTENT_TYPES.containsKey(formato)) {
                    throw imagenInvalida();
                }
                long ancho = lector.getWidth(0);
                long alto = lector.getHeight(0);
                if (ancho <= 0 || alto <= 0 || ancho * alto > MAX_PIXELS) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "La resolución de la imagen es demasiado grande");
                }
                if (contentType != null && contentType.startsWith("image/")
                        && !CONTENT_TYPES.get(formato).equalsIgnoreCase(contentType)) {
                    throw imagenInvalida();
                }
                if (contentType != null && !contentType.startsWith("image/")
                        && !contentType.equalsIgnoreCase("application/octet-stream")) {
                    throw imagenInvalida();
                }
                return formato;
            } finally {
                lector.dispose();
            }
        }
    }

    private Path resolver(String referencia) {
        if (referencia == null || !referencia.matches(
                "[a-f0-9-]{36}\\.(jpg|png|gif|bmp)")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada");
        }
        Path ruta = directorio.resolve(referencia).normalize();
        if (!ruta.getParent().equals(directorio)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada");
        }
        return ruta;
    }

    private String extension(String referencia) {
        return referencia.substring(referencia.lastIndexOf('.') + 1);
    }

    private ResponseStatusException imagenInvalida() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Formato de imagen inválido; se permiten JPEG, PNG, GIF y BMP");
    }

    public record StoredImage(Path path, String contentType) {}
}
