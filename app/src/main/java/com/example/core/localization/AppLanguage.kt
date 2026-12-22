package com.example.core.localization

import androidx.annotation.DrawableRes
import com.example.R
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val bcp47Tag: String,
    @param:DrawableRes val flagRes: Int
) {
    EN("en", "English", "English", "en-US", R.drawable.ic_flag_gb),
    IT("it", "Italiano", "Italian", "it-IT", R.drawable.ic_flag_it),
    ES("es", "Español", "Spanish", "es-ES", R.drawable.ic_flag_es),
    FR("fr", "Français", "French", "fr-FR", R.drawable.ic_flag_fr),
    DE("de", "Deutsch", "German", "de-DE", R.drawable.ic_flag_de),
    RU("ru", "Русский", "Russian", "ru-RU", R.drawable.ic_flag_ru),
    ZH("zh", "简体中文", "Simplified Chinese", "zh-CN", R.drawable.ic_flag_cn),
    JA("ja", "日本語", "Japanese", "ja-JP", R.drawable.ic_flag_jp);

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN

        fun systemDefault(): AppLanguage {
            val langCode = runCatching { Locale.getDefault().language }.getOrDefault("en")
            return fromCode(langCode)
        }
    }
}

/**
 * Offline localization catalog backed by bundled per-language JSON packs (`l10n/{code}.json`).
 * Lazy-loaded once per language and cached in memory; requires no Context so both Compose UI
 * and pure JVM / Robolectric unit tests resolve every string consistently offline.
 */
object LocalizationCatalog {
    private val cache = ConcurrentHashMap<AppLanguage, Map<String, String>>()

    fun translate(lang: AppLanguage, en: String): String {
        if (lang == AppLanguage.EN || en.isEmpty()) return en
        val map = cache.computeIfAbsent(lang) { loadPack(it) }
        return map[en]?.takeIf { it.isNotBlank() } ?: en
    }

    fun loadedKeysCount(lang: AppLanguage): Int {
        if (lang == AppLanguage.EN) return 0
        return cache.computeIfAbsent(lang) { loadPack(it) }.size
    }

    fun packFor(lang: AppLanguage): Map<String, String> {
        if (lang == AppLanguage.EN) return emptyMap()
        return cache.computeIfAbsent(lang) { loadPack(it) }
    }

    private fun loadPack(lang: AppLanguage): Map<String, String> {
        val path = "l10n/${lang.code}.json"
        val stream = LocalizationCatalog::class.java.classLoader?.getResourceAsStream(path)
            ?: Thread.currentThread().contextClassLoader?.getResourceAsStream(path)
            ?: return emptyMap()
        return runCatching {
            val raw = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(raw)
            val result = HashMap<String, String>(json.length() * 2)
            val keys = json.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = json.optString(k, "")
                if (v.isNotBlank()) result[k] = v
            }
            result
        }.getOrElse { emptyMap() }
    }
}

data class LText(val en: String, val it: String) {
    fun get(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> en
        AppLanguage.IT -> if (it.isNotBlank() && it != en) it else LocalizationCatalog.translate(AppLanguage.IT, en)
        else -> LocalizationCatalog.translate(lang, en)
    }
}

fun tr(lang: AppLanguage, en: String): String =
    if (lang == AppLanguage.EN || en.isEmpty()) en else LocalizationCatalog.translate(lang, en)

fun tr(lang: AppLanguage, en: String, it: String): String = when (lang) {
    AppLanguage.EN -> en
    AppLanguage.IT -> if (it.isNotBlank() && it != en) it else LocalizationCatalog.translate(AppLanguage.IT, en)
    else -> LocalizationCatalog.translate(lang, en)
}

fun trFmt(lang: AppLanguage, enTemplate: String, vararg args: Any?): String {
    var out = tr(lang, enTemplate)
    args.forEachIndexed { index, arg ->
        out = out.replace("{$index}", arg?.toString() ?: "")
    }
    return out
}

fun trFmt(lang: AppLanguage, enTemplate: String, itTemplate: String, vararg args: Any?): String {
    var out = when (lang) {
        AppLanguage.EN -> enTemplate
        AppLanguage.IT -> if (itTemplate.isNotBlank() && itTemplate != enTemplate) itTemplate else LocalizationCatalog.translate(AppLanguage.IT, enTemplate)
        else -> LocalizationCatalog.translate(lang, enTemplate)
    }
    args.forEachIndexed { index, arg ->
        out = out.replace("{$index}", arg?.toString() ?: "")
    }
    return out
}
