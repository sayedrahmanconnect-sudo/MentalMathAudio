Add-Type -AssemblyName System.Speech
$speak = New-Object System.Speech.Synthesis.SpeechSynthesizer
$speak.Rate = 0  # 0 is normal speed, -10 to 10

function Speak-To-File ($text, $filename) {
    Write-Host "Generating: $filename ($text)"
    $path = Join-Path "app\src\main\assets\audio" $filename
    $speak.SetOutputToWaveFile($path)
    $speak.Speak($text)
    $speak.SetOutputToNull()
}

# Ensure directories exist
New-Item -ItemType Directory -Force -Path "app\src\main\assets\audio\numbers" | Out-Null
New-Item -ItemType Directory -Force -Path "app\src\main\assets\audio\operations" | Out-Null
New-Item -ItemType Directory -Force -Path "app\src\main\assets\audio\feedback" | Out-Null
New-Item -ItemType Directory -Force -Path "app\src\main\assets\audio\sounds" | Out-Null

# Numbers 0-9
0..9 | ForEach-Object { Speak-To-File "$_" "numbers\num_$_.wav" }

# Numbers 10-19 (Required by prompt)
10..19 | ForEach-Object { Speak-To-File "$_" "numbers\num_$_.wav" }

# Tens: 20, 30...90
2..9 | ForEach-Object { 
    $val = $_ * 10
    Speak-To-File "$val" "numbers\num_$val.wav" 
}

# Hundreds: 100, 200...900
1..9 | ForEach-Object { 
    $val = $_ * 100
    Speak-To-File "$val" "numbers\num_$val.wav" 
}

# Thousands
1..9 | ForEach-Object { 
    $val = $_ * 1000
    Speak-To-File "$val" "numbers\num_$val.wav" 
}

# Operations
Speak-To-File "plus" "operations\op_plus.wav"
Speak-To-File "minus" "operations\op_minus.wav"
Speak-To-File "multiplied by" "operations\op_multiply.wav"
Speak-To-File "divided by" "operations\op_divide.wav"

# Feedback
Speak-To-File "Correct!" "feedback\correct.wav"
Speak-To-File "Wrong!" "feedback\wrong.wav"
Speak-To-File "The answer is" "feedback\answer_is.wav"

# Sounds (Simulated with speech for now, or minimal beep if possible, but speech is safer)
Speak-To-File "Great job!" "sounds\success.wav"
Speak-To-File "Oops." "sounds\error.wav"

Write-Host "Audio generation complete."
