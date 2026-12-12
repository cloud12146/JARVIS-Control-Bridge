package com.jarvis.controlbridge

import org.w3c.dom.Element
import java.io.InputStream
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory

/** Bounded local-only extraction for Office Open XML files. */
object DocumentExtractor {
    private const val MAX_ARCHIVE_BYTES = 12 * 1024 * 1024
    private const val MAX_ENTRY_BYTES = 4 * 1024 * 1024
    private const val MAX_OUTPUT_CHARS = 200_000
    private const val MAX_ROWS = 2_000
    private const val MAX_CELLS = 20_000

    private fun entries(input: InputStream): Map<String, ByteArray> {
        val result = linkedMapOf<String, ByteArray>()
        var total = 0
        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                if (!entry.isDirectory && entry.name in setOf("word/document.xml", "xl/sharedStrings.xml", "xl/worksheets/sheet1.xml")) {
                    val out = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    var size = 0
                    while (true) {
                        val n = zip.read(buffer)
                        if (n < 0) break
                        size += n
                        total += n
                        require(size <= MAX_ENTRY_BYTES && total <= MAX_ARCHIVE_BYTES) { "Office document safe extraction limit se bada hai." }
                        out.write(buffer, 0, n)
                    }
                    result[entry.name] = out.toByteArray()
                }
                zip.closeEntry()
            }
        }
        return result
    }

    private fun parse(bytes: ByteArray): org.w3c.dom.Document {
        val f = DocumentBuilderFactory.newInstance()
        f.isNamespaceAware = true
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        f.setFeature("http://xml.org/sax/features/external-general-entities", false)
        f.setFeature("http://xml.org/sax/features/external-parameter-entities", false)
        f.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
        f.setXIncludeAware(false)
        f.isExpandEntityReferences = false
        return f.newDocumentBuilder().parse(bytes.inputStream())
    }

    private fun texts(element: Element): List<String> {
        val nodes = element.getElementsByTagNameNS("*", "t")
        return (0 until nodes.length).map { nodes.item(it).textContent }
    }

    fun readDocx(input: InputStream): String {
        val bytes = entries(input)["word/document.xml"] ?: throw IllegalArgumentException("DOCX document.xml nahi mila.")
        val paragraphs = parse(bytes).getElementsByTagNameNS("*", "p")
        val out = StringBuilder()
        for (i in 0 until minOf(paragraphs.length, 10_000)) {
            val p = paragraphs.item(i) as? Element ?: continue
            val line = texts(p).joinToString("")
            if (line.isNotBlank()) out.append(line).append('\n')
            require(out.length <= MAX_OUTPUT_CHARS) { "DOCX text safe limit se bada hai." }
        }
        return out.toString().trim()
    }

    fun readXlsx(input: InputStream): String {
        val files = entries(input)
        val sheetBytes = files["xl/worksheets/sheet1.xml"] ?: throw IllegalArgumentException("XLSX first worksheet nahi mili.")
        val shared = files["xl/sharedStrings.xml"]?.let { bytes ->
            val items = parse(bytes).getElementsByTagNameNS("*", "si")
            (0 until items.length).map { i -> texts(items.item(i) as Element).joinToString("") }
        }.orEmpty()
        val rows = parse(sheetBytes).getElementsByTagNameNS("*", "row")
        val out = StringBuilder()
        var seen = 0
        for (r in 0 until minOf(rows.length, MAX_ROWS)) {
            val row = rows.item(r) as? Element ?: continue
            val cells = row.getElementsByTagNameNS("*", "c")
            val values = mutableListOf<String>()
            for (c in 0 until cells.length) {
                if (++seen > MAX_CELLS) break
                val cell = cells.item(c) as? Element ?: continue
                val raw = cell.getElementsByTagNameNS("*", "v").item(0)?.textContent.orEmpty()
                values.add(when (cell.getAttribute("t")) {
                    "s" -> raw.toIntOrNull()?.let { shared.getOrNull(it) }.orEmpty()
                    "inlineStr" -> texts(cell).joinToString("")
                    "b" -> if (raw == "1") "TRUE" else "FALSE"
                    else -> raw
                })
            }
            if (values.any { it.isNotBlank() }) out.append(values.joinToString(" | ")).append('\n')
            require(out.length <= MAX_OUTPUT_CHARS) { "XLSX text safe limit se bada hai." }
            if (seen > MAX_CELLS) break
        }
        return out.toString().trim()
    }
}
