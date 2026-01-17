package org.eu.hanana.reimu.mc.updater.core.uitl;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonParser;

import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;

public final class GsonBodyHandlers {

    private GsonBodyHandlers() {}

    public static HttpResponse.BodyHandler<JsonElement> ofJson() {
        return responseInfo -> HttpResponse.BodySubscribers.mapping(
                HttpResponse.BodySubscribers.ofString(StandardCharsets.UTF_8),
                s -> {
                    try {
                        return JsonParser.parseString(s);
                    }catch (Throwable throwable){
                        return JsonNull.INSTANCE;
                    }
                }
        );
    }
}
