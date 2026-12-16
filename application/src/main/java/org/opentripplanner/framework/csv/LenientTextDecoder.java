package org.opentripplanner.framework.csv;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PushbackInputStream;
import java.io.Reader;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

/// Decodes a byte stream to text, dropping bytes that are not valid in the encoding of the stream.
///
/// Jackson detects the encoding in the same way, but its UTF-8 decoder fails on the first invalid
/// byte and can not be configured to continue. Transit feeds with a few stray bytes, typically
/// pasted from a Windows-1252 document, are common and should not stop the import.
class LenientTextDecoder {

  private static final int MAX_BOM_LENGTH = 4;

  /// Detect the encoding (UTF-8, UTF-16 or UTF-32) from the first bytes of the stream and return a
  /// reader for the text. A byte order mark is not part of the returned text.
  static Reader decode(InputStream input) throws IOException {
    var stream = new PushbackInputStream(input, MAX_BOM_LENGTH);
    byte[] start = stream.readNBytes(MAX_BOM_LENGTH);
    var encoding = detect(start);
    stream.unread(start, encoding.bomLength(), start.length - encoding.bomLength());

    var decoder = encoding
      .charset()
      .newDecoder()
      .onMalformedInput(CodingErrorAction.IGNORE)
      .onUnmappableCharacter(CodingErrorAction.IGNORE);
    return new InputStreamReader(stream, decoder);
  }

  private static Encoding detect(byte[] start) {
    // UTF-32 must be checked before UTF-16, because the little-endian UTF-16 mark is a prefix of
    // the UTF-32 one
    if (startsWith(start, 0x00, 0x00, 0xFE, 0xFF)) {
      return new Encoding(StandardCharsets.UTF_32BE, 4);
    }
    if (startsWith(start, 0xFF, 0xFE, 0x00, 0x00)) {
      return new Encoding(StandardCharsets.UTF_32LE, 4);
    }
    if (startsWith(start, 0xFE, 0xFF)) {
      return new Encoding(StandardCharsets.UTF_16BE, 2);
    }
    if (startsWith(start, 0xFF, 0xFE)) {
      return new Encoding(StandardCharsets.UTF_16LE, 2);
    }
    if (startsWith(start, 0xEF, 0xBB, 0xBF)) {
      return new Encoding(StandardCharsets.UTF_8, 3);
    }
    return new Encoding(detectFromZeroBytes(start), 0);
  }

  /// Without a byte order mark, the position of the zero bytes reveals the encoding, given that the
  /// text starts with an ASCII character. This is the case for a CSV header.
  private static Charset detectFromZeroBytes(byte[] start) {
    if (start.length == 4) {
      if (start[0] == 0 && start[1] == 0 && start[2] == 0) {
        return StandardCharsets.UTF_32BE;
      }
      if (start[1] == 0 && start[2] == 0 && start[3] == 0) {
        return StandardCharsets.UTF_32LE;
      }
    }
    if (start.length >= 2) {
      if (start[0] == 0 && start[1] != 0) {
        return StandardCharsets.UTF_16BE;
      }
      if (start[0] != 0 && start[1] == 0) {
        return StandardCharsets.UTF_16LE;
      }
    }
    return StandardCharsets.UTF_8;
  }

  private static boolean startsWith(byte[] bytes, int... prefix) {
    if (bytes.length < prefix.length) {
      return false;
    }
    for (int i = 0; i < prefix.length; i++) {
      if (Byte.toUnsignedInt(bytes[i]) != prefix[i]) {
        return false;
      }
    }
    return true;
  }

  private record Encoding(Charset charset, int bomLength) {}
}
