package io.nekohasekai.sagernet.fmt;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.Arrays;

/** sing-box 1.15 inbound UDP timeout default; explicit inbound values win. */
public final class ConnectionOptions {

    private ConnectionOptions() {}

    public static String apply(String config, int udpSeconds) {
        int safeUdp = Math.max(0, Math.min(86400, udpSeconds));
        if (safeUdp <= 0) {
            return config;
        }

        JsonObject root = JsonParser.parseString(config).getAsJsonObject();
        if (root.has("inbounds")) {
            for (JsonElement element : root.getAsJsonArray("inbounds")) {
                JsonObject inbound = element.getAsJsonObject();
                if (inbound.has("type")
                        && Arrays.asList("tun", "mixed", "socks").contains(inbound.get("type").getAsString())
                        && !inbound.has("udp_timeout")) {
                    inbound.addProperty("udp_timeout", safeUdp + "s");
                }
            }
        }

        return new Gson().toJson(root);
    }
}
