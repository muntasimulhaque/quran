# Font licenses

Six of the faces the app bundles travel under the SIL Open Font License 1.1:

- **Amiri Quran**: Khaled Hosny and the Amiri project.
- **Kitab**: Khaled Hosny and the Nuqayah project.
- **Literata**: TypeTogether.
- **Noto Sans Bengali** and **Noto Serif Bengali**: Google.
- **Inter**: Rasmus Andersson.

**KFGQPC Hafs Uthmanic Script** is not OFL. It is the King Fahd Glorious
Quran Printing Complex's own typeface. The app ships it unmodified under the
Complex's permission of 3 December 2026: free of cost to use, copy, and
distribute, never sold, modified, or reverse engineered, and never used for a
commercial purpose or financial income. The shipped file is the official 2.2
typeface, byte for byte (SHA-256
`aa68bffce289b4c0ebac68e90502eb69e42356abcd1603cb2b8e99c2c723f145`). The
permission and the Complex's reply are in
[content/permissions/kfgqpc.md](content/permissions/kfgqpc.md); the notice this
folder keeps is [KFGQPC.md](KFGQPC.md).

The full OFL text is in [OFL-1.1.txt](OFL-1.1.txt). The app ships that one
file in its assets beside the fonts, because the license travels with the
software it covers, and no screen opens it: the app's About page names each
face and its designer, and a license reader is not part of reading the Quran.
The correspondence and the rights register stay in this folder and never enter
the package. The font files keep their own copyright and license metadata, and
the content manifest records the content datasets' licenses separately.
