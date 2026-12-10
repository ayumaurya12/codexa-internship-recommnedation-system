package com.codexa.util;

import com.codexa.exception.ValidationException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Small JSON reader and writer. User text is escaped, never concatenated raw.
 */
public final class Json {
    private Json() {
    }

    public static String quote(String value) {
        if (value == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder(value.length() + 2);
        sb.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
        return sb.toString();
    }

    public static String strings(List<String> values) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(quote(values.get(i)));
        }
        sb.append(']');
        return sb.toString();
    }

    public static String error(String message) {
        return new Obj().put("error", message).build();
    }

    public static Map<String, Object> parseObject(String body) {
        if (body == null || body.isBlank()) {
            throw new ValidationException("Request body is empty");
        }
        Parser parser = new Parser(body);
        Object value = parser.parseValue();
        parser.skipWs();
        if (!parser.done()) {
            throw new ValidationException("Unexpected extra data in JSON");
        }
        if (!(value instanceof Map<?, ?> map)) {
            throw new ValidationException("JSON body must be an object");
        }
        Map<String, Object> typed = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            typed.put(String.valueOf(entry.getKey()), entry.getValue());
        }
        return typed;
    }

    public static String text(Map<String, Object> json, String key) {
        Object value = json.get(key);
        if (value == null) {
            return "";
        }
        return String.valueOf(value).trim();
    }

    public static int integer(Map<String, Object> json, String key) {
        Object value = json.get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new ValidationException(key + " must be a number");
    }

    @SuppressWarnings("unchecked")
    public static List<String> stringList(Map<String, Object> json, String key) {
        Object value = json.get(key);
        if (value == null) {
            return List.of();
        }
        if (!(value instanceof List<?> list)) {
            throw new ValidationException(key + " must be a list of strings");
        }
        List<String> out = new ArrayList<>();
        for (Object item : list) {
            if (!(item instanceof String text)) {
                throw new ValidationException(key + " must contain only strings");
            }
            out.add(text.trim());
        }
        return out;
    }

    public static final class Obj {
        private final StringBuilder sb = new StringBuilder("{");
        private boolean first = true;

        public Obj put(String key, String value) {
            return raw(key, quote(value));
        }

        public Obj put(String key, int value) {
            return raw(key, Integer.toString(value));
        }

        public Obj put(String key, long value) {
            return raw(key, Long.toString(value));
        }

        public Obj put(String key, double value) {
            return raw(key, Double.toString(value));
        }

        public Obj put(String key, boolean value) {
            return raw(key, value ? "true" : "false");
        }

        public Obj putRaw(String key, String json) {
            return raw(key, json);
        }

        private Obj raw(String key, String json) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append(quote(key)).append(':').append(json);
            return this;
        }

        public String build() {
            return sb.append('}').toString();
        }
    }

    private static final class Parser {
        private final String source;
        private int index;

        private Parser(String source) {
            this.source = source;
        }

        boolean done() {
            return index >= source.length();
        }

        Object parseValue() {
            skipWs();
            if (done()) {
                throw new ValidationException("Incomplete JSON");
            }
            char c = source.charAt(index);
            if (c == '{') {
                return parseObject();
            }
            if (c == '[') {
                return parseArray();
            }
            if (c == '"') {
                return parseString();
            }
            if (c == 't' || c == 'f') {
                return parseLiteral();
            }
            if (c == 'n') {
                expect("null");
                return null;
            }
            if (c == '-' || (c >= '0' && c <= '9')) {
                return parseNumber();
            }
            throw new ValidationException("Invalid JSON");
        }

        private Map<String, Object> parseObject() {
            index++;
            Map<String, Object> map = new LinkedHashMap<>();
            skipWs();
            if (peek('}')) {
                index++;
                return map;
            }
            while (true) {
                skipWs();
                String key = parseString();
                skipWs();
                if (!peek(':')) {
                    throw new ValidationException("Expected ':' in JSON object");
                }
                index++;
                map.put(key, parseValue());
                skipWs();
                if (peek('}')) {
                    index++;
                    return map;
                }
                if (!peek(',')) {
                    throw new ValidationException("Expected ',' in JSON object");
                }
                index++;
            }
        }

        private List<Object> parseArray() {
            index++;
            List<Object> list = new ArrayList<>();
            skipWs();
            if (peek(']')) {
                index++;
                return list;
            }
            while (true) {
                list.add(parseValue());
                skipWs();
                if (peek(']')) {
                    index++;
                    return list;
                }
                if (!peek(',')) {
                    throw new ValidationException("Expected ',' in JSON array");
                }
                index++;
            }
        }

        private String parseString() {
            if (!peek('"')) {
                throw new ValidationException("Expected a JSON string");
            }
            index++;
            StringBuilder sb = new StringBuilder();
            while (index < source.length()) {
                char c = source.charAt(index++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (index >= source.length()) {
                        throw new ValidationException("Bad escape in JSON string");
                    }
                    char esc = source.charAt(index++);
                    switch (esc) {
                        case '"', '\\', '/' -> sb.append(esc);
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            if (index + 4 > source.length()) {
                                throw new ValidationException("Bad unicode escape");
                            }
                            int code = Integer.parseInt(source.substring(index, index + 4), 16);
                            sb.append((char) code);
                            index += 4;
                        }
                        default -> throw new ValidationException("Bad escape in JSON string");
                    }
                } else if (c < 0x20) {
                    throw new ValidationException("Unescaped control character in JSON");
                } else {
                    sb.append(c);
                }
            }
            throw new ValidationException("Unclosed JSON string");
        }

        private Object parseNumber() {
            int start = index;
            if (peek('-')) {
                index++;
            }
            while (index < source.length() && Character.isDigit(source.charAt(index))) {
                index++;
            }
            boolean decimal = false;
            if (peek('.')) {
                decimal = true;
                index++;
                while (index < source.length() && Character.isDigit(source.charAt(index))) {
                    index++;
                }
            }
            if (peek('e') || peek('E')) {
                decimal = true;
                index++;
                if (peek('+') || peek('-')) {
                    index++;
                }
                while (index < source.length() && Character.isDigit(source.charAt(index))) {
                    index++;
                }
            }
            String token = source.substring(start, index);
            if (decimal) {
                return Double.valueOf(token);
            }
            return Long.valueOf(token);
        }

        private Boolean parseLiteral() {
            if (source.startsWith("true", index)) {
                index += 4;
                return Boolean.TRUE;
            }
            if (source.startsWith("false", index)) {
                index += 5;
                return Boolean.FALSE;
            }
            throw new ValidationException("Invalid JSON literal");
        }

        private void expect(String token) {
            if (!source.startsWith(token, index)) {
                throw new ValidationException("Invalid JSON");
            }
            index += token.length();
        }

        private void skipWs() {
            while (index < source.length() && Character.isWhitespace(source.charAt(index))) {
                index++;
            }
        }

        private boolean peek(char c) {
            return index < source.length() && source.charAt(index) == c;
        }
    }
}
