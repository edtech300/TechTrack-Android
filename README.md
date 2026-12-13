# TechTrack | Android IT Equipment Tracker

**Branden Edwards · Saint Leo University · Module 8 · Version 1.0**

[GitHub README](https://github.com/edtech300/TechTrack-Android/blob/main/README.md) · [Project Wiki](https://github.com/edtech300/TechTrack-Android/wiki/TechTrack-Project-Outline)

## I. Project description

**A. Purpose.** TechTrack gives a person responsible for IT equipment a portable inventory. A technician standing in front of a switch can check its model, identify its assigned address and record a move before leaving the room.

**B. Intended users.** The first users are small business owners, home network administrators and IT students who maintain their own equipment. A single person can manage the inventory on one Android device.

## II. Problem addressed

**A. Scattered records.** A spreadsheet may list a switch’s IP address while a handwritten label identifies its room. After a move, those records can disagree. A technician then has to decide which information to trust before starting a repair.

**B. Design objective.** TechTrack keeps identification, location and operating status together. A useful test is whether a user can move a switch from Lab A to Lab B, restart the app and find one updated record by searching for Lab B.

## III. Platform

**A. Development environment.** The project began with introductory MIT App Inventor exercises. The Android Studio application uses Kotlin and Jetpack Compose. It targets Android API 37 and supports API 26 and later.

**B. Operating environment.** Users enter records manually and can work offline. The optional light sensor provides a reminder to check labels in dim rooms. Phones without that sensor retain all inventory functions.

## IV. Front-end and back-end support

**A. Front end.** Compose displays an inventory list, a search field and a shared add/edit dialog. Each card shows the populated details and offers Edit and Delete. The active count and bar summarize the entire inventory even when a search narrows the list.

**B. Local storage.** The app assigns each new record a unique identifier and stores its fields as a JSON array in private Android SharedPreferences. Editing reuses the identifier, so two devices can share a name. The app reloads saved records when it starts.

**C. Scope and limitations.** No remote server or account is required. Status reflects the user’s last entry. The app does not monitor network availability. Clearing app data can erase the inventory. Shared access and cloud synchronization remain future work.

## V. Functionality

**A. Create a record.**

1. Choose Add device and enter a name. Type, manufacturer, model, IPv4 address and location are optional.
2. Select Active, Spare or Repair. Save becomes available when the name contains text and any supplied address has four numeric parts from 0 through 255.
3. Save the record. A visual confirmation appears, and the app requests a click sound subject to the phone’s sound settings.

**B. Retrieve and update a record.** Search any field, open Edit, change the location or status and save. The search clears so the revised record is visible. Cancel discards the draft.

**C. Remove a record.** Delete opens a prompt naming the selected device. Cancel preserves it. Confirming removes the selected identifier and updates the totals.

## VI. Design and wireframes

![Inventory with device details, edit form and delete confirmation](https://raw.githubusercontent.com/edtech300/TechTrack-Android/main/docs/Wireframes.png)

**A. Inventory.** The first wireframe shows a switch in Lab A. The card places the address beside the equipment details so users can check both without opening another screen.

**B. Editing.** The second wireframe shows the same switch moving to Lab B. The form starts with the saved values, reducing retyping. The drawing condenses the scrollable controls.

**C. Deletion.** The third wireframe shows the separate confirmation step. These original wireframes illustrate the design with fictional data.

## VII. Development history

| Version | Milestone |
| --- | --- |
| 0.1 | Defined the inventory problem, identified users and established the repository and outline. |
| 0.2 | Completed introductory Android exercises, installed Android Studio and reviewed storage needs. |
| 0.3 | Revised the outline and created the Wiki changelog for Activity Submission 3. |
| 0.4 | Built the Kotlin and Compose prototype. The API 37 emulator test covered the home screen, entry form and temporary list. |
| 0.5 scope | Incorporated persistence, editing, deletion and address validation into version 1.0. This work was combined with 1.0. |
| 1.0 | Added location, status, search, a summary bar, save feedback and a light sensor hint. Prepared the APK, source package and report. |

## VIII. Implementation and verification

**A. Android Studio component mapping.** The implementation is in MainActivity.kt under app/src/main/java/com/example/techtrack.

| Course concept | Implementation and observable behavior |
| --- | --- |
| Buttons and images | Button and TextButton trigger actions. Image displays the Android agenda icon beside the title. |
| Canvas and arrangements | Canvas draws the active fraction. Column, Row and LazyColumn arrange controls and scrolling records. |
| Sound and sensors | AudioManager requests a save click. SensorManager delivers ambient light readings while the activity is visible. |
| Behaviors and event arguments | The field callback receives new text and updates the indexed field. onSensorChanged receives a SensorEvent and checks its lux value. |
| Variables | devices holds saved records, query filters them, editor identifies the draft and removal tracks pending deletion. |

**B. Verification.** Two JUnit tests passed across eleven address examples. The Gradle debug build installed on the API 37 emulator without the test-only flag. Save stayed disabled for a blank name and an invalid address. A record with address 192.0.2.1 changed from Active to Spare, and the active count dropped from one to zero. Search found the updated status. The record survived closing and reopening the app. Cancel preserved it, and confirming deletion restored the empty inventory. The low-light hint appeared. Audio playback was not independently verified.

**C. Acceptance test.** Add two devices with the same name and different rooms. Check that a blank name and 256.0.0.1 prevent saving. Edit one room, restart and search for it. Confirm that the other record remains unchanged. Cancel a deletion, then confirm it and restart again. Check the count, status bar, sound settings and light hint.

## IX. Reflection and next steps

**A. Reflection.** In the first working version, I could enter several devices and see them on the screen. Closing the app exposed the most important gap in that design. An inventory is useful only if I can come back later and trust the record. That changed how I defined a successful save. I now include reopening the app and checking the same device in my test plan.

**B. Next steps.** I would test the workflow with a small group of technicians and compare lookup times with their existing spreadsheets. Before adding shared access, I would prioritize a backup and restore option so users can move their records to another phone.

## X. Portfolio and project materials

[Android APK](https://github.com/edtech300/TechTrack-Android/releases/download/v1.0/TechTrack.apk) · [Source ZIP](https://github.com/edtech300/TechTrack-Android/releases/download/v1.0/TechTrack-source.zip)

The QR code points to the v1.0 APK release asset. The current GitHub APK is the earlier test-only build. The emulator results above apply to the rebuilt Gradle APK awaiting upload.

<img src="https://raw.githubusercontent.com/edtech300/TechTrack-Android/main/docs/APK-QR.png" alt="TechTrack APK download QR code" width="180">

To build from source, open the extracted TechTrack folder in Android Studio with SDK 37 installed, sync Gradle and run the app module. The command-line build is `./gradlew testDebugUnitTest assembleDebug`.

The project history draws on the Activity Submission 3 README, the linked Wiki changelog and repository commits 8cec9ef and e5870a7. The wireframes are original. The application uses the Android platform’s built-in ic_menu_agenda drawable.
