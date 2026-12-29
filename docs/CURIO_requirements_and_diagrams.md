# Curio: Requirements and Architecture Diagrams

This document outlines the complete project specifications, feature set, user paths, wireframes, tech stack, and structural/behavioral/functional diagrams for **Curio**, an offline-first educational Android application.

---

# 1. Project Specifications

## 1.1 Project Description
Curio is an offline-first Android application that delivers a daily curated educational feed in a modern vertical pager format (one discovery card at a time). Users select a theme (e.g., Space, Art) and a daily delivery mode (Guided, Surprise, or Choose). Each day, the app presents a structured sequence of discoveries for that day's topic. A discovery card is marked complete after 3 seconds on screen, when opened in Detail, or when bookmarked. A day is completed when all 6 discoveries of its topic are completed in the feed.

Curio rewards consistent learning through a month progress calendar, unlockable badges (Achievements), and an interactive Knowledge Tree that grows through six stages (Seed, Sprout, Sapling, Tree, Mature, Bloom) based on accumulated discoveries. Shaking the device provides bonus discovery cards (capped at 3 per day). All content is bundled locally, ensuring full offline capability from first launch.

**Success Criteria:**
- First-launch onboarding completes and renders the initial feed card in under 1 minute.
- Full functionality operates seamlessly in airplane mode without internet permissions.
- Card completion, day completion, and achievement evaluation are 100% deterministic and unit-tested.
- Vertical feed scrolling maintains a stable frame rate without jank on mid-range devices.

**Timeline & Budget:** Milestone 1 (M1) completed; Milestone 2 (M2) completed for final submission January 2027. Student project with zero monetary budget and two engineering developers.

## 1.2 Features (Screens and Capabilities)
1. **Onboarding**: Theme selector and daily mode picker (Guided, Surprise, Choose).
2. **Feed (Home)**: Vertical discovery pager, detail view, bookmarking with personal notes, shake bonus cards, end card with tree growth teaser, and achievement unlock banners.
3. **Card Detail**: Full article text, "Pe scurt" knowledge summary, personal note editor (`NoteSection`), publisher source, and licence attribution.
4. **Calendar (Progress)**: Month grid tracking completed days, with tap-to-open read-only past-day feeds (`FeedDay`).
5. **Achievements**: Grid of unlocked and locked badges with detailed progress and unlock timestamps (including 3 forum badges).
6. **Knowledge Tree**: Theme tree progress, topic branch states (Locked, Seeded, Growing, Complete), and landmark discovery exploration.
7. **Settings**: Theme and daily mode switching, sources and licences review, automatic light sensor theme adaptation, and progress reset.
8. **Library**: Saved cards (newest first, displaying personal notes under titles) and view history grouped by day.
9. **Community Forum**: User registration, email verification, profile privacy, secure Firestore rules, automated server-side moderation (Cloud Functions + Anthropic AI with on-topic and personal data checks), reporting, moderation queue, thread/reply creation, editing, and deletion, and user account deletion with server cleanup (`onUserDeleted`).
10. **Bilingual Content & Translation**: Romanian and English content localization and forum translator support.
11. **Sharing & Social**: Card sharing with Messenger badge integration and social achievements (`stats.threadsApproved`, `stats.repliesApproved`).

```mermaid
mindmap
  root((Curio))
    Onboarding
      Choose theme
      Choose daily mode
    Daily feed
      Topic of the day
      Swipe cards
      Card detail
      Save card & note
      Shake bonus card
      End card with tree teaser
    Library
      Saved notes & history
    Calendar
      Month progress
      Past day read-only
    Achievements
      Badge list & tree
    Knowledge tree
      Branch states
    Community Forum
      Threads & replies
      Server moderation
      Profile privacy & deletion
    Settings
      Theme, mode & light sensor
      Sources & reset
```

## 1.3 User Path and User Stories
Primary user role (**Learner / User**), moderator role (**Moderator**), and system actors (Android OS sensors, Firebase, LLM).

**User Stories:**
- **US1-US13**: Initial learning loop, progress, tree, notes, shaking, and settings.
- **US14**: As a learner, I can register, verify my email, and participate in the community forum by posting threads and replies.
- **US15**: As a learner, I can manage my profile, change my password, and delete my account securely with automatic server data cleanup.
- **US16**: As a learner, I can let the app automatically switch between light and dark themes using the ambient light sensor.

---

# 2. Project Requirements: Diagrams

## 2.1 Behavioral Diagrams

### 2.1.1 Use-Case Diagram (PlantUML)
```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle
actor "User / Learner" as U
actor "Moderator" as M
actor "Android OS\n(sensors, clock)" as OS <<system>>
actor "Firebase Backend" as FB <<system>>
actor "LLM Service\n(Anthropic Claude)" as AI <<system>>

rectangle "Curio" {
  usecase "Complete onboarding" as UC1
  usecase "Browse daily feed" as UC2
  usecase "Save card & write note" as UC3
  usecase "View progress & tree" as UC4
  usecase "Register & sign in" as UC5
  usecase "Verify email" as UC6
  usecase "Participate in forum" as UC7
  usecase "Moderate forum posts" as UC8
  usecase "Delete account" as UC9
  usecase "Ambient light theme switch" as UC10
}

U --> UC1
U --> UC2
U --> UC3
U --> UC4
U --> UC5
U --> UC6
U --> UC7
U --> UC9
U --> UC10
M --> UC8
FB --> UC7
AI --> UC7
@enduml
```

### 2.1.3 Sequence Diagram: Post a Thread
```plantuml
@startuml
actor User
participant App
database "Firestore"
participant "Cloud Functions\n(moderateThread)" as CF
participant "LLM Service" as AI

User -> App : Create thread / reply
App -> Firestore : Write post (status: pending, authorUid: me)
Firestore -> CF : Trigger moderateThread (written)
CF -> CF : Basic checks & rate limit check
CF -> CF : Personal data check (email, phone, CNP)
alt Personal data found
  CF -> Firestore : update status = needs_review (stops before LLM)
else Clean text
  CF -> AI : Classify with theme & topics
  AI --> CF : Verdict JSON (offensive, spam, on_topic, etc.)
  CF -> CF : decide() pure logic
  CF -> Firestore : update status = approved/rejected/needs_review + moderation.code
end
App -> Firestore : Real-time listener updates UI (My posts / Feed)
@enduml
```

### 2.2.2 Component Diagram (PlantUML)
```plantuml
@startuml
skinparam componentStyle uml2
package "UI Layer (Compose, M3)" {
  [App UI Screens] as UI
  [Forum & Account Screens] as FORUM
}
package "Data & Domain Layer" {
  [Repositories] as REPO
  [Room DB & DataStore] as LOCAL
}
package "Backend & Cloud" {
  [Firebase Auth] as AUTH
  [Cloud Firestore] as FS
  [Cloud Functions] as FNS
  [Secret Manager] as SEC
}
UI --> REPO
FORUM --> REPO
REPO --> LOCAL
REPO --> AUTH
REPO --> FS
FNS --> FS
FNS --> SEC
@enduml
```

---

# 3. Handover Checklist
- [x] Project specifications and user journey defined.
- [x] Architectural diagrams updated (forum, AI moderation, privacy, light sensor).
- [x] All 651 unit tests and 155 ingest tests passing successfully.
