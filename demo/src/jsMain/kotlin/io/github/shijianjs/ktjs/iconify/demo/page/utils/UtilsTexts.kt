package io.github.shijianjs.ktjs.iconify.demo.page.utils

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

internal class UtilsTexts(
    override val i18nLang: Lang,
    val title: String,
    val summary: String,
    val registrationTitle: String,
    val registrationHint: String,
    val registrationNote: String,
    val svgTitle: String,
    val svgHint: String,
    val colourLine: String,
    val emojiLine: String,
    val nameLine: String,
    val cssTitle: String,
    val cssHint: String,
) : Localized
