package com.cike.space.campus

import android.content.Context
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.GZIPInputStream

internal data class CampusBundle(
    val mapGeoJson: String,
    val eventsJson: String,
    val mapSource: String,
    val eventsSource: String,
    val generatedAt: String,
)

/** Network-first campus data with a last-known-good cache and bundled Yanyuan fallback. */
internal class CampusDataRepository(context: Context) {
    private val appContext = context.applicationContext
    private val cacheDir = File(appContext.filesDir, "campus-cache").apply { mkdirs() }
    private val baseUrl = "https://cikeapp.org/"
    private val eventIndexFile = File(cacheDir, "events-index.json")
    @Volatile private var cachedMapConfigs: JSONObject? = null
    @Volatile private var cachedEventsIndex: String? = null
    @Volatile private var cachedEventsIndexSource: String = "缓存"

    fun bundledCatalog(): CampusCatalog = CampusCatalog.fromAsset(appContext)

    fun bundledYanyuanBundle(): CampusBundle = CampusBundle(
        mapGeoJson = readAsset("campus/yanyuan-map.geojson"),
        eventsJson = readAsset("campus/yanyuan-events.json"),
        mapSource = "内置",
        eventsSource = "内置",
        generatedAt = runCatching { JSONObject(readAsset("campus/yanyuan-events.json")).optString("generatedAt", "") }.getOrDefault(""),
    )

    suspend fun refreshCatalog(): CampusCatalog = withContext(Dispatchers.IO) {
        runCatching {
            val schoolsJs = httpGet("data/schools.js")
            val rows = extractSchools(schoolsJs)
            val catalog = JSONObject().put("schemaVersion", 1).put("generatedAt", System.currentTimeMillis().toString())
                .put("schools", rows)
            CampusCatalog.fromJson(catalog)
        }.getOrElse { bundledCatalog() }
    }

    suspend fun loadCampusBundle(campus: CampusOption): CampusBundle = withContext(Dispatchers.IO) {
        coroutineScope {
            val mapTask = async { loadMap(campus) }
            val eventsTask = async { loadEvents(campus) }
            val mapResult = mapTask.await()
            val eventsResult = eventsTask.await()
            CampusBundle(
                mapGeoJson = mapResult.first,
                eventsJson = eventsResult.first,
                mapSource = mapResult.second,
                eventsSource = eventsResult.second,
                generatedAt = eventsResult.third,
            )
        }
    }

    private suspend fun loadMap(campus: CampusOption): Pair<String, String> {
        val cache = File(cacheDir, "map-${safeId(campus.id)}.geojson")
        val online = runCatching {
            val configs = fetchMapConfigs()
            val config = configs.optJSONObject("${campus.schoolId}/${campus.id}")
                ?: error("No map configuration for ${campus.schoolId}/${campus.id}")
            val raw = fetchMapGeoJson(config)
            JSONObject(raw).also { require(it.optString("type") == "FeatureCollection" && it.optJSONArray("features") != null) }
            writeAtomic(cache, raw)
            raw
        }.getOrNull()
        if (online != null) return online to "网络"
        val cached = readText(cache)
        if (cached != null) return cached to "缓存"
        if (campus.id == "yanyuan") {
            val bundled = readAsset("campus/yanyuan-map.geojson")
            return bundled to "内置"
        }
        error("${campus.displayName} 尚未缓存地图，首次加载需要联网")
    }

    private fun loadEvents(campus: CampusOption): Triple<String, String, String> {
        val cache = File(cacheDir, "events-${safeId(campus.id)}.json")
        val online = runCatching {
            val (indexRaw, source) = loadEventsIndex()
            val index = JSONObject(indexRaw)
            val rows = index.getJSONArray("events")
            val filtered = JSONArray()
            for (i in 0 until rows.length()) {
                val event = rows.getJSONObject(i)
                if (event.optString("campusId") == campus.id && event.optString("schoolId") == campus.schoolId) filtered.put(event)
            }
            val generatedAt = index.optString("generatedAt", "")
            val snapshot = JSONObject().put("schemaVersion", 1).put("campusId", campus.id)
                .put("generatedAt", generatedAt).put("events", filtered)
            val raw = snapshot.toString()
            writeAtomic(cache, raw)
            Triple(raw, source, generatedAt)
        }.getOrNull()
        if (online != null) return online
        val cached = readText(cache)
        if (cached != null) {
            val generated = runCatching { JSONObject(cached).optString("generatedAt", "") }.getOrDefault("")
            return Triple(cached, "缓存", generated)
        }
        if (campus.id == "yanyuan") {
            val bundled = readAsset("campus/yanyuan-events.json")
            val generated = runCatching { JSONObject(bundled).optString("generatedAt", "") }.getOrDefault("")
            return Triple(bundled, "内置", generated)
        }
        return Triple(JSONObject().put("schemaVersion", 1).put("campusId", campus.id).put("events", JSONArray()).toString(), "无数据", "")
    }

    private fun fetchMapConfigs(): JSONObject {
        cachedMapConfigs?.let { return it }
        val parsed = JSONObject(readAsset("campus/campus-map-configs.json"))
        cachedMapConfigs = parsed
        return parsed
    }

    private fun loadEventsIndex(): Pair<String, String> {
        cachedEventsIndex?.let { return it to cachedEventsIndexSource }
        val online = runCatching {
            httpGet("data/events/index.json").also { raw ->
                JSONObject(raw).getJSONArray("events")
                writeAtomic(eventIndexFile, raw)
                cachedEventsIndex = raw
                cachedEventsIndexSource = "网络缓存"
            }
        }.getOrNull()
        if (online != null) return online to "网络"
        val cached = readText(eventIndexFile)
        if (cached != null) {
            cachedEventsIndex = cached
            cachedEventsIndexSource = "缓存"
            return cached to "缓存"
        }
        error("活动数据暂不可用")
    }

    private fun extractSchools(js: String): JSONArray {
        val marker = js.indexOf("const PACKAGED_SCHOOLS")
        require(marker >= 0)
        val start = js.indexOf('[', marker)
        val end = js.indexOf("\n];", start)
        require(start >= 0 && end > start)
        val raw = JSONArray(js.substring(start, end + 2))
        val configs = fetchMapConfigs()
        val schools = JSONArray()
        for (i in 0 until raw.length()) {
            val school = raw.getJSONObject(i)
            val campuses = JSONArray()
            val rows = school.optJSONArray("campuses") ?: JSONArray()
            for (j in 0 until rows.length()) {
                val campus = rows.getJSONObject(j)
                val campusId = campus.getString("id")
                campuses.put(JSONObject()
                    .put("id", campusId)
                    .put("name", campus.optString("name", campusId))
                    .put("mapStatus", campus.optString("mapStatus", "prototype"))
                    .put("sourceId", campus.optString("sourceId", campusId))
                    .put("center", campus.optJSONObject("center") ?: JSONObject.NULL)
                    .put("bbox", campus.optJSONArray("bbox") ?: JSONObject.NULL)
                    .put("mapAvailable", configs.has("${school.getString("id")}/$campusId")))
            }
            schools.put(JSONObject()
                .put("id", school.getString("id"))
                .put("name", school.getString("name"))
                .put("short", school.optString("short", school.getString("name")))
                .put("defaultCampus", school.optString("defaultCampus", ""))
                .put("campuses", campuses))
        }
        return schools
    }

    private suspend fun fetchMapGeoJson(config: JSONObject): String = coroutineScope {
        val parts = config.optJSONArray("parts") ?: error("Map config has no data parts")
        val encodedParts = (0 until parts.length()).map { index ->
            async(Dispatchers.IO) { httpGet(resolveDataPath(parts.getString(index))).filterNot(Char::isWhitespace) }
        }.awaitAll()
        val encoded = encodedParts.joinToString(separator = "")
        val compressed = Base64.decode(encoded, Base64.DEFAULT)
        val base = GZIPInputStream(ByteArrayInputStream(compressed)).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val result = JSONObject(base)
        val features = result.optJSONArray("features") ?: JSONArray()
        val extras = config.optJSONArray("supplementalGeoJson")
        if (extras != null) {
            val extraRows = (0 until extras.length()).map { index ->
                async(Dispatchers.IO) {
                    runCatching { JSONObject(httpGet(resolveDataPath(extras.getString(index)))).optJSONArray("features") }.getOrNull()
                }
            }.awaitAll()
            extraRows.filterNotNull().forEach { rows ->
                for (j in 0 until rows.length()) features.put(rows.getJSONObject(j))
            }
        }
        result.put("features", features)
        result.toString()
    }

    private fun resolveDataPath(path: String): String = path.substringBefore("?").removePrefix("./")

    private fun httpGet(relativePath: String): String {
        require(relativePath.matches(Regex("data/(schools\\.js|events/index\\.json|map/[A-Za-z0-9_-]+/[A-Za-z0-9._-]+)"))) {
            "Rejected non-public campus data path"
        }
        val url = URL(baseUrl + relativePath)
        require(url.protocol == "https" && url.host == "cikeapp.org" && (url.port == -1 || url.port == 443))
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 6_000
            connection.readTimeout = 12_000
            connection.instanceFollowRedirects = false
            connection.useCaches = false
            connection.setRequestProperty("Accept", "application/json, text/javascript, text/plain, */*")
            connection.setRequestProperty("User-Agent", "CIKE-Space-Android/1.0")
            val status = connection.responseCode
            if (status !in 200..299) error("HTTP $status for $relativePath")
            val output = ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(8 * 1024)
                var total = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    require(total <= 8 * 1024 * 1024) { "Campus public data response exceeds 8 MiB" }
                    output.write(buffer, 0, count)
                }
            }
            return output.toString(Charsets.UTF_8.name())
        } finally {
            connection.disconnect()
        }
    }

    private fun readAsset(path: String): String = appContext.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
    private fun readText(file: File): String? = runCatching { if (file.isFile) file.readText(Charsets.UTF_8) else null }.getOrNull()
    private fun writeAtomic(file: File, value: String) {
        val temporary = File(file.parentFile, file.name + ".tmp")
        temporary.writeText(value, Charsets.UTF_8)
        runCatching {
            Files.move(temporary.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        }.getOrElse {
            Files.move(temporary.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }
    private fun safeId(value: String): String = value.replace(Regex("[^A-Za-z0-9_-]"), "_")
}
