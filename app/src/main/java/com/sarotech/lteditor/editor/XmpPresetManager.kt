package com.sarotech.lteditor.editor

import java.io.InputStream
import java.nio.charset.Charset
import kotlin.math.roundToInt

/** Imports Lightroom Camera Raw XMP settings, including XMP packets embedded in DNG files. */
object XmpPresetManager {
    data class ImportResult(val params: EditParams, val appliedFields: Int, val source: String)

    fun importFrom(input: InputStream, fileName: String, current: EditParams): ImportResult {
        val bytes = input.use { stream ->
            val out = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(16 * 1024)
            var total = 0
            while (true) {
                val count = stream.read(buffer)
                if (count < 0) break
                total += count
                require(total <= 120 * 1024 * 1024) { "Preset file is too large (120 MB limit)" }
                out.write(buffer, 0, count)
            }
            out.toByteArray()
        }
        val raw = String(bytes, Charset.forName("ISO-8859-1"))
        val packet = extractPacket(raw) ?: (if (fileName.endsWith(".xmp", true)) raw else null)
            ?: throw IllegalArgumentException("No embedded Lightroom XMP metadata found in this file")
        return parsePacket(packet, current, fileName)
    }

    private fun extractPacket(raw: String): String? {
        val starts = listOf(raw.indexOf("<x:xmpmeta"), raw.indexOf("<xmpmeta"), raw.indexOf("<?xpacket"))
            .filter { it >= 0 }.minOrNull() ?: return null
        val xmpEnd = raw.indexOf("</x:xmpmeta>", starts).takeIf { it >= 0 }?.plus("</x:xmpmeta>".length)
            ?: raw.indexOf("</xmpmeta>", starts).takeIf { it >= 0 }?.plus("</xmpmeta>".length)
        val packetEnd = raw.indexOf("<?xpacket end", starts).takeIf { it >= 0 }?.let { raw.indexOf("?>", it).takeIf { e -> e >= 0 }?.plus(2) }
        val end = listOfNotNull(xmpEnd, packetEnd).maxOrNull() ?: return null
        return raw.substring(starts, end)
    }

    private fun parsePacket(xml: String, current: EditParams, fileName: String): ImportResult {
        // Lightroom commonly stores Camera Raw values as crs:* RDF attributes.
        val attrs = Regex("(?:crs:)?([A-Za-z][A-Za-z0-9]+)\\s*=\\s*[\\\"']([^\\\"']*)[\\\"']")
            .findAll(xml).associate { it.groupValues[1] to it.groupValues[2] }
        val p = current.deepCopy()
        var applied = 0
        fun value(vararg keys: String): Float? = keys.firstNotNullOfOrNull { key ->
            attrs[key]?.toFloatOrNull()?.takeIf { it.isFinite() }
        }
        fun set(v: Float?, action: (Float) -> Unit) { if (v != null) { action(v); applied++ } }
        set(value("Exposure2012", "Exposure")) { p.exposure = (it / 3f).coerceIn(-1.5f, 1.5f) }
        set(value("Contrast2012", "Contrast")) { p.contrast = (it / 200f).coerceIn(-0.5f, 0.5f) }
        set(value("Highlights2012", "Highlight2012")) { p.highlights = (it / 100f).coerceIn(-1f, 1f) }
        set(value("Shadows2012")) { p.shadows = (it / 100f).coerceIn(-1f, 1f) }
        set(value("Whites2012")) { p.whites = (it / 200f).coerceIn(-0.5f, 0.5f) }
        set(value("Blacks2012")) { p.blacks = (it / 200f).coerceIn(-0.5f, 0.5f) }
        set(value("Temperature")) { p.warmth = ((it - 5500f) / 5000f).coerceIn(-0.5f, 0.5f) }
        set(value("Tint")) { p.tint = (it / 150f).coerceIn(-0.5f, 0.5f) }
        set(value("Saturation")) { p.saturation = (it / 100f).coerceIn(-1f, 1f) }
        set(value("Vibrance")) { p.vibrance = (it / 100f).coerceIn(-1f, 1f) }
        set(value("Texture")) { p.popStructure = (it / 100f).coerceIn(0f, 1f) }
        set(value("Clarity2012", "Clarity")) { p.ambiance = (it / 100f).coerceIn(-1f, 1f) }
        set(value("VignetteAmount")) { p.vignette = (kotlin.math.abs(it) / 100f).coerceIn(0f, 1f) }
        set(value("GrainAmount")) { p.grain = (it / 250f).coerceIn(0f, 0.4f) }
        if (applied == 0) throw IllegalArgumentException("XMP found, but no supported Lightroom adjustment fields were found")
        return ImportResult(p, applied, fileName)
    }

    fun export(params: EditParams, presetName: String = "SAROTECH LT Custom"): String {
        fun n(v: Float) = "%.3f".format(java.util.Locale.US, v)
        val safeName = presetName.replace("&", "&amp;").replace("\"", "&quot;").take(80)
        val attrs = listOf(
            "crs:PresetType=\"Normal\"", "crs:Cluster=\"User Presets\"",
            "crs:Name=\"$safeName\"", "crs:UUID=\"${java.util.UUID.randomUUID()}\"",
            "crs:HasSettings=\"True\"", "crs:SupportsAmount=\"True\"",
            "crs:SupportsColor=\"True\"", "crs:SupportsMonochrome=\"True\"",
            "crs:SupportsHighDynamicRange=\"True\"", "crs:SupportsNormalDynamicRange=\"True\"",
            "crs:Version=\"15.0\"", "crs:ProcessVersion=\"11.0\"", "crs:Exposure2012=\"${n(params.exposure * 3f)}\"",
            "crs:Contrast2012=\"${n(params.contrast * 200f)}\"", "crs:Highlights2012=\"${n(params.highlights * 100f)}\"",
            "crs:Shadows2012=\"${n(params.shadows * 100f)}\"", "crs:Whites2012=\"${n(params.whites * 200f)}\"",
            "crs:Blacks2012=\"${n(params.blacks * 200f)}\"", "crs:Temperature=\"${n(5500f + params.warmth * 5000f)}\"",
            "crs:Tint=\"${n(params.tint * 150f)}\"", "crs:Saturation=\"${n(params.saturation * 100f)}\"",
            "crs:Vibrance=\"${n(params.vibrance * 100f)}\"", "crs:Texture=\"${n(params.popStructure * 100f)}\"",
            "crs:Clarity2012=\"${n(params.ambiance * 100f)}\"", "crs:VignetteAmount=\"${n(-params.vignette * 100f)}\"",
            "crs:GrainAmount=\"${n(params.grain * 250f)}\""
        ).joinToString("\n        ")
        return """<?xml version="1.0" encoding="UTF-8"?>
<x:xmpmeta xmlns:x="adobe:ns:meta/" x:xmptk="SAROTECH LT Editor">
 <rdf:RDF xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#">
  <rdf:Description xmlns:crs="http://ns.adobe.com/camera-raw-settings/1.0/"
        $attrs />
 </rdf:RDF>
</x:xmpmeta>
"""
    }
}
