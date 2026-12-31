# Curio: Requirements and Specifications

Version 1.0. This file is the only source of the submitted PDF. Export it with `tools/docs/export_requirements.py`.

# 1. Project specifications

## 1.1 Description

Curio is a native Android app that turns the vertical swipe of short-video apps into a short daily feed of things worth knowing. The user picks a theme (Space or Art) and a daily mode. Each day the app chooses one topic of that theme, for example the Moon: from the user's interests (Guided), at random (Surprise), or by the user (Choose). The feed shows the topic's six cards, one swipe per card.

A card counts as completed when it stays on screen for 3 seconds, when its detail is opened, or when it is saved. A day is complete when all six cards of its topic are completed. A month calendar shows the complete days, twelve badges reward learning, sharing and taking part, and a knowledge tree grows with every completed card.

Curio uses three sensors and one actuator. The accelerometer turns a shake into a bonus card, at most three per day. The gyroscope tilts some cards and reveals a hidden detail. The light sensor can switch between the light and the dark theme. The vibration motor marks a shake and a complete day. The touchscreen is the main input and is not counted among them.

**Learning needs no account and no internet:** cards, pictures and videos ship with the app, and learning data stays on the phone. **The forum is an optional online extension beyond the minimum product.** It needs an account with a verified e-mail. An automatic check and human moderators review the posts.

The target users are teenagers and adults who already scroll short feeds and want three to five minutes of something they remember afterwards.

**Success criteria**

| # | Criterion | Target | Measured result |
|---|---|---|---|
| SC1 | Learning works offline from the first launch | Every learning feature works in airplane mode | *fill in* |
| SC2 | The daily feed opens quickly | Under 2 s on a mid-range phone | *fill in* |
| SC3 | Shake detection is reliable | 10 of 10 deliberate shakes; none in 2 minutes of walking | *fill in* |
| SC4 | Tilt feels direct | No visible lag; dragging gives the same reveal without a gyroscope | *fill in* |
| SC5 | Progress is honest | Bonus cards, review cards and past days never complete a day | Unit tests pass |
| SC6 | Content is complete and licensed | 84 daily cards (2 themes × 7 topics × 6) with source and licence | 84 daily and 21 bonus cards, checked by a test |
| SC7 | Stability | No crash in the final checklist on two phones | *fill in* |
| SC8 | Usefulness | 4 of 5 classmates finish a day and repeat 2 facts the next day | *fill in* |

**Timeline.** Milestone 1 delivered the daily feed and progress. Milestone 2 added sensors, the Art theme and notes. Version 1.0, with the forum and recommendations, is submitted in January 2027.

**Budget.** Two student developers, no paid licences. The only running costs are Firebase (pay-as-you-go plan, needed for Cloud Functions) and the language model that checks forum posts, both with spending limits: *fill in the amounts so far*.

## 1.2 Features

The app has 18 destinations. Ten of them are the learning app. The other eight belong to the optional forum and accounts.

| # | Screen | What it does |
|---|---|---|
| 1 | Onboarding | Pick a theme and a daily mode; shown only at first launch |
| 2 | Feed | Today's six cards, reason for the topic, save, share, quiz, tilt card, bonus card, review card |
| 3 | Past day | An earlier day, read-only; progress does not change |
| 4 | Card detail | Full text, personal note, source and licence; measures reading time |
| 5 | Library | Saved cards with notes, and history grouped by day |
| 6 | Progress | Month calendar, counters, entries to the badges and the tree |
| 7 | Achievements | 12 badges with their rules and progress, and a badge tree |
| 8 | Knowledge tree | Growth stage of a theme, one branch per topic, one leaf per card |
| 9 | Settings | Theme, mode, language, appearance, sensors, reset |
| 10 | Sources | Every source with its licence |
| 11 | Forum | Discussions per theme; own posts with their status |
| 12 | Discussion | Text, replies, translation, report |
| 13 | Write a post | New or edited discussion |
| 14 | Moderation | Held posts, for moderators only |
| 15 | Sign in | E-mail and password |
| 16 | Create account | Name, e-mail, password, followed themes |
| 17 | Reset password | Sends a link by e-mail |
| 18 | Profile | Name, themes, password, sign out, delete account |

Two elements appear over the screens: the "Badge unlocked" banner and the celebration after a complete day.

```plantuml
@startuml
title Navigation - 18 destinations
hide empty description
skinparam state {
BackgroundColor<<core>> #DDF3F0
BackgroundColor<<online>> #FBE9D7
}
state "Onboarding" as ON <<core>>
state "Bottom navigation bar" as BAR {
state "Feed" as FE <<core>>
state "Library" as LI <<core>>
state "Progress" as PR <<core>>
state "Forum" as FO <<online>>
state "Settings" as SE <<core>>
}
state "Card detail" as DE <<core>>
state "Past day" as PD <<core>>
state "Achievements" as AC <<core>>
state "Knowledge tree" as TR <<core>>
state "Sources" as SO <<core>>
state "Discussion" as TH <<online>>
state "Write a post" as CO <<online>>
state "Moderation" as MO <<online>>
state "Sign in" as LO <<online>>
state "Create account" as RE <<online>>
state "Reset password" as FP <<online>>
state "Profile" as PF <<online>>
[*] --> ON : first launch
[*] --> FE : later launches
ON --> FE : Start
FE --> DE : Details
LI --> DE : tap a card
PR --> PD : tap a past day
PR --> AC
PR --> TR
PD --> DE
TR --> DE : tap a leaf
SE --> SO
FO --> TH : tap a discussion
FO --> CO : New thread
FO --> MO : moderators only
FO --> LO : signed out
FO --> PF : signed in
TH --> CO : Edit
LO --> RE
LO --> FP
LO --> PF
RE --> PF
PF --> LO : Sign out
@enduml
```


## 1.3 Users, user paths and user stories

| Role | Who | Uses |
|---|---|---|
| First-time learner | Someone opening Curio for the first time | Onboarding, Feed |
| Returning learner | The same person on a later day | All ten learning screens |
| Forum member | A learner with an account and a verified e-mail | Forum, Discussion, Write a post, Profile |
| Moderator | A team member with the moderator role | Moderation |
| Content curator | A team member, outside the app | Edits the content files, sources and licences; runs the content tests |

**User paths**

| Path | Steps |
|---|---|
| First day | Onboarding → Feed → six cards → celebration → Progress |
| Later day | Feed, with a line that explains the topic → six cards → review card, if one is due → shake for a bonus card |
| Look back | Progress → tap a past day → Card detail; or Library → saved card → note |
| First post | Forum → Sign in or Create account → verify the e-mail → Write a post → wait for the review → Discussion |
| Moderation | Forum → Moderation → read the reason → approve or reject |

**User stories**

| ID | Story | Priority |
|---|---|---|
| US1 | As a first-time learner, I can pick a theme and a daily mode so that the feed matches my interests. | Must |
| US2 | As a learner in Choose mode, I can pick today's topic so that I learn what I want today. | Must |
| US3 | As a learner, I can swipe through six full-screen cards so that I learn something in a few minutes. | Must |
| US4 | As a learner, I see the feed end after today's cards so that I do not keep scrolling for hours. | Must |
| US5 | As a learner, I can open a card's detail so that I can read more and check its source. | Must |
| US6 | As a learner, I can save a card so that I can find it again. | Must |
| US7 | As a learner, I can shake the phone to get a bonus card when I want more. | Must |
| US8 | As a learner, I can tilt the phone on some cards to discover a hidden detail. | Must |
| US9 | As a learner without a gyroscope, I can drag the card or press a button and still see the detail. | Should |
| US10 | As a learner, I can see a calendar of my complete days. | Must |
| US11 | As a learner, I can reopen a past day without changing my progress. | Should |
| US12 | As a learner, I can see my badges and how to earn each one. | Must |
| US13 | As a learner, I see a banner when I unlock a badge. | Must |
| US14 | As a learner, I can watch a knowledge tree grow so that I see what I covered and what is left. | Should |
| US15 | As a learner, I can turn shake, tilt and vibration off and choose the appearance. | Must |
| US16 | As a learner, I can see the sources and licences so that I can trust the content. | Must |
| US17 | As a learner, I can reset my progress and start again. | Should |
| US18 | As a learner without internet, I can use every learning feature. | Must |
| US19 | As a content curator, I can add a card by editing a JSON file, with a test that reports missing data. | Must |
| US20 | As a learner, I can find my saved cards and earlier cards in the Library. | Must |
| US21 | As a learner, I can write a note on a saved card so that I remember my own thoughts. | Should |
| US22 | As a learner, I see why today's topic was picked. | Should |
| US23 | As a learner, I get a card again some days after a wrong answer so that I remember it. | Should |
| US24 | As a learner, I can share a card with a friend. | Could |
| US25 | As a learner, I can use the app in Romanian or English. | Should |
| US26 | As a visitor, I can create an account, reset my password and delete my account. | Should |
| US27 | As a forum member, I can publish, edit and delete my discussions and replies. | Should |
| US28 | As a forum member, I can see whether my post is waiting, public or rejected, and why. | Should |
| US29 | As a forum member, I can report a post. | Should |
| US30 | As a forum member, I can translate a post written in another language. | Could |
| US31 | As a moderator, I can approve or reject the posts that the automatic check could not decide. | Should |

**Functional requirements**

| ID | Requirement |
|---|---|
| FR1 | Choose one topic per day by mode and keep it for that day. Surprise avoids yesterday's topic. |
| FR2 | Complete a card after 3 seconds, when its detail is opened, or when it is saved. |
| FR3 | Complete a day only with the six cards of its topic. |
| FR4 | Give each badge once and keep it. |
| FR5 | Compute the knowledge tree from the completed cards. |
| FR6 | Give at most 3 bonus cards per day. |
| FR7 | Show at most one review card per day: 1, 3 and 7 days after a wrong answer, or 7 days after reading a detail. |
| FR8 | Keep every new or edited post hidden until it is approved. |
| FR9 | Hold a post with an e-mail address, a phone number or a CNP for a moderator, and never send it to the language model. |
| FR10 | Accept at most 10 posts per person in 24 hours. |
| FR11 | Run at most 30 automatic checks per person per day, edits included; after that a moderator decides. |

**Non-functional requirements**

| ID | Requirement |
|---|---|
| NFR1 | Learning works without internet. |
| NFR2 | The same date and history always give the same topic. |
| NFR3 | The learning rules are plain Kotlin and are tested without a phone. |
| NFR4 | An update never deletes user data; every database change has a tested migration. |
| NFR5 | Every icon button has a label for TalkBack, and touch targets are at least 48 dp. |
| NFR6 | Access to forum data is decided by the server's rules, not by the app. |
| NFR7 | No secret key is in the app or in the repository. |

## 1.4 Wireframes

Low-fidelity layouts. The app itself uses Material 3, real pictures and coloured cards. Sources, Past day, Create account and Reset password reuse the layouts of Settings, Feed and Sign in, so they are not drawn.

```plantuml
@startsalt
{
{+
<b>W1 Onboarding
--
Pick a theme
(X) Space
() Art
--
How should we choose
each day's topic?
(X) Guided
() Surprise
() Choose
.
[       Start       ]
} | {+
<b>W2 Feed
<&minus> <&minus> . . . .
Continuing Mars        ( <&heart> )
.
[       picture or video       ]
.
<b>Card title
Short text of the card
.
{ [Details] | Source }
--
{ Feed | Library | Progress | Forum | Settings }
} | {+
<b>W3 Feed, tilt card
<&minus> <&minus> <&minus> <&minus> <&minus> .
Knowledge card         ( <&heart> )
.
<b>Card title
Short text of the card
.
Tilt your phone to reveal
the hidden detail
[Show the detail]
{ [Details] | Source }
--
{ Feed | Library | Progress | Forum | Settings }
}
}
@endsalt
```

```plantuml
@startsalt
{
{+
<b>W4 Card detail
{ [ < Back ] | [Share] | ( <&heart> ) }
[       large picture       ]
<b>Card title
Full text
--
My note
"Write what you want to remember"
[Save note]
--
Source and licence
} | {+
<b>W5 Library
{/ <b>Saved | History }
Card title 1
<i>my note
--
Card title 2
--
Card title 3
.
--
{ Feed | Library | Progress | Forum | Settings }
} | {+
<b>W6 Progress
{ [<] | December 2026 | [>] }
{#
Mo|Tu|We|Th|Fr|Sa|Su
. | X| X| o| X| . | .
}
X complete, o started
--
Badges: 5 of 12        >
Knowledge tree: Sapling  >
--
{ Feed | Library | Progress | Forum | Settings }
}
}
@endsalt
```

```plantuml
@startsalt
{
{+
<b>W7 Achievements
[ badge tree, level 5 of 12 ]
5 of 12 badges unlocked
--
<&star> First Discovery
Unlocked 12 Dec
--
<&lock-locked> Curious Mind
18 / 25
--
<&lock-locked> First reply
Account needed
} | {+
<b>W8 Knowledge tree
{ Space | [Art] }
Stage: Sapling
[ tree picture ]
--
Mars       6 of 6  Complete
Moon       3 of 6  Growing
Sun        0 of 6  Not explored
--
<&check> leaf   <&lock-locked> hidden leaf
} | {+
<b>W9 Settings
{ Theme | ^Space^ }
{ Daily mode | ^Guided^ }
{ Language | ^English^ }
--
[X] Theme from light
[X] Shake to Discover
[X] Tilt cards
[X] Vibration
--
Sources and licences   >
[Reset progress]
--
{ Feed | Library | Progress | Forum | Settings }
}
}
@endsalt
```

```plantuml
@startsalt
{
{+
<b>W10 Forum
{ Space | [Art] | [My posts] }
--
<b>Discussion title
Ana, 3 replies
--
<b>Discussion title
Radu, Under review
--
{ [Moderation] | [New thread] }
--
{ Feed | Library | Progress | Forum | Settings }
} | {+
<b>W11 Discussion
{ [ < Back ] | [Report] }
<b>Title
Text of the discussion
Source: https://...
[See translation]
--
Reply 1
Reply 2
--
"Write a reply"
[Reply]
} | {+
<b>W12 Write a post
Title, 3 to 120 characters
"                         "
Text, at most 2000 characters
"                         "
"                         "
Source link, optional
"                         "
[Submit]
Others see it after review
}
}
@endsalt
```

```plantuml
@startsalt
{
{+
<b>W13 Moderation
<b>Title of the held post
Text of the post
Reason: personal data
{ [Approve] | [Reject] }
--
<b>Next held post
...
} | {+
<b>W14 Sign in
E-mail
"                    "
Password
"****                "
Forgot password?
[Sign in]
--
Don't have an account?
[Register]
} | {+
<b>W15 Profile
Display name
"Ana                 "
Followed themes
[X] Space
[X] Art
[Save changes]
--
E-mail verified
{ [Sign out] | [Delete account] }
}
}
@endsalt
```


## 1.5 Tech stack

| Layer | Technology | Used for |
|---|---|---|
| Interface | Kotlin, Jetpack Compose, Material 3 | All screens, light and dark theme |
| Feed | Compose VerticalPager | One card per page |
| Navigation | Navigation Compose with typed routes | 18 destinations, bottom bar |
| Architecture | ViewModel, StateFlow, coroutines | Screens observe their state |
| Dependencies | Manual `AppContainer` | One place that creates repositories and sensors |
| Local data | Room over SQLite, schema version 4, 6 tables | Views, day topics, saved cards and notes, badges, quiz answers, shares |
| Settings | Preferences DataStore | Theme, mode, switches, appearance |
| Content | kotlinx.serialization, JSON in the app | Themes, topics, cards, sources |
| Pictures and video | Coil 3, Media3 ExoPlayer | Card media |
| Sensors | SensorManager: accelerometer, gyroscope, light | Shake, tilt, automatic theme |
| Actuator | Android vibration motor | Shake and complete day |
| Accounts | Firebase Authentication | E-mail and password |
| Forum data | Cloud Firestore with security rules | Profiles, discussions, replies, reports |
| Server code | Cloud Functions, TypeScript, Node 22 | Checking posts, counters, account clean-up |
| Post check | Anthropic language model | Tone, topic, and support from the linked source |
| Translation | ML Kit | Translating forum posts on the phone |
| Tests | JUnit 4, Room and Compose tests, Vitest, Python unittest | App, server and content tools |

**Why two kinds of storage.** Learning history is a set of related records that the app filters and counts by day, so it is in a database. Settings are a few independent values, so a key-value store is simpler.

## 1.6 Content

Every card has a source and a licence. Only public-domain or openly licensed works are accepted, from a fixed list of licences. The Art cards come from museum records and templates written by people. For Space, a language model helped shortlist pictures and videos from the NASA library; a person approved each one. English texts were made with Cloud Translation and reviewed by a person. No language model runs while the user learns.

```plantuml
@startuml
title Content pipeline - Art theme
start
:Fetch museum records of public-domain works\n(Art Institute of Chicago, The Met);
:Build 6 cards per work from templates written by a person;
:Download the original image;
:A person checks every statement against the museum page,\ntranslates the museum's values, writes the alternative text\nand approves the work;
if (Licence on the allow-list and work approved?) then (yes)
:Add the cards to assets/content/art.json;
:Automated tests: ids, order, sources,\nlicences, sizes, language;
else (no)
:Refuse and print the reason;
endif
stop
@enduml
```


# 2. Diagrams

## 2.1 Behavioural diagrams

### 2.1.1 Use cases

```plantuml
@startuml
title Use cases 1 - learning (no account needed)
left to right direction
skinparam packageStyle rectangle
actor "First-time learner" as New
actor "Learner" as L
actor "Accelerometer" as ACC <<device>>
actor "Gyroscope" as GYR <<device>>
actor "Light sensor" as LUX <<device>>
New --|> L
rectangle "Curio" {
package "Setup" {
usecase "Complete onboarding" as UC1
usecase "Choose theme" as UC2
usecase "Choose daily mode" as UC3
}
package "Daily feed" {
usecase "Browse daily feed" as UC5
usecase "Pick today's topic" as UC4
usecase "Read discovery detail" as UC6
usecase "Save discovery" as UC7
usecase "Get bonus card (shake)" as UC8
usecase "Explore tilt card (tilt)" as UC9
usecase "Unlock achievement" as UC15
usecase "Answer the review card" as UC19
usecase "Share a card" as UC20
}
package "Progress and library" {
usecase "View saved and history" as UC10
usecase "Write a note" as UC21
usecase "View monthly progress" as UC11
usecase "Reopen a past day" as UC12
usecase "Explore knowledge tree" as UC13
usecase "View achievements" as UC14
}
package "Settings" {
usecase "Manage settings" as UC16
usecase "Reset progress" as UC17
usecase "Change language" as UC22
usecase "View sources and licences" as UC18
}
}
New --> UC1
UC1 ..> UC2 : <<include>>
UC1 ..> UC3 : <<include>>
L --> UC2
L --> UC3
UC4 ..> UC5 : <<extend>>
L --> UC5
UC6 ..> UC5 : <<extend>>
UC7 ..> UC5 : <<extend>>
UC8 ..> UC5 : <<extend>>
UC9 ..> UC5 : <<extend>>
UC15 ..> UC5 : <<extend>>
ACC --> UC8
GYR --> UC9
LUX --> UC16
UC19 ..> UC5 : <<extend>>
UC20 ..> UC5 : <<extend>>
L --> UC10
UC6 ..> UC10 : <<extend>>
L --> UC11
UC12 ..> UC11 : <<extend>>
L --> UC13
UC6 ..> UC13 : <<extend>>
L --> UC14
UC21 ..> UC7 : <<extend>>
L --> UC16
UC22 ..> UC16 : <<extend>>
UC17 ..> UC16 : <<extend>>
UC18 ..> UC16 : <<extend>>
@enduml
```

```plantuml
@startuml
title Use cases 2 - accounts and forum (online extension)
left to right direction
skinparam packageStyle rectangle
actor "Learner" as L
actor "Forum member\n(signed in, verified e-mail)" as M
actor "Moderator" as MOD
actor "Language model\n(Anthropic)" as LLM <<service>>
M --|> L
MOD --|> M
rectangle "Curio" {
package "Account" {
usecase "Create an account" as A1
usecase "Sign in" as A2
usecase "Reset the password" as A3
usecase "Edit profile" as A4
usecase "Delete account" as A5
}
package "Forum" {
usecase "Publish a discussion" as F2
usecase "Reply" as F3
usecase "Edit or delete own post" as F4
usecase "Read discussions" as F1
usecase "See a translation" as F6
usecase "Report a post" as F5
usecase "Check a post automatically" as F7
usecase "Decide on held posts" as F8
}
}
L --> A1
L --> A2
A3 ..> A2 : <<extend>>
M --> A4
A5 ..> A4 : <<extend>>
M --> F1
F6 ..> F1 : <<extend>>
F5 ..> F1 : <<extend>>
M --> F2
M --> F3
M --> F4
F2 ..> F7 : <<include>>
F3 ..> F7 : <<include>>
F4 ..> F7 : <<include>>
F7 <-- LLM
MOD --> F8
@enduml
```


| ID | Use case | Precondition | Result |
|---|---|---|---|
| UC1 | Complete onboarding | First launch | Theme and mode saved; not shown again |
| UC2 | Choose theme | A theme is available | The next feed uses it |
| UC3 | Choose daily mode | A theme is selected | Mode saved |
| UC4 | Pick today's topic | Mode is Choose, no topic today | Topic stored for the date |
| UC5 | Browse daily feed | A theme is selected | Cards seen for 3 s are completed |
| UC6 | Read discovery detail | A card is opened | Reading time added |
| UC7 | Save discovery | A card is visible | Card in the Library |
| UC8 | Get bonus card | Feed visible, shake on, under 3 today | Bonus card shown, or a message |
| UC9 | Explore tilt card | A KNOWLEDGE card is on screen | Hidden detail shown past 15° |
| UC10 | View saved and history | None | Lists shown |
| UC11 | View monthly progress | None | Complete and started days shown |
| UC12 | Reopen a past day | That day has a topic | Read-only feed |
| UC13 | Explore knowledge tree | A theme is selected | A completed leaf opens its card |
| UC14 | View achievements | None | Badges with progress |
| UC15 | Unlock achievement | Threshold reached for the first time | Stored once, banner shown once |
| UC16 | Manage settings | None | Applied at once |
| UC17 | Reset progress | Learner confirms | All learning data deleted |
| UC18 | View sources and licences | None | List shown |
| UC19 | Answer the review card | A review is due | Next review date moves |
| UC20 | Share a card | A card is visible | Counted when an app is chosen |
| UC21 | Write a note | The card is saved | Note stored on the phone |
| UC22 | Change language | None | Interface changes language |
| UC23 | Publish, reply, edit | Verified e-mail | Post waits for the check |
| UC24 | Decide on held posts | Moderator role | Post public or rejected |

### 2.1.2 Collaboration diagram: open today's feed

```plantuml
@startuml
title Collaboration diagram - UC5 Browse daily feed (opening the feed)
actor Learner
rectangle ":FeedScreen" as FS
rectangle ":FeedViewModel" as VM
rectangle ":CurrentThemeSource\n:DailyModeSource" as SET
rectangle ":DayPlanRepository" as DP
rectangle "FeedRecommender\n(Guided)" as REC
rectangle "TopicSelector\n(Surprise)" as TS
rectangle ":DayChoiceDao" as DC
rectangle ":BonusRepository" as BR
rectangle ":FreshnessRepository" as FR
rectangle "FeedAssembler" as FA
rectangle "FreshFirst" as FF
Learner --> FS : 1: opens the Feed tab
FS --> VM : 2: collect state
VM --> SET : 2.1: observe theme and mode
VM --> DP : 3: ensureToday(themeId, topicIds, mode)
DP --> DC : 3.1: find(today)
DP --> REC : 3.2a: pickTopic(today, topics, cards, signals)
DP --> TS : 3.2b: surprise(today, theme, topics, avoid = yesterday)
DP --> DC : 3.3: upsert(day_choice with the reason)
VM --> BR : 4: todaysBonusCards()
VM --> FR : 5: seenBefore(today)
VM --> REC : 5.1: reviewCard(today, topic, signals, cards)
VM --> FA : 6: assemble(topic, discoveries, bonus,\nrevisitIds, seenBefore, review card, reason)
FA --> FF : 6.1: order(cards, seenBefore)
VM --> FS : 7: state = Ready(6 cards + bonus + review)
FS --> Learner : 8: first card
@enduml
```


### 2.1.3 Sequence diagrams

**Open today's feed**

```plantuml
@startuml
title Sequence - open today's feed
actor Learner
participant "FeedScreen" as FS
participant "FeedViewModel" as VM
participant "PreferencesSettingsStore" as SS
participant "DayPlanRepository" as DP
participant "FeedRecommender" as REC
participant "TopicSelector" as TS
participant "FreshnessRepository" as FR
participant "FeedAssembler" as FA
Learner -> FS : opens the Feed tab
FS -> VM : collect state
VM -> SS : observe() theme and mode
SS --> VM : themeId, mode
VM -> DP : ensureToday(themeId, topicIds, mode)
alt today already has a stored topic
DP --> VM : Ready(stored choice)
else first open today
alt Guided
DP -> REC : pickTopic(today, topics, topicCards, signals)
REC --> DP : topic and reason (interest, continue, new, rotation)
DP -> DP : upsert day_choice
DP --> VM : Ready(choice)
else Surprise
DP -> TS : surprise(today, themeId, topicIds, avoid = yesterday's topic)
TS --> DP : topicId
DP -> DP : upsert day_choice
DP --> VM : Ready(choice)
else Choose
DP --> VM : NeedsChoice
VM --> FS : topic list
Learner -> FS : picks a topic
FS -> VM : onTopicChosen(topicId)
VM -> DP : chooseTopic(themeId, topicIds, topicId)
DP --> VM : Ready(choice)
end
end
VM -> FR : seenBefore(today)
FR --> VM : ids completed on earlier days
VM -> REC : reviewCard(today, topicId, signals, cards)
REC --> VM : one optional review card
VM -> FA : assemble(topic, discoveries, bonus, revisitIds,\nseenBefore, review card, reason)
FA --> VM : 6 cards, unseen first, then the review card
VM --> FS : FeedUiState.Ready
FS --> Learner : first card
@enduml
```


**Complete a card and unlock a badge**

```plantuml
@startuml
title Sequence - complete a discovery and unlock an achievement
actor Learner
participant "FeedScreen" as FS
participant "FeedViewModel" as VM
participant "DwellTracker" as DT
participant "TouchQueue" as TQ
participant "ViewEventDao\n(Room)" as DAO
participant "UserActivityRepository" as UA
participant "AchievementTracker" as AT
participant "AchievementRepository" as AR
participant "AchievementEvaluator" as AE
participant "UnlockBannerHost" as BN
Learner -> FS : swipes to a card
FS -> VM : onPageSettled(index)
VM -> DT : show(id, FEED, now)
DT --> VM : touches
VM -> TQ : offerAll(touches)
loop every 3 s while the card is on screen
VM -> DT : checkpoint(now)
DT --> VM : touch (markCompleted after 3 s)
VM -> TQ : offerAll(touches)
end
TQ -> DAO : record(touch)
DAO -> DAO : ViewEventRecorder.merge(existing, touch)\nupsert view_event
DAO --> UA : observeAll() emits
UA --> AT : observeSnapshot() emits ActivitySnapshot
AT -> AR : evaluateNow()
AR -> AE : evaluate(snapshot, content, defs, unlocked)
AE --> AR : Evaluation(progress, newlyEarned)
alt a badge is earned for the first time
AR -> DAO : insertUnlock(achievement_unlock)
AR --> BN : observeNextPending() emits the badge
BN --> Learner : "Badge unlocked" banner (3.5 s) + vibration
BN -> AR : markNotified(id)
else nothing new
AR --> AT : empty list
end
@enduml
```


**Shake for a bonus card**

```plantuml
@startuml
title Sequence - shake for a bonus card
actor Learner
participant "Accelerometer\n(SensorManager)" as S
participant "ShakeSensor" as SS
participant "ShakeDetector" as SD
participant "FeedScreen" as FS
participant "FeedViewModel" as VM
participant "BonusRepository" as BR
participant "ShakeBonusSelector" as SEL
Learner -> S : shakes the phone
loop every sensor event (about 50 per second)
S -> SS : onSensorChanged(x, y, z, timestamp)
SS -> SD : onSensorSample(x, y, z, timeMs)
SD --> SS : true only after 2 rising peaks above 2.5 g within 700 ms
end
SS --> FS : shakes() emits Unit
note right of FS : only while the feed is resumed\nand "Shake to Discover" is on
FS -> FS : VibrationMotor pulse
FS -> VM : onShake()
VM -> BR : reveal(themeId, todayTopicId)
BR -> SEL : select(today, theme, topic, discoveries, events, maxPerDay = 3)
alt an unseen card from another topic exists
SEL --> BR : Found(card, isRevisit = false)
BR -> BR : record(ViewTouch BONUS)
BR --> VM : Found
VM --> FS : items + bonus card, ScrollTo(index)
FS --> Learner : jumps to the bonus card
else only seen cards are left
SEL --> BR : Found(oldest seen card, isRevisit = true)
BR --> VM : Found
VM --> FS : bonus card with the "Revisit" chip
else three bonus cards already today
SEL --> BR : CapReached
VM --> FS : BonusCapReached
FS --> Learner : snackbar "today's bonus allowance"
else nothing left in the theme
SEL --> BR : NothingLeft
VM --> FS : BonusNothingLeft
FS --> Learner : snackbar "you've found everything"
end
@enduml
```


**Reopen a past day and read a detail**

```plantuml
@startuml
title Sequence - reopen a past day from the calendar, then read a detail
actor Learner
participant "ProgressScreen" as PS
participant "ProgressViewModel" as PVM
participant "ProgressRepository" as PR
participant "FeedScreen\n(FeedDay route)" as FS
participant "FeedViewModel\n(forDate)" as VM
participant "DayPlanRepository" as DP
participant "DetailScreen" as DS
participant "DetailViewModel" as DVM
participant "DetailReadingTracker" as RT
participant "TouchQueue" as TQ
Learner -> PS : opens Progress
PS -> PVM : collect monthProgress
PVM -> PR : observeMonth(month)
PR --> PVM : MonthProgress (ProgressCalculator)
PVM --> PS : calendar: filled = complete, outlined = started
Learner -> PS : taps a past day
PS -> FS : navigate(Route.FeedDay(date))
FS -> VM : FeedViewModel(forDate = date)
VM -> DP : peek(date)
alt that day has a stored topic
DP --> VM : DayChoice
VM --> FS : Ready(readOnly = true)
note right of VM : read-only: no view records,\nno shake, progress unchanged
else no record for that day
DP --> VM : null
VM --> FS : PastDayMissing(date)
end
Learner -> DS : opens a discovery's detail
DS -> DVM : onVisible()
DVM -> RT : open(now), visible(now)
loop every 3 s while visible
DVM -> RT : checkpoint(now)
DVM -> TQ : offerAll(touches with detailDwellDeltaMs)
end
Learner -> DS : leaves
DS -> DVM : onHidden()
DVM -> TQ : offerAll(hidden(now))
note right of TQ : source DETAIL; reading time\ncounts toward the Deep Learner badge
@enduml
```


**Explore a tilt card**

```plantuml
@startuml
title Sequence - explore a tilt card
actor Learner
participant "Gyroscope\n(SensorManager)" as G
participant "TiltSensor" as TS
participant "TiltIntegrator" as TI
participant "TiltCard\n(in FeedScreen)" as TC
Learner -> TC : swipes to the KNOWLEDGE card of the day
TC -> TS : collect tilt() (card is current, "Tilt cards" on)
TS -> G : registerListener(TYPE_GYROSCOPE)
loop every sensor event (about 50 per second)
G -> TS : onSensorChanged(gx, gy, timestamp)
TS -> TI : update(gx, gy, dtSec)
TI --> TS : TiltState(pitch, roll), at most 25 degrees
TS --> TC : emits TiltState
TC -> TC : graphicsLayer: rotate and shift the card
opt pitch or roll beyond 15 degrees
TC --> Learner : "Hidden detail" appears and stays
end
end
Learner -> TC : swipes to the next card
TC -> TS : stops collecting
TS -> G : unregisterListener()
note over TC : without a gyroscope or with "Tilt cards" off,\na horizontal drag changes the roll instead
@enduml
```


**Publish a discussion**

```plantuml
@startuml
title Sequence - publish a discussion
actor "Forum member" as M
participant "ComposeScreen" as CS
participant "ComposeViewModel" as VM
participant "PostRules" as PR
participant "FirestoreForumRepository" as R
database "Firestore\n(security rules)" as FS
participant "moderateThread\n(Cloud Function)" as F
participant "Language model" as LLM
M -> CS : title, text, optional source
CS -> VM : submit()
VM -> PR : checkThread(title, body, source)
PR --> VM : no problem
VM -> R : createThread(themeId, title, body, sourceUrl)
R -> FS : add(status = "pending", server date)
FS -> FS : rules: verified e-mail, own uid,\nallowed fields and lengths
FS --> R : saved
VM --> CS : "Sent. Others will see it after review."
FS -> F : document written
F -> F : basicChecks, theme, at most 10 posts a day
alt e-mail, phone or CNP found
F -> FS : status = "needs_review" (the model is never called)
else no personal data
F -> F : read the text of the linked source
F -> LLM : classify(theme, title, text, source text)
LLM --> F : verdict
F -> F : decide(verdict)
F -> FS : status = "approved", "rejected" or "needs_review"
end
FS --> CS : the author sees the new status in the forum;\nothers see the discussion only if it is approved
@enduml
```


**Decide on a held discussion**

```plantuml
@startuml
title Sequence - decide on a held discussion
actor Moderator as M
participant "ModeratorScreen" as S
participant "ModeratorViewModel" as VM
participant "FirestoreForumRepository" as R
database "Firestore\n(security rules)" as FS
participant "threadStats\n(Cloud Function)" as ST
participant "AchievementRepository\n(author's phone)" as AR
M -> S : opens Moderation
S -> VM : collect the queue
VM -> R : moderationQueue()
R -> FS : threads where status = "needs_review"
FS --> S : held discussions with the reason
M -> S : Approve
S -> VM : setStatus(path, "approved", reason)
VM -> R : setStatus(...)
R -> FS : update status and moderation only
FS -> FS : rules: role is moderator,\nno other field changed
FS -> ST : document written
ST -> FS : users/{author}.stats.threadsApproved = count
FS --> AR : profile stats
AR -> AR : evaluateNow(): "First thread" badge
@enduml
```


### 2.1.4 Activity diagram: a daily session

```plantuml
@startuml
title Activity diagram - a daily session in Curio
start
:Open Curio;
if (Onboarding done?) then (no)
:Choose theme and daily mode;
else (yes)
endif
:DayPlanRepository.ensureToday(theme, topics, mode);
if (Mode is Choose and no topic stored for today?) then (yes)
:Pick today's topic;
else (no)
endif
:Save today's topic (day_choice);
:Order the 6 cards fresh-first (unseen first on a revisit);
:Add the review card, if one is due;
fork
repeat
:Show card;
if (KNOWLEDGE card and Tilt cards on?) then (yes)
:Follow the gyroscope (or a sideways drag);
if (Tilt beyond 15 degrees?) then (yes)
:Show the hidden detail;
else (no)
endif
else (no)
endif
if (Learner action?) then (open detail)
:Read the detail (reading time is recorded);
elseif (heart) then (save)
:Save discovery;
else (stays 3 s)
endif
:Record the card as completed (view_event);
if (Achievement threshold reached for the first time?) then (yes)
:Show the Badge unlocked banner and vibrate;
else (no)
endif
:Swipe up;
repeat while (More cards?) is (yes) not (no)
:Show the end card with the tree teaser;
fork again
while (Feed visible?) is (yes)
if (Shake detected, shake on,\nfewer than 3 bonus cards today?) then (yes)
:Pick a bonus card (unseen, else oldest seen);
:Insert it and jump to it;
else (no)
endif
endwhile (no)
:Stop the accelerometer and the gyroscope;
end fork
:The day is complete when all 6 cards of today's topic\nwere completed (bonus and review cards never count);\nthe celebration shows the day count;
stop
@enduml
```


## 2.2 Structural diagrams

### 2.2.1 Class diagrams

```plantuml
@startuml
title Class diagram 1 - data model
hide empty methods
package "Content (read-only, bundled JSON)" {
class ContentIndex <<entity>> {
+themes: List<Theme>
+discoveries: List<Discovery>
+discovery(id): Discovery?
+topicsOf(themeId): List<Topic>
+discoveriesOf(topicId): List<Discovery>
}
class Theme <<entity>> {
+id: String
+title: String
+available: Boolean
}
class Topic <<entity>> {
+id: String
+themeId: String
+title: String
}
class Discovery <<entity>> {
+id: String
+themeId: String
+topicId: String
+type: ContentType
+title: String
+body: String [0..1]
+mediaUrl: String [0..1]
+mediaAlt: String [0..1]
+mediaSource: Source [0..1]
+bonus: Boolean
+accentColor: Long
}
class Source <<entity>> {
+name: String
+url: String
+license: String
+attribution: String
}
class Quiz <<entity>> {
+question: String
+options: List<String>
+correctIndex: Int
+explanation: String
}
enum ContentType {
VIDEO
IMAGE
FACT
ARTICLE
QUIZ
SOURCE
KNOWLEDGE
}
}
package "User data (Room, version 4)" {
class ViewEventEntity <<entity>> {
+discoveryId: String (PK)
+date: String (PK)
+firstViewedAt: Long
+dwellMs: Long
+completed: Boolean
+skipped: Boolean
+source: ViewSource
+detailDwellMs: Long
}
class DayChoiceEntity <<entity>> {
+date: String (PK)
+themeId: String
+topicId: String
+mode: DailyMode
+reason: String [0..1]
}
class SavedDiscoveryEntity <<entity>> {
+discoveryId: String (PK)
+savedAt: Long
+note: String [0..1]
}
class QuizAnswerEntity <<entity>> {
+discoveryId: String (PK)
+date: String (PK)
+correct: Boolean
+answeredAt: Long
}
class ShareEventEntity <<entity>> {
+id: Long (PK)
+discoveryId: String
+sharedAt: Long
}
class AchievementUnlockEntity <<entity>> {
+achievementId: String (PK)
+unlockedAt: Long
+notifiedAt: Long [0..1]
+seenAt: Long [0..1]
}
enum ViewSource {
FEED
BONUS
REVIEW
DETAIL
}
}
package "Settings (DataStore Preferences)" {
class Settings <<entity>> {
+onboardingDone: Boolean
+selectedTheme: String
+dailyMode: DailyMode
+shakeEnabled: Boolean
+hapticsEnabled: Boolean
+tiltEnabled: Boolean
+autoLightEnabled: Boolean
+darkMode: String
+treeLastVisitedAt: Long [0..1]
}
enum DailyMode {
GUIDED
CHOOSE
SURPRISE
}
}
package "Derived (computed, never stored)" {
class ActivitySnapshot <<entity>> {
+completedIds: Set<String>
+completedDays: Set<LocalDate>
+savedIds: Set<String>
+deepReadIds: Set<String>
+bonusCompletedIds: Set<String>
+shares: Int
+forum: ForumStats [0..1]
}
class AchievementProgress <<entity>> {
+def: AchievementDef
+current: Int
+unlockedAt: Long [0..1]
}
}
ContentIndex "1" *-- "1..*" Theme
Theme "1" *-- "1..*" Topic : topics
Topic "1" -- "6..*" Discovery : 6 daily + bonus >
Discovery "1" *-- "1" Source : source
Discovery "1" *-- "0..1" Quiz
Discovery --> ContentType
ViewEventEntity "0..*" ..> "1" Discovery : discoveryId
ViewEventEntity --> ViewSource
DayChoiceEntity "0..*" ..> "1" Topic : topicId
DayChoiceEntity --> DailyMode
SavedDiscoveryEntity "0..*" ..> "1" Discovery : discoveryId
QuizAnswerEntity "0..*" ..> "1" Discovery : discoveryId
ShareEventEntity "0..*" ..> "1" Discovery : discoveryId
Settings ..> Theme : selectedTheme
Settings --> DailyMode
ActivitySnapshot ..> ViewEventEntity : built from
ActivitySnapshot ..> SavedDiscoveryEntity : built from
ActivitySnapshot ..> DayChoiceEntity : built from
AchievementProgress ..> ActivitySnapshot : evaluated from
AchievementProgress ..> AchievementUnlockEntity : unlockedAt
@enduml
```

```plantuml
@startuml
title Class diagram 2 - accounts and forum data (Firestore)
hide empty methods
class UserProfile <<entity>> {
+uid: String
+displayName: String
+themes: List<String>
+role: String
+isEmailVerified: Boolean
+email: String
}
class ForumStats <<entity>> {
+threadsApproved: Int
+repliesApproved: Int
}
class Thread <<entity>> {
+id: String
+themeId: String
+authorUid: String
+authorName: String
+title: String
+body: String
+sourceUrl: String [0..1]
+status: String
+moderationCode: String [0..1]
+replyCount: Int
+createdAt: Long [0..1]
}
class Reply <<entity>> {
+id: String
+threadId: String
+authorUid: String
+body: String
+sourceUrl: String [0..1]
+status: String
+createdAt: Long [0..1]
}
class "reports (Firestore)" as Report <<entity>> {
+reporterUid: String
+path: String
+reason: String
+createdAt: Timestamp
}
interface AccountRepository <<boundary>>
interface ForumRepository <<boundary>>
class FirebaseAccountRepository <<control>>
class FirestoreForumRepository <<control>>
UserProfile "1" *-- "1" ForumStats : stats, written\nby the server only
UserProfile "1" -- "0..*" Thread : writes >
UserProfile "1" -- "0..*" Reply : writes >
Thread "1" *-- "0..*" Reply
Report "0..*" ..> "1" Thread : path
AccountRepository <|.. FirebaseAccountRepository
ForumRepository <|.. FirestoreForumRepository
AccountRepository ..> UserProfile
ForumRepository ..> Thread
ForumRepository ..> Reply
note bottom of Thread : status is one of\npending, approved, rejected, needs_review
note bottom of UserProfile : the e-mail comes from Firebase Authentication\nand is not stored in Firestore
@enduml
```

```plantuml
@startuml
title Class diagram 3 - architecture of the learning screens
hide empty fields
hide empty methods
left to right direction
package "UI screens (Jetpack Compose)" {
class OnboardingScreen <<boundary>>
class FeedScreen <<boundary>>
class TiltCard <<boundary>>
class DetailScreen <<boundary>>
class LibraryScreen <<boundary>>
class ProgressScreen <<boundary>>
class TreeCard <<boundary>>
class TreeScreen <<boundary>>
class AchievementsScreen <<boundary>>
class SettingsScreen <<boundary>>
class SourcesScreen <<boundary>>
class UnlockBannerHost <<boundary>>
class CurioNavHost <<boundary>> {
-routes: Route
}
}
package "ViewModels" {
class OnboardingViewModel <<control>> {
+onThemeSelected(id)
+onModeSelected(mode)
+finish()
}
class FeedViewModel <<control>> {
-forDate: LocalDate?
+state: StateFlow<FeedUiState>
+onPageSettled(index)
+onSave(id, saved)
+onShake()
+onTopicChosen(topicId)
}
class DetailViewModel <<control>> {
+onVisible()
+onHidden()
+toggleSave()
}
class LibraryViewModel <<control>> {
+saved: StateFlow
+history: StateFlow (grouped by day)
}
class ProgressViewModel <<control>> {
+month: StateFlow<MonthProgress>
+onMonthChange(delta)
}
class TreeViewModel <<control>> {
+state: StateFlow<TreeUiState>
}
class TreeScreenViewModel <<control>> {
+state: StateFlow
+onThemeSelected(id)
}
class AchievementsViewModel <<control>> {
+badges: StateFlow
}
class SettingsViewModel <<control>> {
+settings: StateFlow
+setShake(on)
+setTilt(on)
+setHaptics(on)
+setDarkMode(mode)
+resetProgress()
}
}
package "Data layer" {
class ContentIndex <<entity>>
class DayPlanRepository <<control>>
class BonusRepository <<control>>
class UserActivityRepository <<control>>
class ProgressRepository <<control>>
class AchievementRepository <<control>>
class FreshnessRepository <<control>>
class TouchQueue <<control>>
class SignalsRepository <<control>>
interface SettingsStore <<boundary>>
interface ActivitySource <<boundary>>
interface AchievementSource <<boundary>>
interface DetailSaves <<boundary>>
interface FreshnessSource <<boundary>>
interface TreeVisitStore <<boundary>>
interface CurrentThemeSource <<boundary>>
interface DailyModeSource <<boundary>>
interface ProgressResetter <<boundary>>
}
CurioNavHost --> OnboardingScreen
CurioNavHost --> FeedScreen
CurioNavHost --> DetailScreen
CurioNavHost --> LibraryScreen
CurioNavHost --> ProgressScreen
CurioNavHost --> TreeScreen
CurioNavHost --> AchievementsScreen
CurioNavHost --> SettingsScreen
CurioNavHost --> SourcesScreen
FeedScreen *-- TiltCard
ProgressScreen *-- TreeCard
OnboardingScreen --> OnboardingViewModel
FeedScreen --> FeedViewModel
DetailScreen --> DetailViewModel
LibraryScreen --> LibraryViewModel
ProgressScreen --> ProgressViewModel
TreeCard --> TreeViewModel
TreeScreen --> TreeScreenViewModel
AchievementsScreen --> AchievementsViewModel
SettingsScreen --> SettingsViewModel
UnlockBannerHost --> AchievementSource
OnboardingViewModel --> SettingsStore
FeedViewModel --> DayPlanRepository
FeedViewModel --> BonusRepository
FeedViewModel --> UserActivityRepository
FeedViewModel --> TouchQueue
FeedViewModel --> CurrentThemeSource
FeedViewModel --> DailyModeSource
FeedViewModel --> FreshnessSource
FeedViewModel --> SignalsRepository
FeedViewModel --> ContentIndex
DetailViewModel --> DetailSaves
DetailViewModel --> TouchQueue
DetailViewModel --> ContentIndex
LibraryViewModel --> UserActivityRepository
ProgressViewModel --> ProgressRepository
ProgressViewModel --> UserActivityRepository
TreeViewModel --> ActivitySource
TreeViewModel --> CurrentThemeSource
TreeScreenViewModel --> ActivitySource
TreeScreenViewModel --> TreeVisitStore
AchievementsViewModel --> AchievementSource
SettingsViewModel --> SettingsStore
SettingsViewModel --> ProgressResetter
AchievementSource <|.. AchievementRepository
ActivitySource <|.. UserActivityRepository
FreshnessSource <|.. FreshnessRepository
DetailSaves ..> UserActivityRepository : UserActivityDetailSaves
@enduml
```

```plantuml
@startuml
title Class diagram 4 - architecture of the account and forum screens
hide empty members
left to right direction
package "UI screens (Jetpack Compose)" {
class LoginScreen <<boundary>>
class RegisterScreen <<boundary>>
class ForgotPasswordScreen <<boundary>>
class ProfileScreen <<boundary>>
class ForumHomeScreen <<boundary>>
class ThreadScreen <<boundary>>
class ComposeScreen <<boundary>>
class ModeratorScreen <<boundary>>
}
package "ViewModels" {
class AccountViewModel <<control>>
class ForumViewModel <<control>>
class ThreadViewModel <<control>>
class ComposeViewModel <<control>>
class ModeratorViewModel <<control>>
}
package "Domain" {
interface AccountRepository <<boundary>>
interface ForumRepository <<boundary>>
class AccountRules <<control>>
class PostRules <<control>>
}
package "Data" {
class FirebaseAccountRepository <<control>>
class FirestoreForumRepository <<control>>
interface LanguageDetector <<boundary>>
interface TextTranslator <<boundary>>
class MlKitLanguageDetector <<control>>
class MlKitTextTranslator <<control>>
}
LoginScreen --> AccountViewModel
RegisterScreen --> AccountViewModel
ForgotPasswordScreen --> AccountViewModel
ProfileScreen --> AccountViewModel
ForumHomeScreen --> ForumViewModel
ThreadScreen --> ThreadViewModel
ComposeScreen --> ComposeViewModel
ModeratorScreen --> ModeratorViewModel
AccountViewModel --> AccountRepository
AccountViewModel ..> AccountRules
ForumViewModel --> ForumRepository
ForumViewModel --> AccountRepository
ThreadViewModel --> ForumRepository
ThreadViewModel --> LanguageDetector
ThreadViewModel --> TextTranslator
ComposeViewModel --> ForumRepository
ComposeViewModel ..> PostRules
ModeratorViewModel --> ForumRepository
AccountRepository <|.. FirebaseAccountRepository
ForumRepository <|.. FirestoreForumRepository
LanguageDetector <|.. MlKitLanguageDetector
TextTranslator <|.. MlKitTextTranslator
@enduml
```

```plantuml
@startuml
title Class diagram 5 - domain logic and sensors
hide empty fields
left to right direction
package "Hardware" {
class ShakeSensor <<boundary>> {
+shakes(): Flow<Unit>
}
class ShakeDetector <<control>> {
-spikeThresholdG = 2.5
-requiredSpikes = 2
-windowMs = 700
-cooldownMs = 1500
+onSensorSample(x, y, z, timeMs): Boolean
}
class TiltSensor <<boundary>> {
+isAvailable: Boolean
+tilt(): Flow<TiltState>
}
class TiltIntegrator <<control>> {
-maxTiltDegrees = 25
-decayFactor = 0.98
+update(gx, gy, dtSec): TiltState
}
class LightSensor <<boundary>>
class AutoDarkDecider <<control>> {
-darkBelowLux = 10
-lightAboveLux = 50
-holdMs = 3000
}
class VibrationMotor <<boundary>>
class VibrationPattern <<control>>
}
package "Repositories" {
class DayPlanRepository <<control>> {
+ensureToday(themeId, topicIds, mode): DayPlan
+chooseTopic(themeId, topicIds, topicId): DayPlan
+peek(date): DayChoice?
}
class BonusRepository <<control>> {
+reveal(themeId, todayTopicId): Result
+todaysBonusCards(): List<Discovery>
}
class ProgressRepository <<control>> {
+observeMonth(month): Flow<MonthProgress>
}
class UserActivityRepository <<control>> {
+observeSnapshot(): Flow<ActivitySnapshot>
+setSaved(id, saved, source, date)
+resetAll()
}
class AchievementRepository <<control>> {
+evaluateNow(): List<AchievementId>
+insertUnlock(id)
+markNotified(id)
}
class AchievementTracker <<control>> {
+start()
}
class TouchQueue <<control>> {
+offer(touch)
+offerAll(touches)
}
}
package "Pure domain (no Android)" {
class TopicSelector <<control>> {
+select(mode, date, themeId, topicIds, stored, avoid): String?
}
class FeedRecommender <<control>> {
+pickTopic(date, topics, topicCards, signals): TopicPick
+reviewCard(date, todaysTopicId, signals, cards): ReviewPick?
}
class FeedAssembler <<control>> {
+assemble(topicId, discoveries, bonus, revisitIds, seenBefore)
}
class FreshFirst <<control>> {
+order(cards, seenBefore)
}
class DwellTracker <<control>> {
+show(id, source, now)
+checkpoint(now)
+leave(now)
}
class DetailReadingTracker <<control>> {
+open(now)
+checkpoint(now)
+hidden(now)
}
class ViewEventRecorder <<control>> {
+merge(existing, touch): ViewEvent
}
class ShakeBonusSelector <<control>> {
+select(date, theme, topic, discoveries, events, maxPerDay = 3)
}
class ProgressCalculator <<control>> {
+dayProgress(choice, events, membership): DayProgress
+monthProgress(...): MonthProgress
}
class AchievementEvaluator <<control>> {
+evaluate(snapshot, content, defs, unlocked): Evaluation
}
class TreeBuilder <<control>> {
+build(theme, content, snapshot): ThemeTree
+buildAll(content, snapshot): List<ThemeTree>
}
}
ShakeSensor *-- ShakeDetector
TiltSensor *-- TiltIntegrator
LightSensor ..> AutoDarkDecider
VibrationMotor ..> VibrationPattern
DayPlanRepository ..> FeedRecommender
DayPlanRepository ..> TopicSelector
FeedAssembler ..> FreshFirst
BonusRepository ..> ShakeBonusSelector
ProgressRepository ..> ProgressCalculator
TouchQueue ..> ViewEventRecorder : via ViewEventDao.record
AchievementTracker --> UserActivityRepository : observes snapshot
AchievementTracker --> AchievementRepository : evaluateNow
AchievementRepository --> UserActivityRepository
AchievementRepository ..> AchievementEvaluator
note "FeedViewModel uses FeedAssembler and DwellTracker;\nDetailViewModel uses DetailReadingTracker;\nTreeViewModel uses TreeBuilder" as N
@enduml
```


### 2.2.2 Component diagram

```plantuml
@startuml
title Component diagram - Curio
node "Android phone" {
package "Curio app" {
[Navigation\n(type-safe routes)] as NAV
[UI screens\n(Jetpack Compose)] as UI
[ViewModels] as VM
[Domain rules\nFeedRecommender, TopicSelector, FeedAssembler,\nDwellTracker, ProgressCalculator, ShakeBonusSelector,\nAchievementEvaluator, TreeBuilder, PostRules] as DOM
[Local repositories\nDayPlan, Bonus, UserActivity, Progress,\nAchievement, Freshness, Signals, Share] as REPO
[Online repositories\nFirebaseAccountRepository,\nFirestoreForumRepository] as NET
[Settings stores] as SET
[ContentIndex] as CI
[Translation\n(ML Kit)] as MLK
[Hardware layer\nTiltSensor, ShakeSensor,\nLightSensor, VibrationMotor] as HW
[AppContainer\n(manual dependency injection)] as DI
database "Room curio.db\n6 tables" as DB
database "DataStore\nsettings" as DS
database "assets/content\nJSON, images, videos" as JSON
}
[Android sensors and vibration motor] as OS
}
cloud "Firebase (europe-west3)" {
[Authentication] as AUTH
database "Firestore\n+ security rules" as FS
[Cloud Functions\nmoderation, counters, clean-up] as CF
}
cloud "Anthropic" {
[Language model] as LLM
}
NAV --> UI
UI --> VM
UI --> HW
VM --> DOM
VM --> REPO
VM --> NET
VM --> SET
VM --> MLK
REPO --> DOM
REPO --> DB
REPO --> CI
SET --> DS
CI --> JSON
HW --> OS
NET --> AUTH
NET --> FS
FS --> CF : document written
CF --> FS : status, counters
CF --> LLM : post without personal data
DI ..> VM : provides
DI ..> REPO : provides
DI ..> HW : provides
@enduml
```


### 2.2.3 Composite structure: AppContainer, created once at start

```plantuml
@startuml
left to right direction
title Composite structure diagram - AppContainer
rectangle "AppContainer" {
rectangle "appScope : CoroutineScope [1]" as sc
rectangle "clock : Clock [1]" as clk
rectangle "settingsRepository : SettingsRepository [1]" as srepo
rectangle "settingsStore : PreferencesSettingsStore [1]" as ss
rectangle "currentTheme : CurrentThemeSource [1]" as cth
rectangle "dailyMode : DailyModeSource [1]" as dm
rectangle "treeVisits : PreferencesTreeVisitStore [1]" as tv
rectangle "database : CurioDatabase [1]" as db
rectangle "contentIndex : ContentIndex [1]" as ci
rectangle "dayPlans : DayPlanRepository [1]" as dp
rectangle "progress : ProgressRepository [1]" as pr
rectangle "bonus : BonusRepository [1]" as br
rectangle "freshness : FreshnessRepository [1]" as fr
rectangle "userActivity : UserActivityRepository [1]" as ua
rectangle "detailSaves : UserActivityDetailSaves [1]" as dsv
rectangle "achievements : AchievementRepository [1]" as ar
rectangle "achievementTracker : AchievementTracker [1]" as at
rectangle "progressResetter : ProgressResetter [1]" as rs
rectangle "touchQueue : TouchQueue [1]" as tq
rectangle "signalsRepository : SignalsRepository [1]" as sig
rectangle "shareRepository : RealShareRepository [1]" as shr
rectangle "accounts : FirebaseAccountRepository [1]" as acc
rectangle "forumRepository : FirestoreForumRepository [1]" as forum
rectangle "languageDetector : MlKitLanguageDetector [1]" as lang
rectangle "textTranslator : MlKitTextTranslator [1]" as tr
rectangle "Hardware" {
rectangle "shakeSensor : ShakeSensor [1]" as shake
rectangle "tiltSensor : TiltSensor [1]" as tilt
rectangle "lightSensor : LightSensor [1]" as light
rectangle "vibrationMotor : VibrationMotor [1]" as vib
}
}
rectangle "context : Application" as ctx <<external>>
rectangle "sensorManager : SensorManager" as sm <<external>>
rectangle "firebaseAuth : FirebaseAuth" as fa <<external>>
rectangle "firestore : FirebaseFirestore" as ff <<external>>
ss -- srepo : reads and writes
cth -- ss : theme flow
dm -- ss : mode flow
tv -- srepo : treeLastVisitedAt
dp -- db : dayChoiceDao
pr -- db : viewEventDao, dayChoiceDao
br -- db : viewEventDao
fr -- db : viewEventDao
ua -- db : DAOs
dsv -- ua : setSaved
ar -- db : achievementDao
ar -- ua : snapshot
at -- ua : observes
at -- ar : evaluateNow
at -- sc : runs in
rs -- ua : resetAll
tq -- db : viewEventDao.record
tq -- sc : runs in
br -- ci : discoveries
pr -- ci : membership
ua -- ci
dp -- clk
br -- clk
shake -- sm : accelerometer listener
tilt -- sm : gyroscope listener
light -- sm : light sensor listener
sig -- db : reads history
shr -- db : shareEventDao
acc -- fa
acc -- ff : users
forum -- fa
forum -- ff : threads, replies, reports
ar -- acc : forum stats
ctx -- vib
ctx -- light
ctx -- srepo : DataStore
ctx -- db : builds
ctx -- shake
ctx -- tilt
@enduml
```


## 2.3 Functional diagrams

### 2.3.1 Data flow, level 0

```plantuml
@startuml
title Data flow diagram - level 0 (context)
left to right direction
rectangle "Learner\n(touchscreen)" as L
rectangle "Accelerometer" as A
rectangle "Gyroscope" as G
rectangle "Light sensor" as LS
rectangle "Content curator" as C
rectangle "Moderator" as M
rectangle "Firebase" as FB
rectangle "Language model" as LLM
usecase "0\nCurio\n(app and server functions)" as P0
L --> P0 : theme, mode, topic,\nswipes, taps, saves, drags
P0 --> L : cards, detail, calendar,\nbadges, tree
A --> P0 : acceleration samples
G --> P0 : rotation speed samples
LS --> P0 : light level
C --> P0 : content JSON, images, videos\n(at build time)
L --> P0 : account data, forum posts
P0 --> L : forum discussions
P0 --> M : held posts
M --> P0 : decisions
P0 --> FB : account, posts, reports
FB --> P0 : sign-in, stored posts
P0 --> LLM : post and source text\n(no detected personal data)
LLM --> P0 : verdict
@enduml
```


### 2.3.2 Data flow, level 1

```plantuml
@startuml
left to right direction
title Data flow diagram - level 1 (learning)
rectangle "Learner" as L
rectangle "Accelerometer" as A
rectangle "Gyroscope" as G
usecase "1\nSelect today's topic" as P1
usecase "2\nBuild daily feed" as P2
usecase "3\nRecord activity" as P3
usecase "4\nDetect shake" as P4
usecase "5\nPick bonus card" as P5
usecase "6\nCompute progress" as P6
usecase "7\nEvaluate achievements" as P7
usecase "8\nBuild knowledge tree" as P8
usecase "9\nManage settings" as P9
usecase "10\nTrack tilt" as P10
usecase "11\nChoose the review card" as P11
database "D1 Content\n(ContentIndex, JSON)" as D1
database "D2 Settings\n(DataStore)" as D2
database "D3 View records\n(view_event)" as D3
database "D4 Day topics\n(day_choice)" as D4
database "D5 Saved\n(saved_discovery)" as D5
database "D6 Unlocks\n(achievement_unlock)" as D6
database "D7 Quiz answers\n(quiz_answer)" as D7
database "D8 Shares\n(share_event)" as D8
L --> P9 : theme, mode, shake / tilt / haptics,\ndark mode, reset
P9 --> D2 : settings
D2 --> P1 : theme, mode
L --> P1 : chosen topic (Choose mode)
D1 --> P1 : topics of the theme
D4 --> P1 : yesterday's topic (Surprise avoids it)
P1 --> D4 : today's topic
D4 --> P2 : topic of the day
D1 --> P2 : discoveries
D3 --> P2 : seen before (fresh-first)
D3 --> P1 : seen and read cards (Guided)
D5 --> P1 : saved cards and notes (Guided)
L --> P3 : quiz answer, note, share
P3 --> D7 : quiz answer
P3 --> D8 : share
D7 --> P11 : wrong answers
D3 --> P11 : details read
P11 --> P2 : one optional review card
P2 --> L : 6 cards
L --> P3 : 3 s on a card, detail reading time, save
P3 --> D3 : view record
P3 --> D5 : saved card and note
A --> P4 : acceleration samples
D2 --> P4 : shake on/off
P4 --> P5 : shake event
D1 --> P5 : discoveries of the theme
D3 --> P5 : viewing history, bonus cards today
P5 --> D3 : bonus row
P5 --> L : bonus card
D3 --> P6 : view records
D4 --> P6 : day topics
P6 --> L : calendar, days complete
D3 --> P7 : view records
D5 --> P7 : saved ids
D8 --> P7 : shares
D6 --> P7 : already unlocked
P7 --> D6 : new unlock
P7 --> L : badges, unlock banner
D1 --> P8 : topics and discoveries
D3 --> P8 : completed discoveries
P8 --> L : knowledge tree
G --> P10 : rotation speed samples
L --> P10 : sideways drag (no gyroscope)
D2 --> P10 : tilt on/off
D1 --> P10 : hidden detail (KNOWLEDGE body)
P10 --> L : tilted card, hidden detail
@enduml
```

```plantuml
@startuml
title Data flow diagram - level 1 (accounts and forum)
rectangle "Forum member" as L
rectangle "Moderator" as M
rectangle "Language model" as LLM
usecase "12\nManage account" as P1
usecase "13\nPublish and edit posts" as P2
usecase "14\nCheck posts\n(Cloud Function)" as P3
usecase "15\nShow discussions" as P4
usecase "16\nDecide on held posts" as P5
usecase "17\nCount approved posts\nand reports (Cloud Function)" as P6
database "D9 Accounts\n(Firebase Authentication)" as D1
database "D10 Profiles\n(users)" as D2
database "D11 Discussions and replies\n(threads, replies)" as D3
database "D12 Reports\n(reports)" as D4
L --> P1 : e-mail, password, name, themes
P1 --> D1 : e-mail, password
P1 --> D2 : name, themes
L --> P2 : title, text, source
P2 --> D3 : post, status = pending
D3 --> P3 : new or edited post
P3 --> LLM : text without personal data
LLM --> P3 : verdict
P3 --> D3 : status and reason
D3 --> P4 : approved posts, own posts
P4 --> L : discussions
L --> P2 : report
P2 --> D4 : report
D4 --> P6 : reports of a post
P6 --> D3 : hold after 3 reports
D3 --> P5 : held posts
P5 --> M : post and reason
M --> P5 : approve or reject
P5 --> D3 : status
D3 --> P6 : approved posts
P6 --> D2 : counters for the badges
@enduml
```


# 3. Main rules

**Complete day**

```kotlin
val done = events
    .filter { it.date == choice.date && it.completed }
    .filter { it.source != ViewSource.BONUS && it.source != ViewSource.REVIEW }
    .filter { it.discoveryId in topicItems }
    .map { it.discoveryId }.toSet().size
val isComplete = topicItems.isNotEmpty() && done >= topicItems.size
```

**Topic of the day in Guided mode.** Every topic gets a score and the highest wins. Ties are broken by a fixed calculation from the date, so the result is always the same.

| Signal | Points |
|---|---|
| Topic started but not finished | +3 |
| Interest: 2 per saved card, 2 per note, 1 per detail read | up to +6 |
| Never shown before | +2 |
| Shown in the last 3 days | −5 |

Every seventh day only topics never shown before compete, if any are left.

**Check of a forum post**

```text
if length, link or theme is wrong         -> rejected
if more than 10 posts in 24 hours         -> rejected
if e-mail, phone or CNP found             -> held for a moderator, language model not called
if more than 30 checks today              -> held for a moderator, language model not called
read the linked source, ask the language model
clear result                              -> approved or rejected
uncertain result or technical error       -> held for a moderator
every 3 reports from different people     -> held for a moderator
```

# 4. State of the art

## 4.1 Similar applications

**WikiTok (web, 2025).** A vertical feed of random Wikipedia articles, each with a picture, a summary and a link. It has no recommendations and no tracking. Unlike Curio, it never ends, needs internet, and has no quizzes, progress or sensors. Source: PC Gamer, 12 February 2025.

**Nibble.** Short interactive lessons, videos, audio and games, a feed built from the learner's interests, an AI tutor, and streaks. It needs a subscription and internet. Curio is free, works offline, and has no AI tutor. Source: Nibble, app features page.

**DailyArt.** One artwork a day with a short story, favourites and notes. It is free with ads, with a paid version. It is the closest to Curio's Art theme and daily limit, but covers one field, with one item a day. Source: App Store listing.

## 4.2 Comparison

| | Curio | WikiTok | Nibble | DailyArt |
|---|---|---|---|---|
| Daily limit | 6 cards | None | None | 1 artwork |
| Content | Curated cards with source and licence | Random Wikipedia | Editorial lessons, AI tutor | Curated artworks |
| Offline | Learning: yes | No | No | Not stated |
| Sensors | Accelerometer, gyroscope, light | None | None | None |
| Motivation | Calendar, badges, tree, day count | Likes | Streaks | Favourites, notifications |
| Community | Moderated forum per theme | None | None in the app | None |
| Cost | Free, no ads | Free | Subscription | Free with ads, paid version |

## 4.3 What Curio adds

- A daily set of six cards instead of endless scrolling.
- Cards with a visible source and licence.
- The phone as part of the lesson: tilt, shake and light.
- Motivation without punishment: Curio counts days in a row after a complete day, but a missed day removes nothing.
- A forum where posts stay hidden until they are checked.

# 5. Verification

- The acceptance criteria, their tests and their manual checks are in `docs/ACCEPTANCE_TRACEABILITY.md`.
- The results on phones and on the real server are in `docs/TEST_RECORD_1.0.md`.
- Test results of the final version: *fill in from the last CI run and the last run on a phone*.
