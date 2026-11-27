package io.github.shijianjs.ktjs.iconify.demo.page.gallery

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Everything this page says, in one language. */
internal class GalleryTexts(
    override val i18nLang: Lang,
    val title: String,
    val summary: String,
    val sectionTitle: String,
    val sectionHint: String,
    val note: String,
    val docsLink: String,
) : Localized
