package anhiutangerinee.kittisu.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Lightweight POSIX shell syntax highlighter ported from SukiSU-Nova.
 * Highlights comments, single/double-quoted strings, parameter expansions (`$x`, `${x}`, `$(`, `$?`),
 * reserved control keywords in command position, and `NAME=value` assignments.
 */
enum class ShellTokenKind { COMMENT, STRING, VARIABLE, KEYWORD }

data class ShellToken(val kind: ShellTokenKind, val start: Int, val end: Int)

@Immutable
data class ShellHighlightColors(
    val comment: Color,
    val string: Color,
    val variable: Color,
    val keyword: Color,
) {
    companion object {
        private val light = ShellHighlightColors(
            comment = Color(0xFF6A737D),
            string = Color(0xFF032F62),
            variable = Color(0xFFE36209),
            keyword = Color(0xFFD73A49),
        )
        private val dark = ShellHighlightColors(
            comment = Color(0xFF8B949E),
            string = Color(0xFFA5D6FF),
            variable = Color(0xFFFFA657),
            keyword = Color(0xFFFF7B72),
        )

        fun forBackground(background: Color): ShellHighlightColors =
            if (background.luminance() < 0.5f) dark else light
    }
}

private val shellKeywords = setOf(
    "if", "then", "else", "elif", "fi", "for", "while", "until", "do", "done",
    "case", "esac", "select", "function", "in", "!", "{", "}",
)

private val commandPrefixKeywords = setOf("if", "then", "else", "elif", "do", "while", "until", "!", "{")

private fun isNameStart(c: Char) = c == '_' || c in 'a'..'z' || c in 'A'..'Z'
private fun isNameChar(c: Char) = isNameStart(c) || c in '0'..'9'

fun shellTokens(src: String): List<ShellToken> {
    val tokens = mutableListOf<ShellToken>()
    var i = 0
    val n = src.length
    var commandPosition = true
    var pendingIn = false
    var wordsSinceFor = 0

    fun variableEnd(from: Int): Int {
        val next = from + 1
        if (next >= n) return next
        val c = src[next]
        return when {
            c == '{' -> {
                val close = src.indexOf('}', next + 1)
                if (close < 0) n else close + 1
            }

            c == '(' -> next + 1
            isNameStart(c) -> {
                var j = next + 1
                while (j < n && isNameChar(src[j])) j++
                j
            }

            c in '0'..'9' || c in "?@#$!*-" -> next + 1
            else -> from
        }
    }

    while (i < n) {
        val c = src[i]
        when (c) {
            '\n' -> {
                commandPosition = true
                pendingIn = false
                i++
            }
            ' ', '\t' -> i++
            '\\' -> {
                i += 2
                commandPosition = false
            }
            '#' -> {
                val end = src.indexOf('\n', i).let { if (it < 0) n else it }
                tokens += ShellToken(ShellTokenKind.COMMENT, i, end)
                i = end
            }
            ';', '&', '|', '(', ')' -> {
                commandPosition = true
                pendingIn = false
                i++
            }
            '\'' -> {
                val close = src.indexOf('\'', i + 1)
                val end = if (close < 0) n else close + 1
                tokens += ShellToken(ShellTokenKind.STRING, i, end)
                i = end
                commandPosition = false
                if (pendingIn) wordsSinceFor++
            }
            '"' -> {
                var segmentStart = i
                var j = i + 1
                while (j < n && src[j] != '"') {
                    when {
                        src[j] == '\\' -> j += 2
                        src[j] == '$' -> {
                            val end = variableEnd(j)
                            if (end > j) {
                                if (j > segmentStart) tokens += ShellToken(ShellTokenKind.STRING, segmentStart, j)
                                tokens += ShellToken(ShellTokenKind.VARIABLE, j, end)
                                segmentStart = end
                                j = end
                            } else {
                                j++
                            }
                        }

                        else -> j++
                    }
                }
                val end = minOf(j + 1, n)
                if (end > segmentStart) tokens += ShellToken(ShellTokenKind.STRING, segmentStart, end)
                i = end
                commandPosition = false
                if (pendingIn) wordsSinceFor++
            }
            '$' -> {
                val end = variableEnd(i)
                if (end > i) {
                    tokens += ShellToken(ShellTokenKind.VARIABLE, i, end)
                    commandPosition = src[end - 1] == '('
                    if (pendingIn) wordsSinceFor++
                    i = end
                } else {
                    i++
                    commandPosition = false
                }
            }
            else -> {
                var j = i
                while (j < n && src[j] !in " \t\n;&|()'\"\\$") j++
                if (j == i) j = i + 1
                val word = src.substring(i, j)
                if (commandPosition && word in shellKeywords) {
                    tokens += ShellToken(ShellTokenKind.KEYWORD, i, j)
                    commandPosition = word in commandPrefixKeywords
                    pendingIn = word == "for" || word == "case" || word == "select"
                    wordsSinceFor = 0
                } else if (pendingIn && word == "in" && wordsSinceFor == 1) {
                    tokens += ShellToken(ShellTokenKind.KEYWORD, i, j)
                    pendingIn = false
                    commandPosition = false
                } else {
                    val eq = word.indexOf('=')
                    if (commandPosition && eq > 0 && isNameStart(word[0]) && (1 until eq).all { isNameChar(word[it]) }) {
                        tokens += ShellToken(ShellTokenKind.VARIABLE, i, i + eq)
                    } else {
                        commandPosition = false
                    }
                    if (pendingIn) wordsSinceFor++
                }
                i = j
            }
        }
    }
    return tokens
}

fun highlightShell(src: String, colors: ShellHighlightColors): AnnotatedString {
    val builder = AnnotatedString.Builder(src)
    for ((kind, start, end) in shellTokens(src)) {
        val style = when (kind) {
            ShellTokenKind.COMMENT -> SpanStyle(color = colors.comment, fontStyle = FontStyle.Italic)
            ShellTokenKind.STRING -> SpanStyle(color = colors.string)
            ShellTokenKind.VARIABLE -> SpanStyle(color = colors.variable)
            ShellTokenKind.KEYWORD -> SpanStyle(color = colors.keyword)
        }
        builder.addStyle(style, start, end)
    }
    return builder.toAnnotatedString()
}

@Composable
fun rememberShellHighlight(src: String, colors: ShellHighlightColors): AnnotatedString =
    remember(src, colors) { highlightShell(src, colors) }

/**
 * Live syntax-highlighting [VisualTransformation] for Compose text editors.
 */
class ShellSyntaxVisualTransformation(
    private val colors: ShellHighlightColors,
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText =
        TransformedText(highlightShell(text.text, colors), OffsetMapping.Identity)

    override fun equals(other: Any?): Boolean =
        other is ShellSyntaxVisualTransformation && other.colors == colors

    override fun hashCode(): Int = colors.hashCode()
}
