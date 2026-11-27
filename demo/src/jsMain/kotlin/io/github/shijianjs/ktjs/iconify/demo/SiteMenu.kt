package io.github.shijianjs.ktjs.iconify.demo

import io.github.shijianjs.ktjs.demo.nav.DemoMenu
import io.github.shijianjs.ktjs.demo.nav.Entry
import io.github.shijianjs.ktjs.demo.nav.Group
import io.github.shijianjs.ktjs.iconify.demo.page.element.ModesPage
import io.github.shijianjs.ktjs.iconify.demo.page.element.TransformationsPage
import io.github.shijianjs.ktjs.iconify.demo.page.gallery.GalleryPage
import io.github.shijianjs.ktjs.iconify.demo.page.loader.LoaderPage
import io.github.shijianjs.ktjs.iconify.demo.page.utils.UtilsPage
import io.github.shijianjs.ktjs.dom.element.invoke

object SiteMenu {

    /** The upstream npm releases the wrappers follow; the navbar shows the Kotlin version instead. */
    const val VERSION: String = "Kotlin/JS 2.4.21"

    /** The documentation site. */
    const val DOCS_URL: String = "https://shijianjs.github.io/ktjs-iconify/"

    /** Dokka reference assembled by pagesSite next to the demo. */
    const val API_URL: String = "https://shijianjs.github.io/ktjs-iconify/api/"

    /** Source repository, linked from the navbar's link menu. */
    const val SOURCE_URL: String = "https://github.com/shijianjs/ktjs-iconify"

    /** Group ids; `SiteTexts.groupTitles` is keyed by these. */
    object Groups {
        const val ELEMENT: String = "element"
        const val START: String = "start"
        const val UTILS: String = "utils"
    }

    /** Page ids; the router keys pages by them, `SiteTexts.pageTitles` is keyed by these. */
    object Pages {
        const val LOADER: String = "loader"
        const val MODES: String = "modes"
        const val OVERVIEW: String = "overview"
        const val TRANSFORMATIONS: String = "transformations"
        const val UTILS: String = "utils"
    }

    private val start: Group = Group(Groups.START, "lucide:sparkles")

    private val element: Group = Group(Groups.ELEMENT, "lucide:component")

    private val utils: Group = Group(Groups.UTILS, "lucide:braces")

    /**
     * The site: one entry per page. Adding a page means one entry here and its titles in
     * [SiteTexts]; the sidebar, the breadcrumb and the router all derive from this list.
     */
    val menu: DemoMenu = DemoMenu(
        listOf(
            Entry(Pages.OVERVIEW, start) { GalleryPage.NAME() },
            Entry(Pages.TRANSFORMATIONS, element) { TransformationsPage.NAME() },
            Entry(Pages.MODES, element) { ModesPage.NAME() },
            Entry(Pages.UTILS, utils) { UtilsPage.NAME() },
            Entry(Pages.LOADER, utils) { LoaderPage.NAME() },
        ),
    )
}
