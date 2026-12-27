// The plugin's user manual. Only its content is in this repo: formatting.typ, the logo and the fonts are OpenDefence's
// template in python-tpp-preflight, which its tpp-manual action adds when the release builds the PDF into each
// TPP zip (README.md, Release, at the repo's root; docs/user_manual/README.md says how to write it).
#import "formatting.typ": *

// Screenshots (images/) sit beside the text they belong to, as in the ATAK plugin manuals: text on the left, cropped
// captures on the right in a column of the given width share, stacked, or side by side with `row: true`.
#let with-shots(body, width: 40%, row: false, ..paths) = {
  let shots = paths.pos().map(path => image(path, width: 100%))
  grid(
    columns: (1fr, width),
    column-gutter: 1.5em,
    body,
    if row { grid(columns: shots.len(), column-gutter: 0.8em, ..shots) } else { stack(spacing: 0.8em, ..shots) },
  )
}

// tpp-manual writes the plugin version and the ATAK line from each zip into the two versions below.
#show: userguide.with(
  plugin-name: "OpenDefence Plugin Template",
  plugin-version: "0.0.0",
  platform: "ATAK",
  platform-version: "0.0.0",
)

#tak-slide[
  = Overview

  The first sentence is "OpenDefence \<Plugin\> (OD \<Plugin\>) …" and says in one line what the plugin does. Then
  a short list of what it offers, and how to open it: the plugin's icon in ATAK's toolbar. One slide.

  Before you start:
  - what the plugin needs before it works, one item each: a server, a data package, a key, another plugin.
]

#tak-slide[
  = Getting Started

  What the user does once, before the first use, as numbered steps: sign in, set up, pick a role, allow the first
  permissions. A plugin with nothing to set up leaves this slide out.
]

#tak-slide[
  = Use

  The plugin adds an icon to ATAK's toolbar. Tap it to open the plugin's pane. The gear in the pane's title row opens
  the plugin's settings page in ATAK's Settings. A plugin replaces this slide with its own tasks, one slide each, each
  with the screenshots that show it:

  // #with-shots([Text beside the capture.], width: 30%, "images/s01-pane.png")
]

#tak-slide[
  = Settings

  Tap the gear in the pane, or in ATAK open _Settings → Tool Preferences → Specific Tool Preferences → OpenDefence
  Plugin Template Preferences_.

  - *Pane width*: how wide the pane opens, *Half the screen* (the default) or *Full screen*. A change shows the next
    time you open the pane.
  - *User manual*: opens this guide.

  A plugin lists each of its own settings here, what it changes and its default.
]

#tak-slide[
  = Messages

  #table(
    columns: (auto, 1fr),
    stroke: none,
    table.header([*Message*], [*What to do*]),
    [The message as it appears on screen], [What to do about it.],
    [A problem with no message, in a few words], [What to do about it.],
  )
]
