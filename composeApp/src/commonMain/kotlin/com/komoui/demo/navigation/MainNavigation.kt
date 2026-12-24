package com.komoui.demo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.komoui.demo.MainRoute
import com.komoui.demo.pages.components.AccordionPage
import com.komoui.demo.pages.components.AlertDialogPage
import com.komoui.demo.pages.components.AlertPage
import com.komoui.demo.pages.components.AspectRatioPage
import com.komoui.demo.pages.components.AvatarPage
import com.komoui.demo.pages.components.BadgePage
import com.komoui.demo.pages.components.BreadcrumbPage
import com.komoui.demo.pages.components.ButtonGroupPage
import com.komoui.demo.pages.components.ButtonPage
import com.komoui.demo.pages.components.CalendarPage
import com.komoui.demo.pages.components.CardPage
import com.komoui.demo.pages.components.CardPlaygroundPage
import com.komoui.demo.pages.components.CarouselPage
import com.komoui.demo.pages.components.ChartPage
import com.komoui.demo.pages.components.CheckboxPage
import com.komoui.demo.pages.components.CollapsiblePage
import com.komoui.demo.pages.components.ComboBoxPage
import com.komoui.demo.pages.components.CommandPage
import com.komoui.demo.pages.components.DataTablePage
import com.komoui.demo.pages.components.DatePickerPage
import com.komoui.demo.pages.components.DropDownPage
import com.komoui.demo.pages.components.EmptyPage
import com.komoui.demo.pages.components.FieldPage
import com.komoui.demo.pages.components.HoverCardPage
import com.komoui.demo.pages.components.InputGroupPage
import com.komoui.demo.pages.components.InputOTPPage
import com.komoui.demo.pages.components.InputPage
import com.komoui.demo.pages.components.KbdPage
import com.komoui.demo.pages.components.MultiSelectPage
import com.komoui.demo.pages.components.PaginationPage
import com.komoui.demo.pages.components.PopoverPage
import com.komoui.demo.pages.components.ProgressPage
import com.komoui.demo.pages.components.RadioButtonPage
import com.komoui.demo.pages.components.ScrollAreaPage
import com.komoui.demo.pages.components.SelectPage
import com.komoui.demo.pages.components.SeparatorPage
import com.komoui.demo.pages.components.SheetPage
import com.komoui.demo.pages.components.SidebarCollectionPage
import com.komoui.demo.pages.components.SkeletonPage
import com.komoui.demo.pages.components.SpinnerPage
import com.komoui.demo.pages.components.SliderPage
import com.komoui.demo.pages.components.SonnerPage
import com.komoui.demo.pages.components.SwitchPage
import com.komoui.demo.pages.components.TabsPage
import com.komoui.demo.pages.components.TextareaPage
import com.komoui.demo.pages.components.TimePickerPage
import com.komoui.demo.pages.components.TriStateCheckboxPage
import com.komoui.demo.pages.components.TogglePage
import com.komoui.demo.pages.components.TooltipPage
import com.komoui.demo.pages.home.HomePage
import com.komoui.demo.pages.theme.ThemesPage
import com.komoui.demo.pages.theme.ThemesViewModel

@Composable
fun ComponentNavigation(
    parentNav: NavHostController,
    childNav: NavHostController,
    prefs: DataStore<Preferences>,
    modifier: Modifier,
) {
    NavHost(
        navController = childNav,
        startDestination = MainRoute.HomePage.path,
        // Keeps a sliding page from painting over a docked sidebar.
        modifier = modifier.clipToBounds()
    ) {
        opaqueComposable(MainRoute.HomePage.path) {
            HomePage(parentNav)
        }
        opaqueComposable(MainRoute.Button.path) {
            ButtonPage()
        }
        opaqueComposable(MainRoute.Accordion.path) {
            AccordionPage()
        }
        opaqueComposable(MainRoute.Alert.path) {
            AlertPage()
        }
        opaqueComposable(MainRoute.AspectRatio.path) {
            AspectRatioPage()
        }
        opaqueComposable(MainRoute.Dialog.path) {
            AlertDialogPage()
        }
        opaqueComposable(MainRoute.Avatar.path) {
            AvatarPage()
        }
        opaqueComposable(MainRoute.Badge.path) {
            BadgePage()
        }
        opaqueComposable(MainRoute.Breadcrumb.path) {
            BreadcrumbPage()
        }
        opaqueComposable(MainRoute.ButtonGroup.path) {
            ButtonGroupPage()
        }
        opaqueComposable(MainRoute.Calendar.path) {
            CalendarPage()
        }
        opaqueComposable(MainRoute.Card.path) {
            CardPage(childNav)
        }
        opaqueComposable(MainRoute.CardPlayground.path) {
            CardPlaygroundPage()
        }
        opaqueComposable(MainRoute.Carousel.path) {
            CarouselPage()
        }
        opaqueComposable(MainRoute.Chart.path) {
            ChartPage()
        }
        opaqueComposable(MainRoute.Checkbox.path) {
            CheckboxPage()
        }
        opaqueComposable(MainRoute.Collapsible.path) {
            CollapsiblePage()
        }
        opaqueComposable(MainRoute.ComboBox.path) {
            ComboBoxPage()
        }
        opaqueComposable(MainRoute.Command.path) {
            CommandPage()
        }
        opaqueComposable(MainRoute.DataTable.path) {
            DataTablePage()
        }
        opaqueComposable(MainRoute.DatePicker.path) {
            DatePickerPage()
        }
        opaqueComposable(MainRoute.DropDown.path) {
            DropDownPage()
        }
        opaqueComposable(MainRoute.Empty.path) {
            EmptyPage()
        }
        opaqueComposable(MainRoute.Field.path) {
            FieldPage()
        }
        opaqueComposable(MainRoute.HoverCard.path) {
            HoverCardPage()
        }
        opaqueComposable(MainRoute.Input.path) {
            InputPage()
        }
        opaqueComposable(MainRoute.InputGroup.path) {
            InputGroupPage()
        }
        opaqueComposable(MainRoute.InputOTP.path) {
            InputOTPPage()
        }
        opaqueComposable(MainRoute.Kbd.path) {
            KbdPage()
        }
        opaqueComposable(MainRoute.MultiSelect.path) {
            MultiSelectPage()
        }
        opaqueComposable(MainRoute.Pagination.path) {
            PaginationPage()
        }
        opaqueComposable(MainRoute.Popover.path) {
            PopoverPage()
        }
        opaqueComposable(MainRoute.Progress.path) {
            ProgressPage()
        }
        opaqueComposable(MainRoute.RadioButton.path) {
            RadioButtonPage()
        }
        opaqueComposable(MainRoute.ScrollArea.path) {
            ScrollAreaPage()
        }
        opaqueComposable(MainRoute.Select.path) {
            SelectPage()
        }
        opaqueComposable(MainRoute.Separator.path) {
            SeparatorPage()
        }
        opaqueComposable(MainRoute.Sheet.path) {
            SheetPage()
        }
        opaqueComposable(MainRoute.Sidebar.path) {
            SidebarCollectionPage(parentNav)
        }
        opaqueComposable(MainRoute.Sonner.path) {
            SonnerPage()
        }
        opaqueComposable(MainRoute.Skeleton.path) {
            SkeletonPage()
        }
        opaqueComposable(MainRoute.Slider.path) {
            SliderPage()
        }
        opaqueComposable(MainRoute.Spinner.path) {
            SpinnerPage()
        }
        opaqueComposable(MainRoute.Switch.path) {
            SwitchPage()
        }
        opaqueComposable(MainRoute.Tabs.path) {
            TabsPage()
        }
        opaqueComposable(MainRoute.Textarea.path) {
            TextareaPage()
        }
        opaqueComposable(MainRoute.TimePicker.path) {
            TimePickerPage()
        }
        opaqueComposable(MainRoute.TriStateCheckbox.path) {
            TriStateCheckboxPage()
        }
        opaqueComposable(MainRoute.Toggle.path) {
            TogglePage()
        }
        opaqueComposable(MainRoute.Tooltip.path) {
            TooltipPage()
        }
        opaqueComposable(MainRoute.Themes.path) {
            ThemesPage(viewModel<ThemesViewModel>(factory = viewModelFactory {
                initializer {
                    ThemesViewModel(
                        prefs
                    )
                }
            }))
        }
    }
}