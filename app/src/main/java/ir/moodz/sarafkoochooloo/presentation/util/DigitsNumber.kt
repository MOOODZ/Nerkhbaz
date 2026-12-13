package ir.moodz.sarafkoochooloo.presentation.util

object DigitsNumber {
    fun numberToWords(number: String): String {
        val value = number.toLongOrNull() ?: return ""
        if (value == 0L) return "صفر"
        if (value < 0L) return ""

        val units = arrayOf(
            "", "یک", "دو", "سه", "چهار", "پنج", "شش", "هفت", "هشت", "نه", "ده",
            "یازده", "دوازده", "سیزده", "چهارده", "پانزده", "شانزده", "هفده", "هجده", "نوزده"
        )

        val tens = arrayOf(
            "", "", "بیست", "سی", "چهل", "پنجاه", "شصت", "هفتاد", "هشتاد", "نود"
        )

        val hundreds = arrayOf(
            "", "صد", "دویست", "سیصد", "چهارصد", "پانصد", "ششصد", "هفتصد", "هشتصد", "نهصد"
        )

        val thousands = arrayOf("", "هزار", "میلیون", "میلیارد", "تریلیون" , "کوادریلیون", "کوینتیلیون" , "سیکستیلون")

        fun convertChunk(input: Int): String {
            val parts = mutableListOf<String>()

            var num = input

            if (num >= 100) {
                parts.add(hundreds[num / 100])
                num %= 100
            }

            if (num >= 20) {
                parts.add(tens[num / 10])
                num %= 10
            }

            if (num in 1..19) {
                parts.add(units[num])
            }

            return parts.joinToString(" و ")
        }

        var num = value
        var chunkIndex = 0
        val words = mutableListOf<String>()

        while (num > 0) {
            val chunk = (num % 1000).toInt()
            if (chunk > 0) {
                val chunkWords = convertChunk(chunk)
                words.add(0, if (chunkIndex > 0) "$chunkWords ${thousands[chunkIndex]}" else chunkWords)
            }
            num /= 1000
            chunkIndex++
        }

        return words.joinToString(" و ")
    }

}