package io.github.shijianjs.ktjs.iconify.demo.page.element

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

internal class TransformationsTexts(
    override val i18nLang: Lang,
    val title: String,
    val summary: String,
    val transformTitle: String,
    val transformHint: String,
    val inlineTitle: String,
    val inlineHint: String,
) : Localized
