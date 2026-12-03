# Ticket 11: Emulator screenshot check

Ten captures from a Pixel 6 emulator running Android 15 show three small-text contrast issues. The affected colors match the design tokens. WCAG 2.2 gives a minimum contrast ratio of 4.5:1 for normal text. [Design preview](design-preview.html) · [Design tokens](../DESIGN.md) · [WCAG contrast minimum](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html)

## Differences, most important first

1. The **selected Timer mode** uses small white text in both themes. Focus on red measures **3.73:1** and Short break on green measures **3.43:1**. [Light idle](screenshots/timer-idle-light.png) · [Dark idle](screenshots/timer-idle-dark.png) · [Light break](screenshots/timer-break-light.png) · [Dark break](screenshots/timer-break-dark.png)

2. **Stats card and chart labels** sit just below the threshold in light mode at **4.39:1**. The dark palette gives the same labels **6.30:1**. [Light empty](screenshots/stats-empty-light.png) · [Dark empty](screenshots/stats-empty-dark.png)

3. The debug-only **Load demo data** button measures **3.67:1** on the light screen and **4.56:1** on the dark screen. [Light demo](screenshots/stats-demo-light.png) · [Dark demo](screenshots/stats-demo-dark.png)

Timer controls and Stats content clear the bottom navigation in every capture. The weekly chart has seven positions with today highlighted when populated. The 12-column, seven-row heatmap leaves future dates blank and places the legend below the grid. The charts match the documented proportions on this device.

## Captures

| State | Light | Dark |
|---|---|---|
| Timer, idle focus | [timer-idle-light.png](screenshots/timer-idle-light.png) | [timer-idle-dark.png](screenshots/timer-idle-dark.png) |
| Timer, running | [timer-running-light.png](screenshots/timer-running-light.png) | [timer-running-dark.png](screenshots/timer-running-dark.png) |
| Timer, short break | [timer-break-light.png](screenshots/timer-break-light.png) | [timer-break-dark.png](screenshots/timer-break-dark.png) |
| Stats, empty | [stats-empty-light.png](screenshots/stats-empty-light.png) | [stats-empty-dark.png](screenshots/stats-empty-dark.png) |
| Stats, demo data | [stats-demo-light.png](screenshots/stats-demo-light.png) | [stats-demo-dark.png](screenshots/stats-demo-dark.png) |
