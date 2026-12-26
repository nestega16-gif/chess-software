package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.util.Optional;

class JsonBodyParser {
    private final Gson gson = new Gson();

    <T> T parse(String body, Class<T> type) {
        try {
            return Optional.ofNullable(gson.fromJson(body, type))
                    .orElseThrow(() -> new IllegalArgumentException("empty body"));
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("malformed JSON", e);
        }
    }

    String required(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("missing " + field);
        return value;
    }
}
