package io.nekohasekai.sagernet.fmt.plugin

import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.LOCALHOST
import io.nekohasekai.sagernet.ktx.wrapIPV6Host
import org.json.JSONObject

const val PLACEHOLDER_LISTEN_HOST = "{{listen_host}}"
const val PLACEHOLDER_LISTEN_PORT = "{{listen_port}}"
const val PLACEHOLDER_LISTEN_ADDR = "{{listen_addr}}"
const val PLACEHOLDER_FINAL_HOST = "{{final_host}}"
const val PLACEHOLDER_FINAL_PORT = "{{final_port}}"
const val PLACEHOLDER_FINAL_ADDR = "{{final_addr}}"
const val PLACEHOLDER_SERVER_HOST = "{{server_host}}"
const val PLACEHOLDER_SERVER_PORT = "{{server_port}}"
const val PLACEHOLDER_CONFIG = "{{config}}"
const val PLACEHOLDER_PROTECT_PATH = "{{protect_path}}"
const val PLACEHOLDER_CA_PATH = "{{ca_path}}"
const val PLACEHOLDER_CA_CONTENT = "{{ca_content}}"
const val PLACEHOLDER_CA_CONTENT_JSON = "{{ca_content_json}}"
const val PLACEHOLDER_LOG_LEVEL = "{{log_level}}"
const val PLACEHOLDER_CACHE_DIR = "{{cache_dir}}"

data class CustomPluginRenderContext(
    val port: Int,
    val shouldProtect: Boolean = false,
    val logLevel: Int = DataStore.logLevel,
    val protectPath: String = "protect_path",
    val caPath: String = "",
    val caContent: String = "",
    val cacheDir: String = "",
    val configFileToken: String = "",
)

fun CustomPluginBean.sanitizedConfigFileName(port: Int): String {
    val rawName = configFileName ?: CustomPluginBean.DEFAULT_CONFIG_FILE_NAME
    val cleaned = buildString(rawName.length) {
        for (char in rawName.trim()) {
            if (char != '/' && char != '\\' && char != '\u0000') {
                append(char)
            }
        }
    }
    if (cleaned.isEmpty() || cleaned == "." || cleaned == "..") {
        return "custom_$port.json"
    }
    return "custom_${port}_$cleaned"
}

private enum class ArgTokenizerState {
    NORMAL,
    SINGLE_QUOTED,
    DOUBLE_QUOTED,
}

fun parseCommandArgs(raw: String): List<String> {
    if (raw.isEmpty()) return emptyList()
    val result = ArrayList<String>()
    val current = StringBuilder()
    var state = ArgTokenizerState.NORMAL
    var hasToken = false
    var i = 0
    while (i < raw.length) {
        val char = raw[i]
        when (state) {
            ArgTokenizerState.NORMAL -> when {
                char == '\'' -> {
                    state = ArgTokenizerState.SINGLE_QUOTED
                    hasToken = true
                }

                char == '"' -> {
                    state = ArgTokenizerState.DOUBLE_QUOTED
                    hasToken = true
                }

                char == '\\' -> {
                    if (i + 1 < raw.length) {
                        i++
                        current.append(raw[i])
                    } else {
                        current.append('\\')
                    }
                    hasToken = true
                }

                char.isWhitespace() -> {
                    if (hasToken) {
                        result.add(current.toString())
                        current.setLength(0)
                        hasToken = false
                    }
                }

                else -> {
                    current.append(char)
                    hasToken = true
                }
            }

            ArgTokenizerState.SINGLE_QUOTED -> {
                if (char == '\'') {
                    state = ArgTokenizerState.NORMAL
                } else {
                    current.append(char)
                }
            }

            ArgTokenizerState.DOUBLE_QUOTED -> when (char) {
                '"' -> state = ArgTokenizerState.NORMAL

                '\\' -> {
                    if (i + 1 < raw.length && (raw[i + 1] == '"' || raw[i + 1] == '\\')) {
                        i++
                        current.append(raw[i])
                    } else {
                        current.append('\\')
                    }
                }

                else -> current.append(char)
            }
        }
        i++
    }
    if (hasToken) {
        result.add(current.toString())
    }
    return result
}

fun parseEnvironment(raw: String): Map<String, String> {
    if (raw.isBlank()) return emptyMap()
    val result = LinkedHashMap<String, String>()
    for (line in raw.lineSequence()) {
        val trimmed = line.trim()
        if (trimmed.isEmpty() || trimmed.startsWith('#')) continue
        val equalIndex = trimmed.indexOf('=')
        if (equalIndex <= 0) continue
        val key = trimmed.substring(0, equalIndex).trim()
        if (key.isEmpty()) continue
        result[key] = trimmed.substring(equalIndex + 1)
    }
    return result
}

fun expandPlaceholders(template: String, values: Map<String, String>): String {
    if (!template.contains("{{") || values.isEmpty()) return template
    val result = StringBuilder(template.length)
    var cursor = 0
    while (cursor < template.length) {
        val start = template.indexOf("{{", cursor)
        if (start < 0) {
            result.append(template, cursor, template.length)
            break
        }
        result.append(template, cursor, start)
        val end = template.indexOf("}}", start + 2)
        if (end < 0) {
            result.append(template, start, template.length)
            break
        }
        val nestedStart = template.indexOf("{{", start + 2)
        if (nestedStart in 0 until end) {
            result.append(template, start, nestedStart)
            cursor = nestedStart
            continue
        }
        val token = template.substring(start, end + 2)
        result.append(values[token] ?: token)
        cursor = end + 2
    }
    return result.toString()
}

private fun escapeJsonStringContent(raw: String): String = JSONObject.quote(raw).removeSurrounding("\"")

private fun logLevelName(level: Int): String = io.nekohasekai.sagernet.logLevelString(level)

private fun CustomPluginBean.buildPlaceholderValues(
    context: CustomPluginRenderContext,
    includeConfig: Boolean,
): Map<String, String> {
    val fHost = finalAddress ?: ""
    val fPort = finalPort
    val fPortStr = if (fPort > 0) fPort.toString() else ""
    val fAddrStr = if (fHost.isNotBlank() && fPort > 0) "${fHost.wrapIPV6Host()}:$fPort" else ""
    val sHost = serverAddress ?: ""
    val sPort = serverPort ?: 0
    val sPortStr = if (sPort > 0) sPort.toString() else ""
    val map = LinkedHashMap<String, String>(16)
    map[PLACEHOLDER_LISTEN_HOST] = LOCALHOST
    map[PLACEHOLDER_LISTEN_PORT] = context.port.toString()
    map[PLACEHOLDER_LISTEN_ADDR] = "$LOCALHOST:${context.port}"
    map[PLACEHOLDER_FINAL_HOST] = fHost
    map[PLACEHOLDER_FINAL_PORT] = fPortStr
    map[PLACEHOLDER_FINAL_ADDR] = fAddrStr
    map[PLACEHOLDER_SERVER_HOST] = sHost
    map[PLACEHOLDER_SERVER_PORT] = sPortStr
    if (includeConfig) {
        map[PLACEHOLDER_CONFIG] = context.configFileToken
    }
    map[PLACEHOLDER_PROTECT_PATH] = if (context.shouldProtect) context.protectPath else ""
    map[PLACEHOLDER_CA_PATH] = context.caPath
    map[PLACEHOLDER_CA_CONTENT] = context.caContent
    map[PLACEHOLDER_CA_CONTENT_JSON] = escapeJsonStringContent(context.caContent)
    map[PLACEHOLDER_LOG_LEVEL] = logLevelName(context.logLevel)
    map[PLACEHOLDER_CACHE_DIR] = context.cacheDir
    return map
}

fun CustomPluginBean.renderConfig(context: CustomPluginRenderContext): String {
    if (config.isNullOrEmpty()) return ""
    return expandPlaceholders(config, buildPlaceholderValues(context, includeConfig = false))
}

fun CustomPluginBean.renderCommandArgs(context: CustomPluginRenderContext): List<String> {
    val values = buildPlaceholderValues(context, includeConfig = true)
    return parseCommandArgs(commandArgs ?: "").map { expandPlaceholders(it, values) }
}

fun CustomPluginBean.renderEnvironment(context: CustomPluginRenderContext): Map<String, String> {
    val values = buildPlaceholderValues(context, includeConfig = true)
    return parseEnvironment(environment ?: "").mapValues { (_, v) -> expandPlaceholders(v, values) }
}

fun CustomPluginBean.buildCustomPluginConfig(
    port: Int,
    cacheDir: String = "",
): String = renderConfig(
    CustomPluginRenderContext(
        port = port,
        shouldProtect = supportProtect == true,
        logLevel = DataStore.logLevel,
        cacheDir = cacheDir,
    ),
)
