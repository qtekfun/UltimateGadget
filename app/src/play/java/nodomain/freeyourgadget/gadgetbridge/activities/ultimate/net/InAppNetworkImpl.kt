/*  Copyright (C) 2026 UltimateGadget contributors

    This file is part of Gadgetbridge.

    Gadgetbridge is free software: you can redistribute it and/or modify
    it under the terms of the GNU Affero General Public License as published
    by the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    Gadgetbridge is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU Affero General Public License for more details.

    You should have received a copy of the GNU Affero General Public License
    along with this program.  If not, see <https://www.gnu.org/licenses/>. */
package nodomain.freeyourgadget.gadgetbridge.activities.ultimate.net

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.alforjadigital.ultimategadget.mapsdl.Downloader
import com.alforjadigital.ultimategadget.mapsdl.GolfApi
import com.alforjadigital.ultimategadget.mapsdl.HuamiRegion
import com.alforjadigital.ultimategadget.mapsdl.HuamiToken
import com.alforjadigital.ultimategadget.mapsdl.MapRegion
import com.alforjadigital.ultimategadget.mapsdl.XiaomiToken
import com.alforjadigital.ultimategadget.mapsdl.agnss.AgnssDownloader
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.phonemaps.PhoneMapStore
import java.io.File

/** `play` flavor: runs the shared :mapsdl-core downloaders in-process. */
object InAppNetworkImpl : InAppNetwork {
    override val available: Boolean = true

    override fun fetchAgnss(context: Context, wifiOnly: Boolean): AgnssPayload {
        if (wifiOnly && !isOnWifi(context)) throw IllegalStateException("Sin Wi-Fi")
        val res = AgnssDownloader.generate()
        return AgnssPayload(
            rtcm = res.rtcm,
            validUntilMs = res.validUntilMs,
            source = res.source,
            gps = res.counts['G'] ?: 0,
            glonass = res.counts['R'] ?: 0,
            galileo = res.counts['E'] ?: 0,
            beidou = res.counts['C'] ?: 0,
        )
    }

    private fun isOnWifi(context: Context): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    @Volatile
    private var catalog: Map<String, MapRegion> = emptyMap()

    override fun fetchMapCatalog(): List<RemoteMap> {
        val regions = Downloader.fetchCatalog()
        catalog = regions.associateBy { it.id }
        return regions.map { RemoteMap(it.id, it.name, it.parent, it.size) }
    }

    override fun downloadMap(context: Context, id: String, onProgress: (done: Long, total: Long) -> Unit): String {
        val region = catalog[id] ?: throw IllegalStateException("Mapa no encontrado en el catálogo")
        // The file name comes from the remote catalog: keep only the last path segment.
        val name = region.file.substringAfterLast('/').replace("\u0000", "")
            .let { if (it.endsWith(".pmtiles")) it else "$it.pmtiles" }
        Downloader.downloadToFile(region, File(PhoneMapStore.mapsDir(context), name), onProgress)
        return name
    }

    override fun downloadFile(context: Context, url: String, wifiOnly: Boolean, onProgress: (done: Long, total: Long) -> Unit): File {
        if (wifiOnly && !isOnWifi(context)) throw IllegalStateException("Not on Wi-Fi")
        val dest = File(context.cacheDir, "download-" + System.nanoTime() + ".zip")
        Downloader.downloadUrlToFile(url, dest, onProgress)
        return dest
    }

    override fun golfCountries(): List<GolfCountry> =
        GolfApi.countries().map { GolfCountry(it.id, it.code, it.name) }

    override fun golfCities(country: GolfCountry): List<GolfCity> =
        GolfApi.cities(country.id, country = country.code).map { GolfCity(it.id, it.name, it.province) }

    override fun golfCourses(country: GolfCountry, city: GolfCity): List<GolfCourseInfo> =
        GolfApi.courses(city.id, country = country.code).map { GolfCourseInfo(it.id, it.name, it.totalLength, it.version) }

    override fun downloadGolfCourse(context: Context, country: GolfCountry, course: GolfCourseInfo): GolfCourseDownload {
        val map = GolfApi.courseMap(course.id, country = country.code)
            ?: throw IllegalStateException("Sin datos de mapa para este campo")
        val (_, bytes) = GolfApi.downloadMapBin(map.url)
        val id = course.id.toInt()
        // Same convention as the companion's file names: the id and version travel with the course.
        val version = map.version.filter { it.isDigit() }.toIntOrNull() ?: 0
        val file = File(context.cacheDir, "golf_import_$id.bin")
        file.writeBytes(bytes)
        return GolfCourseDownload(id, version, course.name.trim(), file)
    }

    override val huamiRegions: List<String> = HuamiRegion.values().map { it.label }

    override fun fetchHuamiKeys(email: String, password: String, regionIndex: Int): List<HuamiKey> {
        val region = HuamiRegion.values().getOrElse(regionIndex) { HuamiRegion.GLOBAL }
        return HuamiToken.fetchAuthKeys(email, password, region).map { HuamiKey(it.mac, it.active, it.pasteKey) }
    }

    override fun fetchHuamiKeysWithToken(userId: String, appToken: String, regionIndex: Int): List<HuamiKey> {
        val region = HuamiRegion.values().getOrElse(regionIndex) { HuamiRegion.US3 }
        return HuamiToken.fetchAuthKeysWithToken(userId, appToken, region).map { HuamiKey(it.mac, it.active, it.pasteKey) }
    }

    override fun fetchXiaomiKeys(email: String, password: String): List<XiaomiKey> =
        XiaomiToken.fetchAuthKeys(email, password).map { XiaomiKey(it.name, it.mac, it.pasteKey) }

    override fun fetchXiaomiKeysWithPassToken(userId: String, passToken: String): List<XiaomiKey> =
        XiaomiToken.fetchAuthKeysWithPassToken(userId, passToken).map { XiaomiKey(it.name, it.mac, it.pasteKey) }
}
