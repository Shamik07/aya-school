# 01 — Auth, Onboarding, Profile & App Shell States (`01-auth-and-onboarding`)

Launch, splash, Google Sign-In, onboarding carousel (`Xintro`), phone OTP verification, server/version/block guard screens, settings, user profile, image cropping, and in-app web viewer. Covers **16 Activities** and **4 Fragments**.

---

## Onboarding & Session State Flow

```
SplashActivity (launcher)
 ├──[Demo intent]──▶ DemoSessionBootstrap ──▶ AccountSelection / MainKids / MainActivity / Target
 └──[Normal]──────▶ AayaaSplashActivity ──▶ LoginActivity (Google Sign-In -> POST registration/stage1)
                                              ├── first_run=true ──▶ XintroActivity (7 intro slides)
                                              ├── user_blocked=true ──▶ UserBlockedActivity
                                              ├── app_update required ──▶ UpdateCheckActivity
                                              ├── otp_passed=false ──▶ OtpUserApprovalActivity ──▶ OtpActivity
                                              ├── network/500 failure ──▶ CouldNotReachServerErrorActivity / SystemDownActivity
                                              └── success ──▶ AccountSelectionActivity / AccountStudentSelectionActivity / AccountSchoolSelectionActivity
                                                               └──▶ AccountLoadingActivity ──▶ MainKidsActivity / MainActivity
```

---

## Activities

### 1. `SplashActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.start.SplashActivity`
- **Capture Status:** `requires_extras` *(Transient router `<100ms` — forwards immediately to `AayaaSplashActivity` or `DemoSessionBootstrap` target)*
- **Layout XML:** `activity_splash`
- **Purpose & User Intent:** Launcher entrypoint (`MAIN`/`LAUNCHER`); checks `BuildConfig.DEBUG` `demo_role` intent extras before forwarding to `AayaaSplashActivity`.
- **Permissions:** Public (unauthenticated entry).
- **UI Anatomy:** Branded launch frame forwarding cleanly without user input.
- **Legacy API Contract & MySQL Tables:** None (calls `DemoSessionBootstrap.handleDebugIntentIfPresent` in debug builds).
- **Material 3 UX Modernization Notes:** Replace dual-splash (`SplashActivity` -> `AayaaSplashActivity`) with Android 12+ `SplashScreen` API (`installSplashScreen()`).

---

### 2. `AayaaSplashActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.start.AayaaSplashActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/01-auth-and-onboarding/aya-splash.png`
- **Layout XML:** `activity_aayaa_splash` (`text_view_app_tag_line`: `"An app for "`, `text_view_app_version`: `@string/app_ver_name`)
- **Purpose & User Intent:** Animated brand splash screen displaying the Aya chalkboard emblem, rotating audience tagline, and version string before entering `LoginActivity` or home.
- **Permissions:** Public (unauthenticated entry).
- **UI Anatomy:** Fullscreen chalkboard background, centered Ay logo, animated role tagline (`"An app for Students / Teachers / Parents / Schools"`), bottom app version footer.
- **Legacy API Contract & MySQL Tables:** None (reads `first_run` and cached login state).
- **Material 3 UX Modernization Notes:** Rebrand legacy `"Aayaa"` class/filename to **Aya**, keep launch under 300ms using `SplashScreen` API, and remove unnecessary artificial timer delay.

---

### 3. `LoginActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.start.LoginActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/01-auth-and-onboarding/login.png`
- **Layout XML:** `activity_login` (`sign_in_button` Google `SignInButton`, debug `demo_roles_button` `"Explore Demo Roles (11 Personas)"`, `avi` loader)
- **Intent Extras:** `logout_is` (`Boolean`), `switch` (`Boolean`)
- **Purpose & User Intent:** Primary authentication screen using Google Sign-In (`GoogleSignInOptions` email/profile) followed by `POST /api/registration/stage1` to register/authenticate the device and load all linked `prime_accounts` and `accounts`. In debug builds, reveals `"Explore Demo Roles (11 Personas)"` picker.
- **Permissions:** Public / unauthenticated; also reached via drawer `Logout` or `Switch Account`.
- **UI Anatomy:** Fullscreen chalkboard pattern, centered Ay emblem, Google `"Sign in with Google"` card button, debug `"Explore Demo Roles (11 Personas)"` button, bottom status snackbar (`"Internet connection found"` / `"No internet connection found"`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/registration/stage1` (params: `profile_id`, `email`, `name`, `phone`, `app_user_version`, `country_code`, `device_type`, `user_google_profile_pic`) -> `RegistrationBasicModel` (`error`, `error_message`, `is_prime`, `user_blocked`, `user_blocked_message`, `move_to`, `user_id`, `public_api_token`, `app_update`, `app_update_image_link`, `otp_passed`, `sex`, `prime_id`, `school_id`, `prime_accounts`, `accounts`, `has_resume`, `has_job_profile`, `job_profile_id`, `resume_link`, `guest_school_id`).
  - `POST /api/updateToken` (params: `token` FCM token) -> `ResponseObjectModel`.
  - Tables: `prime_users`, `users`, `prime_schools`.
- **Material 3 UX Modernization Notes:** Migrate from deprecated `GoogleApiClient` + `Auth.GOOGLE_SIGN_IN_API` to Android `CredentialManager` + email/OTP/magic-link login so schools without Google Workspace accounts can also sign in seamlessly.

---

### 4. `XintroActivity` (plus `IntroFragment`, `SimpleIntroFragment`, `ImageOnlyIntroFragment`)
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.tools.xintro.activities.XintroActivity` (fragments: `IntroFragment`, `SimpleIntroFragment`, `ImageOnlyIntroFragment`)
- **Capture Status:** `requires_extras` *(Throws `InvalidParameterException: Unable to start XintroActivity without slides` when started directly; requires `XintroActivityBuilder` + `IntroFragmentModel` slide list from `LoginActivity` when `first_run == true`)*
- **Layout XML:** `activity_app_intro` (fragments: `base_fragment_layout`, `image_only_fragment_layout`)
- **Purpose & User Intent:** 7-slide first-run onboarding carousel introducing Aya across personas (`Welcome`, `Student`, `Teacher`, `Guardian`, `Staff`, `Principal`, `School Admin`).
- **Permissions:** Public first-run only (`first_run == true`).
- **UI Anatomy:** Fullscreen `ViewPager` with `RotatingTransformer(130)` page animation, `GlideImageLoader`, Next/Skip/Done controls, colored per-role slides.
- **Legacy API Contract & MySQL Tables:** None (`SharedPreferences["first_run"] = false` on finish).
- **Material 3 UX Modernization Notes:** Replace vendored `xintro` library + remote `thinktek.in` URLs with 3 concise, offline-bundled Material 3 onboarding slides (`Compose HorizontalPager`) focused on **Teach. Learn. Manage.**

---

### 5. `OtpUserApprovalActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.start.OtpUserApprovalActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/01-auth-and-onboarding/otp-user-approval.png`
- **Layout XML:** `activity_otp_user_approval` (`text_view_otp_title`, `text_view_otp_description`, `button_update_now` `"Verify Now"`, `button_update_later` `"Verify Later"`)
- **Intent Extras:** `otp_verify_type` (`String`), `next_activity` (`String`), `is_junior` (`Int`)
- **Purpose & User Intent:** Prompts users with unverified phone numbers (`otp_passed == false`) to verify their mobile number via OTP now or defer if optional.
- **Permissions:** Authenticated `prime_user` pending phone verification.
- **UI Anatomy:** Fullscreen onboarding illustration card, verification title & explanation text, primary `"Verify Now"` CTA (launches `OtpActivity`) and secondary `"Verify Later"` CTA.
- **Legacy API Contract & MySQL Tables:** Calls `POST /api/users/updateUserPhoneNumber` (params: `phone_number`) -> `ResponseObjectModel`; table: `users`.
- **Material 3 UX Modernization Notes:** Replace hardcoded modal strings with clear step indicator (`1 of 2: Verify Phone`) and inline phone-input field rather than forcing a separate Activity hop to Firebase AuthUI.

---

### 6. `OtpActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.start.OtpActivity`
- **Capture Status:** `requires_extras` *(Depends on live Firebase Phone Auth `AuthUI` intent session; crashes offline/sandbox without valid Firebase project config)*
- **Layout XML:** `activity_otp`
- **Purpose & User Intent:** Executes SMS OTP verification via Firebase AuthUI and confirms verification back to Aya backend.
- **Permissions:** Authenticated user verifying phone number.
- **UI Anatomy:** Toolbar + Firebase Phone Auth UI container / OTP verification callback handler.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/registration/otpIsVerified` (params: `otp_verified`, `otp_code`) -> `ResponseObjectModel`.
  - Table: `users`.
- **Material 3 UX Modernization Notes:** Use Aya-hosted 6-digit SMS/WhatsApp OTP verification directly (`CredentialManager` SMS Retriever API) instead of coupling to Firebase `AuthUI`.

---

### 7. `AccountLoadingActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.start.AccountLoadingActivity`
- **Capture Status:** `requires_extras` *(Auto-executes startup location permission/cache prefill and immediately launches `MainActivity` or `MainKidsActivity` before settling into an idle state)*
- **Layout XML:** `activity_account_loading` (`CircularFillableLoaders` per role theme)
- **Intent Extras:** `is_junior` (`Int`: `1` -> `MainKidsActivity`, `0` -> `MainActivity`)
- **Purpose & User Intent:** Pre-warms initial role caches (`DatabaseNotificationsService`, `DatabaseTandAStudentService`, `DatabaseEandRStudentService`, `DatabaseTimetableSchoolUpcomingService`, `DatabaseAssignmentReceiveService`, `DatabaseFeedbackGiveService`, `DatabaseApiLogService`), verifies `ACCESS_FINE_LOCATION` / `LocationSettingsRequest`, and routes to home.
- **Permissions:** Any authenticated role transitioning from account picker to home.
- **UI Anatomy:** Fullscreen role-tinted background with animated `CircularFillableLoaders` Ay logo progress gauge.
- **Legacy API Contract & MySQL Tables:** Fires background prefetch calls for the selected role.
- **Material 3 UX Modernization Notes:** Remove blocking splash-style preloader by loading home tabs incrementally with Material 3 skeleton cards, and defer location permission requests strictly to opt-in features (`LocateMyChildActivity` / check-in).

---

### 8. `UserBlockedActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.start.UserBlockedActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/01-auth-and-onboarding/user-blocked.png`
- **Layout XML:** `activity_user_blocked` (`text_view_app_title` `@string/title_activity_user_blocked`)
- **Purpose & User Intent:** Hard lockout screen shown when `RegistrationBasicModel.user_blocked == true`, displaying `user_blocked_message` and preventing access to school data.
- **Permissions:** Blocked user accounts.
- **UI Anatomy:** Alert header + blocked status notice + contact/support info.
- **Legacy API Contract & MySQL Tables:** Driven by `POST /api/registration/stage1` (`user_blocked`, `user_blocked_message`); `POST /api/registration/blockUnBlockUser` (`used=false`). Table: `users`.
- **Material 3 UX Modernization Notes:** Provide clear reason text, school admin contact button, and `"Switch Account"` / `"Sign Out"` button so legitimate users aren't trapped in a dead end.

---

### 9. `SystemDownActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.start.SystemDownActivity`
- **Capture Status:** `captured` (`incomingJavaRefs = 0`)
- **Screenshot:** `marketing/screenshots/android-atlas/01-auth-and-onboarding/system-down.png`
- **Layout XML:** `activity_system_down` (`text_view_app_title` `@string/title_activity_system_down`)
- **Purpose & User Intent:** Maintenance mode / scheduled downtime notice screen.
- **Permissions:** Global fallback (`incomingJavaRefs = 0` — unused in legacy Java router).
- **UI Anatomy:** Branded maintenance card explaining temporary service unavailability.
- **Legacy API Contract & MySQL Tables:** Triggered if `stage1` `move_to == "system_down"` (unwired in Java).
- **Material 3 UX Modernization Notes:** Wire into HTTP `503 Service Unavailable` / `X-Aya-Maintenance` interceptor with auto-retry ETA countdown.

---

### 10. `UpdateCheckActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.start.UpdateCheckActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/01-auth-and-onboarding/update-check.png`
- **Layout XML:** `activity_update_check` (`text_view_update_title`, `text_view_update_description`, `button_update_now` `"Update Now"`, `button_update_later` `"Update Later"`)
- **Intent Extras:** `app_update` (`String`: `"optional"` | `"mandatory"`), `app_update_image_link` (`String`), `switch_accounts` (`Boolean`)
- **Purpose & User Intent:** Prompts user to update from Play Store when backend version check (`app_variables.app_minimum_version` / `app_current_version`) flags an outdated APK.
- **Permissions:** Any role at login.
- **UI Anatomy:** Promotional update graphic, `"Update Now"` (opens Play Store URI) and `"Update Later"` (hidden when update is mandatory).
- **Legacy API Contract & MySQL Tables:** Driven by `POST /api/registration/stage1` (`app_update`, `app_update_image_link`); table: `app_variables`.
- **Material 3 UX Modernization Notes:** Adopt Google Play In-App Updates (`AppUpdateManager` immediate/flexible flows) instead of custom full-screen banner PNGs.

---

### 11. `CouldNotReachServerErrorActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.start.CouldNotReachServerErrorActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/01-auth-and-onboarding/could-not-reach-server.png`
- **Layout XML:** `activity_could_not_reach_server_error` (`text_view_error_title`, `text_view_error_description`, `button_retry` `"Retry"`, `button_close` `"Close app"`)
- **Purpose & User Intent:** Fatal connectivity / HTTP 500 fallback screen when `registration/stage1` fails to reach Aya API.
- **Permissions:** Any role on startup failure.
- **UI Anatomy:** Error illustration, `@string/activity_server_error_500_title` & description, `"Retry"` and `"Close app"` buttons.
- **Legacy API Contract & MySQL Tables:** Triggered on `VolleyError` in `LoginActivity` (`registration/stage1`).
- **Material 3 UX Modernization Notes:** Replace full-screen crash/retry page with non-blocking offline banner + cached read-only mode so teachers/students can still view already-synced timetable & notices offline.

---

### 12. `SettingsActivity` + `SettingsFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.start.SettingsActivity` + `in.thinktek.aayaa.ui.fragment.SettingsFragment`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/01-auth-and-onboarding/settings.png`
- **Layout XML:** `activity_settings` + `fragment_template_1`
- **Purpose & User Intent:** Theme mode selector (`Light theme`, `Normal theme`, `Dark theme`) and per-role push/notification preference toggles.
- **Permissions:** All 11 roles (accessible from navigation drawer `"Settings"`).
- **UI Anatomy:**
  - Top card: Theme radio group (`Light theme`, `Normal theme`, `Dark theme`).
  - Bottom `SettingsFragment` card: `"Notifications - "` preference list *(Visual audit finding: renders blank white card below theme selector when settings list returns empty or mismatching keys).*
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/settings/listOfSettings` -> `SettingsObjectModel` (`1`: `SettingListModel`, `2`: `errorMessage`, `3`: `error`).
  - `POST /api/settings/changeSetting` (params: `setting_id`) -> `ResponseObjectModel`.
  - Tables: 10 per-role tables (`settings_ex_students`, `settings_guardians`, `settings_guests`, `settings_main`, `settings_principals`, `settings_school_admins`, `settings_staff`, `settings_students`, `settings_teachers`, `settings_trustees`).
- **Material 3 UX Modernization Notes:** Unify the 10 `settings_*` tables into one `user_settings(user_prime_id, role, setting_key, enabled)` table, use Android's Material 3 `Follow System / Light / Dark` segmented toggle, and surface explicit `Switch` controls rather than an empty white box.

---

### 13. `SelfUserProfileActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.SelfUserProfileActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/01-auth-and-onboarding/self-user-profile.png`
- **Layout XML:** `activity_self_user_profile`
- **Purpose & User Intent:** Lets the signed-in user edit their own display name (`first_name`, `middle_name`, `last_name`), bio/status (`user_status`), square avatar, and header banner image.
- **Permissions:** All non-junior roles (tapping own profile header in navigation drawer).
- **UI Anatomy:**
  - Header banner preview + circular avatar preview + camera/crop triggers (`ImageCropResultActivity`).
  - `edit_text_user_status`, `edit_text_user_first_name`, `edit_text_user_middle_name`, `edit_text_user_last_name`, `fab_edit`.
  - *(Visual contrast defect observed in `self-user-profile.png`: black text labels `"Middle name"`, `"Active"` drawn directly over the dark chalkboard background fail WCAG AA contrast.)*
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/users/updateUserStatusAndImages` (params: `first_name`, `middle_name`, `last_name`, `user_status`, `user_profile_image`, `user_rectangle_image`) -> `ResponseObjectModel`.
  - Table: `prime_users`.
- **Material 3 UX Modernization Notes:** Fix severe dark-on-dark contrast by placing all profile fields inside a high-contrast `SurfaceContainerLow` card (`#FFFFFF` light / `#1E1E1E` dark) and moving image upload to Aya's unified media API rather than legacy Firebase Storage paths.

---

### 14. `UserProfileViewActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.UserProfileViewActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/01-auth-and-onboarding/user-profile-view.png`
- **Layout XML:** `activity_user_profile_view`
- **Intent Extras:** `has_contact_id`, `contact_id`, `has_chat`, `chat_id`, `chat_room`, `user_email`, `user_status`, `user_name`, `user_abb`, `user_has_image`, `user_image_link`, `user_prime_id`, `user_account_id`, `user_sub_account_type`
- **Purpose & User Intent:** Displays another user's public/school profile with contact connection controls (`Add Contact`, `Accept`/`Reject` request, `Start Chat`, `Block Contact`).
- **Permissions:** All non-junior roles (accessed from Contacts, Chat, Discuss, School Users; `incomingJavaRefs = 24`).
- **UI Anatomy:** Banner image / circular monogram (`text_view_user_abb`), `text_view_app_title`, `text_view_user_status`, email/role metadata, action FABs (`fab_add`, `fab_accept`, `fab_reject`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/contacts/viewContact` (`contact_id`, `has_contact_id`, `contact_user_prime_id`, `contact_user_account_id`, `contact_user_sub_account_type`) -> `IndividualContactViewObjectModel.contact` (`IndividualContactViewModel`: `1` `contactExists`, `2` `hasContactRequest`, `3` `hasActiveContactRequest`, `4` `contactId`, `5` `connectionRequestId`, `6` `activeConnectionRequestId`, `7` `userStatus`, `a..o` name/pics/abb/blocked/chat fields).
  - Mutations: `POST /api/contacts/addContact`, `POST /api/contacts/connectionRequest`, `POST /api/contacts/blockContact`, `POST /api/chat/createContactChat`.
  - Tables: `contacts`, `connection_request`, `contact_chat`, `prime_users`.
- **Material 3 UX Modernization Notes:** Replace floating unlabeled FAB circles (`fab_accept` / `fab_add` / `fab_reject`) with explicit Material 3 `FilledTonalButton` / `OutlinedButton` text CTAs (`Message`, `Connect`, `Block`) and verify contact privacy rules for minor students.

---

### 15. `ImageCropResultActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.ImageCropResultActivity`
- **Capture Status:** `requires_extras` *(Requires valid local `file_name` image URI to preview cropped result before returning; `incomingJavaRefs = 77`)*
- **Layout XML:** `activity_image_crop_result` (`text_view_app_title`: `"Selected Image"`, preview `ImageView`, confirm/retry actions)
- **Intent Extras:** `calling_class` (`String`), `file_name` (`String`), `aspect_ratio_type` (`String`: square vs rectangle), `id` (`Int`)
- **Purpose & User Intent:** Shared post-UCrop confirmation screen used across all 30+ `createEditView` forms to confirm cropped square (`1:1`) or banner (`16:9`) images prior to upload.
- **Permissions:** Any authenticated role with image upload forms.
- **Legacy API Contract & MySQL Tables:** None (returns local file URI via `onActivityResult` to caller Activity for Firebase/HTTP upload).
- **Material 3 UX Modernization Notes:** Replace 2-hop UCrop + `ImageCropResultActivity` with Jetpack Photo Picker + single built-in crop sheet.

---

### 16. `WebActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.WebActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/01-auth-and-onboarding/web-view.png`
- **Layout XML:** `activity_web` (fullscreen `WebView`)
- **Intent Extras:** `URL` (`String`)
- **Purpose & User Intent:** In-app browser used for `Help`, `Aayaa` (`aya.shamik.app`), `Thinktek`, Terms/Privacy, and embedded web resources (`incomingJavaRefs = 37`).
- **Permissions:** All non-junior roles (via drawer footer links).
- **UI Anatomy:** Toolbar + `WebView` with progress indicator.
- **Legacy API Contract & MySQL Tables:** None.
- **Material 3 UX Modernization Notes:** Replace bare `WebView` with AndroidX `CustomTabsIntent` (matching `AyaConferenceAdapter`) for better security, cookie isolation, and TLS UI.
