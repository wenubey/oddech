# Play Console answers for Oddech

Answers for the forms that are not part of the listing files in `androidApp/src/main/play`.
Keep them in sync with the code: a new permission, SDK or network call means revisiting this file.

## App content
| Form | Answer | Why |
|---|---|---|
| Privacy policy | https://wenubey.github.io/oddech/privacy-policy.html | `docs/privacy-policy.md` via GitHub Pages |
| Ads | No ads | |
| App access | All functionality available without special access | No login |
| Content rating (IARC) | Utility/Reference; no violence, sex, language, drugs, gambling, user interaction or sharing of location with others | Rating expected: PEGI 3 / Everyone |
| Target audience | 18+ (or 13+); not designed for children | Avoids Families policy; app is fine for all ages but not aimed at kids |
| News app | No | |
| Government app | No | Independent app that reuses public GIOŚ data; the listing says it is not affiliated |
| Health app | No | Environmental information, not health/medical |
| Financial features | None | |
| Advertising ID | Not used | No `AD_ID` permission |

## Data safety
- **Does your app collect or share any of the required user data types?** No.
  - Approximate location is processed only on the device (never transmitted), which Play does not count as collection.
  - Requests to `api.gios.gov.pl` carry only station/sensor ids. The IP address seen by GIOŚ's server is inherent to any network request and is not collected by the app.
- **Is all user data encrypted in transit?** Yes (HTTPS only).
- **Can users request data deletion?** No user data is collected; uninstalling removes local data.

## Store settings
- Category: **Weather**
- Tags: Weather, Air quality, Environment (pick the closest offered)
- Default language: Polish (pl-PL); also English (en-US)
- Countries: Poland at minimum (data only covers Poland); worldwide is fine
- Contact email: in `androidApp/src/main/play/contact-email.txt`
