package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

/** Elementos auxiliares compartidos por las tres estrategias de exportación: nomenclatura de archivos y texto de las celdas. */
final class ExportFileSupport {

  private static final DateTimeFormatter FILE_STAMP =
      DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

  private ExportFileSupport() {}

  /** {@code <directory>/cea_12_children_with_registered_allergies_20261201_101500.pdf} */
  static Path targetFile(
      final ReportResult result, final Path directory, final ExportFormat format)
      throws IOException {
    Files.createDirectories(directory);
    final String fileName =
        slug(result.queryName())
            + "_"
            + result.generatedAt().format(FILE_STAMP)
            + "."
            + format.getExtension();
    return directory.resolve(fileName);
  }

  static String slug(final String text) {
    final String withoutAccents =
        Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
    return withoutAccents
        .toLowerCase(Locale.ROOT)
        .replaceAll("[^a-z0-9]+", "_")
        .replaceAll("^_+|_+$", "");
  }

  static String text(final Object value) {
    return Objects.isNull(value) ? "" : value.toString();
  }

  static void deleteQuietly(final Path file) {
    try {
      Files.deleteIfExists(file);
    } catch (final IOException ignored) {
      // mejor esfuerzo: el error de exportación original es el que importa
    }
  }
}
