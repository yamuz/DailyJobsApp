# Daily Jobs App 🔔

A simple Android app (minimum Android 12 / API 31) that lets you manage a list of everyday jobs and sends a daily notification at the exact time you choose for each job.

---

## Features

- **Job list** — initially empty; add as many jobs as you want
- **Each job has:**
  - A name (e.g. "Morning Exercise")
  - A time (picked with a native TimePicker)
- **Daily notifications** — fires every day at the exact scheduled time using `AlarmManager.setExactAndAllowWhileIdle`
- **Reschedules after reboot** — `BOOT_COMPLETED` receiver re-registers all alarms automatically
- **Delete a job** — cancels the alarm and removes it from the list
- **Persistent storage** — jobs survive app restarts (SharedPreferences + Gson)

---

## How to build

### Requirements
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 8+
- Android SDK 34

### Steps
1. Open Android Studio → **File → Open** → select the `DailyJobsApp` folder
2. Wait for Gradle sync to complete
3. Connect a device or start an emulator running Android 12+ (API 31+)
4. Click **Run ▶**

---

## Permissions explained

| Permission | Why |
|---|---|
| `POST_NOTIFICATIONS` | Required on Android 13+ to show notifications |
| `SCHEDULE_EXACT_ALARM` | Android 12 — lets AlarmManager fire at exact time |
| `USE_EXACT_ALARM` | Android 13+ — auto-granted for reminder apps |
| `RECEIVE_BOOT_COMPLETED` | Re-schedules alarms after device reboot |
| `WAKE_LOCK` | Ensures alarm fires even when screen is off |

---

## How notifications work

1. User adds a job with a name and time (e.g. 08:30)
2. App calls `AlarmManager.setExactAndAllowWhileIdle()` with `RTC_WAKEUP` — fires even in Doze mode
3. At 08:30 → `NotificationReceiver.onReceive()` runs → shows a high-priority notification
4. The receiver immediately re-schedules the alarm for the next day (since exact alarms don't repeat)
5. This cycle continues every day indefinitely

---

## Project structure

```
app/src/main/
├── java/com/dailyjobs/app/
│   ├── MainActivity.kt          # Main screen, permission handling
│   ├── AddJobDialog.kt          # Dialog with EditText + TimePicker
│   ├── JobAdapter.kt            # RecyclerView adapter
│   ├── Job.kt                   # Data model
│   ├── JobRepository.kt         # SharedPreferences persistence
│   ├── AlarmScheduler.kt        # Schedule / cancel alarms
│   └── NotificationReceiver.kt  # BroadcastReceiver: show notification + reschedule
├── res/
│   ├── layout/
│   │   ├── activity_main.xml
│   │   ├── item_job.xml
│   │   └── dialog_add_job.xml
│   └── values/
│       ├── strings.xml
│       ├── colors.xml
│       └── themes.xml
└── AndroidManifest.xml
```
