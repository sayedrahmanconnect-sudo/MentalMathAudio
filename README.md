# Audio Mental Math App

A mental math practice application that relies entirely on pre-recorded audio files for numbers, operations, and feedback.

## ⚠️ Important: Audio Files Required
This app **requires** you to provide MP3 audio files for it to function completely. Without these files, the app will run but remain silent.

### Where to put the files
Place your MP3 files in the following directory structure inside `app/src/main/assets/audio/`:

```
app/src/main/assets/audio/
├── numbers/
│   ├── num_0.mp3
│   ├── num_1.mp3
│   ├── ...
│   ├── num_19.mp3
│   ├── num_20.mp3
│   ├── num_30.mp3
│   ├── ...
│   ├── num_90.mp3
│   ├── num_100.mp3
│   ├── num_200.mp3
│   └── ...
├── operations/
│   ├── op_plus.mp3
│   ├── op_minus.mp3
│   ├── op_multiply.mp3
│   └── op_divide.mp3
├── feedback/ (Optional mostly, currently mostly unused but structure is there)
│   ├── correct.mp3
│   ├── wrong.mp3
│   └── answer_is.mp3
└── sounds/
    └── success.mp3
```

### File Naming Convention
-   **Numbers**: `num_{value}.mp3` (e.g., `num_5.mp3`, `num_100.mp3`)
-   **Operations**: `op_plus.mp3`, `op_minus.mp3`, etc.
-   **Feedback**: `feedback/correct.mp3`, `feedback/wrong.mp3`

## Features
-   **Audio-Only Questions**: Hear "Twenty... Plus... Five".
-   **Visual Feedback**: Green check for correct, Red X for wrong.
-   **Score Tracking**: Local database stores your session scores.
-   **Difficulty**: Currently set to "Easy" (Range 1-20), but code supports expanding.

## Building
Open this project in Android Studio and run. Ensure you have SDK 34 installed.
