package com.komoui.demo

enum class WebViewSlug {
    Github,
    Documentation,
}
sealed class TopLevelRoute(val path: String) {
    object MainGraph : TopLevelRoute("main")
    object SidebarLayoutGraph : TopLevelRoute("sidebar_layout")
    object SidebarInsetGraph : TopLevelRoute("sidebar_inset")
    object SidebarOffcanvasGraph : TopLevelRoute("sidebar_offcanvas")
    object SidebarFloatingGraph : TopLevelRoute("sidebar_floating")
    object WebviewGraph : TopLevelRoute("webview/{slug}") {
        fun pathWithSlug(slug: WebViewSlug) = "webview/${slug.name}"
    }
}

sealed class MainRoute(val path: String) {
    data object HomePage : MainRoute("home")
    data object Button : MainRoute("button")
    data object Accordion : MainRoute("accordion")
    data object Alert : MainRoute("alert")
    data object AspectRatio : MainRoute("aspect-ratio")
    data object Dialog : MainRoute("dialog")
    data object Avatar : MainRoute("avatar")
    data object Badge : MainRoute("badge")
    data object Breadcrumb : MainRoute("breadcrumb")
    data object ButtonGroup : MainRoute("button-group")
    data object Calendar : MainRoute("calendar")
    data object Card : MainRoute("card")
    data object CardPlayground : MainRoute("card-playground")
    data object Carousel : MainRoute("carousel")
    data object Collapsible : MainRoute("collapsible")
    data object Chart : MainRoute("chart")
    data object Checkbox : MainRoute("checkbox")
    data object ComboBox : MainRoute("combobox")
    data object Command : MainRoute("command")
    data object DataTable : MainRoute("data-table")
    data object DatePicker : MainRoute("date-picker")
    data object DropDown : MainRoute("dropdown")
    data object Empty : MainRoute("empty")
    data object Field : MainRoute("field")
    data object HoverCard : MainRoute("hover-card")
    data object Input : MainRoute("input")
    data object InputGroup : MainRoute("input-group")
    data object InputOTP : MainRoute("input-otp")
    data object Kbd : MainRoute("kbd")
    data object MultiSelect : MainRoute("multi-select")
    data object Pagination : MainRoute("pagination")
    data object Popover : MainRoute("popover")
    data object Progress : MainRoute("progress")
    data object RadioButton : MainRoute("radio-button")
    data object ScrollArea : MainRoute("scroll-area")
    data object Select : MainRoute("select")
    data object Separator : MainRoute("separator")
    data object Sheet : MainRoute("sheet")
    data object Sidebar : MainRoute("sidebar")
    data object Sonner : MainRoute("sonner")
    data object Skeleton : MainRoute("skeleton")
    data object Slider : MainRoute("slider")
    data object Spinner : MainRoute("spinner")
    data object Switch : MainRoute("switch")
    data object Tabs : MainRoute("tabs")
    data object Textarea : MainRoute("textarea")
    data object TimePicker : MainRoute("time-picker")
    data object TriStateCheckbox : MainRoute("tri-state-checkbox")
    data object Toggle : MainRoute("toggle")
    data object Tooltip : MainRoute("tooltip")
    data object Themes : MainRoute("themes-selection")
}

sealed class SidebarRoute(val path: String) {
    data object Dashboard : MainRoute("dashboard")
    data object Project : MainRoute("project")
    data object Task : MainRoute("task")
}
