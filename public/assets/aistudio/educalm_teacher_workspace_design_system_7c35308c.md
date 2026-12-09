---
name: "Classify — Teacher Workspace"
description: "Soft pastel lavender and sage-mint academic workspace for teachers, pairing calm geometric typography with pill-shaped controls, adaptive light/dark/system theming, and iOS-inspired spring motion."
---

## Overview

Classify Teacher Workspace is a calm, approachable, and structured desktop environment for teachers and homeroom educators (Guru Pengajar & Wali Kelas). Adapted directly from the EduCalm mobile reference, it preserves a serene, clutter-free aesthetic across Light, Dark, and System (Ikuti HP) modes: soft canvases, generous rounded containers (`24px`–`28px`), pastel lavender and sage-mint subject cards with subtle line-art book motifs, crisp circular icon badges, and fluid iOS-like spring motion.

## Colors

The palette pairs a deep charcoal primary (`#1C1E21`) for high-contrast actions and active calendar dates with two signature pastel card surfaces: **Soft Lavender** (`#D6C6F2`) and **Sage Mint** (`#CEE3DF`). All foreground text uses deep ink (`#191C1E`) or muted slate (`#45474A`) to maintain clear readability over both white and pastel surfaces.

- **Primary:** Deep charcoal for primary buttons, active calendar selection, and key headings.
- **Lavender & Mint Surfaces:** Signature pastel card fills used to distinguish classes, subjects, and schedule panels without visual noise.
- **Surface Hierarchy:** Cool off-white app background (`#F6F7F9`) with pure white (`#FFFFFF`) elevated pills, icon circles, and badge chips.

```yaml
colors:
  lavender-card: "#D6C6F2"
  on-lavender-card: "#191C1E"
  lavender-accent: "#B6A1DD"
  lavender-tint: "#EDE6FA"
  mint-card: "#CEE3DF"
  on-mint-card: "#191C1E"
  mint-accent: "#97B0AC"
  mint-tint: "#E6F2F0"
  success: "#2E6F5E"
  warning: "#9A6700"
  light:
    primary: "#1C1E21"
    on-primary: "#FFFFFF"
    primary-container: "#2F3034"
    on-primary-container: "#F0F1F3"
    secondary: "#67558B"
    on-secondary: "#FFFFFF"
    secondary-container: "#D6C6F2"
    on-secondary-container: "#221044"
    tertiary: "#344B48"
    on-tertiary: "#FFFFFF"
    tertiary-container: "#CEE3DF"
    on-tertiary-container: "#071F1C"
    error: "#BA1A1A"
    on-error: "#FFFFFF"
    error-container: "#FFDAD6"
    on-error-container: "#93000A"
    background: "#F6F7F9"
    on-background: "#191C1E"
    surface: "#F6F7F9"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#F2F4F6"
    surface-container: "#EDEEF0"
    surface-container-high: "#E7E8EA"
    surface-container-highest: "#E1E2E4"
    on-surface: "#191C1E"
    on-surface-variant: "#45474A"
    outline: "#76777B"
    outline-variant: "#D9DCE0"
  dark:
    primary: "#C6C6CA"
    on-primary: "#2F3034"
    primary-container: "#1C1E21"
    on-primary-container: "#F0F1F3"
    secondary: "#D2BCFA"
    on-secondary: "#38275A"
    secondary-container: "#4F3D72"
    on-secondary-container: "#EADDFF"
    tertiary: "#B2CCC7"
    on-tertiary: "#1D3531"
    tertiary-container: "#344B48"
    on-tertiary-container: "#CEE8E3"
    error: "#FFB4AB"
    on-error: "#690005"
    error-container: "#93000A"
    on-error-container: "#FFDAD6"
    background: "#111415"
    on-background: "#E1E2E4"
    surface: "#111415"
    surface-container-lowest: "#0C0F10"
    surface-container-low: "#191C1E"
    surface-container: "#1D2022"
    surface-container-high: "#282A2C"
    surface-container-highest: "#323537"
    on-surface: "#E1E2E4"
    on-surface-variant: "#C6C6CA"
    outline: "#8F9194"
    outline-variant: "#45474A"
```

## Typography

**Wix Madefor Display** provides the friendly, geometric warmth for headings and greeting titles, paired with **Instrument Sans** for crisp, legible academic data, schedules, and student lists, and **Source Code Pro** for grades, attendance percentages, and numeric codes.

```yaml
typography:
  display-lg:
    fontFamily: "Wix Madefor Display"
    fontSize: 36px
    fontWeight: 700
    lineHeight: 42px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Wix Madefor Display"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Wix Madefor Display"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.3px
  headline-md:
    fontFamily: "Wix Madefor Display"
    fontSize: 22px
    fontWeight: 600
    lineHeight: 28px
    letterSpacing: -0.2px
  title-lg:
    fontFamily: "Wix Madefor Display"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Instrument Sans"
    fontSize: 15px
    fontWeight: 400
    lineHeight: 22px
    letterSpacing: 0px
  body-md:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 18px
    letterSpacing: 0px
  label-md:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.1px
  label-sm:
    fontFamily: "Instrument Sans"
    fontSize: 11px
    fontWeight: 500
    lineHeight: 14px
    letterSpacing: 0.2px
  mono-md:
    fontFamily: "Source Code Pro"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
    letterSpacing: 0px
```

## Layout & Spacing

The desktop layout uses a structured 12-column grid within a `1280px`–`1440px` workspace frame: a slim, calm left navigation rail (`240px` on desktop, collapsible on smaller viewports) paired with a spacious two-zone main content grid (8 columns for primary teaching cards, tasks, and attendance summaries; 4 columns for the signature Mint Schedule Plan calendar and daily agenda). Spacing follows a strict `4px` / `8px` rhythm.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 24px
  gutter-xl: 32px
  section: 32px
  page-margin: 28px
```

## Elevation & Depth

Depth is achieved primarily through **tonal surface contrast** rather than heavy drop shadows: pure white (`#FFFFFF`) circular icon containers, rating pills, and avatar borders sit cleanly atop pastel `#D6C6F2` and `#CEE3DF` cards, which in turn rest on the cool `#F6F7F9` canvas. Subtle ambient shadows (`0 8px 24px rgba(25, 28, 30, 0.04)`) are reserved for floating overlays and active white cards.

## Shapes

Generous, friendly curvature defines the EduCalm language. Feature cards use `24px` (`xl`) corners, calendar containers use `24px`, and all buttons, badges, search bars, and icon containers use full pill/circle radii (`9999px`).

```yaml
rounded:
  sm: 8px
  DEFAULT: 12px
  md: 16px
  lg: 20px
  xl: 24px
  2xl: 28px
  full: 9999px
```

## Motion & Micro-interaction

Interactions feel fluid and tactile like iPhone/iOS spring physics: cards and sheets enter with a crisp decelerating curve (`cubic-bezier(0.22, 1, 0.36, 1)`), while buttons and interactive pills respond with subtle tap-down compression (`scale(0.97)`) and smooth color transitions.

```yaml
motion:
  state-change:
    duration: 200ms
    delay: 0ms
    timingFunction: cubic-bezier(0.22, 1, 0.36, 1)
  surface-enter:
    duration: 320ms
    delay: 0ms
    timingFunction: cubic-bezier(0.22, 1, 0.36, 1)
```

## Voice & Content Strategy

- **Tone of voice:** Calm, clear, and supportive—written in Bahasa Indonesia for Indonesian teachers (`Guru Pengajar & Wali Kelas`), using concise academic terminology (`Jadwal Mengajar`, `Tugas Perlu Diperiksa`, `Rekap Kehadiran`, `Penilaian UH/UTS/UAS`).
- **Capitalisation:** Title Case for section headers and class titles; Sentence case for descriptions and reminders.
- **Numbers & dates:** `tabular-nums` for all schedules (`08:00 - 09:30`), grades (`88.5`), and attendance counts (`31/32 Hadir`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Avatar** → `@components/avatar.html` — `avatar-image`, `avatar-editable`
- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
