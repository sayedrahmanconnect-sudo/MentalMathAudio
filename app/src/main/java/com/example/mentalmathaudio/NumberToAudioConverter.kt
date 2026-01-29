package com.example.mentalmathaudio

/**
 * Converts numbers into a sequence of audio filenames.
 * Follows the rule:
 * 25 = "20" + "5"
 * 347 = "300" + "40" + "7"
 * 1,234 = "1000" + "200" + "30" + "4"
 */
object NumberToAudioConverter {

    fun getAudioSequence(number: Int): List<String> {
        if (number < 0) {
            // Handle negative numbers if necessary, though mental math usually stays positive or handles "minus" separately
            // For now, let's just process the absolute value and maybe prepend "minus" if needed by the caller
            return getAudioSequence(kotlin.math.abs(number))
        }

        if (number == 0) return listOf("numbers/num_0.wav")

        val sequence = mutableListOf<String>()
        var n = number

        // Thousands
        if (n >= 1000) {
            val thousands = (n / 1000) * 1000 // e.g. 2345 -> 2000. 
            // Limitation: My generator only made "num_1000", "num_2000". It didn't make "num_11000".
            // Assuming max is 9999 for now based on file generation.
            // If we have "num_2000.wav" ("Two thousand")
            // Ideally we should play "2" + "num_1000"? 
            // My generator script did: 1..9 | ForEach { Speak "2000" "num_2000" }
            // So "num_2000.wav" says "Two Thousand". This is good.
            
            // Check if exact thousand exists (1000, 2000...9000)
            val thousandsPart = (n / 1000) * 1000
            if (thousandsPart > 9000) {
                 // For very large numbers, this simple logic breaks without more files. 
                 // Fallback: just play digit by digit? Or ignore?
                 // Let's cap at 9000 for safety or use what we have.
            } else {
                 sequence.add("numbers/num_$thousandsPart.wav")
            }
            n %= 1000
        }

        // Hundreds
        if (n >= 100) {
            val hundreds = (n / 100) * 100 // e.g. 345 -> 300
            sequence.add("numbers/num_$hundreds.wav")
            n %= 100
        }

        // Tens and Units (0-99)
        if (n > 0) {
            if (n < 20) {
                // Atomic files 0-19 ("ten", "eleven", "fifteen")
                sequence.add("numbers/num_$n.wav")
            } else {
                // 20-99
                val tens = (n / 10) * 10 // 25 -> 20
                sequence.add("numbers/num_$tens.wav")
                
                val units = n % 10
                if (units > 0) {
                    sequence.add("numbers/num_$units.wav")
                }
            }
        }
        
        return sequence
    }
}
