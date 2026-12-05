![QuestLog Ã— Envelope â€” quests delivered by mail](https://media.forgecdn.net/attachments/description/null/description_883335d8-a9df-4b5e-bf0b-a41ddd9135b7.png)

# QuestLog Ã— Envelope Addon

Turn **Questlog, FTB Quests and Ember’s Questing rewards** into **Envelope letters and packages**. Deliver invitations, send supplies, and let players accept a contract with a magical signature.

**Minecraft 1.21.1 Â· Fabric & NeoForge Â· Java 21**

[Download v0.1.2](https://github.com/exco9/QuestLog-X-Envelope-Addon/releases/tag/v0.1.2) Â· [Configuration guide](GUIDE.md)

## What can you do?

![Quest letters, package rewards, magic circles and player signatures](https://raw.githubusercontent.com/exco9/mods-media/fef14caf7081d16f3a7fa3cc2c6b448ad71276e0/features.png)

- **Build mail quests:** track received quest mail or sent deliveries, with recipient, text and item filters.
- **Design letters in Questlog:** format text, place circles and signatures anywhere on the paper, then save the quest in one click.
- **Add animated text:** optional **Ember's Text API 3.x** support, with an editor preview.

Mail transport, mailboxes, pigeons and wax seals come from **Envelope**; quest progression comes from your quest mod.

![Showcase gif](https://raw.githubusercontent.com/exco9/qlxe-media/main/playtest.gif)

## Letter reward example

For example, this **Questlog letter reward** adds a framed signature and announces the signer:

```json
{
  "type": "questlog_envelope:letter",
  "title": "Guild contract",
  "text": "Sign below to accept the assignment.",
  "signature": "@s",
  "signature_frame": true,
  "signature_magic_color": "#AA55FF",
  "signature_command": "/say Signed by @s"
}
```

With Ember installed, try `<wave>Welcome to the guild!</wave>` in the letter body.

## Installation

Install **one** addon jar matching your loader, alongside **Envelope 0.8.2** and your quest mod for Minecraft 1.21.1. The target versions are **Questlog 3.5.5**, **FTB Quests 2101.1.39** and **Ember’s Questing 1.11.0**. Add Ember's Text API 3.x if you want its text effects.

[Full setup & JSON examples](GUIDE.md) Â· [Changelog](CHANGELOG.md) Â· [Testing](TESTING.md)

Licensed under [GPL-3.0](LICENSE).
