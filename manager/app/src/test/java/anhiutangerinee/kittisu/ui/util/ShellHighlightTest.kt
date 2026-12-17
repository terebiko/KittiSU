package anhiutangerinee.kittisu.ui.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShellHighlightTest {

    @Test
    fun `lexes comments, keywords, variables, and quoted strings`() {
        val script = """
            #!/system/bin/sh
            FOO="hello ${'$'}USER"
            if [ -n "${'$'}{FOO}" ]; then
                echo 'done'
            fi
        """.trimIndent()

        val tokens = shellTokens(script)
        val kindsByText = tokens.map { it.kind to script.substring(it.start, it.end) }

        assertTrue(kindsByText.contains(ShellTokenKind.COMMENT to "#!/system/bin/sh"))
        assertTrue(kindsByText.contains(ShellTokenKind.VARIABLE to "FOO"))
        assertTrue(kindsByText.contains(ShellTokenKind.VARIABLE to "\$USER"))
        assertTrue(kindsByText.contains(ShellTokenKind.KEYWORD to "if"))
        assertTrue(kindsByText.contains(ShellTokenKind.VARIABLE to "\${FOO}"))
        assertTrue(kindsByText.contains(ShellTokenKind.KEYWORD to "then"))
        assertTrue(kindsByText.contains(ShellTokenKind.STRING to "'done'"))
        assertTrue(kindsByText.contains(ShellTokenKind.KEYWORD to "fi"))
    }

    @Test
    fun `recognizes for-in loop keyword accurately`() {
        val script = "for f in a b; do echo \$f; done"
        val keywords = shellTokens(script)
            .filter { it.kind == ShellTokenKind.KEYWORD }
            .map { script.substring(it.start, it.end) }

        assertEquals(listOf("for", "in", "do", "done"), keywords)
    }
}
