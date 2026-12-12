package com.appversal.appstorys.ui.scratchcard

import android.os.Build
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.AlignmentSpan
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.URLSpan
import android.text.style.UnderlineSpan
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@RequiresApi(Build.VERSION_CODES.M)
@Composable
fun TermsAndConditionsView(
    onDismiss: () -> Unit,
    termsHtml: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // HTML content
            androidx.compose.ui.viewinterop.AndroidView(
                factory = { context ->
                    android.widget.TextView(context).apply {
                        setTextAppearance(android.R.style.TextAppearance_Material_Body1)
                        text = termsHtmlToSpanned(termsHtml)
                        // Make links clickable
                        movementMethod = android.text.method.LinkMovementMethod.getInstance()
                        textSize = TERMS_BASE_SIZE
                        setPadding(0, 0, 0, 0)
                    }
                },
                update = { textView -> textView.text = termsHtmlToSpanned(termsHtml) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Terms HTML -> Spanned.
//
// The dashboard sends hand-written HTML with inline CSS, e.g.
//   <h1 style="color:red;">…</h1><ol style="color:blue;"><li>…</li></ol>
// Html.fromHtml numbers no <ol> (every <li> becomes a bullet) and reads CSS
// only on <span>, so both the list order and the styling were lost. This
// parser mirrors the Flutter SDK's _HtmlTerms so both platforms render alike:
// tags b/i/u/s/a/h1-6/p/div/br/ul/ol/li, inline CSS color, background-color,
// font-weight, font-style, text-decoration, font-size, text-align, and list
// order (ol type/start, list-style-type). Class-based <style> rules are not
// applied; <style>/<script>/<head> content is skipped.
// ---------------------------------------------------------------------------

private const val TERMS_BASE_SIZE = 14f

private val TOKEN = Regex("<!--[\\s\\S]*?-->|<[^>]*>|[^<]+")
private val TAG_NAME = Regex("^</?\\s*([a-zA-Z0-9]+)")
private val WHITESPACE = Regex("\\s+")
private val ENTITY = Regex("&(#[xX][0-9a-fA-F]+|#\\d+|[a-zA-Z]+);")
private val RGB = Regex("^rgba?\\(\\s*([\\d.]+)\\s*,\\s*([\\d.]+)\\s*,\\s*([\\d.]+)\\s*(?:,\\s*([\\d.]+%?)\\s*)?\\)$")
private val CSS_LENGTH = Regex("^([\\d.]+)\\s*(px|pt|em|rem|%)?$")

private val BLOCK_TAGS = setOf(
    "p", "div", "ul", "ol", "li", "blockquote", "h1", "h2", "h3", "h4", "h5", "h6", "hr", "section", "article"
)
private val VOID_TAGS = setOf("br", "hr", "img", "input", "meta", "link", "wbr", "source")
private val HIDDEN_TAGS = setOf("style", "script", "head", "title")
private val LIST_STYLES = setOf(
    "none", "disc", "circle", "square", "decimal", "lower-alpha", "upper-alpha",
    "lower-latin", "upper-latin", "lower-roman", "upper-roman"
)
private val HEADING_SCALE = floatArrayOf(1.5f, 1.4f, 1.3f, 1.2f, 1.1f, 1f)

private val ENTITIES = mapOf(
    "amp" to "&", "lt" to "<", "gt" to ">", "quot" to "\"", "apos" to "'", "nbsp" to " ",
    "copy" to "©", "reg" to "®", "trade" to "™", "hellip" to "…", "ndash" to "–", "mdash" to "—",
    "lsquo" to "‘", "rsquo" to "’", "ldquo" to "“", "rdquo" to "”", "bull" to "•"
)

private class TermsNode(val tag: String, val raw: String, val css: Map<String, String>) {
    var counter = 0 // <ol>/<ul> only: last item number used (starts at `start` - 1)
}

private class RunStyle(
    var bold: Boolean = false,
    var italic: Boolean = false,
    var underline: Boolean = false,
    var strike: Boolean = false,
    var color: Int? = null,
    var background: Int? = null,
    var size: Float = TERMS_BASE_SIZE,
    var href: String? = null,
    var align: Layout.Alignment? = null,
)

internal fun termsHtmlToSpanned(html: String): Spanned {
    val out = SpannableStringBuilder()
    val stack = ArrayList<TermsNode>()
    var hidden = 0

    fun lastChar(): Char = if (out.isEmpty()) '\n' else out[out.length - 1]

    // Each run gets its fully resolved style (inherited down the open-tag stack),
    // so spans never overlap and an inner colour always wins over an outer one.
    fun emit(text: String) {
        if (text.isEmpty()) return
        val start = out.length
        out.append(text)
        val s = resolveStyle(stack)
        val end = out.length
        fun span(what: Any) = out.setSpan(what, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        if (!s.href.isNullOrEmpty()) span(URLSpan(s.href))
        when {
            s.bold && s.italic -> span(StyleSpan(android.graphics.Typeface.BOLD_ITALIC))
            s.bold -> span(StyleSpan(android.graphics.Typeface.BOLD))
            s.italic -> span(StyleSpan(android.graphics.Typeface.ITALIC))
        }
        if (s.underline) span(UnderlineSpan())
        if (s.strike) span(StrikethroughSpan())
        s.color?.let { span(ForegroundColorSpan(it)) }
        s.background?.let { span(BackgroundColorSpan(it)) }
        if (s.size != TERMS_BASE_SIZE) span(RelativeSizeSpan(s.size / TERMS_BASE_SIZE))
        s.align?.let { span(AlignmentSpan.Standard(it)) }
    }

    fun newline() {
        if (out.isNotEmpty() && lastChar() != '\n') out.append('\n')
    }

    fun popTo(index: Int) {
        while (stack.size > index) stack.removeAt(stack.lastIndex)
    }

    for (match in TOKEN.findAll(html)) {
        val token = match.value
        if (token.startsWith("<!")) continue
        if (!token.startsWith("<")) {
            if (hidden > 0) continue
            var text = decodeEntities(token.replace(WHITESPACE, " "))
            if (lastChar() == '\n') text = text.trimStart()
            emit(text)
            continue
        }
        val closing = token.startsWith("</")
        val name = TAG_NAME.find(token)?.groupValues?.get(1)?.lowercase() ?: continue

        if (name in HIDDEN_TAGS) {
            hidden = if (closing) maxOf(hidden - 1, 0) else hidden + 1
            continue
        }
        if (hidden > 0) continue

        if (closing) {
            val index = stack.indexOfLast { it.tag == name }
            if (index >= 0) popTo(index)
            if (name in BLOCK_TAGS) newline()
            continue
        }

        if (name == "br") out.append('\n')
        if (name in BLOCK_TAGS) newline()
        if (name in VOID_TAGS) continue

        val node = TermsNode(name, token, parseCss(attr(token, "style")))
        when (name) {
            "ol", "ul" -> node.counter = (attr(token, "start")?.trim()?.toIntOrNull() ?: 1) - 1
            "li" -> {
                // An unclosed <li> ends at the next <li> of the same list.
                val innermost = stack.indexOfLast { it.tag == "li" || it.tag == "ol" || it.tag == "ul" }
                if (innermost >= 0 && stack[innermost].tag == "li") popTo(innermost)
            }
        }
        if (!token.endsWith("/>")) stack.add(node)

        if (name == "li") {
            val lists = stack.filter { it.tag == "ol" || it.tag == "ul" }
            val list = lists.lastOrNull()
            val marker = if (list == null) "• " else {
                list.counter++
                listMarker(listStyleOf(list), list.counter)
            }
            emit("   ".repeat(maxOf(lists.size - 1, 0)) + marker)
        }
    }

    // Trailing line breaks would leave empty lines under the text.
    var end = out.length
    while (end > 0 && out[end - 1] == '\n') end--
    if (end < out.length) out.delete(end, out.length)
    return out
}

private fun resolveStyle(stack: List<TermsNode>): RunStyle {
    val s = RunStyle()
    for (node in stack) {
        val parentSize = s.size
        when (node.tag) {
            "b", "strong" -> s.bold = true
            "i", "em", "cite", "dfn" -> s.italic = true
            "u", "ins" -> s.underline = true
            "s", "strike", "del" -> s.strike = true
            "a" -> s.href = attr(node.raw, "href")
            "h1", "h2", "h3", "h4", "h5", "h6" -> {
                s.bold = true
                s.size *= HEADING_SCALE[node.tag[1] - '1']
            }
        }
        val css = node.css
        css["color"]?.let { v -> cssColor(v)?.let { s.color = it } }
        (css["background-color"] ?: css["background"])?.let { v -> cssColor(v)?.let { s.background = it } }
        css["font-weight"]?.let { v ->
            s.bold = v == "bold" || v == "bolder" || (v.toIntOrNull() ?: 400) >= 600
        }
        css["font-style"]?.let { v -> s.italic = v == "italic" || v == "oblique" }
        (css["text-decoration-line"] ?: css["text-decoration"])?.let { v ->
            if ("none" in v) {
                s.underline = false
                s.strike = false
            }
            if ("underline" in v) s.underline = true
            if ("line-through" in v) s.strike = true
        }
        css["font-size"]?.let { v -> cssFontSize(v, parentSize)?.let { s.size = it } }
        css["text-align"]?.let { v ->
            s.align = when (v) {
                "center" -> Layout.Alignment.ALIGN_CENTER
                "right", "end" -> Layout.Alignment.ALIGN_OPPOSITE
                else -> Layout.Alignment.ALIGN_NORMAL
            }
        }
    }
    return s
}

/** ol/ul marker style: CSS list-style-type, then the `type` attribute, then the tag default. */
private fun listStyleOf(list: TermsNode): String {
    val css = list.css["list-style-type"]
        ?: list.css["list-style"]?.split(' ')?.firstOrNull { it in LIST_STYLES }
    if (css != null) return css
    return when (attr(list.raw, "type")?.trim()) {
        "1" -> "decimal"
        "a" -> "lower-alpha"
        "A" -> "upper-alpha"
        "i" -> "lower-roman"
        "I" -> "upper-roman"
        "circle" -> "circle"
        "square" -> "square"
        "disc" -> "disc"
        else -> if (list.tag == "ol") "decimal" else "disc"
    }
}

private fun listMarker(style: String, n: Int): String = when (style) {
    "none" -> ""
    "circle" -> "◦ "
    "square" -> "▪ "
    "decimal" -> "$n. "
    "lower-alpha", "lower-latin" -> "${alpha(n)}. "
    "upper-alpha", "upper-latin" -> "${alpha(n).uppercase()}. "
    "lower-roman" -> "${roman(n)}. "
    "upper-roman" -> "${roman(n).uppercase()}. "
    else -> "• "
}

private fun alpha(n: Int): String {
    if (n <= 0) return n.toString()
    var i = n
    val sb = StringBuilder()
    while (i > 0) {
        i--
        sb.insert(0, 'a' + i % 26)
        i /= 26
    }
    return sb.toString()
}

private fun roman(n: Int): String {
    if (n <= 0 || n >= 4000) return n.toString()
    val values = intArrayOf(1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1)
    val symbols = arrayOf("m", "cm", "d", "cd", "c", "xc", "l", "xl", "x", "ix", "v", "iv", "i")
    var i = n
    val sb = StringBuilder()
    for (k in values.indices) while (i >= values[k]) {
        sb.append(symbols[k])
        i -= values[k]
    }
    return sb.toString()
}

/** Attribute value from a raw start tag; quoted, single-quoted or bare. */
private fun attr(tag: String, name: String): String? {
    val m = Regex("""\s$name\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s>]+))""", RegexOption.IGNORE_CASE)
        .find(tag) ?: return null
    return m.groups[1]?.value ?: m.groups[2]?.value ?: m.groups[3]?.value
}

private fun parseCss(style: String?): Map<String, String> {
    if (style.isNullOrBlank()) return emptyMap()
    return style.split(';').mapNotNull { decl ->
        val i = decl.indexOf(':')
        if (i <= 0) null
        else decl.substring(0, i).trim().lowercase() to
            decl.substring(i + 1).replace("!important", "").trim().lowercase()
    }.toMap()
}

/** CSS colour: #rgb, #rgba, #rrggbb, #rrggbbaa, rgb()/rgba(), or a CSS_NAMED_COLORS name. */
private fun cssColor(value: String): Int? {
    val v = value.trim()
    if (v.startsWith("#")) {
        val hex = v.substring(1)
        val full = when (hex.length) {
            3, 4 -> hex.map { "$it$it" }.joinToString("")
            6, 8 -> hex
            else -> return null
        }
        val rgb = full.substring(0, 6).toIntOrNull(16) ?: return null
        val a = if (full.length == 8) full.substring(6).toIntOrNull(16) ?: return null else 255
        return (a shl 24) or rgb
    }
    RGB.find(v)?.let { m ->
        val (r, g, b) = m.groupValues.subList(1, 4).map { it.toFloat().toInt().coerceIn(0, 255) }
        val alphaRaw = m.groupValues[4]
        val a = when {
            alphaRaw.isEmpty() -> 255
            alphaRaw.endsWith("%") -> (alphaRaw.dropLast(1).toFloat() * 2.55f).toInt()
            else -> (alphaRaw.toFloat() * 255).toInt()
        }.coerceIn(0, 255)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }
    return CSS_NAMED_COLORS[v]?.toInt()
}

// CSS values, not Color.parseColor's (whose "green" is #00FF00 and which has no "orange").
private val CSS_NAMED_COLORS = mapOf(
    "black" to 0xFF000000, "white" to 0xFFFFFFFF, "red" to 0xFFFF0000, "green" to 0xFF008000,
    "blue" to 0xFF0000FF, "yellow" to 0xFFFFFF00, "orange" to 0xFFFFA500, "purple" to 0xFF800080,
    "pink" to 0xFFFFC0CB, "brown" to 0xFFA52A2A, "gold" to 0xFFFFD700, "gray" to 0xFF808080,
    "grey" to 0xFF808080, "lightgray" to 0xFFD3D3D3, "lightgrey" to 0xFFD3D3D3,
    "darkgray" to 0xFFA9A9A9, "darkgrey" to 0xFFA9A9A9, "cyan" to 0xFF00FFFF, "aqua" to 0xFF00FFFF,
    "magenta" to 0xFFFF00FF, "fuchsia" to 0xFFFF00FF, "lime" to 0xFF00FF00, "maroon" to 0xFF800000,
    "navy" to 0xFF000080, "olive" to 0xFF808000, "silver" to 0xFFC0C0C0, "teal" to 0xFF008080,
    "transparent" to 0x00000000L,
)

/** CSS font-size in the base unit (sp): px, pt, em, rem, %. */
private fun cssFontSize(value: String, parent: Float): Float? {
    val m = CSS_LENGTH.find(value.trim()) ?: return null
    val n = m.groupValues[1].toFloatOrNull() ?: return null
    return when (m.groupValues[2]) {
        "", "px" -> n
        "pt" -> n * 4f / 3f
        "em" -> n * parent
        "rem" -> n * TERMS_BASE_SIZE
        "%" -> n / 100f * parent
        else -> null
    }?.takeIf { it > 0f }
}

private fun decodeEntities(s: String): String = ENTITY.replace(s) { m ->
    val e = m.groupValues[1]
    val code = when {
        e.startsWith("#x") || e.startsWith("#X") -> e.substring(2).toIntOrNull(16)
        e.startsWith("#") -> e.substring(1).toIntOrNull()
        else -> return@replace ENTITIES[e.lowercase()] ?: m.value
    }
    if (code != null && Character.isValidCodePoint(code)) String(Character.toChars(code)) else m.value
}
