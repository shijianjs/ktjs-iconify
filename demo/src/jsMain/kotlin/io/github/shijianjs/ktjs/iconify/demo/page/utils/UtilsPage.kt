package io.github.shijianjs.ktjs.iconify.demo.page.utils

import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Readout
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.page.ink
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import io.github.shijianjs.ktjs.iconify.IconifyIcon
import io.github.shijianjs.ktjs.iconify.addIcon
import io.github.shijianjs.ktjs.iconify.createIconifyIcon
import io.github.shijianjs.ktjs.iconify.getIcon
import io.github.shijianjs.ktjs.iconify.utils.IconifyIconCustomisations
import io.github.shijianjs.ktjs.iconify.utils.StringOrDouble
import io.github.shijianjs.ktjs.iconify.utils.colorToString
import io.github.shijianjs.ktjs.iconify.utils.compareColors
import io.github.shijianjs.ktjs.iconify.utils.getEmojiSequenceFromString
import io.github.shijianjs.ktjs.iconify.utils.getEmojiSequenceKeyword
import io.github.shijianjs.ktjs.iconify.utils.getIconCSS
import io.github.shijianjs.ktjs.iconify.utils.iconToHTML
import io.github.shijianjs.ktjs.iconify.utils.iconToSVG
import io.github.shijianjs.ktjs.iconify.utils.stringToColor
import io.github.shijianjs.ktjs.iconify.utils.stringToIcon
import js.objects.Record
import kotlin.js.js
import kotlin.js.unsafeCast
import web.html.HtmlTagName

/** Three sections: local registration, SVG generation and CSS generation. */
internal class UtilsPage : DemoPage() {
    /** Computed once: the values are deterministic, so a language switch must not re-run them. */
    private val storedBodyLength: Int
    private val storedWidth: Int
    private val storedHeight: Int

    init {
        addIcon("demo:star", starIconData.unsafeCast<IconifyIcon>())
        val stored = getIcon("demo:star")
        storedBodyLength = stored?.body?.length ?: 0
        storedWidth = (stored?.width ?: 0.0).toInt()
        storedHeight = (stored?.height ?: 0.0).toInt()

        val registrationSection = SectionBlock.NAME { show(english.registrationTitle, english.registrationHint) }
        texts.bind(registrationSection.heading) { textContent = it.registrationTitle }
        texts.bind(registrationSection.hint) { textContent = it.registrationHint }

        val readout = Readout.NAME { show() }
        readout.set("demo:star · body ${storedBodyLength} chars · ${storedWidth}×${storedHeight}")
        registrationSection.body.append(
            Row.NAME { add(createIconifyIcon("demo:star") { width = "2.5rem"; height = "2.5rem" }, readout.root) },
            HtmlTagName.code { ink(); textContent = "addIcon(\"demo:star\", js(\"{ body, width, height }\"))" },
        )

        val registrationNote = HtmlTagName.p().apply { textContent = english.registrationNote }
        texts.bind(registrationNote) { textContent = it.registrationNote }
        registrationSection.body.append(registrationNote)

        val svgSection = SectionBlock.NAME { show(english.svgTitle, english.svgHint) }
        texts.bind(svgSection.heading) { textContent = it.svgTitle }
        texts.bind(svgSection.hint) { textContent = it.svgHint }

        // Computed once. The three lines below are bound rather than written, so a language switch
        // rewrites their label and keeps the measured value — it never re-runs the conversion.
        val built = buildSvg()
        val colourLine = HtmlTagName.p()
        texts.bind(colourLine) { textContent = it.colourLine + ": " + built.colour }
        val emojiLine = HtmlTagName.p()
        texts.bind(emojiLine) { textContent = it.emojiLine + " → " + built.emoji }
        val nameLine = HtmlTagName.p()
        texts.bind(nameLine) { textContent = it.nameLine + " → " + built.name }

        svgSection.body.append(ExampleBox.NAME { add(HtmlTagName.code { ink(); textContent = built.svg }) }, colourLine, emojiLine, nameLine)

        val cssSection = SectionBlock.NAME { show(english.cssTitle, english.cssHint) }
        texts.bind(cssSection.heading) { textContent = it.cssTitle }
        texts.bind(cssSection.hint) { textContent = it.cssHint }
        cssSection.body.append(HtmlTagName.code { ink(); textContent = buildCss() })

        body.append(registrationSection.root, svgSection.root, cssSection.root)
        texts {
            val copy = it
            setTitle(copy.title)
            setSummary(copy.summary)
        }
    }

    companion object : UtilsPageDefaultReference() {
        /** An icon registered from data embedded in this page — no request, no API dependency. */
        private val starIconData = js(
            """{
                body: '<path fill="currentColor" d="M12 2l3.09 6.26L22 9.27l-5 4.87L18.18 22 12 18.56 5.82 22 7 14.14l-5-4.87 6.91-1.01z"/>',
                width: 24,
                height: 24
            }""",
        )
        private val english: UtilsTexts = UtilsTexts(
            i18nLang = Langs.EN,
            title = "SVG, CSS and registration",
            summary = "`ktjs-iconify-utils` turns icon data into markup and rules, and the element accepts data " +
                "registered locally — the build-time path.",
            registrationTitle = "Registered from data",
            registrationHint = "`addIcon(\"demo:star\", data)` puts the icon in storage; `getIcon` reads it back.",
            registrationNote = "Nothing here touched the network: the data object above is the whole icon.",
            svgTitle = "Generated markup",
            svgHint = "`iconToSVG` merges the customisations, `iconToHTML` serialises the result.",
            colourLine = "stringToColor(\"#ff8800\") vs rgb(255, 136, 0)",
            emojiLine = "getEmojiSequenceFromString(\"1f600\")",
            nameLine = "stringToIcon(\"mdi:home\")",
            cssTitle = "Generated CSS",
            cssHint = "`getIconCSS` writes one rule for mask or background mode — one sheet instead of one " +
                "element per icon.",
        )
        private val chinese: UtilsTexts = UtilsTexts(
            i18nLang = Langs.ZH_HANS,
            title = "SVG、CSS 与本地注册",
            summary = "`ktjs-iconify-utils` 把图标数据变成标记和规则；元素也接受本地注册的数据，这就是构建期那条路。",
            registrationTitle = "用数据注册",
            registrationHint = "`addIcon(\"demo:star\", data)` 把图标写进存储，`getIcon` 再读回来。",
            registrationNote = "这里没有访问网络：上面那个数据对象就是整个图标。",
            svgTitle = "生成的标记",
            svgHint = "`iconToSVG` 合并定制项，`iconToHTML` 把结果序列化。",
            colourLine = "stringToColor(\"#ff8800\") 与 rgb(255, 136, 0)",
            emojiLine = "getEmojiSequenceFromString(\"1f600\")",
            nameLine = "stringToIcon(\"mdi:home\")",
            cssTitle = "生成的 CSS",
            cssHint = "`getIconCSS` 为 mask 或 background 模式写一条规则——一张表，而不是每个图标一个元素。",
        )
        private val texts: Translations<UtilsTexts> = Translations(english, chinese)
        private fun buildSvg(): SvgReport {
            val icon = getIcon("demo:star") ?: return SvgReport("(icon data unavailable)", "—", "—", "—")
            val customisations = js("({})").unsafeCast<IconifyIconCustomisations>().apply {
                width = StringOrDouble("2em")
                height = StringOrDouble("2em")
                hFlip = true
                rotate = 1.0
            }
            val built = iconToSVG(icon, customisations)

            val orange = stringToColor("#ff8800")
            val rgb = stringToColor("rgb(255, 136, 0)")
            val same = orange != null && rgb != null && compareColors(orange, rgb)
            val hex = orange?.let { colorToString(it) } ?: "null"

            val sequence = getEmojiSequenceFromString("1f600")
            val glyph = js("(codes) => String.fromCodePoint.apply(null, codes)")(sequence) as String
            val keyword = getEmojiSequenceKeyword(sequence)
            val parsed = stringToIcon("mdi:home")

            return SvgReport(
                svg = iconToHTML(built.body, built.attributes.unsafeCast<Record<String, String>>()),
                colour = "$hex · equal to rgb(255, 136, 0): $same",
                emoji = "$glyph ($keyword)",
                name = "provider=\"${parsed?.provider ?: ""}\", prefix=\"${parsed?.prefix ?: ""}\", " +
                    "name=\"${parsed?.name ?: ""}\"",
            )
        }
        private fun buildCss(): String {
            val icon = getIcon("demo:star") ?: return "(icon data unavailable)"
            return getIconCSS(icon, js("({ iconSelector: '.demo-star' })"))
        }
    }
}
