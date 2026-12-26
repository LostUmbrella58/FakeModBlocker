package creeper_knc;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Decodes the 26.4+ {@code minecraft:mod_list} payload. No server or PacketEvents types, so
 * both the Paper messenger path and the PacketEvents path can share it.
 *
 * <p>Wire form, from the 26.4 server's ModListPayload / PropertyMap stream codecs:
 * map(Identifier -> map(Identifier -> String[128], max 32), max 8192). The vanilla client
 * always sends it empty; mod loaders are expected to fill it in.
 */
final class ModListCodec {

    static final String CHANNEL = "minecraft:mod_list";

    private static final int MAX_ENTRIES = 8192;
    private static final int MAX_PROPERTIES = 32;
    private static final int MAX_VALUE_CHARS = 128;
    private static final int IDENTIFIER_MAX_CHARS = 32767;

    private ModListCodec() {
    }

    /** Mod id -> properties, in wire order. Throws IllegalArgumentException on malformed data. */
    static Map<String, Map<String, String>> decode(byte[] data) {
        Map<String, Map<String, String>> result = new LinkedHashMap<>();
        if (data == null || data.length == 0) {
            return result;
        }
        int[] pos = {0};
        int count = readVarInt(data, pos);
        if (count < 0 || count > MAX_ENTRIES) {
            throw new IllegalArgumentException("mod count " + count + " out of range");
        }
        for (int i = 0; i < count; i++) {
            String id = readString(data, pos, IDENTIFIER_MAX_CHARS);
            int propCount = readVarInt(data, pos);
            if (propCount < 0 || propCount > MAX_PROPERTIES) {
                throw new IllegalArgumentException("property count " + propCount + " out of range for " + id);
            }
            Map<String, String> props = new LinkedHashMap<>();
            for (int j = 0; j < propCount; j++) {
                String key = readString(data, pos, IDENTIFIER_MAX_CHARS);
                props.put(key, readString(data, pos, MAX_VALUE_CHARS));
            }
            result.put(id, props);
        }
        return result;
    }

    private static int readVarInt(byte[] data, int[] pos) {
        int value = 0;
        for (int shift = 0; shift < 35; shift += 7) {
            if (pos[0] >= data.length) {
                throw new IllegalArgumentException("truncated VarInt");
            }
            byte b = data[pos[0]++];
            value |= (b & 0x7F) << shift;
            if ((b & 0x80) == 0) {
                return value;
            }
        }
        throw new IllegalArgumentException("VarInt too long");
    }

    private static String readString(byte[] data, int[] pos, int maxChars) {
        int bytes = readVarInt(data, pos);
        if (bytes < 0 || bytes > maxChars * 3 || bytes > data.length - pos[0]) {
            throw new IllegalArgumentException("bad string length " + bytes);
        }
        String s = new String(data, pos[0], bytes, StandardCharsets.UTF_8);
        pos[0] += bytes;
        if (s.length() > maxChars) {
            throw new IllegalArgumentException("string longer than " + maxChars + " chars");
        }
        return s;
    }
}
