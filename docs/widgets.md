# OrangeHRM widgets: one component and one test each

Added in December 2026. OrangeHRM 5 is a single-page app built from its own widgets (the "oxd"
design system), not plain HTML controls, which is what makes it good practice: a `<select>` is a
stack of `div`s, a date field has its own calendar, a check box is a styled `span`. Each widget has a
component in `pages/components` (built from its field label with `FormField.byLabel`) or a method on
the page that holds it, and a test in `tests/widgets`. The regression suite runs them in Chrome,
Firefox and Edge.

| Widget | Test (class.method) | Component / page | Where in OrangeHRM |
|---|---|---|---|
| Custom single-choice drop-down | `DropdownWidgetsTest.singleChoiceDropdown` | `DropdownComponent` | Admin > Users, User Role |
| Multi-select with chips | `DropdownWidgetsTest.multiSelectDropdown` | `DropdownComponent.chips()` | Leave List, Show Leave with Status |
| Autocomplete ("Type for hints...") | `AutocompleteWidgetTest.pickASuggestion` | `AutocompleteComponent` | Admin > Users, Employee Name |
| Date picker, by calendar | `DatePickerWidgetTest.pickFromTheCalendar` | `DatePickerComponent` | Leave List, From Date |
| Date picker, by typing in the field's own format | `DatePickerWidgetTest.typeADate` | `DatePickerComponent.typeDate` | Leave List, From Date |
| File upload (photo) | `FormWidgetsTest.uploadAPhoto` | `AddEmployeePage.choosePhoto` | PIM > Add Employee |
| Text boxes, switch, radio buttons | `FormWidgetsTest.switchAndRadioButtons` | `AddEmployeePage` | PIM > Add Employee, Create Login Details |
| Table sort menu | `TableWidgetsTest.sortAColumn` | `TableComponent.sortBy` | Admin > Users |
| Table select-all check box | `TableWidgetsTest.selectAllRows` | `TableComponent.selectAll` | Admin > Users |
| Modal confirmation dialog | `TableWidgetsTest.cancelTheDeleteConfirmation` | `ConfirmDialogComponent` | Admin > Users, trash button |
| Toast message | `ToastWidgetTest.noRecordsToast` | `ToastComponent` | Admin > Users, search with no result |

The login is the one the demo prints on its own login page (Admin / admin123).

## Rules for a shared demo

The OrangeHRM demo is used by many people at once and is reset now and then, so these tests:

- never press Save or Delete: they fill in, choose, open and cancel;
- read what is there (the first hint, the last row, not the logged-in Admin) instead of expecting fixed
  employees or users, because other people add and remove them;
- compare a sorted column only by its first values, because the server's sort order for odd user
  names (digits, symbols) is not Java's.

Controls OrangeHRM does not have (JavaScript alerts, frames, windows, shadow DOM, drag and drop,
hover menus, sliders, file download) are practised in the other learning repos
(project-selenium-testng-hybrid, project-pom-letcode, learn-selenium-java), which use practice sites
made for them.
