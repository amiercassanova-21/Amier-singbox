package io.nekohasekai.sagernet.fmt;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonWriter;

import moe.matsuri.nb4a.utils.JavaUtil;

import java.io.StringWriter;
import java.net.InetAddress;
import java.util.Map;

/** sing-box 1.14/1.15 advanced DNS, inbound, and cache_file options applied before core migration. */
public final class AdvancedOptions {

    private AdvancedOptions() {}

    public static class Settings {
        public boolean dnsCache = true;
        public boolean optimistic = false;
        public boolean blockAAAA = false;
        public boolean blockHttps = false;
        public boolean systemHosts = false;
        public boolean cacheFile = false;
        public int dnsTimeout = 10;
        public int dnsCapacity = 4096;
        public String bootstrap = "";
        public String cachePath = "";
        public String cacheId = "";
        public String cacheBufferSize = "";
        public String cacheFlushInterval = "";
        public String tunDnsMode = "";
        public String optimisticTimeout = "";
    }

    public static void validateIp(String value) {
        try {
            if (!value.matches("[0-9]+\\.[0-9]+\\.[0-9]+\\.[0-9]+")
                    && !(value.contains(":") && value.matches("[0-9a-fA-F:.]+"))) {
                throw new IllegalArgumentException("A numeric IP address is required");
            }
            if (!value.contains(":")) {
                for (String part : value.split("\\.")) {
                    if (Integer.parseInt(part) > 255 || part.length() > 3) {
                        throw new IllegalArgumentException("Invalid IPv4 address");
                    }
                }
            }
            InetAddress.getByName(value);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid IP address: " + value);
        }
    }

    public static String apply(String config, Settings options) {
        JsonObject root = JsonParser.parseString(config).getAsJsonObject();

        if (root.has("dns")) {
            int timeout = Math.max(1, Math.min(60, options.dnsTimeout));
            int capacity = Math.max(1024, Math.min(65536, options.dnsCapacity));
            JsonObject dns = root.getAsJsonObject("dns");
            dns.addProperty("disable_cache", !options.dnsCache);
            if (options.optimistic && options.dnsCache) {
                JsonObject opt = new JsonObject();
                opt.addProperty("enabled", true);
                if (options.optimisticTimeout != null && !options.optimisticTimeout.isBlank()) {
                    opt.addProperty("timeout", options.optimisticTimeout.trim());
                }
                dns.add("optimistic", opt);
                dns.remove("disable_expire");
            } else {
                dns.remove("optimistic");
            }
            dns.addProperty("cache_capacity", capacity);
            dns.addProperty("timeout", timeout + "s");

            JsonArray servers = array(dns, "servers");
            if (options.bootstrap != null && !options.bootstrap.isBlank()) {
                String cleanBootstrap = options.bootstrap.trim();
                validateIp(cleanBootstrap);
                JsonObject bootstrap = new JsonObject();
                bootstrap.addProperty("type", "udp");
                bootstrap.addProperty("tag", "meowbox-bootstrap");
                bootstrap.addProperty("server", cleanBootstrap);
                servers.add(bootstrap);
                for (JsonElement element : servers) {
                    JsonObject server = element.getAsJsonObject();
                    if (server.has("tag") && "dns-direct".equals(server.get("tag").getAsString())) {
                        server.addProperty("address_resolver", "meowbox-bootstrap");
                    }
                }
            }

            JsonArray rules = new JsonArray();
            if (options.blockAAAA || options.blockHttps) {
                JsonObject block = new JsonObject();
                JsonArray types = new JsonArray();
                if (options.blockAAAA) types.add("AAAA");
                if (options.blockHttps) {
                    types.add("SVCB");
                    types.add("HTTPS");
                }
                block.add("query_type", types);
                block.addProperty("action", "predefined");
                block.addProperty("rcode", "NOERROR");
                rules.add(block);
            }
            if (options.systemHosts) {
                JsonObject hosts = new JsonObject();
                hosts.addProperty("type", "hosts");
                hosts.addProperty("tag", "meowbox-system-hosts");
                JsonArray paths = new JsonArray();
                paths.add("/system/etc/hosts");
                hosts.add("path", paths);
                servers.add(hosts);
                JsonObject rule = new JsonObject();
                rule.addProperty("preferred_by", "meowbox-system-hosts");
                rule.addProperty("action", "route");
                rule.addProperty("server", "meowbox-system-hosts");
                rules.add(rule);
            }
            if (dns.has("rules")) {
                rules.addAll(dns.getAsJsonArray("rules"));
            }
            dns.add("servers", servers);
            dns.add("rules", rules);
        }

        // TUN DNS mode (sing-box 1.14+ / 1.15-alpha)
        if (options.tunDnsMode != null && !options.tunDnsMode.isBlank() && root.has("inbounds")) {
            String dnsMode = options.tunDnsMode.trim();
            if ("disable".equals(dnsMode)) {
                dnsMode = "disabled";
            }
            for (JsonElement item : root.getAsJsonArray("inbounds")) {
                JsonObject inbound = item.getAsJsonObject();
                if (inbound.has("type") && "tun".equals(inbound.get("type").getAsString())) {
                    inbound.addProperty("dns_mode", dnsMode);
                }
            }
        }

        // Persistent core cache file for remote rule-sets, FakeIP, and DNS (sing-box 1.15)
        if (options.cacheFile && options.cachePath != null && !options.cachePath.isBlank()) {
            JsonObject experimental = root.has("experimental")
                    ? root.getAsJsonObject("experimental")
                    : new JsonObject();
            JsonObject cache = experimental.has("cache_file") && experimental.get("cache_file").isJsonObject()
                    ? experimental.getAsJsonObject("cache_file")
                    : new JsonObject();
            cache.addProperty("enabled", true);
            cache.addProperty("path", options.cachePath);
            if (options.cacheId != null && !options.cacheId.isBlank()) {
                cache.addProperty("cache_id", options.cacheId);
            }
            cache.addProperty("store_fakeip", true);
            cache.addProperty("store_dns", true);
            if (options.cacheBufferSize != null && !options.cacheBufferSize.isBlank()) {
                cache.addProperty("buffer_size", options.cacheBufferSize.trim());
            }
            if (options.cacheFlushInterval != null && !options.cacheFlushInterval.isBlank()) {
                cache.addProperty("flush_interval", options.cacheFlushInterval.trim());
            }
            experimental.add("cache_file", cache);
            root.add("experimental", experimental);
        }

        return formatPrettyJson(root);
    }

    private static final String[] TOP_LEVEL_KEY_ORDER = new String[]{
            "$schema",
            "log",
            "dns",
            "ntp",
            "certificate",
            "http_clients",
            "inbounds",
            "outbounds",
            "endpoints",
            "route",
            "services",
            "experimental"
    };

    private static String formatPrettyJson(JsonObject root) {
        JsonObject ordered = new JsonObject();
        if (!root.has("$schema")) {
            ordered.addProperty("$schema", "https://sing-box.sagernet.org/schema.json");
        }
        for (String key : TOP_LEVEL_KEY_ORDER) {
            if (root.has(key) && !ordered.has(key)) {
                ordered.add(key, root.get(key));
            }
        }
        for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
            if (!ordered.has(entry.getKey())) {
                ordered.add(entry.getKey(), entry.getValue());
            }
        }
        try {
            StringWriter sw = new StringWriter();
            JsonWriter writer = new JsonWriter(sw);
            writer.setIndent("    ");
            writer.setHtmlSafe(false);
            JavaUtil.gson.toJson(ordered, writer);
            writer.flush();
            return sw.toString();
        } catch (Exception ignored) {
            return JavaUtil.gson.toJson(ordered);
        }
    }

    private static JsonArray array(JsonObject root, String key) {
        return root.has(key) ? root.getAsJsonArray(key) : new JsonArray();
    }
}
