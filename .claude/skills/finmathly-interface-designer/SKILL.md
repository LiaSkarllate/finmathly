---
name: finmathly-interface-designer
description: Use when designing, building, changing or reviewing any screen of the finmathly frontend, to apply its design system: the user-experience principles behind it (quality attributes, feedback, forms, voice and messages, accessibility), its brand, colors, typography, space, shapes, icons and motion, its components, screens and navigation, the patterns to avoid, its design tokens, and the steps an agent follows to build and review a screen.
---

# The design system of finmathly

Every screen of finmathly is built from the same decisions: how it looks, how it responds to the user, how it shows numbers, the words of its labels and messages, and how people with disabilities use it. This skill records those decisions, with the reason for each and the concepts behind them.

- [1. What a design system is](#1-what-a-design-system-is)
- [2. User experience](#2-user-experience)
  - [2.1 Quality attributes](#21-quality-attributes)
  - [2.2 Users and their tasks](#22-users-and-their-tasks)
  - [2.3 How people read and use a screen](#23-how-people-read-and-use-a-screen)
    - [2.3.1 Visual hierarchy](#231-visual-hierarchy)
    - [2.3.2 Cognitive load](#232-cognitive-load)
    - [2.3.3 Recognition rather than recall](#233-recognition-rather-than-recall)
    - [2.3.4 Familiar patterns](#234-familiar-patterns)
  - [2.4 Feedback and response time](#24-feedback-and-response-time)
    - [2.4.1 Feedback for every action](#241-feedback-for-every-action)
    - [2.4.2 Response time](#242-response-time)
    - [2.4.3 Layout shift](#243-layout-shift)
  - [2.5 Forms](#25-forms)
    - [2.5.1 Tolerant input](#251-tolerant-input)
    - [2.5.2 Defaults](#252-defaults)
    - [2.5.3 The typing pause](#253-the-typing-pause)
  - [2.6 Text and languages](#26-text-and-languages)
    - [2.6.1 Voice](#261-voice)
    - [2.6.2 Messages and notes](#262-messages-and-notes)
    - [2.6.3 Languages and formats](#263-languages-and-formats)
    - [2.6.4 Concept tips](#264-concept-tips)
  - [2.7 Accessibility](#27-accessibility)
- [3. User interface](#3-user-interface)
  - [3.1 Brand](#31-brand)
    - [3.1.1 Personality and references](#311-personality-and-references)
    - [3.1.2 Logo and product name](#312-logo-and-product-name)
  - [3.2 Color](#32-color)
    - [3.2.1 Palette and roles](#321-palette-and-roles)
    - [3.2.2 Light and dark themes](#322-light-and-dark-themes)
    - [3.2.3 Contrast](#323-contrast)
    - [3.2.4 Message colors](#324-message-colors)
  - [3.3 Typography](#33-typography)
    - [3.3.1 Typefaces](#331-typefaces)
    - [3.3.2 Type scale and weights](#332-type-scale-and-weights)
    - [3.3.3 Line height and line length](#333-line-height-and-line-length)
    - [3.3.4 Financial numbers](#334-financial-numbers)
  - [3.4 Space and layout](#34-space-and-layout)
    - [3.4.1 Spacing scale](#341-spacing-scale)
    - [3.4.2 Grouping](#342-grouping)
    - [3.4.3 Layout and responsiveness](#343-layout-and-responsiveness)
    - [3.4.4 Grid](#344-grid)
  - [3.5 Shape, icons and motion](#35-shape-icons-and-motion)
    - [3.5.1 Corners, borders and shadows](#351-corners-borders-and-shadows)
    - [3.5.2 Icons](#352-icons)
    - [3.5.3 Motion](#353-motion)
  - [3.6 Components](#36-components)
    - [3.6.1 States](#361-states)
    - [3.6.2 Affordance and click targets](#362-affordance-and-click-targets)
    - [3.6.3 Buttons and links](#363-buttons-and-links)
    - [3.6.4 Fields](#364-fields)
    - [3.6.5 Combo box](#365-combo-box)
    - [3.6.6 Message boxes](#366-message-boxes)
    - [3.6.7 Tables](#367-tables)
    - [3.6.8 Prices and calculation details](#368-prices-and-calculation-details)
    - [3.6.9 Read-only data](#369-read-only-data)
    - [3.6.10 Confirmation dialogs](#3610-confirmation-dialogs)
    - [3.6.11 Skeletons](#3611-skeletons)
    - [3.6.12 Notes](#3612-notes)
    - [3.6.13 Concept tips](#3613-concept-tips)
  - [3.7 Screens](#37-screens)
    - [3.7.1 List and record screens](#371-list-and-record-screens)
    - [3.7.2 The record screen of a security](#372-the-record-screen-of-a-security)
    - [3.7.3 The record screen of a modality](#373-the-record-screen-of-a-modality)
    - [3.7.4 The price calculation screen](#374-the-price-calculation-screen)
    - [3.7.5 The landing page](#375-the-landing-page)
    - [3.7.6 The not-found screen](#376-the-not-found-screen)
    - [3.7.7 The version history](#377-the-version-history)
    - [3.7.8 The values of an index](#378-the-values-of-an-index)
  - [3.8 Navigation](#38-navigation)
    - [3.8.1 The top bar](#381-the-top-bar)
    - [3.8.2 Home and addresses](#382-home-and-addresses)
    - [3.8.3 Leaving a screen](#383-leaving-a-screen)
    - [3.8.4 Signing in, signing out and the end of a session](#384-signing-in-signing-out-and-the-end-of-a-session)
    - [3.8.5 Access and permissions](#385-access-and-permissions)
- [4. Patterns to avoid](#4-patterns-to-avoid)
- [5. Design tokens](#5-design-tokens)
  - [5.1 Tokens in CSS](#51-tokens-in-css)
  - [5.2 Token names](#52-token-names)
- [6. How an agent builds and reviews a screen](#6-how-an-agent-builds-and-reviews-a-screen)

## 1. What a design system is

A design system is the written set of decisions that make every screen of a product look and behave as part of the same product. It also includes the parts of a screen built from those decisions, such as buttons and tables. In finmathly, for example, it decides that a price is the largest number on its screen, and that a user types every rate as a percentage.

An interface is what a person sees and uses on a screen. It has two (2) sides, and these decisions cover both. User interface design, or UI, decides how each screen looks. User experience design, or UX, decides how easily a person does what they came to do.

Without a design system, an interface is decided again on each screen, by whoever builds it. Each choice is small, but the choices drift apart: a button is green on one (1) screen and blue on another, and a rate shows two (2) decimal places in one (1) table and four (4) in the next. The user has to relearn the interface on every screen, and a reader of financial values starts to doubt whether two (2) numbers that look different mean different things.

What a design system protects is consistency: the same thing looks and works the same way everywhere. Consistency is one (1) of the [usability heuristics↗](https://www.nngroup.com/articles/ten-usability-heuristics/) of Jakob Nielsen, under the name "Consistency and standards".

This skill is the design system of finmathly. AI agents load it whenever they build or review a screen, and the person behind the agent reviews every screen against it. It follows the two (2) sides of interface design. [User experience](#2-user-experience) comes first, because it sets what the interface must achieve and for whom. [User interface](#3-user-interface) comes next, and its decisions serve those goals, from colors and letters to complete screens and the way between them.

## 2. User experience

User experience covers what a person needs from finmathly and how easily they get it, before any decision about how the interface looks.

### 2.1 Quality attributes

A quality attribute is a property that the interface must have and against which every decision is judged. The interface of finmathly has three (3), in this order of priority, so that when two (2) of them conflict, the first one wins:

1. precision: every number on a screen can be read exactly and checked. A price shows every digit that the API returns, as set in [README 3.9.2](../../../README.md#392-values-in-the-frontend). The API is the interface through which the frontend asks the services for data. The digits of a price line up with the numbers around it, and the price comes with its [calculation details](#368-prices-and-calculation-details);
2. clarity: the most important information on a screen is found at a glance, without reading everything else first. On the [price calculation screen](#374-the-price-calculation-screen), the eye goes to the price before anything else;
3. trust: the interface looks like a serious financial system, sober and consistent, so that a user believes its numbers before checking them.

Precision comes first because finmathly is a reference system: a price that cannot be checked has no value to its users. Precision and clarity conflict, for example, when a price has many decimal places. Clarity alone would show `966.66` instead of `966.662019`, because it reads faster. Precision wins, so the interface shows every digit and makes it easy to read in other ways, such as aligning the digits of a column, as explained in [3.3.4](#334-financial-numbers).

Clarity and trust conflict, for example, when a screen could give every value the same emphasis, as a printed report does. Clarity wins, so the price stands out from the rest by its size, as explained in [2.3.1](#231-visual-hierarchy).

Accessibility is not ranked among them, because it is not traded against the others. It is a requirement that every screen meets, as explained in [2.7](#27-accessibility).

### 2.2 Users and their tasks

finmathly is designed for fixed-income analysts in banks. The design assumes that they already know what a [par unit price](../../../README.md#243-par-unit-price-pu-par) (PU par) or a [day count convention](../../../README.md#222-day-count-conventions-and-holiday-calendar) is, so the interface uses the terms of the market without explaining them, except in short [concept tips](#264-concept-tips). It also assumes that what they need from the interface is to check how each price was calculated, so the interface always shows it.

Their tasks, taken from the [README](../../../README.md), are:

1. register and edit [securities](../../../README.md#211-loan-and-security), with their [events](../../../README.md#215-events-and-interest-periods);
2. register and edit [modalities](../../../README.md#232-modalities), the rules shared by a kind of security;
3. register and edit [indexes and their values](../../../README.md#224-index-and-index-values);
4. calculate the [par unit price](../../../README.md#243-par-unit-price-pu-par) (PU par) and the [unit price](../../../README.md#244-unit-price-pu-and-market-rate) (PU) of a security on a date, and [read the result](../../../README.md#26-reading-a-price-par-premium-and-discount).

The design assumes that these users work mostly on a computer, for long periods, often comparing numbers on the screen with numbers from another source, and that they also open finmathly on a phone, to check a price away from their desk. On a large screen, the design system therefore favors exact reading and density, which is many values on one (1) screen. Every screen also works well on a phone, as explained in [3.4.3](#343-layout-and-responsiveness).

### 2.3 How people read and use a screen

A person does not read a screen from top to bottom. The eye jumps to what stands out and groups what looks related, and the mind relies on what it sees and on habits from other products. The four (4) principles below describe that behavior and turn it into decisions.

#### 2.3.1 Visual hierarchy

Visual hierarchy is the order in which the eye visits the elements of a screen. It is set by differences in size, boldness, color, position and space: the element that differs most from its surroundings is seen first.

In finmathly, a screen that calculates has one (1) key figure, the value the user came for. It differs from the rest by its size, the largest of the [type scale](#332-type-scale-and-weights) after the display size, which only the heading of the landing page uses, and by the space around it, never by color. On the [price calculation screen](#374-the-price-calculation-screen), it is the price, with its calculation details below it, and when a security has two (2) prices, it is the unit price (PU), as set in [3.6.8](#368-prices-and-calculation-details). A list or a record screen has no key figure, because the user reads its rows or its fields one by one. The discarded alternative was to give every screen one (1) main element. On a list or a record screen, no single element is what the user came for.

The [accent](#321-palette-and-roles), the one strong color of finmathly, a petrol green, never makes information stand out. It marks only what the user can act on, and what is chosen or current among those, as set in [3.2.1](#321-palette-and-roles). So the [primary button](#363-buttons-and-links) says where to act, and the key figure says what to read.

Labels are smaller than the values they label and set in the [muted ink](#321-palette-and-roles), because the user looks for the value. The book [*Refactoring UI*↗](https://refactoringui.com/), by Adam Wathan and Steve Schoger, recommends this de-emphasis of labels.

The discarded alternative was to make everything equally strong, with bold labels, bold values and colored titles. Without hierarchy, every element competes for the eye, and the user has to read all of them to find the price.

#### 2.3.2 Cognitive load

[Cognitive load↗](https://www.nngroup.com/articles/minimize-cognitive-load/) is the mental effort needed to understand and use an interface. Every element on a screen adds a little, whether the user needs it or not.

finmathly reduces it in two (2) ways: (i) a screen shows only what its task needs; and (ii) the same concept always has the same name, its name in the [glossary](../../../README.md#28-glossary).

For example, a field that a [modality](../../../README.md#232-modalities) does not allow is hidden, not shown disabled. A disabled field would make the user wonder why it cannot be filled. A [note](#262-messages-and-notes) explains why the field is absent, as set in [3.7.2](#372-the-record-screen-of-a-security).

The domain has complexity of its own, such as [index factors](../../../README.md#225-index-percentage-and-index-factor) and [day count conventions](../../../README.md#222-day-count-conventions-and-holiday-calendar), and the interface cannot remove it. It can only avoid adding more.

#### 2.3.3 Recognition rather than recall

Recognizing something on the screen is easier than remembering it. Nielsen lists this as one (1) of his [usability heuristics↗](https://www.nngroup.com/articles/ten-usability-heuristics/), introduced in [1](#1-what-a-design-system-is), under the name "Recognition rather than recall".

In finmathly, the user never has to remember a value from another screen. The [record screen](#371-list-and-record-screens) of a security shows the rules of its [modality](../../../README.md#232-modalities), and the [price calculation screen](#374-the-price-calculation-screen) shows the security and the data and rules that the calculation uses, as [read-only data](#369-read-only-data). A modality or an index is chosen from a list, never typed from memory, as explained in [3.6.5](#365-combo-box).

This does not conflict with [2.3.2](#232-cognitive-load): the task needs these values, and showing them spares the user the effort of remembering them, which is also cognitive load.

#### 2.3.4 Familiar patterns

People spend most of their time in other products, so they expect a new one to work like those. This observation is called [Jakob's Law↗](https://lawsofux.com/jakobs-law/), after Jakob Nielsen, the author of the usability heuristics of [1](#1-what-a-design-system-is).

finmathly therefore uses common patterns: a table that lists records and opens a record from its row, a form with its fields in reading order, a [primary button](#363-buttons-and-links) at the end of the form, and a link that looks like a link. It invents nothing new where a common pattern serves, because a new pattern makes the user learn it before using it.

### 2.4 Feedback and response time

When the user acts, such as clicking a button, they wait for the interface to answer. A response that is missing, slow or unstable makes the user doubt the system, act twice or lose their place. The three (3) principles below set how finmathly answers each action.

#### 2.4.1 Feedback for every action

Feedback is the response of the interface to an action of the user. Without it, the user does not know whether a click worked, clicks again and may save twice.

Every action in finmathly has a visible response where the user started it: (i) a button shows that it was pressed, as set in [3.6.1](#361-states); (ii) while an action waits for the API, the user cannot start it again, and its button, such as the button that saves a security, shows the [loading state](#361-states) once the wait passes 400 milliseconds, as set in [2.4.2](#242-response-time); and (iii) the end of the action shows its result, as set in [2.6.2](#262-messages-and-notes). The response appears on the button because the eye is there when the user presses it, and the Nielsen Norman Group warns that users who miss a response far from that place [may repeat the action↗](https://www.nngroup.com/articles/indicators-validations-notifications/).

finmathly shows a result only after the API confirms it. A price or a registration that appears and then disappears would harm [trust](#21-quality-attributes) more than a short wait.

#### 2.4.2 Response time

The [Doherty Threshold↗](https://lawsofux.com/doherty-threshold/) states that productivity rises when the system responds in less than 400 milliseconds, so that neither the person nor the system waits for the other. It is named after Walter J. Doherty, who published [the study behind it↗](https://jlelliotton.blogspot.com/p/the-economic-value-of-rapid-response.html) with Ahrvind J. Thadani, at IBM, in 1982. It is an observation, not a hard limit.

finmathly takes it as the limit beyond which the user must see that the system is working. An action that waits longer than 400 milliseconds shows its [loading state](#361-states) on its button, as set in [3.6.1](#361-states). Below that, the button keeps its text, so that a fast response does not make a text flash on the button for an instant. The button refuses a second press from the first instant, as set in [2.4.1](#241-feedback-for-every-action). A [skeleton](#3611-skeletons) follows the same limit: it holds the place of the content at once, with the screen, and shows its gray shapes only after 400 milliseconds, as set in [3.6.11](#3611-skeletons).

The Nielsen Norman Group puts [about 10 seconds as the limit for keeping the attention of the user↗](https://www.nngroup.com/articles/response-times-3-important-limits/). An action that takes longer than 10 seconds changes the text of its [loading state](#361-states) to say that it is still working, such as "Still saving…", so that the user sees that the system has not frozen. The text never names a step that the system cannot confirm, such as "Almost done".

A wait that gets no response after 30 seconds, whether a button started it or not, ends with an error in a [message box](#366-message-boxes), written in the three (3) parts of [2.6.2](#262-messages-and-notes), such as, for a read, "Prices not calculated, because the server did not answer within 30 seconds. It may be busy or out of reach. Please press Enter in a field to calculate again." and, for a change, "Security may not have been saved, because the server did not answer within 30 seconds. Please reload the security to see whether it was saved before you save it again.". The frontend raises this error by itself, because there is no response from the API to read. A wait that cannot reach the API, or that gets the [status](../../../README.md#382-status-codes) 502, 503 or 504, which the load balancer returns when a service does not answer, as set in [README 3.8.8](../../../README.md#388-errors), ends with the same errors without "within 30 seconds", such as "Prices not calculated, because the server did not answer. It may be busy or out of reach. Please press Enter in a field to calculate again.". In every case, the form keeps everything the user typed, so that nothing has to be typed twice.

A response with the status 500 is not a wait without an answer: the service answered that it failed and recorded the failure, so the error says so, such as "Prices not calculated, because the service failed and recorded the failure. Please try again later.". A failed change does not tell whether it was stored before the failure, so its error says that it may not have been, as after a wait without an answer, such as "Security may not have been saved, because the service failed and recorded the failure. Please reload the security to see whether it was saved before you save it again.". Some responses can only come from a defect of the frontend, such as the status 400 or 428, a [version conflict](#371-list-and-record-screens) that names no current version, or a [problem type](../../../README.md#388-errors) that the frontend does not know. The error of such a response never shows its code or its type. It says what did not happen, followed by "because finmathly sent a request that the service could not accept. Please reload the page and try again; if it happens again, please contact support.", such as "Security not saved, because finmathly sent a request that the service could not accept. Please reload the page and try again; if it happens again, please contact support.".

Sometimes a change reaches the API but its response is lost, and the user tries again. The API never applies a change twice: a retried update fails on its version, as set in [README 3.8.7](../../../README.md#387-changes-optimistic-locking-and-idempotency), and a retried creation fails on its code, or on its index and reference date, as set in [README 4.4.2](../../../README.md#442-security) and [README 4.4.5](../../../README.md#445-index-and-index_value). In both cases, the error of the second try names who saved the record and when, as set in [3.7.1](#371-list-and-record-screens), so that the user recognizes the first try as their own.

#### 2.4.3 Layout shift

A layout shift happens when an element moves on its own after the page has appeared, because something above it loaded late. The user can lose their place, or click the wrong thing. Google measures it as [Cumulative Layout Shift↗](https://web.dev/articles/cls), one (1) of its metrics of page quality.

In finmathly, every area that waits for data reserves at least its final height beforehand. A table keeps its header and columns while its rows load, and a result keeps its place until the next one replaces it or the user changes the security, as set in [3.7.4](#374-the-price-calculation-screen). Before the first result, a dashed outline holds the top, the width and about the height of that result, as set in [3.7.4](#374-the-price-calculation-screen), and the result is the last part of its column, so nothing that the user reads moves when the result arrives. A screen that opens shows the [skeleton](#3611-skeletons) of the whole screen, which keeps the place of every part of the screen. The height is a minimum, never a fixed value, so that text enlarged by the user is not cut, as required in [2.7](#27-accessibility).

### 2.5 Forms

A form is the set of fields where the user types or chooses the values of a record, such as the fields of a security on its record screen, or the market rate and the calculation date on the price calculation screen. The three (3) principles below set what a field accepts, what value it holds before the user types, and when a typed value takes effect.

#### 2.5.1 Tolerant input

[Postel's Law↗](https://lawsofux.com/postels-law/) asks a system to be liberal in what it accepts and conservative in what it sends. In an interface, being liberal means accepting the small variations with which people type the same value, and being conservative means passing that value on in one (1) strict format.

In finmathly, a numeric field is liberal with spaces around the number and with the character of the minus sign, which may be the hyphen of the keyboard (`-`) or the minus sign of typography (`−`), because a [contractual rate](../../../README.md#223-contractual-rate-and-rate-factor), a [market rate](../../../README.md#244-unit-price-pu-and-market-rate) and an [index value](../../../README.md#224-index-and-index-values) of a daily rate can be negative. A space inside the number, as in `1 350,25`, is refused with the error of the thousands separator, because that is what it stands for. A numeric field is conservative in what it sends: the value goes to the API in the format of [README 3.9.1](../../../README.md#391-values-in-the-api-and-in-the-messages), whatever the language. A code is liberal with letters in lowercase and with spaces around it, and a name is liberal with spaces around it. The frontend sends the code in capital letters, and sends the code and the name without those spaces. It does so because a code is made only of capital letters, digits and hyphens, and neither a code nor a name may start or end with a space, as set in [README 4.6.2](../../../README.md#462-rules-that-postgresql-enforces), so the change adds nothing that the user did not type. The code turns into capitals when the user leaves its field, and not at each key, because rewriting the value while the user types would move the cursor and break a letter typed in two (2) keys, such as an accented one, and the field checks the code in capitals, so a code typed in lowercase is never shown as an error.

Being liberal never means guessing. Portuguese writes `1.350,25` and English writes `1,350.25`, so each language uses as its decimal separator the mark that the other language uses as its thousands separator. finmathly therefore shows no thousands separator, as set in [README 3.9.2](../../../README.md#392-values-in-the-frontend), and a field accepts only the decimal separator of the [language of the user](#263-languages-and-formats), the comma in Portuguese and the point in English, and rejects any other mark, the thousands separator included, with a [validation error](#262-messages-and-notes) that shows the expected format. Without this rule, `1.350`, copied from an English source into a field in Portuguese, would be read as `1350` instead of `1.35`.

#### 2.5.2 Defaults

A default is the value that a field holds before the user changes it. [People tend to keep defaults↗](https://www.nngroup.com/articles/the-power-of-defaults/), so a default must be the value that most users want.

In finmathly, a field starts empty when no value is common enough to suggest, such as the [contractual rate](../../../README.md#223-contractual-rate-and-rate-factor) and the market rate, so that the user must type it. A rate kept by mistake would produce a wrong price without the user noticing. The defaults of the record screen of a security are the suggestions that [README 4.4.2](../../../README.md#442-security) sets.

The calculation date starts empty too, for every security. The [price calculation screen](#374-the-price-calculation-screen) calculates as soon as its inputs are valid, as set in [2.5.3](#253-the-typing-pause), so a date filled beforehand would not be a suggestion: it would start a calculation that the user did not ask for, and, for a security whose index has no value for that date yet, an error that the user did not cause. With an empty date, every security behaves in the same way: the prices appear after the user types. The discarded alternative was the current date of the browser, the most common choice, which made a security whose index is a daily rate calculate when chosen while every other security waited for the user.

#### 2.5.3 The typing pause

A typed value takes effect when the user stops typing, without a button and without leaving the field. finmathly waits for a pause, a short time with no key pressed, so that it does not act on a value that the user is still typing. It has two (2) pauses, by what the value does:

1. 250 milliseconds for a search, such as "Search by code" on a list, because every part of a search text is already a valid search, and the list narrows as the user types. "Search by reference date" on the [values of an index](#378-the-values-of-an-index) waits the same 250 milliseconds, but only once its text is a whole date or month: before that it searches nothing, and its [validation error](#364-fields) waits for the pause below, as that of any other field does;
2. 750 milliseconds for any other typed value, because a number or a date is complete only at its last digit, and a slower typist pauses longer than 250 milliseconds in the middle of one. After this pause, the [price calculation screen](#374-the-price-calculation-screen) calculates, and any field with an invalid value shows its [validation error](#364-fields).

Three (3) things do not wait for the pause: (i) a validation error disappears at once when the value becomes valid; (ii) leaving the field, or pressing Enter in it, ends the pause at once, because the user has finished the value; and (iii) choosing an option in a [combo box](#365-combo-box) is complete in itself and takes effect at once.

A field that the user has not typed in shows no error, however long it stands empty, until the user presses the [primary button](#363-buttons-and-links) of its form, so that an empty form does not open full of errors. A pause checks only the value of its own field. A rule that involves more than one (1) field, such as two (2) events of the same type on the same date, is checked by the API when the user saves, as set in [2.6.2](#262-messages-and-notes).

The discarded alternatives were: (i) to show an error only when the user leaves the field, under which a user who typed an invalid market rate and waited for the prices saw nothing happen and no reason for it; (ii) to act at every key, which would show an error in the middle of every date and a price for every digit of a rate; and (iii) one (1) pause for everything, either too slow for a search or too fast for a number.

### 2.6 Text and languages

Besides numbers, what the user reads in finmathly is short text, such as labels, buttons, messages and definitions, in Portuguese or in English. The four (4) principles below set how that text is written and shown.

#### 2.6.1 Voice

The voice is the way the texts of the interface are worded, such as its labels, buttons and messages. finmathly writes in a technical and direct voice, with the terms of the [glossary](../../../README.md#28-glossary), because its users are specialists who want facts. It uses no exclamation marks and no filler words.

A label is the term of the glossary, with its unit when it has one, such as "Market rate (% p.a.)". A button names the action and its object, with the verb in its base form, such as "Save security". A label that names what the user does in a field, such as "Search by code" or "Select a security", also has its verb in the base form. In Portuguese, the base form is the infinitive, such as "Salvar título", "Buscar por código" and "Selecionar um título", and never the imperative, such as "Selecione um título", so that every label and button reads the same way. A link names the screen it opens, such as "Version history".

Every label, column, heading, option, tip and note names a concept by its term in the [glossary of the README](../../../README.md#28-glossary), always the same one, such as "maturity date" and never "maturity" alone, "truncation" and never "truncate", and "day count convention of the market rate" and never "market rate day count". A shorter form is used only where the screen leaves no doubt, such as "Values" in the title of the screen of the values of an index and in the heading "Latest values" of its record screen, since both screens show the code of the index, and never for a concept the user meets elsewhere under its full name. A note or a dialog names a field by its label, such as "index factor application", and never by a near concept, such as "index factor", so that the user finds the field it speaks of.

A label for a value that is not a concept of the glossary, such as who created a record, starts from the name of the field that holds that value in the API, which follows the data model, and puts that name in plain words in each language, as close to the field as the language allows, such as "Created by" and "Criado por" for `createdBy`. Two (2) labels depart from their field: "Last updated", the column of a list that shows both `updatedAt` and `updatedBy`, as set in [3.6.7](#367-tables); and "Sent to the calculation service", for `publishedAt`, the time at which a version was sent to the queue that takes it to the calculation service, as explained in [README 3.2.4](../../../README.md#324-synchronization-snapshots-and-the-queue), because the user never sees that queue.

In English, a concept that the Brazilian market names by an abbreviation of its Portuguese name keeps that abbreviation in parentheses after its name, wherever the name appears, such as "unit price (PU)", "par unit price (PU par)", "face value at issue (VNE)", "outstanding face value (VNe)" and "adjusted face value (VNA)", so that a reader who knows the market by its abbreviations recognizes each one, as [README 2](../../../README.md#2-business-domain-fixed-income-mathematics) does. In Portuguese, the term of the glossary already carries it, such as "Preço unitário (PU)" and "PU ao par".

A list in a text of the interface, such as on the landing page, follows the punctuation of the README: each item starts in lowercase and ends with a semicolon, and the last one ends with a period.

The [registry](../../../README.md#322-write-side-the-registry-service) uses the same seven (7) verbs on every screen, so that the same action always has the same word: (i) "Register", which opens the record screen of a new record, such as "Register security"; (ii) "Save", which sends a record, or an index value, to the API, whether it is new or changed, such as "Save security" or "Save value"; (iii) "Delete", such as "Delete modality"; (iv) "Reload", which brings back the stored version, such as "Reload security"; (v) "Open", which shows the record that an error names, such as "Open that security"; (vi) "Add" and (vii) "Remove", which add or remove a row of a part of a record, such as "Add event" and "Remove event", and take effect only when the record is saved. The messages use the past participle of the same verbs, such as "saved" and "deleted", and never a synonym, such as "created", "updated" or "corrected". This holds for messages only: a label that takes its name from a field of the API, such as "Created by" or "Updated at", keeps the word of its field, as set above.

A message starts with what happened. After an action that changes data, what happened is its outcome, as an object and a past participle, such as "Security not saved." or "Modality NTN-B deleted.", or, when a save changed nothing, that fact, such as "Nothing changed in modality LTN.". After any other action, what happened is the fact that stopped it, such as "No IPCA value for September 2026, needed for 10/15/2026.". An error then gives the reason and how to fix it, as set in [2.6.2](#262-messages-and-notes). A note starts with the state it explains, such as "LTN is a fixed-rate modality, so this security has no index.", or, when it only tells the user what to do next, with that instruction, such as "Select a security, and its prices will appear here.". A text addresses the user as "you" only when the fact is about the user, such as their account or their changes. It uses no contractions, no time or quantity word without a value, such as "moments ago" or "a few", and "Please" only in how to fix an error or in a note. No sentence starts with the product name, which is always lowercase. In Portuguese, "Please" has no counterpart: how to fix starts with its verb in the imperative, such as "Recarregue a página." for "Please reload the page.", because an interface in Portuguese states an instruction in the imperative, and a "Por favor" in every message would only lengthen it.

#### 2.6.2 Messages and notes

Besides [labels and buttons](#261-voice), the interface writes two (2) kinds of sentence for the user: (i) messages; and (ii) notes. A message reports an event, the end of an action, and goes away once it has done its job. A note explains a state of the screen, such as a field that is absent or a list that is empty, and lasts as long as that state.

A message appears when an action ends, in a [message box](#366-message-boxes), as set in [3.6.6](#366-message-boxes). An action that changes data, such as saving or deleting a record, always shows a message. It does so even when the screen then shows the record or the list, because the user must be sure that the data changed. The message of a security or an index value names the new [version](../../../README.md#431-versions), and its screen also shows that version, as set in [3.7.1](#371-list-and-record-screens) and [3.7.8](#378-the-values-of-an-index), so nothing is lost when the message goes. A modality or an index has no version to show. An action that only reads, such as calculating a [price](#368-prices-and-calculation-details), shows no message when it works, because its result is the value on the screen.

Messages have two (2) levels, so that the user knows how much a message matters before reading it: (i) information, for an action that worked, which states the fact and, when there is one, the new version, such as "Security saved as version 4."; and (ii) error, for an action that failed, stated in the three (3) parts that [README 5.3.6](../../../README.md#536-errors-defined-out-of-existence-early-failure-and-messages) sets: what happened, why, and how to fix it, which starts with "Please". An error usually comes from the API, such as "No IPCA value for September 2026, needed for 10/15/2026. The last published value is for August 2026. Please register the September value once it is published, or use a calculation date on a monthly anniversary up to 09/15/2026.". The frontend also raises one when the API does not answer, as set in [2.4.2](#242-response-time).

A validation error is a different kind of error. The frontend finds it before anything is sent, and it concerns the value of one (1) field, such as a number that the frontend cannot read, as set in [2.5.1](#251-tolerant-input), or a percentage with more decimal places than the input limit. It does not appear in a message box, but with its [field](#364-fields), as set in [3.6.4](#364-fields), whose border in the error color already says what happened. So it is one (1) short sentence that says how to fix the value, starting with its verb, such as "Type the date as month/day/year, such as 11/30/2026.", and that adds why only when the fix alone does not explain it, such as "Type at most 2 decimal places in the percentage, which make 4 decimal places as a decimal.".

The frontend checks every rule of [README 4.6](../../../README.md#46-validations) that depends only on the value of one (1) field and on settings that the screen already holds, such as the input limit of the modality, never on the value of another field: (i) its format; (ii) whether it is required; (iii) its decimal places, against the input limit of the modality; (iv) its range, such as a face value at issue (VNE) greater than 0, a rate greater than -100%, an index percentage greater than 0% or an amortization fraction greater than 0% and less than 100%; and (v) the rules of a code and of a name, such as a code of up to 30 characters and a name on a single line. So the same kind of rule always shows in the same place, at its field, as soon as the value is typed. A rule that involves more than one (1) field, another record or data that the frontend does not hold, such as an event within the term of the security or a reference date that is a business day, is checked only by the API. The API checks every value again, and when it rejects one, its error comes like any other error of the API, in a message box that names the field.

The discarded alternative was to check at the field only the format and the decimal places, which let a range be refused only after a save, in a message box, while the same range of the market rate, on a screen that calculates as the user types, had to be checked at its field. The cost of the rule is that a range lives in the API and in the frontend, so a change of a range in README 4.6 changes both.

A note appears when its state begins, such as when the user chooses a fixed-rate [modality](../../../README.md#232-modalities), and goes when the state ends, such as when a search that found nothing finds a row. Neither time nor the user removes it, because the explanation is needed as long as the screen shows what it explains. For example, "LTN is a fixed-rate modality, so this security has no index." sits in the place of the [absent index](#372-the-record-screen-of-a-security), and "The last published IPCA value is for August 2026." sits below the [calculation date](#252-defaults). How a note looks and where it sits are set in [3.6.12](#3612-notes).

A note that says why a field is absent gives the reason of that case, such as "A fixed-rate modality has no index, so, without a contractual rate, it has no source of interest: it allows no interest payment and no interest capitalization. It allows no amortization either: its securities repay the whole face value at issue (VNE) on the maturity date.", and not only the name of the rule. When a reason has more than one (1) condition, the note names every one, so that the user does not read one (1) condition as the whole rule. A note that gives a limit or a prohibition gives its reason too, whenever the README has one, so that the user does not take it for an arbitrary rule. A note below a field says only what its label and its [concept tip](#3613-concept-tips) do not, such as "Leave it empty for no limit. A limit is at least 2, so that a whole percentage fits, such as 13%, which is 0.13.".

A note has no level, because it never reports a failure. When the state it explains comes from a failure, such as a list that did not load, an error in a [message box](#366-message-boxes) reports the failure, as set in [2.4.2](#242-response-time), and the note only says what is missing. The Nielsen Norman Group draws the same line between [indicators, which are contextual and conditional, and notifications, which report events↗](https://www.nngroup.com/articles/indicators-validations-notifications/). The discarded alternative was to report a state in an information message. That message disappears once it has been read, as set in [3.6.6](#366-message-boxes), while the state is still on the screen, and would leave, for example, an empty table with nothing that says why.

Values that come from another record, such as the rules of a modality on the record screen of a security, are neither messages nor notes, even when they explain the screen: they are shown as [read-only data](#369-read-only-data).

Every message, validation error and note is written in the [text catalog](#263-languages-and-formats), in both languages, with one (1) sentence for each type of message, error or note. An error of the API comes in the standard format [Problem Details↗](https://www.rfc-editor.org/rfc/rfc9457.html), which gives its type and puts each value in its own field, as set in [README 3.8.8](../../../README.md#388-errors), and the text catalog fills the sentence of its type with those values, in the format of the language. An error that the frontend raises has its own type in the text catalog.

#### 2.6.3 Languages and formats

The interface is available in Portuguese (`pt-BR`) and English (`en-US`), as set in [README 3.9.2](../../../README.md#392-values-in-the-frontend), which also sets the format of numbers, dates and times in each language.

A date with a time, such as the column "Last updated" of a list, the audit section of a record, a version history, a message that names who saved a record, or the note at the end of a result, has one (1) format everywhere: the date and the time in the format of the language, in the time zone of the browser, as README 3.9.2 sets, followed by that time zone in parentheses, as an offset from UTC, such as "11/30/2026 6:00 PM (GMT-3)" in English and "30/11/2026 18:00 (GMT-3)" in Portuguese. Inside a sentence, the word "at" comes before the time, such as "on 11/30/2026 at 6:00 PM (GMT-3)" and "em 30/11/2026 às 18:00 (GMT-3)". The time zone is shown because two (2) users in different zones see the same moment at different times, and a time without its zone could not be compared between them.

On the first visit, the interface follows the language of the browser: Portuguese if its code starts with `pt`, and English otherwise. The user changes it with the selector of the top bar, as set in [3.8.1](#381-the-top-bar). The choice is kept for the next visits.

A change of language is handled by the frontend alone. It never calls the API and never loads the screen again: the frontend shows the data that it already holds with the texts and the formats of the new language, at once, as set in [3.5.3](#353-motion). What the user did stays as it was: (i) the values typed and not yet saved, which are shown in the format of the new language, as set in [3.6.4](#364-fields); (ii) the validation errors and the open [messages](#366-message-boxes), which are now in the new language; (iii) the parts opened on the screen; (iv) the scroll position; and (v) the focus. This works because no text that the screen shows comes from the API: a response carries values and codes, and the frontend names them in each language, as set below.

A change of language changes texts, never the layout around them:

1. every control, such as a button, a link of the navigation or an option of a selector, is as wide as its longest text in the two (2) languages, its loading texts included, as set in [3.8.1](#381-the-top-bar), except a [row button](#363-buttons-and-links), whose column keeps that width instead;
2. every column of a table keeps its width in both languages, as set in [3.6.7](#367-tables);
3. a text that wraps, such as a title, a paragraph, a note or a label, takes the lines that its new text needs, and only what follows it moves, by those lines.

The discarded alternative, for this last item, was to reserve for each of these texts the space of its longer version, which would leave empty space in the language with the shorter text.

The text of a button, except a row button, is centered in that width, so that the shorter of its two (2) texts has the same space on both sides. This includes a link drawn as a button, such as "Register security", whose text a browser would otherwise align to the left.

All visible text comes from the text catalog, the files in `frontend/src/text` that hold every text of the interface with its two (2) languages side by side, so that no screen has text written in its code and no text exists in only one (1) language. The usual name, message catalog, is not used, because here a message is only the text that reports what happened, as set in [2.6.2](#262-messages-and-notes), and the name dictionary is not used either, because a dictionary in code is any map of keys to values, and the README already has a [glossary](../../../README.md#28-glossary) of terms. Every label uses the term of the [glossary](../../../README.md#28-glossary) in its language, as set in [2.6.1](#261-voice). A code of the API, such as `BUSINESS_252`, is never shown as it comes: it has a label in each language, such as "Dias úteis sobre 252" and "Business days over 252".

#### 2.6.4 Concept tips

A concept tip is a short definition that opens next to the name of a concept of the domain. It serves a user who needs to recall a definition without leaving the screen.

Only the concepts of the [glossary](../../../README.md#28-glossary) get a tip, never an ordinary field such as a name, and every one of them gets it: a label, a heading or a column header that names a concept of the glossary has a tip the first time it appears on a screen, except a column header of a table of fields, such as the events of a security, which is hidden below the [breakpoint](#343-layout-and-responsiveness) of 896 pixels, as set in [3.6.7](#367-tables). The method of a calculation, such as how the unit price (PU) is brought to present value, is also told in a tip, next to the heading of its [calculation details](#368-prices-and-calculation-details), and never in a paragraph that every result would repeat to analysts who already know it. The text of a tip follows the definition in the README, in one (1) or two (2) sentences. When a definition changes in the README, its tip changes in the same commit.

A concept shared by every field of a group, such as the day count convention of the contractual rate and of the market rate, has one (1) tip, on the heading of the group, and not one (1) on each field, which would repeat the same definition.

How a tip opens, closes and floats is set in [3.6.13](#3613-concept-tips).

### 2.7 Accessibility

Accessibility means that people with disabilities can use the interface. This includes people who do not distinguish some colors, who see poorly or enlarge the screen, who use only a keyboard, or who touch the screen with less precision. It also includes people who use a screen reader, a program that reads the screen aloud. The reference is the [Web Content Accessibility Guidelines (WCAG) 2.2↗](https://www.w3.org/TR/WCAG22/), which has three (3) levels, A, AA and AAA, each stricter than the one before. finmathly meets level AA.

Every screen meets these requirements:

1. text contrast of at least 4.5:1, and 3:1 for what identifies a button or a field, as explained in [3.2.3](#323-contrast);
2. no information carried by color alone, as explained in [3.2.4](#324-message-colors);
3. every action [reachable with the keyboard↗](https://www.w3.org/TR/WCAG22/#keyboard), in reading order, with no place where the keyboard gets stuck, except inside an open dialog, which Esc closes;
4. a visible focus, the mark that shows where the keyboard is, never hidden under the [top bar](#381-the-top-bar) or a [message box](#366-message-boxes), as explained in [3.6.1](#361-states);
5. a [label on every field↗](https://www.w3.org/TR/WCAG22/#labels-or-instructions), with its validation error linked to it, as explained in [3.6.4](#364-fields);
6. click targets of at least 24 by 24 pixels, as explained in [3.6.2](#362-affordance-and-click-targets);
7. a layout that [works at a width of 320 pixels↗](https://www.w3.org/TR/WCAG22/#reflow) and with text [enlarged to 200%↗](https://www.w3.org/TR/WCAG22/#resize-text), as explained in [3.4.3](#343-layout-and-responsiveness) and [3.3.2](#332-type-scale-and-weights);
8. no text cut when the user [increases the spacing↗](https://www.w3.org/TR/WCAG22/#text-spacing) of lines, letters, words or paragraphs, because every height is a minimum, as explained in [2.4.3](#243-layout-shift);
9. loading states, messages and results [announced to screen readers↗](https://www.w3.org/TR/WCAG22/#status-messages) without moving the focus. A result here is the [key figure](#231-visual-hierarchy) of a calculation, or the number of rows that a search found, or the [note](#3612-notes) that it found none;
10. the [language of the page↗](https://www.w3.org/TR/WCAG22/#language-of-page) declared, and updated when the user changes it;
11. tables with header cells, headings in order, and a [title on every page↗](https://www.w3.org/TR/WCAG22/#page-titled);
12. a link that skips the top bar, and the focus moved to the title of each new screen, as explained in [3.8.1](#381-the-top-bar) and [3.8.2](#382-home-and-addresses).

Beyond level AA, finmathly also: (i) stops every movement and loop for a user who asked for less motion, as explained in [3.5.3](#353-motion); (ii) draws the focus as the AAA criterion for its appearance asks, as explained in [3.6.1](#361-states); and (iii) meets the line height and the width of the AAA criterion for blocks of text, as explained in [3.3.3](#333-line-height-and-line-length).

## 3. User interface

User interface covers how each screen looks, from the basic choices of color, letters and space to the components, the complete screens built from them and the navigation between those screens.

### 3.1 Brand

The brand of finmathly is what makes it recognizable at a glance: how it feels to use, and its logo and name. The two (2) parts below set both.

#### 3.1.1 Personality and references

The personality of a brand is the set of qualities that a person should feel when using the product. finmathly should feel precise, sober, trustworthy and checkable, like a reference document of the market: it shows how it reached every number, and never asks to be believed. It is never playful or decorative, and never cold: sober means few elements and plain words, not unclear ones. The voice carries the same personality, as set in [2.6.1](#261-voice). The personality follows from the [quality attributes](#21-quality-attributes).

The design system draws on two (2) references, as inspiration and never as a copy:

1. the Financial Times, for its tinted paper background instead of pure white, its dense tables with thin [rules](#321-palette-and-roles) (rule is the printing term for a thin line), and its restrained use of color. finmathly does not use its paid typefaces or its salmon tint, which belong to the identity of the Financial Times;
2. the [Swiss Style↗](https://en.wikipedia.org/wiki/International_Typographic_Style), also called the International Typographic Style, for its simple letters without [serifs](#331-typefaces), its hierarchy through size and boldness, and its white space.

The discarded alternative was the bright and rounded look of consumer apps, which would make a reference system look like a game.

#### 3.1.2 Logo and product name

The logo is a square in `#0F5C57` with the letters `fm` in white, in [IBM Plex Mono SemiBold](#331-typefaces). It is the file [`docs/logo.svg`](../../../docs/logo.svg), with its letters drawn as shapes rather than typed as text, so that it looks the same everywhere, even where IBM Plex is not installed. It is always used from that file, never redrawn or retyped: the frontend serves the file itself, at `/logo.svg`, and every place that shows the logo loads it from there.

The logo is fixed: it has the same colors in the [light and the dark theme](#322-light-and-dark-themes), so that the brand has one (1) appearance. It is also the icon of the browser tab, and finmathly does not control the theme of the browser around that tab. The logo is therefore the only element of the interface whose colors are written directly in it, instead of coming from the theme through a [design token](#51-tokens-in-css).

Next to the logo, the interface writes the product name, `finmathly`, always in lowercase, as text in [IBM Plex Sans SemiBold](#331-typefaces), at the [body size](#332-type-scale-and-weights), in the [ink](#321-palette-and-roles) of the theme. When the logo appears next to the product name, it is hidden from screen readers, so that they do not read the name twice.

### 3.2 Color

Color in finmathly does few jobs, and each color has one (1): (i) to separate the page background from what stands out on it, such as fields and panels; (ii) to mark what the user can act on; and (iii) to tell the level of a message. The four (4) parts below set the colors and the rules that keep them readable in both themes.

#### 3.2.1 Palette and roles

A palette is the closed set of colors of a product. Each color in it has a role, a job it does on every screen, and no color is used outside its role. A closed palette keeps every screen consistent and keeps the meaning of each color stable. A new color enters the palette only as a new role, recorded here, with its contrast calculated as in [3.2.3](#323-contrast).

The names of the roles recall printing: the paper is the page, the ink is the text, and a rule is the thin line that separates rows or areas, as in a printed table. finmathly has two (2) themes, light and dark, explained in [3.2.2](#322-light-and-dark-themes), and each role has a value in each, written as a hexadecimal code, the usual notation of colors on the web:

| Role | Light | Dark | Use |
| --- | --- | --- | --- |
| Paper | `#FAF7F2` | `#1A1917` | Background of the page and of an information message box |
| Surface | `#FFFFFF` | `#22211E` | Background of fields, panels, dialogs, concept tips, the list of a combo box and the menu of the top bar |
| Ink | `#1F1D1A` | `#EDE9E2` | Text and numbers |
| Muted ink | `#5E5A53` | `#A8A39A` | Labels, secondary text, notes, the icon of a button with only an icon, at rest, and the left border of an information message box |
| Rule | `#DDD7CD` | `#3A3833` | Thin rules between rows and around what floats above the page or has the surface background, and skeletons |
| Strong rule | `#1F1D1A` | `#EDE9E2` | Rule under a table header, border of a field and of the active option of a combo box, and the dashed outline that holds the place of a result |
| Accent | `#0F5C57` | `#5FB8AE` | Links outside the navigation, buttons, the button of a concept tip, the focus and the bar beside or under what is chosen or current |
| Soft accent | `#E4EFED` | `#1F3330` | Background of what is under the mouse, and of the active option of a combo box, as set in [3.6.1](#361-states) |
| Accent hover | `#0A4440` | `#86CEC5` | Fill of the primary button, color of a link, of the text of a row button and of the icon of a concept tip, all under the mouse |
| Text on accent | `#FFFFFF` | `#1A1917` | Text on the accent and on the accent hover |
| Error | `#A3261D` | `#F08A7E` | Word, text and border of an error |
| Soft error | `#F7E3E0` | `#3A2220` | Background of an error message box |
| Backdrop | `#1F1D1A` at 40% opacity | `#000000` at 60% opacity | Layer that covers the screen behind a dialog, and the shadow of a dialog |

The paper is warm, slightly yellow, rather than pure white, to recall printed financial reports. Forms and tables sit directly on it, as in a printed report, and the white surface is kept for what must stand out from the page: fields, [panels](#342-grouping) and what floats above the page. The discarded alternative was a white surface under every form and table, which would turn each one into a card, a box drawn around a block of content, as explained in [4](#4-patterns-to-avoid).

The accent, a deep petrol green, is the only strong color. A dark green of low saturation reads as ink rather than as a signal, so it marks what can be acted on without competing with the numbers. It is used only for what the user can act on: (i) links, except those of the navigation, which keep the ink, as set in [3.6.1](#361-states); (ii) the fill of the primary button; (iii) the border and the text of the [secondary button](#363-buttons-and-links), the text of a [row button](#363-buttons-and-links), and the button of a [concept tip](#3613-concept-tips); (iv) the focus; and (v) the bar that marks, among those, what is chosen or current: under the chosen option of a [selector](#363-buttons-and-links) and the current link of the [navigation](#381-the-top-bar). The discarded alternatives were navy blue, common to almost every bank, and burgundy, too close to the color of an error.

Seen as a whole, the palette has three (3) colors: (i) the paper, with the surface; (ii) the ink, with the muted ink and the rules, its lighter tones; and (iii) the accent. The error is not a fourth color of the composition, but a signal, which appears only when something fails, as set in [3.2.4](#324-message-colors). The share of each color on a screen follows from its content, never from a fixed proportion such as the [60-30-10 rule↗](https://www.livingetc.com/ideas/60-30-10-rule) of interior decoration, 60% for a dominant color, 30% for a secondary one and 10% for an accent. Such a rule would add color where the content needs space.

finmathly has no second strong color, not even for its brand. The accent works because it is the only element that differs from the neutral page, and what differs from everything around it is what the eye finds and remembers, an observation called the [Von Restorff effect↗](https://lawsofux.com/von-restorff-effect/). Three (3) alternatives were discarded. (i) An antique gold, a brass or an ocher. On the light paper, these read as gold only below the contrast required for text, and a user who does not distinguish red from green sees them almost as the error color. Next to the green, they also recall the colors of the flag of Brazil, which [became a political emblem↗](https://www.npr.org/2022/11/24/1138956878/brazil-world-cup-brazilian-yellow-soccer). (ii) An oxblood, in the same hue family as the error. (iii) A slate blue, which a user who does not distinguish blue from yellow sees as the accent.

A financial value is never colored by its meaning. A [premium or a discount](../../../README.md#26-reading-a-price-par-premium-and-discount) is written in words, never shown in green or red, because a color that means good or bad would compete with the accent and add a judgment that the system does not make.

#### 3.2.2 Light and dark themes

A theme is a full set of values for the palette. finmathly has two (2): a light theme and a dark theme, with the same roles and different values, as listed in [3.2.1](#321-palette-and-roles). The dark theme exists because some users set their operating system to dark, above all in dim rooms, and a light page would then glare among their other windows.

On the first visit, the interface follows the theme of the operating system. The user changes it with the selector of the top bar, as set in [3.8.1](#381-the-top-bar). The choice is kept for the next visits. A change of theme changes only the colors: the frontend swaps the values of the [tokens](#5-design-tokens), so nothing is drawn again, nothing moves and the API is not called. The page also declares its theme to the browser with the CSS property [`color-scheme`↗](https://developer.mozilla.org/en-US/docs/Web/CSS/Reference/Properties/color-scheme), so that what the browser draws itself, such as scroll bars, follows the theme too.

The dark values are not an inversion of the light ones. Each was chosen to keep the contrast of [3.2.3](#323-contrast), and the [accent](#321-palette-and-roles) becomes lighter in the dark theme so that it remains visible on the dark paper.

#### 3.2.3 Contrast

Contrast is the difference in brightness between a text and its background. Low contrast makes text hard to read, above all for people who see poorly and for anyone in front of a bright window. [WCAG↗](https://www.w3.org/TR/WCAG22/) measures it as a ratio from 1:1, no difference, to 21:1, black on white, and requires [at least 4.5:1 for normal text↗](https://www.w3.org/TR/WCAG22/#contrast-minimum).

Every pair of text and background that the interface draws, listed below, meets 4.5:1, in both themes. The table gives the ratio of each pair, calculated with the [formula of WCAG↗](https://www.w3.org/TR/WCAG22/#dfn-contrast-ratio). Each name is a role of the palette in [3.2.1](#321-palette-and-roles), such as ink for text and paper for the page, and each number is the ratio to 1, so 15.73 means 15.73:1:

| Text on background | Ratio in the light theme | Ratio in the dark theme |
| --- | --- | --- |
| Ink on paper | 15.73 | 14.52 |
| Ink on surface | 16.81 | 13.31 |
| Muted ink on paper | 6.42 | 7.00 |
| Muted ink on surface | 6.86 | 6.42 |
| Muted ink on soft accent | 5.83 | 5.32 |
| Muted ink on soft error | 5.56 | 5.86 |
| Accent on paper | 7.31 | 7.49 |
| Accent on surface | 7.81 | 6.86 |
| Accent on soft accent | 6.65 | 5.69 |
| Text on accent | 7.81 | 7.49 |
| Text on accent hover | 10.97 | 9.74 |
| Accent hover on paper | 10.27 | 9.74 |
| Accent hover on surface | 10.97 | 8.93 |
| Accent hover on soft accent | 9.34 | 7.40 |
| Ink on soft accent | 14.31 | 11.02 |
| Ink on soft error | 13.63 | 12.14 |
| Error on paper | 6.89 | 7.23 |
| Error on soft error | 5.97 | 6.04 |
| Error on surface | 7.36 | 6.63 |

For what is not text, WCAG requires [at least 3:1 for what shows that something is a button or a field↗](https://www.w3.org/TR/WCAG22/#non-text-contrast), such as the border of a field. The border of a field uses the strong rule, which sits between the paper around the field and its surface fill, so it meets 3:1 against both: 15.73:1 against the paper and 16.81:1 against the surface in the light theme, and 14.52:1 and 13.31:1 in the dark theme. These pairs are not text, so they are not in the table above.

The thin rule has a ratio to the paper of 1.34:1 in the light theme and 1.50:1 in the dark theme, below 3:1. It is allowed because it only separates rows and areas and shows no button or field.

#### 3.2.4 Message colors

Only one (1) level of [message](#262-messages-and-notes) has a color of its own: the error, in brick red, the error role of the palette. finmathly has no warning level, and no success color, because a green would be confused with the [accent](#321-palette-and-roles). A success is an information message, in neutral colors, such as "Security saved as version 4.".

Color never carries meaning alone, as [WCAG requires↗](https://www.w3.org/TR/WCAG22/#use-of-color). In a [message box](#366-message-boxes), the error color comes with the word "Error" and a border, and below a field, with the sentence of the [validation error](#364-fields), which says what is wrong. So a user who does not distinguish red from green still knows that it is an error.

### 3.3 Typography

Typography is the choice and arrangement of letters: which typefaces, in which sizes, weights and spacing. In finmathly, most of what a user reads is numbers and short labels, so typography is chosen first for numbers. The four (4) parts below set the typefaces, the type scale and weights, line height and line length, and the way financial numbers are set.

#### 3.3.1 Typefaces

A typeface is a family of letters with a common design, such as IBM Plex. It comes in members with different designs, such as Sans and Mono, and each member comes in weights, the technical name for the boldness of its letters, from thin to bold. One (1) weight of one (1) member, such as IBM Plex Mono SemiBold, is a font.

finmathly uses two (2) members of [IBM Plex↗](https://github.com/IBM/plex), which is free to use under the [SIL Open Font License↗](https://openfontlicense.org/):

1. IBM Plex Sans, for all text and numbers, except the two (2) uses of Mono below. Its letters have no serifs, the small strokes at the ends of letters, which suits the [Swiss Style](#311-personality-and-references), and its digits, from 0 to 9, all have the same width, as explained in [3.3.4](#334-financial-numbers);
2. IBM Plex Mono, a monospaced member, in which every character has the same width. It sets only two (2) things: (i) identifiers, such as the code of a security; and (ii) the decimal reference of a rate or percentage field, as explained in [3.6.4](#364-fields). The letters of the logo were drawn from it, as set in [3.1.2](#312-logo-and-product-name).

A financial value on display, other than the decimal reference of a field, is never set in Mono. Mono gives the decimal separator the full width of a digit, which leaves gaps inside a long number. The discarded alternatives were: (i) a pairing with a serif typeface for titles, which would give the look of a magazine that the design system avoids; and (ii) the system typeface of each computer, which looks different on each one and gives the default look of many products. IBM Plex has a Sans and a Mono drawn as one (1) family, covers the accents of Portuguese, and draws digits of the same width by default, so one (1) family serves text, numbers and identifiers.

#### 3.3.2 Type scale and weights

A type scale is the short, fixed list of text sizes that a product uses, and every text on every screen takes one (1) of them.

A scale does two (2) things: (i) it keeps sizes that are almost equal, such as 13 and 14 pixels, from appearing side by side, where they would look like a mistake; and (ii) it makes the size of a text tell its importance, as required by [visual hierarchy](#231-visual-hierarchy), so that the larger the text, the more it matters.

The table gives each role of text its size, in pixels (px), and its weight. A figure is a number shown on its own, outside a table, such as a price, and the [key figure](#231-visual-hierarchy) is the main value of a screen, as set in [2.3.1](#231-visual-hierarchy). The number after each weight is its value in CSS, where 400 is normal text and 700 is bold.

| Role | Size | Weight |
| --- | --- | --- |
| Display, only on the [landing page](#375-the-landing-page) | 40px | SemiBold (600) |
| Key figure, such as the unit price (PU) | 28px | Medium (500) |
| Page title | 24px | SemiBold (600) |
| Secondary figure, such as the par unit price (PU par) next to the unit price (PU) | 20px | Medium (500) |
| Section title | 16px | SemiBold (600) |
| Body text, form fields and buttons | 16px | Regular (400) |
| Table cells | 14px | Regular (400) |
| Labels | 12px | Medium (500) |
| Notes, validation errors and decimal references | 12px | Regular (400) |
| Table headers | 12px | SemiBold (600), uppercase |

Form fields are 16px because, below that size, [Safari on the iPhone enlarges the page↗](https://css-tricks.com/16px-or-larger-text-prevents-ios-form-zoom/) when the user taps a field. A field keeps that size inside a [table](#367-tables) too, with the list of its [combo box](#365-combo-box), although the cells of a table are 14px. Labels, notes, validation errors and table headers share 12px and differ by weight, by uppercase and, for a validation error, by its [color](#321-palette-and-roles), and a decimal reference, also 12px, differs by its member of the [typeface](#331-typefaces), Mono.

Every browser has a setting for the size of text, which is 16px unless the user changes it, for example to read more comfortably. finmathly follows that setting.

For that, the code does not write the sizes in pixels, but in rem, a unit that means a number of times the text size of the browser. By default, 1rem is 16px, so the 12px of a label is written 0.75rem. If the user sets the browser to 20px, 1rem becomes 20px, the label becomes 15px, and every size of the scale grows in the same proportion.

Only three (3) weights are used: (i) Regular for text and numbers; (ii) Medium for figures, labels, the price that ends each part of the [calculation details](#368-prices-and-calculation-details) and the word that names the level of a [message box](#366-message-boxes); and (iii) SemiBold for the display, titles, section titles, table headers and the product name. More weights would create differences too small for the eye to notice.

Uppercase is used only for table headers, which are short, because a long text in uppercase reads slower. Letters in uppercase also look crowded, so the headers get a little extra space between letters, 6% of the size. [*Practical Typography*↗](https://practicaltypography.com/letterspacing.html), by Matthew Butterick, recommends between 5% and 12% for uppercase, and says that this space matters more at small sizes, such as the 12px of these headers. finmathly stays near the bottom of that range, so that a header stays narrow above its column of numbers and breaks in fewer lines.

#### 3.3.3 Line height and line length

Two (2) measures decide how comfortably a paragraph reads. Line height, also called leading, is the vertical distance from one (1) line of text to the next. Line length is the number of characters on one (1) line, spaces included.

When lines are too close, they blur into each other. When they are too long, the eye has a long way back from the end of one (1) line to the start of the next, and easily lands on the wrong one.

Line height is given as a multiple of the size of the text, so that it grows with the text. A line height of 1.5 on a text of 16px puts 24px from one (1) line to the next. finmathly uses three (3) values:

1. body text, such as messages and tips, has 1.5, the most comfortable for reading a paragraph;
2. table cells have 1.4, a little tighter, so that more rows fit on the screen;
3. titles and figures have 1.2, the tightest, because they rarely take more than one (1) line, and the space between lines only matters when there are several.

A paragraph, such as a message or a tip, is at most 65 characters wide. [*Practical Typography*↗](https://practicaltypography.com/line-length.html) recommends an average between 45 and 90 characters, including spaces, because shorter lines are more comfortable to read.

The line height and the width of body text also meet two (2) of the requirements of the [WCAG criterion for blocks of text↗](https://www.w3.org/TR/WCAG22/#visual-presentation): a line spacing of at least 1.5 and a width of at most 80 characters. That criterion is at level AAA, above the AA that finmathly is required to meet.

#### 3.3.4 Financial numbers

Numbers are the main content of finmathly. Four (4) rules make them exact and easy to compare: (i) the digits of a column line up; (ii) a numeric column is aligned to the right; (iii) a value shows every digit, unchanged; and (iv) a rate or a percentage is shown as a percentage. The paragraphs below explain each one.

The first rule is that the digits of a column line up. In a column of numbers, the eye compares units with units and tens with tens. That works only when every digit, from 0 to 9, has the same width, so that a 1 takes as much room as an 8. Such digits are called tabular figures. [IBM Plex Sans↗](https://github.com/IBM/plex) already draws its digits this way. The code still asks for them, with the CSS property [`font-variant-numeric: tabular-nums`↗](https://developer.mozilla.org/en-US/docs/Web/CSS/Reference/Properties/font-variant-numeric), so that they also line up if the browser has to show another typeface.

The second is that a numeric column is aligned to the right, as in a sum written on paper, so that units fall under units. When the values of a column have the same number of decimal places, their decimal separators also fall under each other.

The third is that a value shows every digit that the API returns, unchanged, as set in [README 3.9.2](../../../README.md#392-values-in-the-frontend), and the frontend never rounds, cuts or recalculates it. The code keeps this rule by working on the text that the API returns, and never on a JavaScript number, because converting a value to a JavaScript number could change its last digits. To show a value, it only replaces the decimal point of that text with the decimal separator of the language. The discarded alternative was [`Intl.NumberFormat`↗](https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/NumberFormat/NumberFormat), the formatter of numbers of the browser. By default it keeps at most three (3) decimal places and drops the zeros at the end, so that `1000.00` would show as `1,000`, and the code would have to tell it, for each value, how many places to keep and to show no thousands separator.

Three (3) changes of form are allowed, because they keep the value, as README 3.9.2 lists them: (i) the decimal separator of the language; (ii) a rate or a percentage shown as a percentage, as set in the fourth rule below, with two (2) places less than its decimal form; and (iii) before sending, the zeros at the left of the integer part dropped, which carry no value, so 007.50 is saved and shown again as 7.50.

A value of the input, any value that the user types, such as the face value at issue (VNE), a contractual rate, an amortization fraction or a market rate, comes from the API as the user typed it, so a market rate typed as 10.5 shows as 10.5%, in the field and on every screen, and a field never adds or removes a decimal place of what the user types. A value of the intermediate stage or of the output, which nobody types, comes from the API with all the places of its [cut rule](../../../README.md#25-cut-rules), completed with zeros, as set in README 2.5.2 and 3.9.1, so a unit price (PU) cut at six (6) places shows as 1004.570000. The zeros show the rule that was applied, so that the user does not take a price cut at six (6) places for one cut at two (2). The discarded alternative was to complete a typed value with zeros up to the [input limit](../../../README.md#252-input-limit-intermediate-cut-rule-and-output-cut-rule), which would show the user a value that they did not type.

The fourth is that a rate or a percentage is shown and typed as a percentage, such as 13.5%, as set in [README 3.9.2](../../../README.md#392-values-in-the-frontend), while the API works with decimals, such as 0.135. The label of a rate gives its period, `% p.a.` in English and `% a.a.` in Portuguese, both meaning per year, because every rate is an [effective annual rate](../../../README.md#221-compound-interest-and-effective-annual-rates). The [index percentage](../../../README.md#2251-index-percentage-and-period-factor), which has no period, has only `%`.

Some financial interfaces set the last decimal places smaller or lighter, to bring the integer part forward. finmathly does not, because the user checks exactly those last digits, and [precision](#21-quality-attributes) comes first.

### 3.4 Space and layout

Empty space is as much a part of a screen as its text and its colors: the space around an element tells what belongs together and where one (1) part ends and the next begins. The four (4) parts below set the distances between elements, the way space groups them, the way a screen adapts to its width, and the grid on which its parts start and end.

#### 3.4.1 Spacing scale

A spacing scale is the short, fixed list of distances that may separate the elements of a screen, as the [type scale](#332-type-scale-and-weights) is for text sizes. finmathly uses seven (7): 4, 8, 12, 16, 24, 32 and 64 pixels, the last one only in two (2) places: (i) between the parts of the [landing page](#375-the-landing-page); and (ii) between the content of a screen and its [footer](#343-layout-and-responsiveness), which holds nothing that the user needs while working.

With a scale, the same relation has the same distance on every screen. A [rule](#321-palette-and-roles), the thin line that separates two (2) blocks, has the same space above it and below it, so that it never looks closer to one (1) of them. A label sits 4 pixels above its field, two (2) fields are 16 pixels apart, and two (2) sections of a form are 32 pixels apart. The larger the distance, the weaker the relation, as explained in [3.4.2](#342-grouping).

The book [*Refactoring UI*↗](https://refactoringui.com/) recommends such a system of distances.

#### 3.4.2 Grouping

[Gestalt psychology↗](https://en.wikipedia.org/wiki/Gestalt_psychology) is a school of psychology, born in Germany and Austria in the early twentieth century, that studied how people perceive what they see as organized wholes, rather than as separate parts.

Its laws describe three (3) cases in which people see elements as a group:

1. [proximity↗](https://lawsofux.com/law-of-proximity/): elements close to each other look related;
2. [common region↗](https://lawsofux.com/law-of-common-region/): elements inside the same area, such as a box, look related;
3. [similarity↗](https://lawsofux.com/law-of-similarity/): elements that look alike seem to have the same role.

finmathly groups by proximity first, because space groups without adding anything to the screen. The label of a field is closer to its field than to the field above, and the sections of a form are farther apart than the fields inside them, as set in [3.4.1](#341-spacing-scale).

It groups by common region only where space is not enough, with a panel: an area with the [surface](#321-palette-and-roles) background, a thin rule around it and 24 pixels of space inside it on every side, such as a result of the price calculation. The first and the last element inside a panel add no space of their own, so that the space inside is the same at the top and at the bottom. A panel adds lines and color to the screen, so it is used sparingly, as explained in [4](#4-patterns-to-avoid).

It groups by similarity always: elements with the same role, such as all the values of a column, look the same, and elements with different roles look different.

#### 3.4.3 Layout and responsiveness

The layout of a screen is the arrangement of its areas. Every screen of finmathly has three (3): a [top bar](#381-the-top-bar), a content area below it, and a footer at the end of the page. The footer is never above the bottom of the window: when the content is shorter than the window, the content area grows and the footer sits at the bottom of the window, and when the content is longer, the footer comes after it. The discarded alternative was a footer fixed to the bottom of the window, like the top bar, which would take, on every screen, height that tables need, for information that the user rarely reads.

The page always keeps the space of the scroll bar, with the CSS property [`scrollbar-gutter`↗](https://developer.mozilla.org/en-US/docs/Web/CSS/Reference/Properties/scrollbar-gutter), so that the content does not move sideways when a longer screen, or a [skeleton](#3611-skeletons) that gives way to fewer rows, makes the scroll bar appear or disappear. It keeps that space only on the right, where the scroll bar is, with the value `stable`, so that the margins of the page have the same width on both sides of the content, up to the scroll bar. A screen that does not scroll therefore shows the space kept as a blank strip on the right, as wide as the scroll bar. A phone, and any system whose scroll bar floats over the content, keeps no space, so there both margins are the margin of the page alone. The discarded alternative was the value `stable both-edges`, which keeps the same space on the left too: it evened out a screen that does not scroll, but left a blank strip on the left of every screen that scrolls, which are most of them, and took the width of the scroll bar from the tables at 896 pixels, the breakpoint set below, where the list of securities no longer fit.

The content area holds the screen itself. It is at most 1,180 pixels wide and centered on a large monitor, so that the eye does not have to cross the whole monitor to follow a row. On each side of it, the page keeps a margin of 5% of the width of the window, and never less than 16 pixels, so that the content never touches the edge of a phone. The top bar above it is set in [3.8.1](#381-the-top-bar).

The footer is one (1) line in the [muted ink](#321-palette-and-roles), at the size of notes, below a thin rule, at the end of every screen, the landing page included. It holds: (i) the version of finmathly, such as "finmathly 0.3.0", one (1) number for the whole system, as set in [README 3.7.3](../../../README.md#373-version-numbers-of-builds-and-releases), which the frontend knows from its own build; (ii) the license under which the code is released; and (iii) the link "Source code on GitHub", to the repository of the project. It holds no phrase of effect, such as "made with love", which the [voice](#261-voice) rules out.

Responsiveness is the ability of a layout to adapt to the width of the screen. finmathly is a web application, and every screen works well from a width of 320 pixels, the width of a small phone, up to a large monitor.

The width at which a layout changes is called a breakpoint, and finmathly has one (1), at 896 pixels, the narrowest width at which two (2) columns of fields keep a comfortable width. From 896 pixels up, the fields of a form sit in two (2) columns. Below 896 pixels:

1. the fields of a form stack in one (1) column;
2. a table becomes a list of blocks, one (1) for each row, as set in [3.6.7](#367-tables), so that nothing is wider than the screen.

The top bar does not follow this breakpoint: it hides its controls one (1) group at a time, as the width runs out, as set in [3.8.1](#381-the-top-bar). The discarded alternatives were: (i) a breakpoint at 720 pixels, below which two (2) columns of fields no longer fit; and (ii) one (1) breakpoint for the whole page at the width that the top bar needs, about 1,200 pixels in Portuguese, which hid every control of the bar at once on a screen that still had room for most of them.

#### 3.4.4 Grid

A grid is a set of invisible columns on which every part of a screen starts and ends. The [Swiss Style](#311-personality-and-references) made it its main tool, as Josef Müller-Brockmann describes in [*Grid Systems in Graphic Design*↗](https://en.wikipedia.org/wiki/Josef_M%C3%BCller-Brockmann): parts that share an edge read as one (1) order, and the eye finds each value where it found the one before. The Gestalt law of [similarity↗](https://lawsofux.com/law-of-similarity/), set in [3.4.2](#342-grouping), works on position too: values on the same line look related.

From 896 pixels up, the breakpoint of [3.4.3](#343-layout-and-responsiveness), the content area has twelve (12) columns, with gutters of 24 pixels between them. Every part spans a whole number of columns:

1. a field of a form, as on a record screen or on the [values of an index](#378-the-values-of-an-index), spans six (6), so that a form has two (2) columns, and a value of [read-only data](#369-read-only-data) on a record screen spans six (6) too, because it keeps the place of the field that it stands for, as set in [3.6.9](#369-read-only-data). The button of the form of the values of an index starts the row below its fields, on the left edge;
2. a search field and a filter of a list, such as "Search by code" and "Search by modality", span three (3), so that four (4) of them fill a row, as set in [3.7.1](#371-list-and-record-screens), and so does "Search by reference date";
3. the landing page and the price calculation span five (5) for their text or inputs and seven (7) for their result, so that each number of the payment schedule fits one (1) line at the widest cut rule, as set in [3.6.8](#368-prices-and-calculation-details), [3.7.4](#374-the-price-calculation-screen) and [3.7.5](#375-the-landing-page). The security of the price calculation and the data and rules below it take the whole five (5) columns of the inputs, one (1) value per line, and the two (2) fields of the calculation share them in two (2) columns.

Because six (6) is twice three (3), the edges of a form of two (2) columns fall on the edges of a row of four (4) filters, so the two (2) kinds of rows line up on the same screen. A [note](#3612-notes) in the place of a field takes the columns of that field.

Inside a [panel](#342-grouping), such as a result, the same rule applies to the width inside the panel: its header and its figures share columns of at least 12 rems, as many as fit in the panel, so that the same result fits the seven (7) columns of the landing page and of the price calculation and the width of a phone. A space on the right of the header and of the figures stays free for the logo of the result.

The title of every screen and the buttons beside it share one (1) line as high as the [primary button](#363-buttons-and-links), with the title centered on it and the line below the title under both, so that the buttons sit at the same height on every screen and never move between a list and its records. When a title of fixed text and its buttons do not fit one (1) line, as on a phone, the buttons go down to a line of their own, as set in [3.6.11](#3611-skeletons). These buttons end on the right edge of the content area, and so does the button that deletes a record, as set in [3.7.1](#371-list-and-record-screens).

Below 896 pixels, every part takes the whole width, except the header and the figures of a result, which keep their columns of at least 12 rems, as many as fit, as set above, which on a phone is one (1).

### 3.5 Shape, icons and motion

Beyond color, letters and space, a screen is also made of shapes, small images and changes over time. finmathly keeps all three (3) to a minimum, in keeping with its sober [personality](#311-personality-and-references), and the three (3) parts below set them.

#### 3.5.1 Corners, borders and shadows

The shape of an element is set by three (3) things: (i) its corners; (ii) its border; and (iii) its shadow. The corners can be square or rounded. The border is the line around the element. The shadow is a soft dark area below the element, which makes it look raised above the page.

The roundness of a corner is measured by its radius: the larger the radius, the rounder the corner. Fields and buttons have a radius of 2 pixels, so their corners are almost square. Every other element, such as a panel, a [dialog](#3610-confirmation-dialogs) or a [message box](#366-message-boxes), has square corners. Square shapes recall printed reports and tables, as in the [references](#311-personality-and-references). The discarded alternative was large rounded corners, common in consumer apps, which would soften the sober look that the [personality](#311-personality-and-references) asks for.

Every [rule](#321-palette-and-roles), the printing term for a thin line, and every border is 1 pixel wide, except: (i) the left border of a message box, 4 pixels wide, as set in [3.6.6](#366-message-boxes); (ii) the bar of the [accent](#321-palette-and-roles) that marks what is chosen or current, 2 pixels thick, as set in [3.6.3](#363-buttons-and-links) and [3.8.1](#381-the-top-bar); and (iii) the focus, set in [3.6.1](#361-states). A panel is set apart from the page by a thin rule around it, never by a shadow.

A shadow makes an element look raised above the page, and a raised element suggests that the page behind it is blocked until the user answers. So the only element with a shadow is a [dialog](#3610-confirmation-dialogs), which does block the page. Its shadow is a blur of 24 pixels, shifted 8 pixels down, in the color of the [backdrop](#321-palette-and-roles). In the dark theme, a shadow barely shows on the dark page, so the dialog also gets a thin rule around it.

Some other elements also open above the page without blocking it: a [concept tip](#3613-concept-tips), the list of a [combo box](#365-combo-box), the menu of the top bar, set in [3.8.1](#381-the-top-bar), and a [message box](#366-message-boxes). They have a thin rule around them, but no shadow, because the user can go on using the page behind them. The first three (3) have the [surface](#321-palette-and-roles) background, and a message box has the background of its level.

#### 3.5.2 Icons

An icon is a small image that stands for an action or an idea, such as an × that closes a box. finmathly uses an icon only where a word would not fit, because most of its actions are clearer as words. It has four (4) icons, each with one (1) meaning:

1. the information icon, a lowercase i in a circle, which opens a [concept tip](#3613-concept-tips);
2. the menu icon, three (3) horizontal lines, which opens the menu of the top bar when the bar runs out of width, as set in [3.8.1](#381-the-top-bar);
3. the close icon, an ×, which closes a [message box](#366-message-boxes) or empties a search field, a filter or a [combo box](#365-combo-box), as set in [3.6.5](#365-combo-box) and [3.7.1](#371-list-and-record-screens);
4. the open icon, an arrow that points down, at the right end of a [combo box](#365-combo-box), which shows that it opens a list below it.

The menu icon stays the same while the menu is open, and the same button closes it, as Esc does, so that the × keeps its one (1) meaning. The search field of a list has no search icon, because its label already says "Search".

None of them is used for anything else, so that the user learns its meaning once and trusts it on every screen. Each comes with an accessible name, a text that a screen reader reads in its place. A new icon is a decision recorded here, as a new color is in [3.2.1](#321-palette-and-roles).

Every icon is a drawing in SVG, a format of images for the web, and never a character typed as text. A character that IBM Plex does not have would be drawn by another font of the computer, and so would look different from one (1) computer to the next.

#### 3.5.3 Motion

Motion is any change on the screen that happens over time, such as a color that fades or an element that slides. It helps the eye follow a change that it could miss, but it also pulls the eye away from the task.

finmathly moves only what helps the eye follow a change, and never what the user reads or acts on. A motion that delays a value or lags behind the hand costs the user on every use. The Nielsen Norman Group advises that [the more frequent an animation, the more subtle and shorter it should be↗](https://www.nngroup.com/articles/animation-duration/), and Apple advises not to [make people wait for an animation to complete before they can do anything↗](https://developer.apple.com/design/human-interface-guidelines/motion). Two (2) rules follow from this.

The first is that content and what follows the hand change at once. Content is what the user reads, such as a new screen, a [result](#374-the-price-calculation-screen), a [note](#3612-notes), a [validation error](#262-messages-and-notes), and a change of language or of [theme](#322-light-and-dark-themes), which reaches the whole screen in the same instant. What follows the hand is what reacts to the mouse or the keyboard: the [states](#361-states) of hover, press and focus, the active option of a [combo box](#365-combo-box) and the options that its list keeps as the user types, and every change of color. A fade there would only delay the reading of a value or lag behind the hand. The discarded alternative was a 100-millisecond fade on every change of color, which would leave a trail of rows still changing color behind a mouse that crosses a [table](#367-tables), make the focus lag behind the Tab key and make a change of theme reach some elements later than others.

The second is that motion is used only for four (4) kinds of element, which accompany a change without carrying content. A motion lasts at most 200 milliseconds, starting fast and slowing down at the end, a curve called ease-out. The two (2) exceptions are the loop of a wait in item 3, which has its own rhythm and curve, and the scroll of item 4, whose duration the browser sets:

1. the [marker](#381-the-top-bar) of a selector or of the navigation slides from the old option or link to the new one over 200 milliseconds, so that the eye sees where the choice moved. It runs in the top bar or in the menu, away from the content, and the change itself, such as the new screen, appears at once;
2. what floats above the page fades, which changes only its opacity, how transparent it is, never its position or size: (i) a [message box](#366-message-boxes) and a [dialog](#3610-confirmation-dialogs) with its [backdrop](#321-palette-and-roles) fade in over 200 milliseconds and out over 100 milliseconds, because they appear away from where the user acted or darken the whole screen; and (ii) a [concept tip](#3613-concept-tips), the menu of the top bar and the list of a [combo box](#365-combo-box) fade in and out over 100 milliseconds, because they open where the user clicked and a short fade only softens their jump, except that the list closes at once when the user picks an option, because the chosen value is content. The Nielsen Norman Group recommends [200 to 300 milliseconds when a modal window comes into view, a shorter exit than entrance, and ease-out for objects entering the screen↗](https://www.nngroup.com/articles/animation-duration/);
3. a wait repeats a motion, so that the user sees that the system has not frozen, in one (1) rhythm of 1.5 seconds: the shapes of a [skeleton](#3611-skeletons), once they have faded in over 200 milliseconds, go from half to fully visible in 1.5 seconds and back in 1.5 more, slowly at both ends, a curve called ease-in-out, and the dots of a [loading state](#361-states) go from one (1) to three (3) in 1.5 seconds and start again, as set in [3.6.1](#361-states);
4. the page scrolls smoothly, with the smooth scrolling of the browser, to the first invalid field, as set in [3.6.4](#364-fields), because a smooth scroll shows [that the content is on the same page, and where↗](https://www.nngroup.com/articles/animation-purpose-ux/).

None of these makes the user wait: a message box, a dialog or a tip can be read and used from the first moment of its fade, the focus moves into a dialog at once, and a click lands where it would land without the motion. Nothing else moves: nothing grows, shrinks, bounces, blurs or appears from one side, a message box fades where it stands without sliding in, and no group of elements, such as the rows of a table, appears one after another, because none of these tells the user more than the place of an element and a fade already tell.

Some users ask their operating system for less motion, for example because motion makes them dizzy. The browser passes that setting on to the page, under the name [`prefers-reduced-motion`↗](https://developer.mozilla.org/en-US/docs/Web/CSS/Reference/At-rules/@media/prefers-reduced-motion), and for those users the page scrolls at once, the marker jumps to its new place, a skeleton stays still and half visible, and the ellipsis stays still with its three (3) dots. The fades remain, because they move nothing: WCAG does not count a change of opacity as [motion↗](https://www.w3.org/TR/WCAG22/#dfn-motion-animation), and Apple recommends [replacing transitions that move with fades↗](https://developer.apple.com/design/human-interface-guidelines/accessibility) for those users. The discarded alternative was to turn the fades off too. That would bring back the sudden darkening behind a dialog, and it would spare those users no movement, because a fade moves nothing.

### 3.6 Components

A component is a reusable part of a screen, such as a button or a table, built from the decisions of [3.2](#32-color) to [3.5](#35-shape-icons-and-motion). Every screen is assembled from components, so a component is decided once and looks the same everywhere. The thirteen (13) parts below start with what every component shares, its states and its click targets, and then set each component and each way of showing data, from buttons and links to [notes](#3612-notes) and [concept tips](#3613-concept-tips).

The frontend is written in TypeScript, a version of JavaScript that checks the types of its values, and React, a library that builds an interface from components. It builds its own components from the [tokens](#5-design-tokens), without a component library. The discarded alternative was a component library, which brings its own corners, shadows, colors and messages, and every screen would need extra work to override them and follow this skill.

#### 3.6.1 States

A state is a condition of a component that changes how it looks, so that the user sees what the component is doing. Every component of finmathly has these seven (7) states, when they apply:

1. normal, at rest;
2. hover, when the mouse is over it;
3. focus, when the keyboard is on it;
4. error, when a field holds an invalid value;
5. loading, while an action or the content of a screen waits for the API;
6. empty, when a list, a table or a result has nothing to show;
7. failed, when content did not load, as set in [3.6.11](#3611-skeletons).

The normal state needs no rule of its own: it is the component as the rest of this skill sets it.

When the mouse is over a component, the [primary button](#363-buttons-and-links) and a link take the [accent hover](#321-palette-and-roles), a darker green. A [secondary button](#363-buttons-and-links), a quiet button, a row of a list and a link of the navigation of the [top bar](#381-the-top-bar) take the [soft accent](#321-palette-and-roles) background, a very light green. A button with only an [icon](#352-icons), such as the close icon or the menu icon, is a quiet button: it takes the soft accent background too, and its icon goes from the [muted ink](#321-palette-and-roles) to the ink. Two (2) buttons take no background, each for the reason given where it is set: the icon of the button of a [concept tip](#3613-concept-tips) takes the accent hover, and so does the text of a [row button](#363-buttons-and-links), with an underline. A link of the navigation keeps the [ink](#321-palette-and-roles), so that its hover is never confused with the bar that marks the current screen. In a [combo box](#365-combo-box), the option under the mouse becomes the active option, as set in [3.6.5](#365-combo-box).

The pressed look is part of the hover state: a button also takes its hover color while it is pressed. A touch screen has no hover: the hover color applies only where the pointer can hover, so that it never stays on a control after a tap, and the pressed color shows a tap while the finger is down. After a press, a button that starts an action cannot be activated again until the action ends, as set below, and its loading text appears after 400 milliseconds, the limit under which [2.4.2](#242-response-time) counts a response as immediate. These colors change at once, as set in [3.5.3](#353-motion). The discarded alternative was a button that shrinks a little when pressed, which is motion that [3.5.3](#353-motion) rules out.

The focus is the mark that shows where the keyboard is. In finmathly, it is an outline of 2 pixels in the [accent](#321-palette-and-roles), drawn 2 pixels away from the component, so that it shows even around the primary button, which is filled with the same green. WCAG requires at level AA that [the focus be visible↗](https://www.w3.org/TR/WCAG22/#focus-visible) and [not entirely hidden by other content↗](https://www.w3.org/TR/WCAG22/#focus-not-obscured-minimum), such as the [top bar](#381-the-top-bar) or a [message box](#366-message-boxes), and finmathly never hides any part of it. The title of a screen is the only element that takes the focus without the outline. The focus goes to it when the screen changes, so that a screen reader announces the new screen, as set in [3.8.2](#382-home-and-addresses), and the Tab key never stops on it, because a title does nothing. An outline around it would mark as a control a text that is not one. The 2 pixels come from the [criterion for the appearance of the focus↗](https://www.w3.org/TR/WCAG22/#focus-appearance), at level AAA.

A field with an invalid value has a border and a validation error in the [error color](#321-palette-and-roles), as set in [3.6.4](#364-fields).

Where a wait shows depends on what started it: (i) an action that the user starts with a button, whether it changes data or only reads it, shows it on that button; and (ii) any other wait, such as for the data of a screen that opens, the rows of a search, the rules of a [modality](../../../README.md#232-modalities) just chosen or the prices of a calculation that the [typing pause](#253-the-typing-pause) started, shows a [skeleton](#3611-skeletons) in the place of the content that is coming. A link starts no action: it opens a screen, so its wait is the skeleton of that screen, as is the wait of a screen opened by its address. The buttons "Sign in" and "Sign out" are buttons too, so their wait shows on them, as set in [3.8.4](#384-signing-in-signing-out-and-the-end-of-a-session). The user learns one (1) rule, and the response appears where the eye already is, as set in [2.4.1](#241-feedback-for-every-action). The discarded alternative split actions by whether they change data. Under it, a button that only reads showed no loading state and only stopped responding, like a broken button.

While an action waits, its button cannot be activated again, but stays in the keyboard order, marked as unavailable with [`aria-disabled`↗](https://developer.mozilla.org/en-US/docs/Web/Accessibility/ARIA/Reference/Attributes/aria-disabled), and never takes the `disabled` attribute of HTML, which removes the button from the keyboard order, so the focus would leave the button that the user just pressed. After 400 milliseconds, as set in [2.4.2](#242-response-time), its text names the action in progress with its verb alone, ending with an ellipsis, such as "Saving…" or "Deleting…", because the button already names what the action is on, or "Loading…" for a button that shows what it loads, such as "Show history". The button is as wide as the longest of its texts in the two (2) languages, its label, its loading text and the text set in [2.4.2](#242-response-time) for a long wait, such as "Still saving…", so that neither a change of text nor a change of language moves anything, as set in [2.6.3](#263-languages-and-formats). A [row button](#363-buttons-and-links) is as wide as the text that it shows, as set there. The discarded alternative was a loading text with the name of the record, such as "Ainda salvando indexador…", which made every button that saves as wide as its longest loading text, far wider than its label.

A change of the text of a button, or a skeleton, which is hidden from screen readers, does not reach a screen reader by itself. So one (1) polite live region of the page speaks every wait, as [2.7](#27-accessibility) requires: the loading text of a button when the button shows it, such as "Saving…" and then "Still saving…", and "Loading…" when a skeleton has waited 400 milliseconds, then "Still loading…" at the time set in [2.4.2](#242-response-time). Several skeletons at once speak once. The region empties when the wait ends, so that no stale text stays on the page, and the message or the content that ends the wait speaks for itself.

The ellipsis first shows its three (3) dots for a third of the loop, so that a response that comes soon after the loading text still shows a whole ellipsis. The loop then shows one (1), two (2) and three (3) dots, a third each, and repeats, so that the user sees that the system is still working, in the rhythm set in [3.5.3](#353-motion). The first dot never leaves, because a loading text with no dot would read as a label. A screen reader reads the text once, not each dot. After 10 seconds, the loading text says that the action is still working, and after 30 seconds without a response, the action ends with an error, as set in [2.4.2](#242-response-time). It has no spinner, the turning circle that many apps show, because the dots already do its job with less motion.

In a list or a table with no rows, a [note](#3612-notes) takes the place of the whole table, its header included, and says why, such as "No modality is registered yet." or, after a search, "No security code starts with “NTN-Z”.", which repeats the rule of the search. A search that a filter narrows, such as the securities of one (1) modality, says "No security matches the search.", because no typed text alone names what was searched. Without the header, a screen reader does not read every column name before it reaches the note, as [Carbon, the design system of IBM, points out↗](https://www.carbondesignsystem.com/building-blocks/core/patterns/empty-states). The note does not repeat the link that registers the first record, which the list screen already has with the look of its [primary button](#363-buttons-and-links), because a screen has at most one (1). A list that did not load never shows this note, which would say that there are no records, as set in [3.6.11](#3611-skeletons).

A component that lacks any of these states, where it applies, is not finished.

#### 3.6.2 Affordance and click targets

Affordance is the quality of an element that shows how it can be used: a button looks pressable, a link looks clickable and a field looks fillable. Without it, the user does not find the action, or tries to click what does nothing.

In finmathly, buttons, links and fields have the shapes set in [3.6.3](#363-buttons-and-links) and [3.6.4](#364-fields), and text that is not clickable is never underlined or in the [accent](#321-palette-and-roles).

A click target is the area of an element that responds to a click or a tap, such as the whole surface of a button. [Fitts's Law↗](https://lawsofux.com/fittss-law/) states that a target is faster to reach the larger and the closer it is, and a small target is easy to miss. WCAG sets a [minimum target of 24 by 24 pixels↗](https://www.w3.org/TR/WCAG22/#target-size-minimum).

With a mouse, finmathly makes every button and every field at least 32 pixels high, and a [primary button](#363-buttons-and-links), the button of the main action of a screen, 40 pixels high. A button or a field is as wide as its text and the layout require, which always makes it wider than it is high. The exception is a button with only an icon, such as the close icon, which is also at least 32 pixels wide. The button of a [concept tip](#3613-concept-tips) follows a rule of its own, set there, because it sits inside a line of text. A link inside a sentence keeps the height of its line, as [WCAG allows↗](https://www.w3.org/TR/WCAG22/#target-size-minimum) for a target inline in text, and so does the link in the first cell of a row of a list, because the whole row is its target, as set in [3.6.7](#367-tables).

A finger is less precise than a mouse, so when the user touches the screen, which CSS detects with [`pointer: coarse`↗](https://developer.mozilla.org/en-US/docs/Web/CSS/Reference/At-rules/@media/pointer), every button and every field is at least 44 pixels high, and a button at least 44 pixels wide, as [Apple recommends↗](https://developer.apple.com/design/human-interface-guidelines/accessibility) for a target of 44 by 44. A link inside a sentence keeps the height of its line here too. The [top bar](#381-the-top-bar) and the button of a [concept tip](#3613-concept-tips) are the exceptions, as set there. The discarded alternative was 44 pixels everywhere, which would waste the [density](#22-users-and-their-tasks) that the analysts need on a large screen.

#### 3.6.3 Buttons and links

A link takes the user to another screen: it changes the address, so that the screen can be opened in a new tab, kept and shared, and it changes no data. A button does something: it changes data, such as "Save security"; it changes the screen without changing its address, such as "Show history" or "Add event"; or it starts a process, such as "Sign in" or "Sign out". Keeping the two (2) apart tells the user, before clicking, whether they will act or move, and a screen reader announces each by its role, as the [HTML standard intends↗](https://html.spec.whatwg.org/multipage/links.html#hyperlink).

A link goes in one (1) of three (3) directions, and each direction has a fixed place:

1. back, to the screen that the current one belongs to, such as from a record to its list, from a version history to its security, or from the values of an index to the index. Its text is "Back to" and the name of that screen, such as "Back to securities", "Back to security" or "Back to index", and it is always the last item of the line below the title. It never discards work: unsaved changes still open the dialog "Discard changes?", as set in [3.8.3](#383-leaving-a-screen);
2. down, to a screen tied to what the current one shows, such as "Version history", "All values of IPCA", "Securities of this modality" or "Price calculation". It sits next to what it extends: the version history beside the version, all the values below the latest ones, the securities of a modality in the note that names them;
3. across, between the parts of finmathly, in the [top bar](#381-the-top-bar).

A link names the screen that it opens, so that the user knows where it leads before following it. The discarded alternative for the way back was the secondary button "Close", which looked like an action on the record and only went back to its list.

The button that registers a record, such as "Register security", is the one (1) exception. It opens the screen of a new record, so in the code it is a link, which the user can also open in a new tab, but it has the look of the primary button, because it is the main action of a list and starts the creation of a record.

finmathly has three (3) kinds of button and one (1) kind of link:

1. the primary button, filled with the [accent](#321-palette-and-roles), for the main action of a screen, such as "Save security". Its fill, a solid block where every other button has only a border, sets it apart even for a user who does not see its color, and with a mouse it is also taller, as set in [3.6.2](#362-affordance-and-click-targets);
2. the secondary button, with an accent border and no fill, for any other action, such as "Add event", "Delete modality", "Sign in" and "Sign out";
3. the quiet button, with no border and no fill, only its text, for a control that repeats on a screen, that has only an [icon](#352-icons) or that sits in the [top bar](#381-the-top-bar), other than "Sign in" and "Sign out", where a border on each one would compete with the content and with the actions of the screen. It is used for: (i) the options of a selector, set below; (ii) the row button, set below; and (iii) a button with only an icon, such as the close icon of a [message box](#366-message-boxes) or of a search field and the menu icon of the top bar, whose icon is in the [muted ink](#321-palette-and-roles) at rest, so that it does not compete with the content, and in the ink under the mouse, as set in [3.6.1](#361-states). The button of a [concept tip](#3613-concept-tips) is none of these kinds, and is set there;
4. the link, underlined and in the accent, for going to another screen, as set above. The links of the navigation, in the top bar, are in the [ink](#321-palette-and-roles) and not underlined, as set in [3.6.1](#361-states) and [3.8.1](#381-the-top-bar).

A screen has at most one (1) primary button, and so does a dialog, so that the main action is always clear.

The text of a button says the action and its object, as set in [2.6.1](#261-voice). A button that only says "OK" or "Yes" forces the user to read the rest of the screen to know what it does.

A selector, such as the language and the theme in the [top bar](#381-the-top-bar), is a group of two (2) quiet buttons, of which one (1) is chosen. The chosen one has a bar 2 pixels high in the [accent](#321-palette-and-roles) under it, as the current link of the navigation has, and is marked as chosen for screen readers. The discarded alternative was to mark the chosen option only with the [soft accent](#321-palette-and-roles) background. Its contrast with the paper is 1.10:1 in the light theme and 1.32:1 in the dark, both below the [3:1 that WCAG requires for a state↗](https://www.w3.org/TR/WCAG22/#non-text-contrast).

A row button is the quiet button that ends a row of a [table](#367-tables), such as "Show history" or "Remove event". It sits in a column, among values, so it differs from the other quiet buttons in five (5) ways: (i) its text is in the [accent](#321-palette-and-roles), so that it reads as something to act on among the values; (ii) it has no space on its sides: its box is as wide as its text, so that its text lines up with the values of the column and its box stays inside the column, never in the margin of the page; (iii) under the mouse and while pressed, its text takes the [accent hover](#321-palette-and-roles) and an underline, and it takes no background, because a background as narrow as the text would hug its letters; (iv) it is as wide as the text that it shows, and not as the longest of its texts, as every other button is, as set in [3.6.1](#361-states), because its column already has the width of the longest of its texts and its text is flush right, so a change of text grows it to the left without moving anything, and a box as wide as "Still loading…" around "Show history" looked misplaced when pressed; and (v) its text has the 14 pixels of the cells of a table, and not the 16 pixels of the other buttons, as set in [3.3.2](#332-type-scale-and-weights), because it reads among the values of its row.

#### 3.6.4 Fields

A field is where the user types or chooses a value, such as the market rate. Every field has a label above it, which names what the field asks for, and the box where the user types, with a border in the [strong rule](#321-palette-and-roles). Below the box, it has up to three (3) lines, in the order set below. A field that chooses a value from a list is set in [3.6.5](#365-combo-box).

The label is always visible above the field. It is never written inside the box, as a hint that disappears when the user starts to type, because the user would lose what the field asks for.

A field with an invalid value has a border in the error color and, below it, its [validation error](#262-messages-and-notes), in the error color, with no background. The error is tied to the field, so that a screen reader reads both together. It appears after the [typing pause](#253-the-typing-pause) of 750 milliseconds, when the user leaves the field, or when the user presses the [primary button](#363-buttons-and-links) of the form, never at each key, and it goes as soon as the value is valid.

Below its box, a field shows, in this order: (i) the decimal reference, a line that shows a rate or a percentage as a decimal, set below; (ii) its validation error, when its value is invalid; and (iii) its [note](#3612-notes), when it has one.

When the user presses the primary button of a form, such as "Save security", with invalid fields, the frontend sends nothing. The focus moves to the first invalid field, and the page scrolls to it if it is out of view, so that the user sees what to fix. The scroll is the smooth scrolling of the browser, one (1) of the few motions that [3.5.3](#353-motion) allows.

Beyond these parts, a field follows the kind of value it holds. finmathly has five (5) kinds: (i) a number, such as the [face value at issue](../../../README.md#213-face-value-and-face-value-at-issue-vne) (VNE); (ii) a rate or a percentage, such as the market rate and the index percentage, which is a number that the user types as a percentage; (iii) a date; (iv) a month, for the reference date of a value of a [monthly index number](../../../README.md#224-index-and-index-values); and (v) a yes-or-no value, such as whether a modality allows amortizations, which is a checkbox with its label at its right, the familiar form of a choice that is either on or off.

For every kind, the language changes only how the value is shown, never the value itself. If the user changes the language, every number, rate, percentage and date shows in the new format, and no value is altered.

A number is typed as set in [2.5.1](#251-tolerant-input), with only digits, the minus sign and the decimal separator, and it shows in the same way, in the field and everywhere else, with the hyphen of the keyboard as its minus sign, such as `1000,00` for the face value at issue (VNE) of an NTN-B in Portuguese, so that the user reads a value as they type it. finmathly shows no thousands separator, as set in [README 3.9.2](../../../README.md#392-values-in-the-frontend), because in two (2) languages the thousands separator of one (1) is the decimal separator of the other: `1,040` is one thousand and forty in English and reads as one point zero four in Portuguese. Its values rarely have more than six (6) digits before the decimal separator, and in a table the digits of a column already line up, as set in [3.3.4](#334-financial-numbers). The discarded alternatives were: (i) the thousands separator of each language, which changed the look of the same number when the language changed and made the value shown differ from the value typed; and (ii) a thin space, the separator of the International System of Units in every language, which a user cannot type and which would still differ from the value typed.

The discarded alternative was a mask that inserts the separators as the user types, common in banking apps. It works for amounts with a fixed number of decimal places, such as cents, but values in finmathly have a variable number, such as rates with six (6) places and [index values](../../../README.md#224-index-and-index-values) with any number.

A rate or a percentage is a number, so it follows the rules above, but the user types it as a percentage, as set in [3.3.4](#334-financial-numbers), such as 13,5678 in Portuguese. Only these fields have, below the box, a line in the monospaced member of [IBM Plex](#331-typefaces) that shows the same value as the decimal that is sent to the API, such as `Decimal = 0.135678`. This line shows the value in the format of the API, with a point, in both languages, because it is the value that the API receives.

This line exists because the [input limit](../../../README.md#252-input-limit-intermediate-cut-rule-and-output-cut-rule), the maximum number of decimal places of each value that the user types, is counted, for a rate or a percentage, such as an amortization fraction, in the decimal form, which the user does not see while typing a percentage. The input limit is at least two (2) places, as set in README 2.5.2, so a percentage may always be typed whole, such as 13%, which is 0.13 as a decimal: the field of the input limit of a modality says "Leave it empty for no limit. A limit is at least 2, so that a whole percentage fits, such as 13%, which is 0.13." in its note, and refuses a smaller number. The error of a percentage with too many places names both counts, such as "Type at most 2 decimal places in the percentage, which make 4 decimal places as a decimal.", and under a limit of two (2) places says "Type the percentage with no decimal places, which make 2 decimal places as a decimal.". The face value at issue (VNE) is under the same limit, but the user types it as it is sent, so it needs no line. [Index values](../../../README.md#224-index-and-index-values) have no limit, as set in README 2.5.2. The code gets the decimal by moving the decimal point two (2) places to the left in the text, from 13.5678 to 0.135678, and never by a calculation, which could change the last digits of the number.

A date is typed in the format of the language, as set in [README 3.9.2](../../../README.md#392-values-in-the-frontend), such as `21/10/2026` in Portuguese and `10/21/2026` in English.

A month is typed as its number and year, such as `11/2026` in both languages. The API receives the first day of that month, as set in [README 2.2.4](../../../README.md#224-index-and-index-values).

A date and a month are only typed, never picked in a calendar. Two (2) alternatives were discarded: (i) the calendar that the browser draws, which follows the language of the browser and not that of finmathly, and which Firefox and Safari on a computer do not draw for a month; and (ii) a calendar drawn by finmathly, which would add a fifth icon, and more work, to a field that analysts fill faster by typing.

On a phone, a field asks for the keyboard that can type its value. A date, a month, a rate and an index value of a daily rate ask for the full keyboard, because a date and a month need a slash and a rate can be negative, while the numeric keypad of a phone holds the digits and the decimal separator and, as [MDN notes↗](https://developer.mozilla.org/en-US/docs/Web/HTML/Reference/Global_attributes/inputmode), may or may not show a minus key. A number that is never negative, such as the face value at issue (VNE), the index percentage, an amortization fraction and a monthly index number, asks for that keypad. The discarded alternative was the numeric keypad for every field that takes digits, on which some phones could type neither a date nor a negative rate.

#### 3.6.5 Combo box

A combo box is a field that combines typing and choosing: the user types part of a name, such as "NTN", and picks the option from the list that shrinks to match. When no option matches what the user typed, the list says so in the place of the options: "No option matches.". The option the user is on, with the mouse or the keyboard, is the active option. It has the [soft accent](#321-palette-and-roles) background, a very light green, and a thin [strong rule](#321-palette-and-roles) around it, because the background alone, at 1.18:1 against the [surface](#321-palette-and-roles) in the light theme and 1.21:1 in the dark theme, is below the [3:1 that WCAG requires for a state↗](https://www.w3.org/TR/WCAG22/#non-text-contrast), as explained in [3.6.3](#363-buttons-and-links), and the strong rule reaches 3:1. The discarded alternative was a bar 2 pixels wide in the accent on its left, which looked like the [marker](#381-the-top-bar) of what is chosen or current, while the active option is only where the user is.

The way a combo box works with the keyboard and with screen readers follows the [combo box pattern↗](https://www.w3.org/WAI/ARIA/apg/patterns/combobox/) of the W3C, the body that sets the standards of the web. Its list floats above the page, as set in [3.5.1](#351-corners-borders-and-shadows). The list opens when the user clicks the box, types in it or presses an arrow key, as in that pattern, and never just because the box receives the focus, so that the keyboard that passes through the box, or a [dialog](#3610-confirmation-dialogs) that returns the focus to it, does not cover the fields below. The options of a combo box load with the screen that holds it, so that typing in it never waits for the API. A combo box that the user can empty, such as a filter of a list, has a button with the [close icon](#352-icons) at the end of its box, as wide as the box is high, and the focus goes to the box when the user presses it, as in the search field of a list.

finmathly uses a combo box whenever the user chooses one (1) item from a list: the [modality](../../../README.md#232-modalities) of a security, its [index](../../../README.md#224-index-and-index-values) and any other. Users register modalities and indexes, so both lists grow, and typing is faster than scrolling.

There is only one (1) way to choose from a list, because the same thing must work the same way everywhere, as explained in [1](#1-what-a-design-system-is). The discarded alternative was a select, the list that the browser itself draws, for short lists such as the indexes. A select cannot be typed in, which makes it slow for a long list, and it would give the user two (2) ways to do the same thing.

A combo box whose options come from the API appears at once, with the [surface](#321-palette-and-roles) background and enabled, as it looks with its options, with the notes below it, so that nothing changes color or moves when the options arrive. Until they arrive, its list, when opened, shows three (3) rows of [skeleton](#3611-skeletons), and its empty note, such as "No modality is registered yet.", waits for them, because only the options can say that the list is empty. When they do not load, the note says so, such as "The modalities did not load.". A combo box with no options stays enabled, as every field does, and opens no list, because its note already says why it has none. The discarded alternative was a gray block in the place of the box, which turned white when the options came and showed the note below it only then, so the user saw a change of color and the content below moved.

#### 3.6.6 Message boxes

A message box is the component that shows a [message](#262-messages-and-notes). When it appears and what it says are set in [2.6.2](#262-messages-and-notes), and this section sets how it looks and behaves on the screen.

A message box is a rectangle with a background, a left border 4 pixels wide, a thin rule around it, as set in [3.5.1](#351-corners-borders-and-shadows), and, for an error, a word that says its level. The sentence is in the [ink](#321-palette-and-roles), and every pair of text and background meets the contrast of [3.2.3](#323-contrast). Each level of [2.6.2](#262-messages-and-notes) has its own colors and word:

1. information has the [paper](#321-palette-and-roles) background, a left border in the [muted ink](#321-palette-and-roles) and no word;
2. error has the [soft error](#321-palette-and-roles) background, a left border in the [error color](#321-palette-and-roles) and the word "Error".

In an error, color does not carry the level alone: the word and the border say it too, as required in [3.2.4](#324-message-colors). An information message needs no word, because it asks nothing of the user.

A message box always floats in the bottom right corner of the screen and stays there when the user scrolls, so that the user sees it wherever the page is, and always in the same place. The discarded alternative was the top right corner, below the [top bar](#381-the-top-bar), where every record screen has the button that saves, so that the message of a save covered that button. It is at most as wide as a paragraph, as set in [3.3.3](#333-line-height-and-line-length), so that it covers only a corner of the content, and it blocks nothing: the user can go on working with the page. On a phone, it takes the width of the screen. Because it covers part of the content, the page makes sure that it never covers the element that has the focus, as set in [3.6.1](#361-states): while a message box shows, the page keeps its height free at the bottom with the CSS property [`scroll-padding-bottom`↗](https://developer.mozilla.org/en-US/docs/Web/CSS/Reference/Properties/scroll-padding-bottom), so that an element that gets the focus scrolls clear of it.

How long a message box stays depends on its level, because the more a message matters, the longer it must stay: (i) an information message disappears by itself, after the time it takes to read it, because it only confirms what the user did; and (ii) an error stays until the user closes it, presses a button that starts another action or leaves the screen, because the user must read it and may need to act.

The reading time of an information message is 1.5 seconds to notice it and 250 milliseconds for each word, about the pace of common reading, from 200 to 250 words a minute, and never less than 3 seconds, so that "Modality LTN saved." stays for 3 seconds and a sentence of 15 words for 5.25 seconds. That time pauses while the mouse is over the message or the focus is on it, and goes on from where it stopped.

An address that finmathly itself replaces, as after a refused sign-in, is not the user leaving the screen, so the error that comes with it stays. An error stays while the user types in a field, because the user needs to know how to fix the value. The Nielsen Norman Group finds a message that disappears after a few seconds [appropriate for passive notifications, and a bad way to show an error↗](https://www.nngroup.com/articles/indicators-validations-notifications/).

Every message box has a button with the [close icon](#352-icons), so that the user can remove it whenever it gets in the way, and no other button. The discarded alternative was an Undo button in the message box of a save or a deletion. It would keep an information message on the screen until the user closed it, and would be hard to reach with the keyboard in a box that disappears by itself. A deletion is confirmed beforehand instead, as set in [3.6.10](#3610-confirmation-dialogs), and a wrong save is corrected on the record screen, which stays open after it.

A new message box replaces the one on the screen, so that boxes never pile up over the content. It fades in and out, as set in [3.5.3](#353-motion), and when it replaces another, the old one goes at once and the new one fades in, so that the user sees that a new message arrived even when it reads almost like the previous one.

Every message box is announced to screen readers when it appears, as required in [2.7](#27-accessibility).

#### 3.6.7 Tables

A table shows records or values in rows and columns, and it is the main component of finmathly. It sits directly on the [paper](#321-palette-and-roles) and has only horizontal lines: a [strong rule](#321-palette-and-roles) under its header, the row with the names of the columns, and thin [rules](#321-palette-and-roles) between rows. It has no vertical lines and no rows in alternating colors, because the thin rules already guide the eye along a row, and more lines would only add noise, as explained in [4](#4-patterns-to-avoid).

Numeric columns are aligned to the right and follow [3.3.4](#334-financial-numbers), and text and date columns are aligned to the left.

No column changes its width when the language changes, as set in [2.6.3](#263-languages-and-formats). In a list, whose rows arrive after its header, the width of each column is set by its kind before the data comes, so that the [skeleton](#3611-skeletons) and the rows share it:

1. a column of dates, of numbers or of labels from a closed set, such as the category of a modality, is as wide as its header in the longer of the two (2) languages or as the widest value that its format or its set allows, whichever is wider;
2. a column of codes is as wide as twelve (12) characters of IBM Plex Mono, the length of a code such as `NTN-F-010135`, and a longer code wraps onto a second line, which the row already has for the column "Last updated", so that the row keeps its height up to 24 characters;
3. the column of names takes the rest of the width and wraps;
4. the column "Last updated" shows the date and the time on one (1) line and the name of the user below it, so that the format of the date sets its width.

The discarded alternative was columns as wide as their content, the default of the browser. Their widths changed when the rows arrived and when the language changed, and a skeleton could not know them. The payment schedule of a result follows the same rule, as set in [3.6.8](#368-prices-and-calculation-details).

Below 896 pixels, the breakpoint of [3.4.3](#343-layout-and-responsiveness), every table is a list of blocks, because its columns do not fit a phone. From 896 pixels up, a list, or the table of the values of an index, is a list of blocks too whenever the sum of the widths that its columns need, as set above, with 160 pixels for the column of names, is more than the width of its area. The list of indexes at 896 pixels is such a case: its five (5) columns need about 923 pixels, more than its area at that width. The discarded alternative was to let it slide sideways, which hid its last column on a computer for no gain. Each row is one (1) block, and each cell is one (1) line of the block, with the header of its column as a label on the left, in the muted color, and its value on the right, both in the size of the table and on the same baseline. This holds for the lists, the values of an index, the version histories and the payment schedule. A block follows five (5) rules, so that every block of a table has the same height, with its data or as a [skeleton](#3611-skeletons), except a block of the payment schedule with a number that breaks, as rule 1 allows:

1. a line never breaks: a value longer than its line ends in an ellipsis, and the screen of the record shows it whole. The exception is a number of the payment schedule, which breaks instead, as set in [3.6.8](#368-prices-and-calculation-details), because a number is never cut;
2. a cell with a date and a time, alone or above the name of a user, such as "Last updated", keeps its label on the line of the date and the time, as every other cell does, and the name of the user takes a second line. The date and the time are never cut: when they and the label do not fit one (1) line, as at 320 pixels, the label ends in an ellipsis, and so does a long name, so that the number of lines of a block never depends on the width. The discarded alternative put the label on a line of its own, which left it above its value and out of line with the labels of the other cells;
3. one (1) thin [rule](#321-palette-and-roles) separates a block from the next, with 12 pixels of space above it and below it. No rule comes above the first block or below the last, where the rule of a neighbor, such as a section or a [panel](#342-grouping), would double it;
4. a [row button](#363-buttons-and-links), such as "Show history", ends the block on the right, with its text flush with the values above it. The button has no space on its sides, so its box ends where its text ends and never enters the margin of the page. From 896 pixels up, the same button ends its row in the same way, with its text flush with the right edge of the table and on the line of the first text of the row, and so does "Remove event" in the table of the events. The discarded alternative kept the 16 pixels on each side of the text and moved the box 16 pixels into the margin so that its text would line up, which drew the box of a pressed button in the margin of the page. The history that it opens belongs to the same block: it comes right under the button, 16 pixels in from the left edge of the block, with no rule and no space between the two (2);
5. the table stays a table for a screen reader, as [2.7](#27-accessibility) requires, and each cell is read as its label followed by its value. Browsers used to drop the roles of a table that they drew as blocks. Chromium, Firefox and, since its version 17, Safari keep them, as [Adrian Roselli records↗](https://adrianroselli.com/2018/02/tables-css-display-properties-and-aria.html), and a test in Chromium found that a table drawn as blocks keeps its roles with none in the markup. Every table still carries its roles in the markup, which costs nothing and covers a browser that drops them.

These blocks are the pattern that the U.S. Web Design System calls a [responsive stacked table↗](https://designsystem.digital.gov/components/table/), which "collapses at narrow widths for better readability on small screens". Chris Coyier described it in 2011, in [Responsive Data Tables↗](https://css-tricks.com/responsive-data-tables/), where every element of the table is drawn as a block and each cell gets its label from generated content, as in finmathly, and Adrian Roselli studied how a screen reader reads it, in [A Responsive Accessible Table↗](https://adrianroselli.com/2017/11/a-responsive-accessible-table.html). WCAG exempts a data table from [reflow↗](https://www.w3.org/WAI/WCAG22/Understanding/reflow.html), the rule that content fits a width of 320 pixels with no sideways scroll, because a table needs two (2) dimensions. The blocks meet it anyway.

Below 896 pixels, a table of fields, such as the events of a security, shows each field with its own label above it, as in a form, and its button at the end of the block. The header row is hidden, and with it the concept tips of the column headers, which stay only from 896 pixels up. The same table is used on both sides of the breakpoint, with one (1) set of styles, so a new table gets the blocks without new code.

The discarded alternative was a table that slides sideways inside its own area. It kept the density of the computer, but on a phone it hid most columns, the user had to slide each list to read a row, and the fields of the event schedule were squeezed until their headers overlapped. The blocks cost height: a list of fifty (50) index values is several screens long on a phone. This is accepted, because a phone is used to check a few records, as set in [2.2](#22-users-and-their-tasks), and the search of each list shortens it. From 896 pixels up, any other table wider than its area, such as a version history, still slides sideways inside it, and a sideways swipe that reaches its edge stops there and does not pass on to the page.

A row of a list opens its record, as in [2.3.4](#234-familiar-patterns). Its first cell is a [link](#363-buttons-and-links) to the record, so that the keyboard reaches it and the user can open it in a new tab. The whole row also opens the record when it is clicked, and takes the [soft accent](#321-palette-and-roles) background when the mouse is over it, as set in [3.6.1](#361-states).

#### 3.6.8 Prices and calculation details

A price, either the [unit price](../../../README.md#244-unit-price-pu-and-market-rate) (PU) or the [par unit price](../../../README.md#243-par-unit-price-pu-par) (PU par), is shown as a [key figure](#231-visual-hierarchy), a number shown on its own at the size of the key figure in the [type scale](#332-type-scale-and-weights), with its label above it. When a security has both, the unit price (PU) is the key figure, and the par unit price (PU par) is a secondary figure next to it.

A result starts with a header that names what produced it: (i) the security, by its code, and the [version](../../../README.md#431-versions) that the calculation used, a link to that version in the [version history](#377-the-version-history) when the account can read the registry, as set in [3.8.5](#385-access-and-permissions); (ii) the calculation date; and (iii) the market rate, when the result has a unit price (PU). The header is [read-only data](#369-read-only-data). It keeps a price meaningful wherever it is read, in a copy or next to inputs that have since changed. Its version also shows whether a change just saved has reached the calculation service yet, which takes a short interval, as explained in [README 3.2.4](../../../README.md#324-synchronization-snapshots-and-the-queue). Without it, a price could be read as the result of inputs that did not produce it.

A price never appears without its calculation details, the steps that show how it was calculated, which the API returns with it. They sit below the price, always visible, because hiding them behind a button would break [precision](#21-quality-attributes):

1. the unit price (PU) comes with the payments of its [payment schedule](../../../README.md#242-payment-schedule) after the calculation date, each with its present value, and the unit price (PU) as their total. The API returns the total already cut by the output cut rule of the [modality](../../../README.md#232-modalities), the rule that sets the decimal places of a price, as explained in [README 2.5.2](../../../README.md#252-input-limit-intermediate-cut-rule-and-output-cut-rule). The frontend shows the total as it comes and never recalculates it;
2. the par unit price (PU par) comes with its components, shown as [read-only data](#369-read-only-data) in the order of its formula. Each component is one (1) value, with its own label, such as the start date of the interest period and the business days since it, never two (2) values in one (1) line, so that each one could become a cell from which the price is calculated.

The payment schedule is a table of four (4) columns from 896 pixels up. The payment date and the days have fixed, narrow widths, with headers that may break in two (2) lines, and the payment and its present value share the rest in equal parts, so that no width depends on the rows and each number fits one (1) line at the widest cut rule. A number with more digits than fit breaks into as many lines as it needs. Below 896 pixels it is a list of blocks, as every table, as set in [3.6.7](#367-tables), and every block has the same height, unless one (1) of its numbers breaks. The discarded alternative was to let the numbers break inside four (4) narrow columns, which gave rows of different heights.

Each part of the details has a heading that names what it shows, never the question it answers, and a [concept tip](#264-concept-tips) next to the heading tells how the price comes from it: (i) "Payment schedule", the term of the glossary, over the table of payments; and (ii) "Components of the par unit price (PU par)", over its components. Each part ends with the price it produces, in the same form as the other items of that part, with its label like theirs and its value set apart only by Medium weight: the unit price (PU) is the last row of its table, and the par unit price (PU par) is the last of its components, as read-only data. So no part needs a line or a layout of its own for its total, and the only lines inside a result are the rules that separate its parts and the rows of a table. The discarded alternative was a heading such as "How the unit price (PU) was calculated", which announced an explanation that only its tip gave.

When the API returns the [reading of a price](../../../README.md#26-reading-a-price-par-premium-and-discount), at par, at a premium or at a discount, the interface shows it in words, below the prices, with the value it compares the unit price (PU) to, such as "Reading: at a discount to the par unit price (PU par)." It gives no number, because the prices are just above it and the value it compares them to is on the screen of the security, so a security without a par unit price (PU par) reads "Reading: at a discount to the [face value at issue](../../../README.md#213-face-value-and-face-value-at-issue-vne) (VNE).".

A result is one (1) [panel](#342-grouping), with the [surface](#321-palette-and-roles) background and a thin [rule](#321-palette-and-roles) around it, from its header to its last detail, so that everything that one (1) calculation produced reads as one (1) unit, apart from the inputs beside it, and the panel holds nothing else, because it is the part that the user copies and, later, prints or exports. Inside it, from top to bottom, come: (i) the header; (ii) the prices, with their reading; (iii) the details of the unit price (PU); (iv) the details of the par unit price (PU par); and (v) the final note. The [logo](#312-logo-and-product-name), 24 pixels wide, sits in the top right corner of the header, inside the space of the panel, because a result is read on its own once it is copied or shared, and the logo tells where it comes from. It is hidden from screen readers, because the final note already names the calculation service. Thin rules separate these parts, each with 16 pixels of space above it and below it, the distance between two (2) fields, as set in [3.4.1](#341-spacing-scale), and no panel sits inside another.

It ends with a [note](#3612-notes) that says where the result comes from and what it is not, such as "Response recorded from the calculation service on 11/30/2026 at 6:00 PM (GMT-3), with version 4 of NTN-F-010135 and the rules of its modality at that moment. Not an offer or a recommendation.". Its date and time are those of the response, in the format of the language and the time zone of the browser, as set in [README 3.9.2](../../../README.md#392-values-in-the-frontend). A result is a record of one (1) moment, made with the version of the security and the rules of its modality that the calculation service held then, and it stays so once it is copied or shared, so the note is the same on every screen. A price of finmathly is a calculation, never advice to buy or sell.

#### 3.6.9 Read-only data

Read-only data is a set of labels and values that the user cannot change on that screen, such as the rules of the [modality](../../../README.md#232-modalities) of a security, shown on the record screen of the security. Each label sits above its value, aligned with the [fields](#364-fields) around it, but the value has no border, so that it never looks editable. On a record screen, each value is at least as high as a field, so that a locked record keeps the layout of an editable one and of its skeleton. A value and its label wrap when they do not fit, and are never cut, as set in [3.6.11](#3611-skeletons), and so does a note in the place of a value, as every note does, as set in [3.6.12](#3612-notes). Labels and values are the same as on the screen where that data is edited, so that the user recognizes them. A record that the account cannot change, such as a security seen without `registry:write`, keeps its fields in their places, drawn as read-only data: with no border, no background and no arrow, the value flush with its label, and out of the order of the keyboard, as other read-only data is. The decimal reference of a rate or a percentage stays, because it shows the value that the API holds.

#### 3.6.10 Confirmation dialogs

A dialog is an area that opens above the screen, over the [backdrop](#321-palette-and-roles), and asks for a decision before the user goes on. It is the only element with a shadow, as set in [3.5.1](#351-corners-borders-and-shadows). The way it works with the keyboard and with screen readers follows the [dialog pattern of the W3C↗](https://www.w3.org/WAI/ARIA/apg/patterns/dialog-modal/).

finmathly opens a dialog only before an action that loses work or deletes a record. Its title names the action, such as "Discard changes?" or "Delete modality?", and not "Are you sure?". Its buttons name their results, such as "Discard changes" and "Keep editing", never "Yes" and "No". The button that cancels the action, such as "Keep editing", is the [primary button](#363-buttons-and-links), and the keyboard starts on it, so that pressing Enter by mistake never loses anything. The dialog and its backdrop fade in and out together, as set in [3.5.3](#353-motion).

While its action waits, a dialog stays open, with its button in the [loading state](#361-states), and it closes when the response comes, whatever it is, so that a [message box](#366-message-boxes) never appears under the backdrop.

When a dialog closes, the focus goes back to the element that opened it, as the pattern requires, without acting on it: a [combo box](#365-combo-box) that receives the focus back does not open its list again.

When the user leaves a record screen with unsaved changes by one (1) of the first three (3) ways set in [3.8.3](#383-leaving-a-screen), signs out, or signs in again after the session ended, this dialog asks whether to discard them, so that leaving a record screen never discards work silently.

#### 3.6.11 Skeletons

A skeleton is a gray shape, in the [rule](#321-palette-and-roles) color, that takes the place and the size of content that is still loading. It shows that the content is coming and reserves its space, which prevents a [layout shift](#243-layout-shift).

A skeleton is used only for a wait that no button started, such as the rows of a list or the prices of a calculation, as set in [3.6.1](#361-states). During an action started by a button, what the action will replace, such as the fields of a record that is being saved, stays on the screen until the response comes.

A skeleton comes in two (2) moments. At once, with the rest of the screen, it holds the place of the content and shows the texts that the screen already knows, such as titles, labels and table headers. Its gray shapes show only when the wait passes 400 milliseconds, the limit of [2.4.2](#242-response-time), and fade in over 200 milliseconds. A fast response therefore fills the places that were held, and nothing flashes or moves. A response that comes soon after the 400 milliseconds finds the shapes still faint.

Three (3) alternatives were discarded: (i) to show the shapes at once, which made them flash on every fast response, as on a local environment; (ii) to show nothing of the skeleton before 400 milliseconds, which left the screen without its content and then moved it; and (iii) to keep the shapes for a minimum time once they show, as [some libraries do↗](https://github.com/smeijer/spin-delay), which would hold back data that has already arrived.

A skeleton stands for the whole screen, never for part of it: (i) the header, with the title, the code of the record when the list or a link already gave it, the links beside the title, such as the version history, and the buttons, in gray and in their place; (ii) every section of the screen, down to the last, such as the event schedule and the audit of a security; and (iii) the texts that the screen always shows, such as its notes and the link back to the list, also in gray. A skeleton that stops halfway lets the sections below it jump down when the data arrives. The discarded alternative was a skeleton of the first sections only, shorter to build, which moved the rest of the screen on every load.

A screen also leaves its skeleton at once. A screen that needs several requests to open, such as the record of an index, which reads the index and its latest values, starts them all together, because none of them needs the answer of another, and shows its content only when all of them have answered, so that no part shows data while another still shows its skeleton. When the request of a part that the screen can do without fails, such as the latest values of an index, the screen opens with a [note](#3612-notes) in its place, such as "The values did not load.". When a part that it needs fails, the whole screen shows the failed state, as set below. A part that the user opens after the screen, such as the next page of a list, a version of the [version history](#377-the-version-history) or a calculation, waits behind its own skeleton, even when the address opens it, and never shows its content before the screen does. The discarded alternative showed each part as soon as its own request answered, which left a screen half loaded and half gray, looking broken, and chained the requests, one (1) waiting for the other, which doubled the wait.

A skeleton has the layout of what it stands for, so that the content takes its place without moving anything:

1. a list shows its table, with its header, its columns at their final widths, as set in [3.6.7](#367-tables), and as many rows as reach the bottom of the window, of the height of a row of data, with a gray bar in the place of each value, because rows beyond the window would show nothing and fewer rows would leave part of the window empty. The next page of a list waits behind five (5) such rows at its end, as set in [3.7.1](#371-list-and-record-screens);
2. a record screen shows its sections, with their titles and the labels of the fields that every record of its kind has, and a gray block in the place of each field or value. The record screen of a security also holds the place of the rules of its modality, which every security shows, and the record screen of an index the place of its latest twelve (12) values and of the link to all of them, as set in [3.7.1](#371-list-and-record-screens);
3. the price calculation screen opened with a security in its address holds, while the securities load, the place of the data and rules of the security and of the fields of the calculation, so that the result, which comes after them below 896 pixels, does not move when they arrive;
4. the result of a price calculation that is being calculated again is the previous result itself. For the first 400 milliseconds, all of it stays readable in the [muted ink](#321-palette-and-roles), which tells that it is no longer current, so that a fast response changes the numbers without making them vanish first. After that, its labels keep the muted ink, and so their contrast, and a gray bar in the place of everything that the calculation service returned, which is the code and the version of the security, the dates, the rates, the numbers, the sentence of the reading and the final note, so that the new result changes no height and nothing of the previous result reads as current. The first result of a security has no previous one, so its skeleton has the layout of the recorded result of the [landing page](#375-the-landing-page), with every value hidden, and the payment schedule that comes may be longer or shorter.

A skeleton is built only from what the screen knows before the data arrives. It keeps nothing from a record or a list shown before. The discarded alternative remembered each record that the session had loaded and used it as the skeleton of its next visit. It removed the shift of a second visit, at the cost of a memory to keep correct in every screen, and it did nothing for the first visit, which is the one that counts.

A [layout shift](#243-layout-shift) is accepted only for what the data decides, and then it is mapped here and made as small as it can be. Everything else keeps, in the skeleton, the place and the height that it has with the data, on every width and in both languages: a field keeps its label, its reference line and its note, and the header of a record screen is as high as the primary button, so that a button that comes with the data moves nothing.

A line break moves a screen only when the data sets the text that breaks, and that shift is mapped below. A text that the screen always shows, such as a title or a label, is the same in the skeleton, so its breaks move nothing:

1. the title of a record screen, which is its code, stays on one (1) line beside its buttons and ends in an ellipsis when it does not fit, as on a phone with a long code, which the code field of the record shows in full. A title of fixed text, such as "Securities", is never cut: when it and its buttons do not fit one (1) line, the buttons go down to a line of their own, below the title, as they do in its skeleton. The links below the title take the full width, under the title and the buttons;
2. a read-only label and its value wrap when they do not fit, and are never cut, because [WCAG requires that content reflow↗](https://www.w3.org/TR/WCAG22/#reflow) to 320 pixels with no loss of information, and a cut value, such as the contractual rate of an NTN-F, lost its convention. A label is fixed text, so its lines never move anything. A long value takes as many lines as it needs, which is a shift that the data decides, mapped below;
3. a note in the place of a field is as high as that field, as set in [3.6.12](#3612-notes).

An ellipsis is the character "…" that the browser puts at the end of a text of one (1) line that does not fit. It ends only the title of a record screen, as set above, and the cells of a block, as set in [3.6.7](#367-tables), whose record shows the value whole, always at the end of their only line, never in the middle of a text and never at the end of a text of several lines. A note and a message never end in an ellipsis: they take the lines that their text needs, as set in [3.6.12](#3612-notes) and [3.6.6](#366-message-boxes), because a note or a message cut short loses its reason. A text cut at the edge of its box without an ellipsis is a defect, because nothing tells the user that a part is missing.

What the data decides, and how the skeleton holds its place:

1. the number of rows of a list, of an event schedule, of the latest values of an index or of a payment schedule: a list shows the rows that reach the bottom of the window, the event schedule of a security three (3), the values of an index twelve (12), and the payment schedule of a first result the rows of the recorded result of the [landing page](#375-the-landing-page), as set above;
2. the rules of the modality of a security, which are four (4) to six (6) read-only pairs: the skeleton shows five (5);
3. the fields that the modality of a security asks for: the skeleton shows the four (4) places of the remuneration, which an indexed security fills, and a fixed-rate security puts a note, as high as a field, in the place of the index and its percentage, so nothing moves from 896 pixels up, where the two (2) share a row;
4. the conventions of a modality: the skeleton shows two (2) places for the remuneration and two (2) for the day count conventions, because each place holds a field or the [note](#3612-notes) that takes its place, on the form and on the read-only data of a locked modality;
5. whether a modality or an index is locked, which decides between its read-only data and its form: the skeleton has the layout of the locked record, which is what a record in use is, and a read-only pair is as high as a field, so the form of an unlocked record differs only in what it adds;
6. whether an index has values: a note takes the place of the table of an index with none;
7. whether a security has a unit price (PU): an indexed security shows, in the price calculation, a note as high as the field of the market rate, and the date of the last value of its index under the calculation date;
8. the length of a read-only value, such as the contractual rate of a security with its convention: the skeleton holds one (1) line, as high as a field, and a value that does not fit, mostly on a phone, grows its pair by a line.

The note of the state of a modality or an index has a reserved place in the skeleton, as high as the longer of its two (2) texts, as set in [3.7.1](#371-list-and-record-screens).

Once its shapes show, the skeleton pulses, as set in [3.5.3](#353-motion), so that the user sees that the system is still working. The Nielsen Norman Group notes that such a [pulsating skeleton↗](https://www.nngroup.com/articles/skeleton-screens/) works like a wait animation and makes the wait feel shorter. The pulse starts from half visible, where the fade ends. A skeleton that flashed is what the Nielsen Norman Group finds can make users [feel that they cannot keep up↗](https://www.nngroup.com/articles/skeleton-screens/). The content replaces the skeleton at once.

When the content does not load, the failed state, its skeleton gives way to a [note](#3612-notes) that says so, such as "The securities did not load.", and the error, with how to fix it, goes to a [message box](#366-message-boxes), as set in [2.4.2](#242-response-time). The skeleton never gives way to the empty state of [3.6.1](#361-states), which would say that there is nothing to show. A record is one (1) load for the user: when any part that it needs does not load, such as the modalities, the indexes or the rules of the modality of a security, the whole record shows the failed state, because a record drawn without them would show wrong data, such as a blank modality. When the code of the record is not known, its title is the kind of the record, such as "Security", and not a skeleton that pulses beside the note. A part that the record can do without, such as the latest values of an index, shows its own note in its place, such as "The values did not load.".

#### 3.6.12 Notes

A note is the component that shows a [note](#262-messages-and-notes). When it appears and what it says are set in [2.6.2](#262-messages-and-notes), and this section sets how it looks and where it sits.

A note is a sentence in the [muted ink](#321-palette-and-roles), at the size of notes in the [type scale](#332-type-scale-and-weights), with no background, no border and no icon, and at most as wide as a paragraph, as set in [3.3.3](#333-line-height-and-line-length). It looks like part of the page because it describes the screen itself. A [message box](#366-message-boxes) floats above the page because a message is not part of the screen. A note is never cut: it takes the lines that its text needs, even in the place of a [read-only value](#369-read-only-data), as in a version of the [version history](#377-the-version-history).

A note sits where the user looks for what it explains:

1. in the place of what is absent, such as a field that the [modality](../../../README.md#232-modalities) does not allow, as set in [3.7.2](#372-the-record-screen-of-a-security), or the table of a list with no rows, as set in [3.6.1](#361-states). A note in the place of a field is as high as that field, with its label and its reference line when the field has them, so that a field and the note that replaces it take the same room and a [skeleton](#3611-skeletons) holds one (1) place for both. From 896 pixels up, where the note stands beside other fields, its text is centered on the box of the field, and not on its label and box together, so that it lines up with the value in the box beside it. The discarded alternative centered it on the whole height, which left the text about 10 pixels above that value, and looked like a mistake. Below 896 pixels, and in a section that holds only the note, nothing stands beside it, so its text is centered on the whole height. It grows only when its text needs more lines, a shift mapped in [3.6.11](#3611-skeletons). A note beside a checkbox is as high as the checkbox. When a section, or the rest of one, depends on a choice not yet made, a note takes its place and names that choice, such as "Choose the category first: it decides the fields of this section.", so that the section never shows a title with nothing below it. When only one (1) field depends on a choice not yet made, among other fields that show, such as the decimal places of a rule not yet chosen, its place stays empty, because no note can yet say why it is absent;
2. below the field it concerns, 4 pixels away, after its [validation error](#364-fields), only as high as its text, and tied to the field, so that a screen reader reads it after the label, as the [W3C advises for instructions↗](https://www.w3.org/WAI/tutorials/forms/instructions/);
3. at the top of what it concerns as a whole, such as below the page title for the state of a [record](#371-list-and-record-screens).

The discarded alternative was a box with a background and a border. It would make a note look like a message box, and the user could no longer tell at a glance an explanation that stays from a message that goes.

#### 3.6.13 Concept tips

A concept tip is the component that shows the definition of a concept, set in [2.6.4](#264-concept-tips). It opens from a button with the [information icon](#352-icons), next to the name of the concept, by click, tap or keyboard. It never opens just because the mouse or the keyboard passes over it, so that it never covers content that the user did not ask to cover. It stays open until the user closes it with Esc, a second click or a click outside it, or leaves the screen. It floats above the page, with the [surface](#321-palette-and-roles) background and a thin rule around it, as set in [3.5.1](#351-corners-borders-and-shadows), and it is at most as wide as a paragraph, as set in [3.3.3](#333-line-height-and-line-length).

A tip starts with the name of the concept and its definition in one (1) sentence. When the definition explains each of several cases or steps, such as what each of the three (3) categories earns or the order of the components of a price, the tip shows them as a list, one (1) item per line, punctuated as every list of finmathly, as set in [2.6.1](#261-voice), so that the user compares them at a glance instead of finding them inside a long sentence. A list that would only name the options of a field, such as the cut rules of a [combo box](#365-combo-box), is not made: the field already shows them, and the tip names them in its sentence.

The button of a tip sits inside the line of the label, heading or column header that it explains, right after its text, never at the end of the width that a column keeps for its header in the longer language, as set in [3.6.7](#367-tables), and it never moves that text. It never wraps to a line of its own, at any width: it keeps to the last word of the text, so that when the line runs out, the word and the button go down together. Its icon is in the [accent](#321-palette-and-roles), and in the accent hover under the mouse and while pressed, with no background, because it sits inside a line of text. It is as tall as the line, so that the label keeps its height and its baseline, and text next to it with no tip stays aligned with it, in a row of labels as in the header of a table. Its click target still meets the [24 by 24 pixels of WCAG↗](https://www.w3.org/TR/WCAG22/#target-size-minimum), because it extends beyond the drawing of the icon without taking space in the line.

### 3.7 Screens

A screen is a whole page of finmathly, assembled from the [components](#36-components) of 3.6. Every kind of record that has screens of its own, which are securities, modalities and indexes, has the same two (2) screens, a list and a record, set in [3.7.1](#371-list-and-record-screens). Seven (7) screens and views also have rules of their own: (i) the record screen of a security, whose fields change with its [modality](../../../README.md#232-modalities), in [3.7.2](#372-the-record-screen-of-a-security); (ii) the record screen of a modality, whose fields change with its category, in [3.7.3](#373-the-record-screen-of-a-modality); (iii) the price calculation screen, the only screen that calculates and the [home](#382-home-and-addresses), in [3.7.4](#374-the-price-calculation-screen); (iv) the landing page, the only screen built for a person who is not signed in, in [3.7.5](#375-the-landing-page); (v) the not-found screen, in [3.7.6](#376-the-not-found-screen); (vi) the [version](../../../README.md#431-versions) history of a security and of an [index value](../../../README.md#445-index-and-index_value), in [3.7.7](#377-the-version-history); and (vii) the values of an index, in [3.7.8](#378-the-values-of-an-index). The return from the identity provider, which shows the landing page with its "Sign in" buttons reading "Signing in…", is set in [3.8.4](#384-signing-in-signing-out-and-the-end-of-a-session). How the user moves between them is set in [3.8](#38-navigation).

#### 3.7.1 List and record screens

Securities, modalities and indexes each have two (2) screens:

1. a list screen, with a search field, the link that registers a record, such as "Register security", which opens the record screen of a new record and has the look of the [primary button](#363-buttons-and-links), as set in [3.6.3](#363-buttons-and-links), and a table with one (1) row per record;
2. a record screen, the same for creating and for editing, with the fields of the record, a primary button that saves it and the [link](#363-buttons-and-links) back to its list, such as "Back to securities", which asks before discarding unsaved changes, as set in [3.6.10](#3610-confirmation-dialogs).

A record that exists only inside another record is edited from its owner, as in the [class diagram](../../../README.md#41-class-diagram): the [events](../../../README.md#215-events-and-interest-periods) on the record screen of the security, and the [index values](../../../README.md#224-index-and-index-values) on the screen of the values of the index, which the record screen of the index opens. They follow two (2) models, because they change in two (2) ways, as explained in [README 4.3.1](../../../README.md#431-versions): the events of a security come from its contract and change with it, while the values of an index arrive, and are corrected, one (1) at a time:

1. an event is part of its security: it has no version of its own and travels in the [snapshot](../../../README.md#432-snapshots) of the security. So the events are edited in the table of the record screen, row by row, and saved together with the security, by "Save security", in one (1) new version, as set in [3.7.2](#372-the-record-screen-of-a-security). A modality has no parts, and is saved in the same way;
2. an index value has its own version and its own snapshot, as set in [README 4.4.5](../../../README.md#445-index-and-index_value). So each value is saved on its own, at once, by "Save value", on the screen of the [values of its index](#378-the-values-of-an-index), and never together with the index.

Both models have the same list screen and the same record screen, set above. What differs is where the parts of a record are edited and how they are saved.

Every column of a list appears on the record screen that its row opens, so that opening a record never hides what the list showed: the code, the name, the modality, the maturity date and the category as fields or [read-only data](#369-read-only-data), and the reference date of the latest value of an index as the first row of its values. The column "Last updated" shows two (2) of the four (4) [audit attributes](../../../README.md#425-audit-attributes-and-times), `updatedAt` and `updatedBy`, the only ones that an item of a list carries, as set in [README 3.8.6](../../../README.md#386-lists-pages-search-and-filters), and every record screen ends with a section "Audit" that shows all four (4) as read-only data: "Created by", "Created at", "Updated by" and "Updated at" ("Criado por", "Criado em", "Atualizado por" and "Atualizado em"). A new record has no audit section until it is saved. An index value shows its own audit in its row and in its [history](#377-the-version-history).

An index can have thousands of values, so they have a screen of their own, set in [3.7.8](#378-the-values-of-an-index). A correction changes only the value, so the reference date of a saved value is read-only. A new value of a monthly index number is typed as a [month](#364-fields), because its reference date is always the first day of that month.

A modality is [locked](../../../README.md#447-locked-modalities-and-indexes) while at least one (1) security refers to it, and an [index](../../../README.md#447-locked-modalities-and-indexes) while at least one (1) security or index value refers to it.

The record screens follow three (3) rules of the [README](../../../README.md#4-data-model): (i) a locked modality or index can be neither changed nor deleted, as explained below; (ii) a security or an index value is never deleted, only corrected, and an unlocked modality or index is deleted after a [confirmation dialog](#3610-confirmation-dialogs); and (iii) a save that conflicts with a newer version fails, as explained next.

A save of a security, an index value, a modality or an index fails when the stored version differs from the one the user read, as set in [README 3.8.7](../../../README.md#387-changes-optimistic-locking-and-idempotency). The error of a security or an index value names both versions and who saved the newer one, such as "Security not saved. Version 5 was saved by maria.souza on 11/30/2026 at 2:32 PM (GMT-3), after you opened version 4. Please note your changes, reload the security and apply them again.". A modality and an index have a version only for this check, which the screen never shows, so their error names who saved and when, such as "Modality not saved. maria.souza saved it on 11/30/2026 at 2:32 PM (GMT-3), after you opened it. Please note your changes, reload the modality and apply them again.". When the user saves a new index value for a date that already has one, because someone else saved it after the user looked or because it lies beyond the values on the screen, the error names who saved the stored value last and when, such as "Value not saved. The IPCA value for November 2026 already exists, last saved by maria.souza on 11/30/2026 at 2:32 PM (GMT-3). Please type the month again to correct it.", and the screen shows that value, so that typing it again corrects it. The screen keeps what the user typed.

The secondary button "Reload security", "Reload modality" or "Reload index", at the top of the screen, which shows only after such an error or after a save that may not have happened, as set below, opens the [confirmation dialog](#3610-confirmation-dialogs) "Discard changes?" and then shows the stored version. It reloads only the record, not the page, because reloading the page would also sign the user in again, as set in [README 3.10.8](../../../README.md#3108-token-renewal-session-and-sign-out).

The record screen of a security shows its version as [read-only data](#369-read-only-data), next to its code, with the link "Version history", and the table of the [values of an index](#378-the-values-of-an-index) shows the version of each value, with the button "Show history", both set in [3.7.7](#377-the-version-history), because a saved change, a refused save and a price all name a version. A save with nothing changed is sent as any other, and the API answers with the version that the record already had, as set in [README 3.8.7](../../../README.md#387-changes-optimistic-locking-and-idempotency), so the screen shows an information message, such as "Nothing changed, so the security is still version 4.", or, for a modality or an index, whose version the screen does not show, "Nothing changed in modality LTN.", because the API makes no version for an update that changes nothing, as set in [README 4.3.1](../../../README.md#431-versions). The discarded alternative was a frontend that compared the form with what it had read and sent nothing, which would repeat in the frontend a rule that belongs to the API.

After a save, the record screen loads the saved record again from the API, behind its [skeleton](#3611-skeletons), so that the screen always shows what the API stored, with its new version and its audit. The page keeps its height while the skeleton shows, so that the scroll does not move, and the focus returns to the button that saved. Two (2) saves differ: (i) a new record gets the address of the saved record first, as set in [3.8.2](#382-home-and-addresses), so the screen changes, the focus moves to its title and the page opens at its top; and (ii) a save of a security that changes nothing stores nothing, so the screen is not loaded again and keeps its form, with the events in the order of their dates. The discarded alternative drew the record from the response of the save, without a new request, which saved a wait but trusted the frontend to rebuild what the API had stored.

While a save waits, the fields of the record are locked: a field, a [combo box](#365-combo-box), a checkbox and a button that changes the form, such as "Add event", take no change, because the screen loads the record again after the save and would discard, without a word, anything typed in the meantime. A locked field keeps its look, its value and its place in the keyboard order, and the focus stays where it is, as [3.6.1](#361-states) requires of the button that waits: it is marked as unavailable with `aria-disabled`, a field of text also takes the `readonly` attribute, and none takes the `disabled` attribute of HTML. The pointer shows the wait over a locked field, as it does over the button. The buttons that reload and delete the record wait in the same way, because either would act on a record that the save is changing. The fields unlock when the response comes, so after a save that failed the user goes on from what the form holds. The form of the [values of an index](#378-the-values-of-an-index) locks nothing, because it stays as it is after a save.

The record screen of a locked modality or index shows its data as [read-only data](#369-read-only-data) and hides the buttons that save and delete it, instead of showing them disabled, as in [2.3.2](#232-cognitive-load).

Below the title, the record screen of every modality and every index has a [note](#262-messages-and-notes) of its state, locked or not. The screen of a new record has no such note, because a record not yet saved has no state. A locked record says why and what to do, such as "Securities refer to this modality, so it cannot be changed or deleted. Each security is calculated with the copy of these rules made when it was saved, and a change here would not reach that copy. To change its rules, please register a new modality and move the securities to it.", the second sentence only to an account that can change the registry, as set in [3.8.5](#385-access-and-permissions), and one that is not locked says so, such as "No security refers to this modality yet, so it can be changed or deleted.", or, to an account that cannot change the registry, only "No security refers to this modality yet.". Only the data tells which of the two (2) applies, so the note has a fixed place: it is as high as the longer of its two (2) texts at the width of the screen, and its [skeleton](#3611-skeletons) reserves that height with gray bars, so that the note pushes nothing when it arrives. The discarded alternatives were: (i) a note only for a locked record, which arrived after the skeleton and pushed down everything that the skeleton had announced; and (ii) the note after the data, which moved nothing but left the reason out of sight, at the end of the screen.

The values of a locked index are not locked: the user can still add and correct them, on the same screen.

Someone else may link a security to a modality or an index while the user is editing it. The API then refuses the save with an error in a [message box](#366-message-boxes), and the screen shows the record again, now locked.

A new record whose code is taken shows an error such as "Security not saved. The code NTN-B-150531 belongs to a security last saved by maria.souza on 11/30/2026 at 2:32 PM (GMT-3). Please open that security, or use another code.". It names who saved that security last and when, which the error of the API carries, as set in [README 3.8.8](../../../README.md#388-errors), and never who registered the code, which nothing records. The secondary button "Open that security", "Open that modality" or "Open that index", at the top of the screen, which shows only after this error, opens the record that the error names, by the id that the error carries, after the [confirmation dialog](#3610-confirmation-dialogs) "Discard changes?" when the user typed something.

A save or a deletion may not have happened when the server does not answer or the service fails, as set in [2.4.2](#242-response-time). The user can always try it again, because every change of the API is idempotent and refuses a repeat, as set in [README 3.8.7](../../../README.md#387-changes-optimistic-locking-and-idempotency), so each screen only has to show the user whether it happened:

1. a save of a stored record shows the button "Reload security", "Reload modality" or "Reload index", as after a save that conflicts, and the error asks the user to reload the record before saving it again. The screen does not reload it by itself, because the stored record would replace what the user typed. A save tried again after one that went through ends in a version conflict;
2. a save of a new record has nothing to reload, so the error asks the user to save it again, such as "Security may not have been saved, because the server did not answer within 30 seconds. Please save it again: if it was saved, the error will say that its code is taken.". A save tried again after one that went through ends in the error of a code taken, with the button that opens that record;
3. a deletion shows the list again, loaded from the API, with an error such as "Modality may not have been deleted, because the server did not answer within 30 seconds. Please check in the modalities, which were loaded again, whether it was deleted before you delete it again.". A deletion tried again after one that went through ends in an error that says the record no longer exists;
4. a save of an index value loads the values again, as set in [3.7.8](#378-the-values-of-an-index), because there the table and the form are apart, and the form keeps what the user typed.

The button that deletes an unlocked modality or index, such as "Delete modality", sits at the end of its record screen, after its audit section, on the right, so that its right edge lines up with the button that saves above, and not with the buttons beside the title. Beside the title stays only the [primary button](#363-buttons-and-links) that saves, with "Reload" after a save that conflicts or may not have happened, or "Open that modality" after a code taken, which fit beside the title on a phone too, and the deletion, rare and destructive, stays away from the button used on every visit. A deletion shows a message, such as "Modality NTN-B deleted.", and then the list. When the API refuses it, because someone linked a security to the modality after the user opened it, the error says so, and the screen shows the record again, now locked. The note of a locked modality links to the securities that lock it, with "Securities of this modality", which opens the list of securities filtered by it, so that the user can find the securities to move. The note of a locked index has no such link: securities or values lock an index, and the API says only that it is locked, so the link could open a list with no security. The user finds the securities of an index with "Search by index", in the list of securities.

A list has the search field "Search by code", which finds, as the user types, after the [typing pause](#253-the-typing-pause) of 250 milliseconds, the records whose code starts with the text typed, without regard to case, as set in [README 3.8.6](../../../README.md#386-lists-pages-search-and-filters). The list of securities also has two (2) [combo boxes](#365-combo-box), "Search by modality" and "Search by index", named as the search field is, because the three (3) narrow the same list. They filter it by the modality and the index, the two (2) columns of a security that have a database index for that search, as set in [README 4.4.8](../../../README.md#448-database-indexes), alone or with the search, and the address keeps them, such as `/securities?modality={id}`. The search field and the filters sit in one (1) row, each one (1) column of a row of four (4), as set in [3.4.4](#344-grid). Each has a button with the close icon at its end, such as "Clear search" or "Clear modality", shown only while it holds something, which empties it and shows every record again. No note repeats what the filters show, because the fields already show it.

A list shows its first fifty (50) records, in the order of their code, and loads the next fifty (50) when the user scrolls near its end, 400 pixels before the last row comes into view, so that the rows are usually there before the user reaches them, as set in [README 3.8.6](../../../README.md#386-lists-pages-search-and-filters). While a page loads, five (5) rows of [skeleton](#3611-skeletons) wait at the end of the table, and a screen reader hears how many rows arrived. If a page does not load, its skeleton goes, a [message box](#366-message-boxes) says so, and the next scroll tries again. The discarded alternative was the secondary button "Show more securities" at the end of the list, one (1) more click for every fifty (50) records. The Nielsen Norman Group warns that loading as the user scrolls [hurts the search for something specific↗](https://www.nngroup.com/articles/infinite-scrolling-tips/), and pushes the footer out of reach. In finmathly the search by code finds a specific record, and the footer holds nothing that the user needs while working, so these costs are small.

Every list shows when and by whom each record was last updated. The list of indexes also shows the reference date of the latest value of each index, in the column "Latest reference date", so that the user sees which index may lack a value just published. finmathly does not say that a value is late, because it does not know when each index is published.

A new installation has no records, and a security needs a modality and, when it has an index, an index. So the empty list of securities says so in its [note](#3612-notes), such as "No security is registered yet. A security needs a registered modality and, when it has an index, a registered index.", and a [combo box](#365-combo-box) with no options says the same in a note below it.

The record screen of an index shows, below its identification, its latest twelve (12) values, read-only, the most recent first, under the heading "Latest values", which its skeleton shows too, with the header of the table, and the link "All values of IPCA", which opens the [values of the index](#378-the-values-of-an-index), where the user adds, corrects and searches them. An index without values has a [note](#3612-notes) in the place of the table, because its first value [locks](../../../README.md#447-locked-modalities-and-indexes) it: "This index has no values yet. Once it has one, nobody can change or delete the index.". A new index gets its values only after it is saved, and a note in their place says so. The record screen saves only the index, and the screen of its values saves only values, so that each screen has one (1) thing to save. The discarded alternatives were: (i) the form of the values on the record screen, next to "Save index", which made the user wonder whether a saved value still needed "Save index"; and (ii) every value on the record screen, thousands for a daily rate, which pushed its audit section out of reach.

What a user whose account cannot change a kind of record sees is set in [3.8.5](#385-access-and-permissions).

#### 3.7.2 The record screen of a security

The record screen of a security has four (4) sections, in this order: (i) identification, with the code, the name and the [modality](../../../README.md#232-modalities); (ii) dates; (iii) face value and remuneration, with the [face value at issue](../../../README.md#213-face-value-and-face-value-at-issue-vne) (VNE), the rates and the index, because the face value is what the rates and the index apply to, and it is a value and not a date; and (iv) [events](../../../README.md#215-events-and-interest-periods), in a [table](#367-tables), whose title has the [concept tip](#3613-concept-tips) of the events. Each section has a section title, as set in [3.3.2](#332-type-scale-and-weights), and the sections are separated by space, as set in [3.4.1](#341-spacing-scale).

This is the only record screen whose fields change with another record. The modality is chosen first, in a [combo box](#365-combo-box), because its rules decide the rest of the screen. Choosing it shows its rules as [read-only data](#369-read-only-data) and hides the fields that the modality does not allow, as set in [2.3.2](#232-cognitive-load). A [note](#262-messages-and-notes), in the place of each hidden field, explains its absence, such as that of an index on a fixed-rate security.

Changing the modality clears every value that the new modality does not accept: the contractual rate, the adjustment start date, the index and its percentage, the amortization base, and, of the events, all of them when the new modality allows no event, and otherwise the type of each event that it does not allow. So, before it clears them, finmathly opens a [confirmation dialog](#3610-confirmation-dialogs) that names every one of them, such as "Change modality? The index and the index percentage will be cleared.", with the buttons "Change modality" and "Keep modality". The list comes from the same rule that clears the form, so that the dialog never names less than what is cleared. A value that the frontend suggested and that would come back by itself is not named, such as the index percentage of 100% of a new security, or an adjustment start date equal to the compounding start date. A modality with an index suggests 100% again when the percentage is empty. When no value would be lost, the modality changes with no dialog.

In the dates, an empty start date takes the value of the date field before it when the user leaves that earlier field: the compounding start date takes the issue date, and the adjustment start date takes the compounding start date, because most securities start both on their issue date, as [README 2.1.2](../../../README.md#212-dates) explains, and the user changes them when they differ.

The events are a [table](#367-tables) of fields, one (1) row per event. The table shows the events sorted by date when the screen opens and after each save. While the user edits, each row stays where it is, and a new row goes to the end, because sorting at each change would move a row away from the hand of the user. The table has these columns: (i) the event date; (ii) the event type, chosen in a [combo box](#365-combo-box) among the types that the modality allows, as set in [README 4.4.1](../../../README.md#441-modality); and (iii), only when the modality allows an amortization, the amortization fraction, a percentage that only an amortization has. In the other rows that cell is empty, and one (1) [note](#3612-notes) below the table explains it once: "Only an amortization has an amortization fraction.". The discarded alternative was a note in each empty cell, which repeated the same sentence in almost every row.

Each column of fields of the table spans three (3) columns of the [grid](#344-grid), as a filter of a list does, so that the fields line up with the fields of the sections above. The table of events does not slide sideways, unlike a table of data, so that the list of a [combo box](#365-combo-box) in a row floats out of the table instead of making it scroll. Below 896 pixels, each event is a block with its fields one (1) below the other, each under its label, and "Remove event" at its end, as set in [3.6.7](#367-tables).

Each row ends with the [row button](#363-buttons-and-links) "Remove event", on the right edge, and the secondary button "Add event", below the table, adds an empty row. When an event is removed, the focus goes to the same button of the next event, to that of the event before when there is no next, or to "Add event" when none is left, because the button that the user pressed left the page with its row. Neither saves anything: the events are saved with the security, by "Save security", in its next version, as set in [3.7.1](#371-list-and-record-screens). Two (2) events of the same type on the same date, which [README 4.4.3](../../../README.md#443-event) forbids, are refused by the API when the user saves, in a message box that names the date and the type, because the rule involves two (2) rows, as set in [2.6.2](#262-messages-and-notes). When the schedule has at least one (1) amortization, the [amortization base](../../../README.md#214-amortizations) appears below the button "Add event", as [README 4.4.2](../../../README.md#442-security) requires, and nothing takes its place otherwise, because it appears as a result of an amortization that the user adds.

A security with no event has a note in the place of the table: "No event is registered for this security.". Why maturity is never an event, because on that date the issuer always pays the accrued interest and repays the rest of the face value, is told in the tip of the title, as [README 2.1.5](../../../README.md#215-events-and-interest-periods) explains, so that the note says only what the user sees. Before a modality is chosen, the section holds only the note "Choose the modality first: its rules decide the events of this security.", and a modality that allows no event, such as the LTN, leaves only a note, such as "LTN allows no event, so this security has none: on the maturity date, the issuer pays any accrued interest and repays the rest of the face value.", in the same words as the tip of the events, with no table and no "Add event", so that the user never adds an event that no type could fill. Changing to such a modality clears the events, after the dialog set above.

The link "Price calculation", which opens the [price calculation screen](#374-the-price-calculation-screen), sits at the top of the record screen of a saved security.

#### 3.7.3 The record screen of a modality

A [modality](../../../README.md#232-modalities) holds the rules that every security of its kind follows. Its fields, and which of them depend on others, are set in [README 4.4.1](../../../README.md#441-modality), and this section sets only how the screen presents them.

The screen has one (1) section for each group of fields of README 4.4.1, in the order of the README, each with a section title, as set in [3.3.2](#332-type-scale-and-weights): identification, remuneration, day count conventions, input limit and cut rules, and the event types that the modality allows, as [checkboxes](#364-fields).

As on the [record screen of a security](#372-the-record-screen-of-a-security), the field that decides the others, the [category](../../../README.md#231-categories), is chosen first. In a floating-rate modality, the event types also wait for the index factor application, with a note that says so, because that choice decides whether the modality has a [source of interest](../../../README.md#228-compounding-factor-of-a-security), as set in [README 2.3.2](../../../README.md#232-modalities). A field that the category or another field does not allow, by the rules of README 4.4.1, is hidden, with a [note](#3612-notes) in its place that says why, such as "A floating-rate modality never has a contractual rate.", as set in [2.3.2](#232-cognitive-load). A field whose value the category fixes is not a field either: the note gives its value, as in that example. Changing the category may hide fields in which the user has already chosen values, so it opens the [confirmation dialog](#3610-confirmation-dialogs) "Change category?", which names the fields that will be cleared.

A modality has a version only for the check of [README 3.8.7](../../../README.md#387-changes-optimistic-locking-and-idempotency), which keeps no history, so its record screen shows no version and no link to a version history. Once a security refers to it, it is [locked](../../../README.md#447-locked-modalities-and-indexes), and its record screen shows its rules as [read-only data](#369-read-only-data), in the same sections, as set in [3.7.1](#371-list-and-record-screens).

#### 3.7.4 The price calculation screen

The price calculation screen opens in four (4) ways: (i) as the [home](#382-home-and-addresses), after the sign-in or from the logo, with no security chosen; (ii) from the navigation of the [top bar](#381-the-top-bar), in the same way; (iii) from the record screen of a saved security, by the link "Price calculation", with that security chosen; and (iv) from an address that names a security and, after a calculation, its inputs, as set in [3.8.2](#382-home-and-addresses).

It is one (1) screen, laid out as the [landing page](#375-the-landing-page), so that the landing page shows what the screen delivers: from 896 pixels up, the inputs take the left five (5) columns of the [grid](#344-grid) and the result the right seven (7), their tops on the same line, and below that width the result comes after the inputs. It has three (3) parts: (i) the security, chosen in a [combo box](#365-combo-box), with the data and the rules that the calculation uses; (ii) the inputs of the calculation, which are the [calculation date](#252-defaults) and, when the security has a unit price (PU), the market rate, side by side from 896 pixels up, both empty, as set in [2.5.2](#252-defaults); and (iii) the result.

The data and the rules of the security are shown as [read-only data](#369-read-only-data), as set in [2.3.3](#233-recognition-rather-than-recall): the modality, the maturity date, the contractual rate and its day count convention, the index and the index percentage, the day count convention of the market rate, and the input limit and the two (2) cut rules of its modality, as set in [README 2.5.2](../../../README.md#252-input-limit-intermediate-cut-rule-and-output-cut-rule). They take one (1) line each, because a rule such as "Rounding, 16 decimal places" does not fit half of the five (5) columns, and a value cut by an ellipsis would hide part of what the price depends on. The discarded alternative put them side by side in two (2) columns, to keep the inputs higher, and cut such values even at 1440 pixels.

The inputs appear once a security is chosen, because the security decides which inputs exist. The screen has no button: it calculates when every input holds a valid value and the user stops typing, after the [typing pause](#253-the-typing-pause) of 750 milliseconds, or at once when the user leaves a field or presses Enter in it. It calculates each set of inputs once, and Enter calculates the same inputs again, which is how the user tries again after an error.

The [combo box](#365-combo-box) of the security is labeled "Select a security", because it is the first thing the user does on the screen, and it takes the five (5) columns of the inputs, as set in [3.4.4](#344-grid), so that the code and the name of each option fit. It lists the securities that the [calculation service](../../../README.md#323-read-side-the-calculation-service) can calculate, with the rules of their modality, so that the screen reads only that service and needs only the permission to calculate, as set in [README 3.10.4](../../../README.md#3104-scopes-and-roles). A newly saved security enters the list only once it reaches the calculation service, which takes a short interval, as explained in [README 3.2.4](../../../README.md#324-synchronization-snapshots-and-the-queue), and a [note](#3612-notes) below the combo box says so: "A newly saved security appears in this list once it reaches the calculation service."

Inputs and result stay on the same screen for two (2) reasons: (i) the user sees which inputs produced the price, as asked in [2.3.3](#233-recognition-rather-than-recall); and (ii) the user can try another date or rate without going back. The discarded alternative was two (2) screens, one (1) for the inputs and one (1) for the result, which would hide the inputs behind the price and make every new try a trip back and forth.

Before the first calculation, a dashed outline in the [strong rule](#321-palette-and-roles) holds the place of the result. It has the top and the width of the panel to the pixel and 640 pixels of height, about that of a result with a short payment schedule. A [note](#3612-notes), centered in it, says what the screen is waiting for: (i) before a security is chosen, "Select a security, and its prices will appear here."; (ii) then, the inputs that still lack a valid value, such as "Type the calculation date and the market rate, and the prices will appear here." or "Type the market rate, and the prices will appear here."; and (iii) once every input is valid and the [typing pause](#253-the-typing-pause) has not yet ended, "The prices of the security will appear here.". The column of the result is thus never an unexplained gap, and the user always knows what makes the prices appear. It is not a [skeleton](#3611-skeletons), which would say that something is loading. The discarded alternative was an empty column, which on a large screen left half of the screen blank with no reason given.

A fixed-rate security is calculated only once its market rate is valid, although the API also answers without it, with the par unit price (PU par) alone, as explained in [README 3.8.5](../../../README.md#385-rest-resources-and-the-names-of-their-fields). The unit price (PU) is the key figure of the result, as set in [2.3.1](#231-visual-hierarchy), so a result without it would change its key figure and its layout at the first valid market rate. A security with an index has no field for the market rate, so its par unit price (PU par) is calculated from the calculation date alone. The discarded alternative was to show the par unit price (PU par) alone while the market rate is empty, which the API allows for a security with a contractual rate, but which would make the result change shape while the user types the rate.

While a calculation runs, the result shows its [skeleton](#3611-skeletons), as every wait that no button started does, as set in [3.6.1](#361-states), and the inputs can still be changed. When the user changes an input during a calculation, the screen waits for the next pause and calculates again, and it discards the response to the earlier inputs if it comes later. When the response comes, the new result replaces the skeleton, and a screen reader announces its [key figure](#231-visual-hierarchy), as required in [2.7](#27-accessibility). The page never scrolls to the result, because the user is in a field, and the page must not move away from a field in which the user is typing. Below 896 pixels, where the result comes after the inputs, the user scrolls to it.

While the user types a new value, the previous result stays, so that the last price remains in view, and its [header](#368-prices-and-calculation-details) shows the inputs that it used. It stays too while an input is invalid, with the [validation error](#364-fields) below the field. When the user changes the security, the result disappears, because the data and rules above it then belong to another security.

The discarded alternative was the [primary button](#363-buttons-and-links) "Calculate prices", with a result that turned to the muted ink when its inputs changed and a note that asked the user to press the button again. It cost one (1) click for every try, although trying another date or rate is what the user does most on this screen, and it needed that note only because the screen could show a result that did not match its inputs. Calculating at every key was discarded too, as set in [2.5.3](#253-the-typing-pause).

When a calculation fails, its error appears in a [message box](#366-message-boxes), as every error of the API does, and the screen keeps its inputs and its previous result. An error never removes a result, because the result is still correct for the inputs in its header.

The screen shows the calculations that apply to the security, as set in [README 2.7](../../../README.md#27-what-finmathly-calculates-and-what-it-doesnt). When a calculation does not apply, a [note](#3612-notes) in the place of what is missing says why: (i) in the place of the market rate, for a security with an index, such as "This security has an index, so it has no unit price (PU) here: the unit price (PU) of a security with an index is out of the scope of finmathly.", because it is a decision of scope, as set in [README 2.4.4](../../../README.md#244-unit-price-pu-and-market-rate); and (ii) in the place of the par unit price (PU par), for a fixed-rate security without a contractual rate, such as "This security has no contractual rate, so it has no par unit price (PU par).". The unit price (PU), or the only price that applies, comes first, as explained in [2.3.1](#231-visual-hierarchy), and its [calculation details](#368-prices-and-calculation-details) follow below it, as set in [3.6.8](#368-prices-and-calculation-details).

#### 3.7.5 The landing page

The landing page is the screen at the bare address of finmathly, `/`, for a person who is not signed in. When the browser opens `/`, the frontend first sends it to the [identity provider](../../../README.md#310-authentication-and-authorization), the external service where users sign in, with the [`prompt=none`↗](https://openid.net/specs/openid-connect-core-1_0.html#AuthRequest) option of OpenID Connect, the sign-in standard that finmathly uses. The provider then returns at once without showing its page: with an authorization code if the person still has a session there, and the frontend signs the person in and opens the [home](#382-home-and-addresses); or with an error if not, and the frontend shows the landing page. A signed-in user never sees it, so it never stands between the user and the work.

Its job is to show, in a few seconds, what finmathly is and that its numbers can be checked, and to lead to the sign-in. It shows this with a real result, never with words about one: a price of an NTN-F, a federal bond with a fixed rate, calculated by the API, with its inputs in its [header](#368-prices-and-calculation-details), its [calculation details](#368-prices-and-calculation-details) and the date and time of its response. The result is a real response of the API, saved as a file in the frontend code and shown as it is, so that the page shows it before any sign-in. It is saved again whenever the calculation or the format of the response changes. It is the same result as on the [price calculation screen](#374-the-price-calculation-screen), with the same panel, components and behavior, so that the page is a true preview of what the user gets after the sign-in. It differs in one (1) point only: the version in the header is plain text, not a link, because the version history needs a sign-in. Any change to the result of the price calculation screen applies to this result too, in the same change, so that the two (2) never drift apart.

The landing page has five (5) parts, from top to bottom:

1. the [top bar](#381-the-top-bar), with the logo, the language and theme [selectors](#363-buttons-and-links) and the [secondary button](#363-buttons-and-links) "Sign in";
2. the opening, with the heading, the subheading, which is one (1) sentence that says what finmathly is, the [primary button](#363-buttons-and-links) "Sign in" and, next to them, the recorded result;
3. what finmathly calculates and what it does not, in the words of [README 2.7](../../../README.md#27-what-finmathly-calculates-and-what-it-doesnt), so that nobody signs in expecting a price that finmathly does not calculate. Among what it does not calculate is the unit price (PU) of a security with an index, left out of the scope, the limit that a user meets most often on the price calculation screen;
4. what makes each price checkable: the details of every price, and the [version](../../../README.md#431-versions) of the security and the rules of its [modality](../../../README.md#232-modalities) that each result used;
5. the footer of every screen, set in [3.4.3](#343-layout-and-responsiveness).

The heading is one (1) short sentence that says what the user does with finmathly, such as "Calculate the prices of Brazilian fixed-income securities and see every step.", and not a slogan. It is in the imperative, in Portuguese too, because it addresses the person, unlike a label, which uses the infinitive, as set in [2.6.1](#261-voice). The subheading, the sentence below it, says what finmathly is. The discarded alternative was a heading that described the system, such as "This reference system calculates…", which ran to seven (7) lines on a phone. The short sentence keeps the heading at 40 pixels on a phone too, so that the page keeps its impact there. finmathly has no sign-up, so the page never shows a sign-up button or form, which would lead nowhere.

The page makes its impression through the decisions of this skill, and never through decoration: (i) the heading at the display size of the [type scale](#332-type-scale-and-weights), 40 pixels, on a phone as on a large screen, used only here; (ii) two (2) columns aligned to the left and not centered, with the text on one (1) side and the result on the other, their tops on the same line, as in the Swiss Style of [3.1.1](#311-personality-and-references); (iii) 64 pixels of space between its parts, as set in [3.4.1](#341-spacing-scale); and (iv) the [accent](#321-palette-and-roles) only on what the user acts on, as on every screen.

Parts 3 and 4, below the opening, follow the same two (2) columns, in three (3) blocks: what finmathly calculates sits on the left, and on the right what it does not calculate sits above what makes each price checkable. So every left edge lines up with the heading or with the result, as in the grid of that style, and the three (3) blocks keep one (1) space between them on every width.

The logo appears only in the top bar and, small, in the corner of the result, as on every result. The discarded alternative was a larger logo above the heading, which repeated the logo of the bar a few centimeters below it. It has no motion beyond that of [3.5.3](#353-motion): no number counts up, nothing slides in, because motion would delay the moment when the largest element of the page appears, which Google measures as [Largest Contentful Paint↗](https://web.dev/articles/lcp). The page is built beforehand as HTML, so that it shows at once when the frontend renders it, but at `/` it is rendered only after the provider answers that the person has no session there. It has the same landmarks, skip link and headings as every screen, as required in [2.7](#27-accessibility).

#### 3.7.6 The not-found screen

The not-found screen appears when an address names no screen, or a record that does not exist, such as an address changed by hand or a link to a [modality](../../../README.md#232-modalities) that was deleted. It keeps the [top bar](#381-the-top-bar), so that the user can go on from it, and says what was not found and what to do, with a link to the list of that kind of record, such as "Modality not found. It may have been deleted, or its address may be wrong. Please look for it in the list of modalities." or "Security not found. Its address may be wrong. Please look for it in the list of securities.". The sentence does not name the record, because the address holds only its identifier, as set in [3.8.2](#382-home-and-addresses), and does not say that a security or an [index value](../../../README.md#445-index-and-index_value) may have been deleted, because they never are, as set in [README 4.2.6](../../../README.md#426-deletion). It never shows a list or a form empty, which would look like a screen that failed to load. A person who is not signed in sees it with the top bar of the [landing page](#375-the-landing-page), as set in [3.8.1](#381-the-top-bar).

#### 3.7.7 The version history

Every change to a security or to an [index value](../../../README.md#445-index-and-index_value) makes a new [version](../../../README.md#431-versions), and the API returns the history of those versions, as set in [README 4.2.5](../../../README.md#425-audit-attributes-and-times). The version history shows it, read-only, for three (3) needs: (i) to check a price, whose [header](#368-prices-and-calculation-details) names the version that the calculation used; (ii) to see who changed what and when, which a reference system must show; and (iii) to see whether a version just saved has already been sent to the [calculation service](../../../README.md#323-read-side-the-calculation-service), as explained in [README 3.2.4](../../../README.md#324-synchronization-snapshots-and-the-queue). Whether a price already uses that version is shown by the version in the header of the result, as set in [3.6.8](#368-prices-and-calculation-details).

The version history of a security is a screen of its own, opened by the link "Version history" next to the version on the record screen of the security, and from a version named in the header of a result. It has a [table](#367-tables) with one (1) row per version, the most recent first, and four (4) columns: (i) "Version"; (ii) "Created by", who saved the change that made that version; (iii) "Created at", when; and (iv) "Sent to the calculation service", when it was sent, or "Not yet" while it waits. In Portuguese they are "Versão", "Criada por", "Criada em" and "Enviada ao serviço de cálculo", in the feminine of "versão", unlike the "Criado por" of the audit of a record.

A row opens that version below the table, as [read-only data](#369-read-only-data), in the four (4) sections of the [record screen](#372-the-record-screen-of-a-security), so that the user recognizes each value in its place. It shows every value of the [snapshot](../../../README.md#432-snapshots) of that version, and it shows them as the record screen shows a security, read-only: the same sections in the same order, the same labels, the rules of the modality below it, and the same table of events. A version holds only what the calculation needs, which does not include the events that its modality allows, so a version with no event shows the note "This version has no events." in the place of the table, and the column of the amortization fraction appears only when the version has an amortization. The record screen and the version take their labels, their notes and the rules of the modality from the same texts and the same component, so that a change to one (1) of these is a change to the other. Its title, such as "Version 3", is above the titles of its sections, which keep the size of the sections of a record. The row of the version open looks like the others, as the row of an index value whose history is open does, and only a screen reader hears that it is current, through `aria-current`.

Each value that differs from the version before has the previous value below it, in the [muted ink](#321-palette-and-roles), such as "Was 13.5000% in version 4.", so that a change is told by words and not by color alone, as required in [3.2.4](#324-message-colors). A note that stands in the place of a value that the version before had, such as the note of a modality with no contractual rate, has that value below it in the same way, and the note of a modality with no index names the index with its percentage, such as "Was IPCA, with an index percentage of 100.0000%, in version 4.". The events are a table, so they have one (1) note for the whole table, below it, such as "The events differ from those of version 4.". The link "Back to security" returns to the record screen.

An index value has few fields and few versions, so its history opens below its row, in the table of the [values of the index](#378-the-values-of-an-index), with the [row button](#363-buttons-and-links) "Show history", which becomes "Hide history" while it is open. While the history loads, the button shows "Loading…", as every button that waits does, as set in [3.6.1](#361-states), so that the press is never left without an answer. It has five (5) columns: the four (4) of the history of a security and, after the version, the value, which the history of a security leaves out because its versions have many values.

The version history only shows versions and never restores one, because restoring would be a new save, with its own version, which the user can do on the record screen. A [modality](../../../README.md#232-modalities) and an [index](../../../README.md#224-index-and-index-values) have a version only for the check of a change, which the screen never shows and which keeps no history, as set in [README 3.8.7](../../../README.md#387-changes-optimistic-locking-and-idempotency), so they have no version history.

#### 3.7.8 The values of an index

The values of an [index](../../../README.md#224-index-and-index-values) have a screen of their own, opened from the record screen of the index, because each value is saved on its own, as set in [3.7.1](#371-list-and-record-screens), and an index gathers thousands of them over its life. Its title is "Values", with the code of the index and the link "Back to index" below it, as on the [version history](#377-the-version-history). From top to bottom, it has:

1. the form that adds or corrects a value, with the reference date, or the month of a monthly index number, the value and the [primary button](#363-buttons-and-links) "Save value", the main action of this screen. A daily rate is an annual rate, as set in [README 2.2.4](../../../README.md#224-index-and-index-values), so its value is typed as a percentage, in the field "Index value (% p.a.)", as set in [3.6.4](#364-fields), and a monthly index number is typed as a number, in the field "Index value". The reference date of a monthly index number is typed as its month, in the field "Reference date (month)". A reference date that is not in the table adds a value, and one (1) that is already there corrects it, so a [note](#3612-notes) below the reference date says so, such as "Type a date already listed to correct its value." or, for a monthly index number, "Type a month already listed to correct its value.". Each save shows a message such as "IPCA value for October 2026 saved as version 1." or, for a correction, "saved as version 2.". A value equal to the one stored is sent as any other, and the API answers with the version that it already had, so the screen shows "Nothing changed, so the IPCA value for October 2026 is still version 1.", because the API makes no version for it, as set in [README 4.4.5](../../../README.md#445-index-and-index_value);
2. the search "Search by reference date", which finds the value of that date, typed as a month for a monthly index number, as the user types, as set in [2.5.3](#253-the-typing-pause), with the button "Clear search" at its end, as a list has. A text that is not a date or a month searches nothing and shows its [validation error](#364-fields) below the field, such as "Type the date as month/day/year, such as 11/30/2026.", as any other field does;
3. the [table](#367-tables) of the values, the most recent first, with the reference date, the value, the version, "Last updated" and the row button "Show history", set in [3.7.7](#377-the-version-history). It loads more values as the user scrolls, behind a [skeleton](#3611-skeletons), as a list does, as set in [3.7.1](#371-list-and-record-screens). After a save, it loads the values again from the API, behind its skeleton, as a record screen does after a save, while the form stays as it is. It also loads them again after a save that may not have stored the value, because the server did not answer or the service failed, as set in [2.4.2](#242-response-time), so that the error asks the user to look in the table, such as "Value may not have been saved, because the server did not answer within 30 seconds. Please check in the values, which were loaded again, whether it was saved before you save it again.".

The table of the record screen of the index and this table have the same columns, with the same widths for a monthly index number and a daily rate. The column of the reference date has that name for both, because the reference date of a monthly index number is the first day of its month, as set in [README 2.2.4](../../../README.md#224-index-and-index-values), and it shows the month alone.

An account that can only read sees no form. With no values, a note takes the place of the table, as on the record screen, and a search that finds nothing says so, such as "IPCA has no value for 01/2020.". The discarded alternative was one (1) more button on each row of the list of indexes, which would give the list a second action besides opening the record.

### 3.8 Navigation

Navigation is the set of ways in which the user moves between screens. finmathly has few screens, so its navigation is flat: every kind of record and the price calculation are one (1) click away from anywhere, and the address of the browser names each screen, so that it can be kept, shared and opened again. The five (5) parts below set the [top bar](#381-the-top-bar), the home and the addresses of the screens, what happens when the user leaves a screen, signing in and out, and what each account can open.

#### 3.8.1 The top bar

The top bar is the band at the top of every screen, fixed when the page scrolls. It holds the same controls with and without a sign-in, so that a user who signs in finds them where they were. From left to right, it holds:

1. the logo and the product name, a link to the [home](#382-home-and-addresses);
2. after a sign-in, the navigation, with the links "Price calculation", "Securities", "Modalities" and "Indexes", in this order, from the most used to the least;
3. the language [selector](#363-buttons-and-links), with the options PT and EN, whose accessible names, the text that a screen reader reads, are "Português" and "English", as set in [2.6.3](#263-languages-and-formats);
4. the theme selector, with the options Light and Dark, as set in [3.2.2](#322-light-and-dark-themes);
5. after a sign-in, the name of the user, as text in the [muted ink](#321-palette-and-roles), and the [secondary button](#363-buttons-and-links) "Sign out". Before a sign-in, the secondary button "Sign in" takes their place.

The discarded alternative was an account button with the name of the user, which opened a panel with the selectors and the button "Sign out". It hid behind a click, after the sign-in, what the landing page shows in the bar, and it added a click to every sign-out.

The marker is the sign of what is chosen or current: a bar 24 pixels wide and 2 pixels high, in the [accent](#321-palette-and-roles), centered under the chosen option of a [selector](#363-buttons-and-links) and under the link of the current screen, which is also marked with [`aria-current`↗](https://developer.mozilla.org/en-US/docs/Web/Accessibility/ARIA/Reference/Attributes/aria-current) for screen readers. In the menu, which is set below and where links and options sit one (1) below another, it is a bar 2 pixels wide and 24 pixels high on the left of the current link, and it stays under the chosen option of a selector. Every marker has the same size, whatever the width of its text, so that a long link and a short one are marked alike. A record screen, a [version history](#377-the-version-history) and the [values of an index](#378-the-values-of-an-index) mark the link of their list. The links of the navigation are never underlined, because their place in the bar already says that they are links. A change, of language, of theme or of screen, alters only what it changes: the marker of the group whose choice changed slides, as set in [3.5.3](#353-motion), and the other markers and the rest of the bar stay as they are, without being drawn again, so that nothing in the bar blinks.

The menu button, each option of a selector and the buttons "Sign in" and "Sign out" are 32 pixels high, as is the logo, and sit in the middle of the bar, with the same space above and below them, so that their tops and bottoms line up. On a touch screen, each keeps those 32 pixels on the screen and reaches the 44 pixels of [3.6.2](#362-affordance-and-click-targets) with an invisible area around it, so that the bar looks the same with a mouse and with a finger. The discarded alternative was controls 44 pixels high on a touch screen, which left 6 pixels above and below them in the bar. The links of the navigation instead take the whole height of the bar, so that the marker of each sits on the line at its bottom. Each link of the navigation, each option of a selector and the buttons "Sign in" and "Sign out" are as wide as their longest text in the two (2) languages, so that a change of language moves nothing in the bar, as set in [2.6.3](#263-languages-and-formats), in the same way as a button in its loading state keeps the width of its longest text, as set in [3.6.1](#361-states).

The first element that the keyboard reaches on every screen is a link, hidden until it has the focus, that skips the top bar and goes to the title of the screen, as [WCAG requires to bypass blocks that repeat↗](https://www.w3.org/TR/WCAG22/#bypass-blocks).

When the bar runs out of width, it moves its controls behind the menu button one (1) group at a time, in this order, and moves each group back as soon as it fits again: (i) the two (2) selectors; (ii) the navigation; (iii) the name of the user, which no phone has room for; and (iv), below about 352 pixels, the product name. The logo and the button "Sign in" or "Sign out" never leave the bar, because the sign-in and the sign-out must always be one (1) click away, and the logo alone is then the link to the home, with the product name as its accessible name. The groups of the bar sit at least 12 pixels apart, and the navigation sits 24 pixels from the product name, so that the bar fits from 320 pixels with nothing cut.

The menu button appears only when the menu holds something, and it sits just before the name of the user, or before the button "Sign in" when there is no name, so that the name stays next to "Sign out", the button it belongs to, and this button always ends the bar at the same margin as the content below it. The space between the menu button and the name is measured from the drawn icon, not from its larger click area, so that the name sits at the same distance from the icon and from "Sign out".

The menu opens as a list below the bar, with what it holds in the order of the bar, and the selectors and the links keep their look and their marker there. In the menu, each selector also shows its name, "Language" or "Theme", as a label 4 pixels above it, which the bar leaves to screen readers, and the two (2) selectors sit 16 pixels apart, as two (2) fields do, as set in [3.4.1](#341-spacing-scale). It stays open while the user uses it, so that a change of language or of screen shows in it, and it closes only with the menu button, with Esc or with a click outside it. Its links sit 4 pixels apart, the distance of related items, as set in [3.4.1](#341-spacing-scale). The discarded alternative was a menu that closed at every click inside it, which hid the change that the click had just made.

The discarded alternative was a side navigation, a column of links on the left. It suits a product with many sections, and in finmathly it would take, for four (4) links, the width that tables need.

#### 3.8.2 Home and addresses

The home is the screen that opens after the sign-in. In finmathly, it is the [price calculation screen](#374-the-price-calculation-screen), with no security chosen, because calculating a price is the main task, as set in [2.2](#22-users-and-their-tasks). It is also reached from the logo and from the first link of the navigation. The discarded alternative was a dashboard, a screen of counts and charts, such as the number of securities registered. A dashboard would show numbers that help no task, called vanity metrics, and would add one (1) more click before the work.

Every screen has its own address, the path after the domain of finmathly, so that it can be kept, shared and opened again. In the table, `{id}` stands for the identifier of a record in the API, which no screen shows, because it means nothing to the user, and not its code, because the code is a field that the user can change on the record screen, and a kept link would then lead to the [not-found screen](#376-the-not-found-screen):

| Address | Screen |
| --- | --- |
| `/` | the [landing page](#375-the-landing-page) for a person who is not signed in; for a signed-in user, replaced with the home of the account, `/prices` unless [3.8.5](#385-access-and-permissions) sets another |
| `/signing-in` | the return from the [identity provider](../../../README.md#310-authentication-and-authorization), which shows the landing page with its buttons "Sign in" waiting, or nothing after a sign-in that the user did not start with a button, such as the check with `prompt=none` or the sign-in of a link, and then the home or the screen that the user had asked for, as set in [3.8.4](#384-signing-in-signing-out-and-the-end-of-a-session) |
| `/no-access` | the home of an account with no permission, with the note set in [3.8.5](#385-access-and-permissions) |
| `/prices` | the [price calculation screen](#374-the-price-calculation-screen), the home |
| `/prices?security={id}` | the price calculation screen with a security chosen, as opened from the record of that security |
| `/prices?security={id}&date=2026-11-30&marketRate=0.135678` | the price calculation screen with the inputs of a calculation |
| `/securities` | the list of securities |
| `/securities?search=NTN-B` | the list of securities filtered by a search |
| `/securities?modality={id}` | the list of the securities of a modality, as opened from a [locked modality](#371-list-and-record-screens) |
| `/securities?index={id}` | the list of the securities of an index, as opened from a locked index |
| `/securities/new` | the record screen of a new security |
| `/securities/{id}` | the [record screen of a saved security](#372-the-record-screen-of-a-security) |
| `/securities/{id}/versions` | the [version history](#377-the-version-history) of a security |
| `/securities/{id}/versions?version=4` | the version history of a security with one (1) version open |
| `/modalities` | the list of modalities |
| `/modalities?search=NTN` | the list of modalities filtered by a search |
| `/modalities/new` | the record screen of a new modality |
| `/modalities/{id}` | the record screen of a saved modality |
| `/indexes` | the list of indexes, with the reference date of the latest value of each |
| `/indexes?search=IPCA` | the list of indexes filtered by a search |
| `/indexes/new` | the record screen of a new index |
| `/indexes/{id}` | the record screen of a saved index, with its latest values |
| `/indexes/{id}/values` | the [values of an index](#378-the-values-of-an-index) |
| `/indexes/{id}/values?referenceDate=2026-10-01` | the values of an index filtered by a reference date |
| any other address | the [not-found screen](#376-the-not-found-screen) |

Each path uses the words of the path of the API that its screen reads, so the version history of a security is at `/securities/{id}/versions`, although its title says "Version history".

The paths are in English in both languages, so that a link works for a colleague who reads finmathly in the other language, and the language is never part of the address, because it is a choice of each user, as set in [2.6.3](#263-languages-and-formats). For the same reason, the values in an address follow the format of [README 3.9.1](../../../README.md#391-values-in-the-api-and-in-the-messages) and never that of a language, such as a date as `2026-11-30` and a rate as a decimal, `0.135678`. The history of an index value has no address of its own, because it opens below the row of the value, on the screen of the [values of its index](#378-the-values-of-an-index).

The address also keeps the state that a user would want to share or open again: (i) the price calculation screen keeps the security and, after a calculation, its inputs, so that a colleague who opens the link sees the same inputs and calculates the same price; (ii) a list keeps its search and its filters; (iii) the values of an index keep the searched reference date; and (iv) the version history keeps the open version. A value of an address that the screen cannot read, such as `?version=x`, is ignored, and the screen opens as if the address did not have it. After the first save of a new record, its address, such as `/securities/new`, is replaced by that of the saved record, and after the deletion of a record, its address is replaced by that of its list, both with [`history.replaceState`↗](https://developer.mozilla.org/en-US/docs/Web/API/History/replaceState), so that the Back button of the browser never returns to a form that was already saved or to a record that no longer exists.

When the screen changes, the focus moves to its title, so that a screen reader announces the new screen. The title of the page, the text that the tab of the browser shows, names the screen from the most specific to the least, such as "NTN-B-150531 – Securities – finmathly", so that the tabs of the browser can be told apart.

#### 3.8.3 Leaving a screen

The user leaves a screen in six (6) ways: (i) a link of the [top bar](#381-the-top-bar) or the [logo](#312-logo-and-product-name); (ii) a link on the screen, such as a row of a list or the link back to a list; (iii) the Back or Forward button of the browser; (iv) closing or reloading the tab; (v) signing out; and (vi) signing in again after the session ended. When a record screen holds unsaved changes, the first three (3) ways open the [confirmation dialog](#3610-confirmation-dialogs) "Discard changes?". The fourth can only show the question of the browser itself, through the [`beforeunload`↗](https://developer.mozilla.org/en-US/docs/Web/API/Window/beforeunload_event) event, whose text the page cannot change. The last two (2) are set in [3.8.4](#384-signing-in-signing-out-and-the-end-of-a-session).

#### 3.8.4 Signing in, signing out and the end of a session

The user signs in on the page of the [identity provider](../../../README.md#310-authentication-and-authorization), never on a page of finmathly, as set in the README. The frontend passes the language of the user to the provider with the `ui_locales` option, so that its page opens in the same language. The button "Sign in" shows the wait, as every button does, as set in [3.6.1](#361-states): from the click until finmathly opens, it cannot be activated again and, after 400 milliseconds, says "Signing in…". The two (2) buttons "Sign in" of the landing page, in the top bar and in the opening, start the same action, so both show it together.

When the provider sends the user back, to the address `/signing-in`, the frontend shows the landing page again while it completes the sign-in, with both buttons saying "Signing in…" at once, without the 400 milliseconds of a new wait, because the wait began before the provider. The return of a sign-in that the user did not start with a button, the check with `prompt=none` or the sign-in of a link set in [3.8.5](#385-access-and-permissions), shows nothing, as the check itself does, as set in [3.7.5](#375-the-landing-page), so a person with a session at the provider goes straight to finmathly and never sees the landing page. The frontend then replaces `/signing-in`, which carries a one-time code, with the address of the home or of the screen that the user had asked for, with `history.replaceState`, so that the code stays out of the history of the browser. A response of the provider to `prompt=none` that says the person has no session, such as `login_required`, is not a failure: the frontend replaces `/signing-in` with `/` and shows the landing page with no message.

When the sign-in fails in any other way, the user returns to the landing page with an error that says why, such as "Not signed in, because the identity provider did not answer. Please sign in again.". The discarded alternative was a screen of its own that said "Signing in…", which put a change of screen between the click and finmathly and showed the wait away from the button that the user pressed.

The button "Sign out", in the [top bar](#381-the-top-bar), does three (3) things: (i) it discards the tokens of every tab of finmathly in the browser, which learn of it through a [`BroadcastChannel`↗](https://developer.mozilla.org/en-US/docs/Web/API/BroadcastChannel); (ii) it asks the provider to cancel the refresh token, described in [README 3.10.8](../../../README.md#3108-token-renewal-session-and-sign-out); and (iii) it ends the session at the provider, with the [logout that the application starts↗](https://openid.net/specs/openid-connect-rpinitiated-1_0.html), so that the next person on the same computer cannot enter without typing the credentials. While it does them, the button says "Signing out…". The user then sees the landing page with the message "Signed out. The next person on this computer must type the credentials to sign in.". A record screen with unsaved changes asks first, as set in [3.8.3](#383-leaving-a-screen).

The tokens, the temporary credentials that prove that the user signed in, live only in the memory of the page, as set in [README 3.10.8](../../../README.md#3108-token-renewal-session-and-sign-out), so a reload or a new tab must sign the user in again. While the session at the provider lasts, this happens through the provider, without a form.

When the session ends while the user works, finmathly says so only at the next action that needs the API, and never interrupts the user before it. The action fails with an error such as "Security not saved, because your session ended. Please sign in again.", the screen keeps what the user typed, and the button "Sign out" of the top bar gives way to the button "Sign in". Signing in sends the browser to the provider, and the browser keeps nothing that the user typed, as set in [README 3.10.8](../../../README.md#3108-token-renewal-session-and-sign-out), so on a record screen with unsaved changes the button "Sign in" first opens the [confirmation dialog](#3610-confirmation-dialogs) "Discard changes?". After the sign-in, the same screen opens again with the stored record. The discarded alternative kept the typed values in the browser through the sign-in, as the [AAA criterion for re-authenticating↗](https://www.w3.org/TR/WCAG22/#re-authenticating) asks. finmathly keeps no data of the registry in the browser, so that a shared computer holds none, and that criterion belongs to level AAA, above the level AA that finmathly meets.

#### 3.8.5 Access and permissions

A permission is what the account of a user may do in finmathly, which OAuth 2.0 calls a scope. The [identity provider](../../../README.md#310-authentication-and-authorization) grants three (3), as set in [README 3.10.4](../../../README.md#3104-scopes-and-roles): (i) `registry:read`, to read the registry; (ii) `registry:write`, to change it; and (iii) `calculation:read`, to calculate prices. The frontend asks for the three (3) at the sign-in, reads the ones granted in the `scope` of the answer of the provider, or takes the three (3) as granted when the answer has no `scope`, and shows only what the account can do, so that the user never meets a button or a link that ends in a refusal, nor a text that offers an action that the account cannot take. The API still checks every call, because the frontend only shows and never grants.

`registry:write` counts only together with `registry:read`, because every screen that changes the registry reads it first, such as the list of modalities from which a new security chooses its own. An account with `registry:write` but without `registry:read` is shown what an account with neither would see, so that it never opens a form that cannot load.

Without `registry:write`:

1. a list screen has no link that registers a record, such as "Register security";
2. a record screen shows its data as [read-only data](#369-read-only-data), with no button that saves or deletes it, as for a [locked record](#371-list-and-record-screens), and a [note](#3612-notes) at the top says why, such as "Your account can read securities but not change them. Please ask for access to change them.". The note of the state of a locked modality or index, set in [3.7.1](#371-list-and-record-screens), says only why the record is locked, such as "Securities refer to this modality, so it cannot be changed or deleted. Each security is calculated with the copy of these rules made when it was saved, and a change here would not reach that copy.", and leaves out what to do, "To change its rules, please register a new modality and move the securities to it.", because the account cannot do it;
3. the screen of the [values of an index](#378-the-values-of-an-index) has no form that adds or corrects a value.

Without `registry:read`:

1. the navigation of the [top bar](#381-the-top-bar) has only "Price calculation";
2. the version in the header of a result is plain text, not a link, because the [version history](#377-the-version-history) comes from the registry, as on the [landing page](#375-the-landing-page). The price calculation itself never depends on the registry, because the calculation service has its own copy of each security, with its version, as set in [3.7.4](#374-the-price-calculation-screen).

Without `calculation:read`:

1. the navigation has no "Price calculation", and a record screen has no link "Price calculation";
2. the [home](#382-home-and-addresses) is the list of securities.

An address of a screen that the account cannot open, such as a link that a colleague shared, shows the top bar and a note in the place of the screen, such as "Your account cannot open the price calculation. Please ask for access to it.", with a link to the home of the account. It is not the [not-found screen](#376-the-not-found-screen), because the screen exists.

An account with no permission at all signs in like any other, and sees the top bar with its name, the selectors and the button "Sign out", but no navigation, and a note in the place of the screen: "Your account has no access to finmathly yet. Please ask for access.". It does not see the landing page, whose button "Sign in" would mean nothing to a user who is already signed in.

The address of a screen other than `/`, opened by a person who is not signed in, starts the sign-in at the provider at once, without `prompt=none`, as set in [README 3.10.8](../../../README.md#3108-token-renewal-session-and-sign-out): (i) with a session at the provider, the provider skips its form and the screen of the address opens; and (ii) without one, the provider shows its form, and the browser comes back to that address after the sign-in. The landing page is skipped, because a person who opens a link to a screen came to use it. An address that names no screen goes through the same check as the landing page, with `prompt=none`, as set in [3.7.5](#375-the-landing-page), and shows the not-found screen whether or not the person is signed in, because the frontend knows its screens without asking the API. An address that names a record waits for the sign-in, because only the API knows whether the record exists.

The permissions are read once, at the sign-in. When the provider removes one (1) during a session, the screen does not change, and the next call that needs it fails with an error that says so, such as "Security not saved, because your account can no longer change securities. Please ask for access to change them.". The screen then follows the new permissions after the next sign-in.

## 4. Patterns to avoid

Some visual, behavioral and verbal patterns have become so common in AI-generated interfaces that they show that nobody made deliberate decisions about the screen. A pattern is not wrong in itself: it is wrong when it appears by habit, with no role. finmathly avoids these:

| Pattern | Why it is avoided | What finmathly does instead |
| --- | --- | --- |
| Everything in a card | Boxes around every block flatten the [hierarchy](#231-visual-hierarchy) and waste space | Groups by space, and uses a panel only where space is not enough, as in [3.4.2](#342-grouping) |
| A rule between every block | Rules everywhere make the screen noisy | Separates with space, and keeps rules for tables and their blocks, fields, the parts of a result, what has the surface background, the top bar and the footer |
| Many shades and transparencies of one (1) color | Colors outside the palette break its roles | Uses only the roles of [3.2.1](#321-palette-and-roles), where the backdrop is the only transparency |
| Gradient and decorative backgrounds | They compete with the content | Uses the flat paper |
| A colored left border as decoration | It suggests a state that does not exist | Uses it only for the level of a [message box](#366-message-boxes) and the marker of the current link in the menu of the top bar |
| Uppercase subtitles | Long uppercase text reads slowly | Uses uppercase only for table headers, as in [3.3.2](#332-type-scale-and-weights) |
| Monospaced text everywhere | It makes reading slower, and Mono no longer marks identifiers | Uses Mono only where [3.3.1](#331-typefaces) lists it |
| Made-up numbers and statistics | They destroy [trust](#21-quality-attributes) in a reference system | Shows only values that come from the API |
| A vague headline, such as "The future of fixed income" | It says nothing that the user can check | Says what finmathly does, as in [3.7.5](#375-the-landing-page) |
| Feature cards with an icon each | They repeat the same box with no hierarchy | Shows a real result and lists in text what makes each price checkable |
| Testimonials, client logos and stock images or illustrations | They claim what the page cannot prove | Shows a price that the API calculated, with its details |
| Translucent panels and blurred backgrounds | They lower contrast and look like every other product | Uses the flat paper and the rules of [3.5.1](#351-corners-borders-and-shadows) |
| Content that slides or fades into place, one (1) element after another | It draws the eye to the motion and delays the content, on every visit | Shows content at once, and uses only the motion of [3.5.3](#353-motion) |
| Every block centered on the page | Centered text has a ragged left edge that slows reading | Aligns text to the left, as in [3.7.5](#375-the-landing-page) |
| Cheerful or apologetic interjections, such as "Oops", "All set" or "Great" | They add tone instead of facts, in a reference system | States the outcome and, when the record shows one, its version, as in [2.6.2](#262-messages-and-notes) |
| A greeting, such as "Welcome back, Maria" | It delays the work and says nothing | Opens the home on the price calculation screen, as in [3.8.2](#382-home-and-addresses) |
| Vague words of time or quantity, such as "soon", "a few" or "moments ago" | They cannot be checked | Gives the value, the version or the date, as in [2.6.1](#261-voice) |
| A disabled field that a modality does not allow | It makes the user wonder why | Hides it and explains its absence in a [note](#3612-notes), as in [2.3.2](#232-cognitive-load) |
| A result shown before the API confirms it | A result that disappears harms [trust](#21-quality-attributes) | Shows the [loading state](#361-states) and waits, as in [2.4.1](#241-feedback-for-every-action) |
| A tip or a menu that opens on hover | It covers content that the user did not ask to cover | Opens on click, tap or keyboard, as in [3.6.13](#3613-concept-tips) |

## 5. Design tokens

This section explains how the decisions of the previous sections reach the code: as design tokens, named values that the code uses in place of the values themselves. It says where they live, in [5.1](#51-tokens-in-css), and how they are named, in [5.2](#52-token-names).

### 5.1 Tokens in CSS

A design token is a decision of the design system stored under a name, such as the [accent](#321-palette-and-roles) color stored as `--color-accent`. The code uses the name, never the value, so that a decision changes in one (1) place and every screen follows.

In CSS, the tokens are [custom properties↗](https://developer.mozilla.org/en-US/docs/Web/CSS/Guides/Cascading_variables/Using_custom_properties), defined once for the light theme and defined again, with the same names, for the dark theme. The dark values apply when the user chose the dark theme or, before any choice, when the operating system asks for it. A component never knows which theme is active, and no component has a literal color, typeface, text size or space between elements: each comes from a token. A measure that belongs to one (1) piece is written in the rules of that piece, such as the side of the logo in the bar, the 44 pixels of a click target on a touch screen, set in [3.6.2](#362-affordance-and-click-targets), the width of a bar of a [skeleton](#3611-skeletons) or the largest width of a [message box](#366-message-boxes), because it is the size of that piece and no decision that other pieces share. The logo is the only exception to the colors, as explained in [3.1.2](#312-logo-and-product-name).

```css
:root {
  color-scheme: light;
  --color-accent: #0F5C57;
  /* ... */
}

@media (prefers-color-scheme: dark) {
  :root:not([data-theme="light"]) {
    color-scheme: dark;
    --color-accent: #5FB8AE;
    /* ... */
  }
}

:root[data-theme="dark"] {
  color-scheme: dark;
  --color-accent: #5FB8AE;
  /* ... */
}
```

CSS cannot use a custom property inside a media query, the CSS rule that applies styles only under a condition, such as a screen width. So five (5) conditions are written there directly: (i) the breakpoint, as `56em`, which is 896 pixels at the default text size and follows the text size that the user set; (ii) `pointer: coarse`, under which `--height-control` and `--height-control-primary` are redefined to 44 pixels, which the top bar does not use, because its controls keep 32 pixels, as set in [3.8.1](#381-the-top-bar); (iii) `prefers-reduced-motion: reduce`, under which the scrolls jump and the loops of [3.5.3](#353-motion) stop; (iv) `hover: hover`, under which a control takes its hover color, as set in [3.6.1](#361-states); and (v) `prefers-color-scheme: dark`, shown above, under which the dark values apply before the user chooses a theme.

The eight (8) timing values of [2.4.2](#242-response-time), [2.5.3](#253-the-typing-pause) and [3.6.6](#366-message-boxes) are not used by CSS, so they are constants in one (1) TypeScript module, `frontend/src/timing.ts`, named as in [5.2](#52-token-names), and never written as literals in a component. That module has a ninth constant, `DURATION_EXIT`, which repeats the 100 milliseconds of `--duration-exit`, because the code takes what fades out off the screen only when its fade ends, as set in [3.5.3](#353-motion). It is the only decision written in two (2) places, so the two (2) change together.

Some custom properties are not tokens, and they are of two (2) kinds: (i) a measure worked out from tokens, which is defined beside the rules that use it, such as `--bar-height`, the height of the [top bar](#381-the-top-bar), which is the 32 pixels of its controls and 12 pixels above and below them, and `--gutter`, the margin of the page, set in [3.4.3](#343-layout-and-responsiveness), both in `frontend/src/styles/base.css`, and `--label-height` and `--reference-height`, the heights of the label of a field and of its decimal reference; and (ii) a value that a component hands to its own rules, which are the labels of the columns of a [table](#367-tables) that becomes blocks, `--l1` to `--l8`, and the least width of that table, `--least`.

### 5.2 Token names

Each token is named by its role, never by its value, so that `--color-accent` stays correct if the [accent](#321-palette-and-roles) changes from green to another color. The spacing tokens are the exception: a step of the scale has no role other than its size.

| Group | Tokens | Values in |
| --- | --- | --- |
| Color | `--color-paper`, `--color-surface`, `--color-ink`, `--color-ink-muted`, `--color-rule`, `--color-rule-strong`, `--color-accent`, `--color-accent-hover`, `--color-accent-soft`, `--color-on-accent`, `--color-error`, `--color-error-soft`, `--color-backdrop` | [3.2.1](#321-palette-and-roles) |
| Typeface | `--font-sans`, `--font-mono` | [3.3.1](#331-typefaces) |
| Size | `--font-size-display`, `--font-size-key-figure`, `--font-size-title`, `--font-size-figure`, `--font-size-body`, `--font-size-table`, `--font-size-small`, where the section title shares `--font-size-body`, and labels, notes, validation errors, decimal references and table headers share `--font-size-small`, because they have the same size | [3.3.2](#332-type-scale-and-weights) |
| Weight | `--font-weight-regular`, `--font-weight-medium`, `--font-weight-semibold` | [3.3.2](#332-type-scale-and-weights) |
| Letter spacing | `--letter-spacing-caps` | [3.3.2](#332-type-scale-and-weights) |
| Line height | `--line-height-body`, `--line-height-table`, `--line-height-title`, the last one also used by figures | [3.3.3](#333-line-height-and-line-length) |
| Space | `--space-4`, `--space-8`, `--space-12`, `--space-16`, `--space-24`, `--space-32`, `--space-64` | [3.4.1](#341-spacing-scale) |
| Width | `--width-content`, `--width-text` | [3.4.3](#343-layout-and-responsiveness) and [3.3.3](#333-line-height-and-line-length) |
| Shape | `--radius-control`, `--border-width`, `--border-width-message`, `--border-width-current`, `--shadow-dialog` | [3.5.1](#351-corners-borders-and-shadows) |
| Motion | `--delay-loading`, `--duration-enter`, `--duration-exit`, `--duration-loop`, `--easing-fade`, `--easing-loop` | [3.5.3](#353-motion) |
| Timing, in TypeScript | `DELAY_LOADING` (400 ms), `DELAY_SEARCH` (250 ms), `DELAY_TYPING` (750 ms), `DELAY_STILL_WORKING` (10 s), `TIMEOUT_REQUEST` (30 s), `DURATION_MESSAGE_NOTICE` (1.5 s), `DURATION_MESSAGE_WORD` (250 ms), `DURATION_MESSAGE_MIN` (3 s), and `DURATION_EXIT` (100 ms), the value of `--duration-exit` | [2.4.2](#242-response-time), [2.5.3](#253-the-typing-pause) and [3.6.6](#366-message-boxes) |
| Control | `--height-control`, `--height-control-primary`, `--focus-width`, `--focus-offset` | [3.6.2](#362-affordance-and-click-targets) and [3.6.1](#361-states) |

## 6. How an agent builds and reviews a screen

The code of the frontend is in `frontend/src`, with one (1) folder for each part of this skill: (i) `components/`, the [components](#36-components) of 3.6; (ii) `screens/`, the [screens](#37-screens) of 3.7, in one (1) folder for each kind of record, for the prices and for the entry; (iii) `text/`, the [text catalog](#263-languages-and-formats); (iv) `styles/`, with the [tokens](#5-design-tokens) in `tokens.css`; and (v) `timing.ts`, the timing constants of [5.1](#51-tokens-in-css). The routes of [3.8.2](#382-home-and-addresses) are in `App.tsx`.

To build a screen, an agent follows these steps:

1. read the parts of the [README](../../../README.md) that the screen touches, use the terms of the [glossary](../../../README.md#28-glossary), and name a value outside the glossary after its field in the API, as set in [2.6.1](#261-voice);
2. name the task of the screen and, on a screen that calculates, its [key figure](#231-visual-hierarchy);
3. if the screen has its own subsection of [3.7](#37-screens), apply it before the general rules;
4. build the screen only from the [components](#36-components) and [tokens](#5-design-tokens) of this skill;
5. stop and ask the person when the screen needs a decision that this skill does not record, and record the answer here before using it.

To review a screen, an agent checks that:

1. on a screen that calculates, the [key figure](#231-visual-hierarchy) is seen first;
2. every number follows [3.3.4](#334-financial-numbers), and every price comes with its [calculation details](#368-prices-and-calculation-details);
3. every text comes from the [text catalog](#263-languages-and-formats), follows the [voice](#261-voice) and uses the terms of the glossary or, for a value outside it, the name of its field in the API, as set in [2.6.1](#261-voice), and every value follows [README 3.9.2](../../../README.md#392-values-in-the-frontend), in both languages, and a change of language or of theme calls no API, keeps what the user typed and moves only text that wraps, as set in [2.6.3](#263-languages-and-formats);
4. the screen works in both themes, uses each color only in its [role](#321-palette-and-roles), with the contrast of [3.2.3](#323-contrast), never carries information by color alone, as set in [3.2.4](#324-message-colors), and works at the width of a phone, as set in [3.4.3](#343-layout-and-responsiveness);
5. every action gives feedback, and every area that waits for data keeps its height, as set in [2.4](#24-feedback-and-response-time), and every field follows [2.5](#25-forms);
6. every component has its [states](#361-states) and follows its subsection of [3.6](#36-components), and the screen has at most one (1) [primary button](#363-buttons-and-links);
7. every requirement of [2.7](#27-accessibility) is met;
8. every path of [3.8](#38-navigation) ends on a screen with a defined state, and every list has its empty and failed states, as set in [3.6.1](#361-states) and [3.6.11](#3611-skeletons);
9. every color, typeface, text size, space, border, radius, shadow, duration and timing comes from a [token](#5-design-tokens), a measure written as a literal belongs to one (1) piece, as set in [5.1](#51-tokens-in-css), text sizes stay on the [type scale](#332-type-scale-and-weights), and blocks are grouped by [space](#342-grouping);
10. icons, corners, shadows and motion follow [3.5](#35-shape-icons-and-motion), including [reduced motion](#353-motion);
11. the screen follows its own subsection of [3.7](#37-screens), if it has one;
12. no [pattern to avoid](#4-patterns-to-avoid) appears;
13. `yarn lint` and `yarn build`, run in `frontend/`, pass.
