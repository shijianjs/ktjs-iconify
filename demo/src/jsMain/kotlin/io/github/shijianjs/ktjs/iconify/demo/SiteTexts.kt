package io.github.shijianjs.ktjs.iconify.demo

import io.github.shijianjs.ktjs.demo.i18n.SiteTexts as Copy
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations

object SiteTexts {

    /**
     * Every string the layout and the navigation show, in English.
     *
     * One object per language, declared once in [translations].
     */
    private val englishSite: Copy = Copy(
        i18nLang = Langs.EN,
        siteTitle = "ktjs-iconify",
        langLabel = "English",
        languageLabel = "Language",
        themeLabel = "Theme",
        docsLabel = "Docs",
        siteDocsLabel = "Documentation",
        apiLabel = "API reference",
        sourceLabel = "GitHub",
        lightLabel = "Light",
        darkLabel = "Dark",
        systemLabel = "Follow browser",
        groupTitles = mapOf(
            SiteMenu.Groups.START to "Getting started",
            SiteMenu.Groups.ELEMENT to "The element",
            SiteMenu.Groups.UTILS to "Utils and loading",
        ),
        pageTitles = mapOf(
            SiteMenu.Pages.OVERVIEW to "Overview",
            SiteMenu.Pages.TRANSFORMATIONS to "Rotate and flip",
            SiteMenu.Pages.MODES to "Rendering modes",
            SiteMenu.Pages.UTILS to "SVG, CSS and registration",
            SiteMenu.Pages.LOADER to "Load an icon by name",
        ),
    )

    private val chineseSite: Copy = Copy(
        i18nLang = Langs.ZH_HANS,
        siteTitle = "ktjs-iconify",
        langLabel = "中文",
        languageLabel = "语言",
        themeLabel = "外观",
        docsLabel = "文档",
        siteDocsLabel = "使用文档",
        apiLabel = "API 文档",
        sourceLabel = "GitHub 仓库",
        lightLabel = "亮色",
        darkLabel = "暗色",
        systemLabel = "跟随浏览器",
        groupTitles = mapOf(
            SiteMenu.Groups.START to "开始",
            SiteMenu.Groups.ELEMENT to "图标元素",
            SiteMenu.Groups.UTILS to "工具与加载",
        ),
        pageTitles = mapOf(
            SiteMenu.Pages.OVERVIEW to "概览",
            SiteMenu.Pages.TRANSFORMATIONS to "旋转与镜像",
            SiteMenu.Pages.MODES to "渲染模式",
            SiteMenu.Pages.UTILS to "SVG、CSS 与本地注册",
            SiteMenu.Pages.LOADER to "按名字加载图标",
        ),
    )

    /** The layout's strings, one entry per registered language. */
    val translations: Translations<Copy> = Translations(englishSite, chineseSite)
}
