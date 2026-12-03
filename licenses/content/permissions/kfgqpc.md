# KFGQPC permission for the QPC Hafs text and font

Received on 3 December 2026, in reply to the Arabic letter sent on 29 November
2026 to `info@qurancomplex.gov.sa`. The request is
`licenses/content/requests/طلب تأكيد استخدام نص مصحف مجمع الملك فهد وخطه في تطبيق قرآن مجاني.eml`.

## The reply, verbatim

> الأستاذ / منتصم الحق                             سلمه الله
>
> السلام عليكم ورحمة الله وبركاته               وبعد
>
> فأسأل الله لكم دوام التوفيق والسداد.
>
> بدايةً نشكر لكم حرصكم على نشر كتاب الله، ونسأل الله أن يجزل لكم الأجر والمثوبة، نفيدكم بعد الاطلاع على بريدكم الإلكتروني أدناه؛ أنه بإمكانكم الاستفادة من إصدارات المجمع الإلكترونية المنشورة على الموقع الرسمي لمجمع الملك فهد لطباعة المصحف الشريف، مع التقيد بسياسة الاستخدام، وعدم التعديل على النسخة المستخدمة، وحفظ حقوق الملكية الفكرية للمجمع، ونسبة الخط المستخدم لمجمع الملك فهد لطباعة المصحف الشريف، كما نود التنويه أن المجمع لا يسمح باستخدام اصداراته الإلكترونية لأي أغراض تجارية أو لتحقيق أي دخل مادي بأي شكل من الأشكال، حيث أن ذلك يتنافى مع رسالة المجمّع السامية المتمثلة بالعناية بكتاب الله تعالى ونشره للمسلمين في كافة أصقاع الأرض بشكل مجاني.
>
> آمل الاطلاع والإحاطة.
>
> وتقبلوا وافر تحياتنا وتقديرنا
>
> توقيع المجمع
>
> الاتصالات الإدارية
>
> 0148615600/1125

## Translation

> To Mr. Muntasim Al-Haq, may Allah preserve him.
>
> Peace be upon you and the mercy of Allah and His blessings. And after:
>
> I ask Allah to grant you continued success and correctness.
>
> First, we thank you for your concern for publishing the Book of Allah, and we
> ask Allah to multiply your reward and recompense. We inform you, after
> reviewing your email below, that you may benefit from the Complex's electronic
> publications published on the official website of the King Fahd Complex for
> the Printing of the Holy Quran, while adhering to the usage policy, not
> modifying the version used, preserving the Complex's intellectual property
> rights, and attributing the font used to the King Fahd Complex for the
> Printing of the Holy Quran. We would also like to note that the Complex does
> not permit the use of its electronic publications for any commercial purposes
> or to achieve any financial income in any form, as that contradicts the
> Complex's high mission of caring for the Book of Allah and disseminating it to
> Muslims in all parts of the world for free.
>
> We hope for your review and awareness.
>
> With our greetings and appreciation,
>
> Signature of the Complex
>
> Administrative Communications
>
> 0148615600/1125

## The conditions and how this app meets them

1. **Use the Complex's electronic publications published on the official
   website.** The app uses the QPC Hafs text and the KFGQPC Hafs Uthmanic
   Script font. The font is the official 2.2 file byte for byte. The text is
   character-identical to the QPC Hafs reference (QUL resource 87) in all 6,236
   ayahs. The official developer text platform is not yet published, so the QUL
   export is the route while it is not.
2. **Follow the usage policy.** The app is free, with no ads, no in-app
   purchases, no accounts, no donations, and no other income.
3. **Do not modify the version used.** The font is byte-identical to the
   official `UthmanicHafs_V22.ttf`; its glyphs, tables, name table, and EULA are
   untouched. The text is character-identical to QUL resource 87 in every ayah.
   The four word merges the build applies add a space to match the print's word
   boundaries; they do not change a letter, a mark, or a tajweed code.
4. **Preserve the Complex's intellectual property rights.** The font's name
   table keeps the Complex's copyright and electronic end-user license. The
   Complex is credited in the About page, the content manifest, the store
   listing, and the README. This permission is filed here.
5. **Attribute the font to the Complex.** The About page's Fonts group names
   the King Fahd Glorious Quran Printing Complex, version 2.2, used unmodified,
   not for sale. The content terms name the Complex as well.
6. **Do not use the publications for any commercial purpose or financial
   income.** The app is free. It has no ads, in-app purchases, accounts,
   donations, or paid tiers. The source code is MIT, and the MIT grant does not
   cover the content. A fork that sells the app must remove the QPC Hafs text
   and the Hafs font or obtain separate permission.

## The attribution line

The exact line the app and its public record use:

> Quran text and the Hafs font: King Fahd Glorious Quran Printing Complex
> (KFGQPC), used unmodified with permission, not for sale or commercial use.

## Evidence

- **The font.** The shipped file is `UthmanicHafs_V22.ttf`, SHA-256
  `aa68bffce289b4c0ebac68e90502eb69e42356abcd1603cb2b8e99c2c723f145`. It is
  byte-identical to the file inside the official `hafs-2.2.zip` from
  `https://qurancomplex.gov.sa/files/fonts/hafs-2.2.zip`, whose SHA-256 is
  `b5cf0666441aabd5ff2be4993934e6f2a57d00b6b89afcdf708cd70288671b23`. The QUL
  zip the build downloads has SHA-256
  `f1e3d78acbf8a6db4a1ec1cf3ef10031a7e3914106c472ee23c49708caf04670` and
  contains the same TTF.
- **The text.** `content/audit-report.md` records 6,236 character-identical
  ayahs against QUL resource 87, marks and tajweed codes included.
- **The app.** `README.md` and `play-store/listing.md` state the free,
  non-commercial terms.

## Notification sent

The notification of the attribution line was sent on 3 December 2026 from the
project mailbox to info@qurancomplex.gov.sa. It informs the Complex of the line
the app uses, the app's free and always free status, the no ads, no in-app
purchases, no accounts, and no donations terms, and the unmodified text and
font. It asks for nothing; the permission is already granted.

The sent text, in Arabic:

> **Subject:** إبلاغ بسطر الإسناد واستخدام نص QPC حفص وخط 2.2 في تطبيق قرآن مجاني
>
> السلام عليكم ورحمة الله وبركاته
>
> فضيلة الأستاذ الكريم،
>
> بالإشارة إلى ردكم الكريم بتاريخ 3 ديسمبر 2026، أشكركم على سماحكم باستخدام إصدارات المجمع. أكتب إليكم لأبلغكم بسطر الإسناد الذي أستخدمه في تطبيق «القرآن: الكتاب الكريم»، وهو:
>
> Quran text and the Hafs font: King Fahd Glorious Quran Printing Complex (KFGQPC), used unmodified with permission, not for sale or commercial use.
>
> ويظهر السطر في صفحة «حول التطبيق» بالإنجليزية والبنغالية، وفي بيان المحتوى في المستودع.
>
> التطبيق مجاني، وسيبقى مجانياً دائماً. لا يحتوي على إعلانات أو مشتريات داخل التطبيق أو حسابات أو تبرعات، ولا يحقق أي دخل مادي. النص والخط يُستخدمان دون تعديل: الخط هو ملف 2.2 الرسمي نفسه، والنص مطابق حرفياً لنسخة QPC حفص في جميع الآيات، وهي النسخة الموزعة عبر المكتبة القرآنية الشاملة (QUL).
>
> وتفضلوا بقبول فائق الاحترام والتقدير،
>
> منتصم الحق
> مطوّر تطبيق Quran: The Noble Book
> muntasim.haque@gmail.com
> https://github.com/muntasimulhaque/quran

The English translation:

> **Subject:** Notification of the attribution line and the use of the QPC Hafs text and the 2.2 font in a free Quran app
>
> Peace be upon you and the mercy of Allah and His blessings.
>
> Dear esteemed Professor,
>
> With reference to your kind reply of 3 December 2026, I thank you for
> permitting the use of the Complex's publications. I write to inform you of
> the attribution line I use in the app "Quran: The Noble Book", which is:
>
> Quran text and the Hafs font: King Fahd Glorious Quran Printing Complex
> (KFGQPC), used unmodified with permission, not for sale or commercial use.
>
> The line appears on the "About the app" page in English and Bangla, and in
> the content manifest in the repository.
>
> The app is free, and it will always remain free. It contains no ads, in-app
> purchases, accounts, or donations, and it earns no financial income. The text
> and font are used without modification: the font is the official 2.2 file
> itself, and the text is character-identical to the QPC Hafs copy in all
> verses. That is the copy distributed through the Quranic Universal Library
> (QUL).
>
> With my highest respect and appreciation,
>
> Muntasim Ul Haque
> Developer, Quran: The Noble Book
> muntasim.haque@gmail.com
> https://github.com/muntasimulhaque/quran
