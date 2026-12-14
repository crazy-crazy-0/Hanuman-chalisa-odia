package com.hanumanchalisa.odia.ui

/**
 * Every user-facing string in the app, in Odia. Kept in one place so nothing
 * English can leak into the UI by accident.
 */
object OdiaStrings {

    const val AppTitle = "ଶ୍ରୀ ହନୁମାନ ଚାଳିଶା"
    const val Author = "ଗୋସ୍ୱାମୀ ତୁଳସୀଦାସ"
    const val LanguageLabel = "ଓଡ଼ିଆ ପାଠ"

    const val StartReading = "ପାଠ ଆରମ୍ଭ କରନ୍ତୁ"
    const val ReadWithMeaning = "ଅର୍ଥ ସହିତ ପଢ଼ନ୍ତୁ"
    const val ListenAndRead = "ଶୁଣି ଶୁଣି ପଢ଼ନ୍ତୁ"

    const val Meaning = "ଅର୍ଥ"
    const val ShowMeaning = "ଅର୍ଥ ଦେଖାନ୍ତୁ"
    const val HideMeaning = "ଅର୍ଥ ଲୁଚାନ୍ତୁ"

    const val SectionDoha = "॥ ଦୋହା ॥"
    const val SectionChaupai = "॥ ଚୌପାଈ ॥"
    const val Jayghosh = "॥ ଜୟଘୋଷ ॥"

    const val JaapTitle = "ଆପଣଙ୍କ ପାଠ"
    const val JaapNever = "ଆପଣ ଏପର୍ଯ୍ୟନ୍ତ ଥରେ ବି ପାଠ କରି ନାହାନ୍ତି। ଆରମ୍ଭ କରନ୍ତୁ।"
    fun jaapTimes(count: Int): String =
        "ଆପଣ ଏହି ଚାଳିଶା " + count.inOdia() + " ଥର ପାଠ କରିଛନ୍ତି।"

    const val ResetCount = "ଗଣନା ଶୂନ୍ୟ କରନ୍ତୁ"
    const val OfflineNote =
        "ଏହି ପାଠ ଓ ଗୀତ ଆପଣଙ୍କ ଫୋନରେ ସଞ୍ଚିତ ଅଛି। ପାଠ କରିବା ପାଇଁ ଇଣ୍ଟରନେଟ୍ ଦରକାର ନାହିଁ।"
    const val SourceNote = "ପାଠ: ଗୀତା ପ୍ରେସ, ଗୋରଖପୁର ସଂସ୍କରଣ"

    const val Back = "ଫେରନ୍ତୁ"
    const val ToTop = "ଉପରକୁ"
    const val Loading = "ପାଠ ଖୋଲୁଛି…"
    const val LoadError = "ପାଠ ଖୋଲିପାରିଲା ନାହିଁ।"
    const val Retry = "ପୁଣି ଚେଷ୍ଟା କରନ୍ତୁ"

    const val Complete = "ପାଠ ସମ୍ପୂର୍ଣ୍ଣ ହେଲା"
    const val Completed = "ଆପଣଙ୍କ ପାଠ ଗଣନାରେ ଯୋଡ଼ାଗଲା। ଜୟ ଶ୍ରୀ ରାମ।"

    const val FontBigger = "ଅ+"
    const val FontSmaller = "ଅ−"

    // audio
    const val Play = "ଶୁଣନ୍ତୁ"
    const val Pause = "ବିରାମ"
    const val Singer = "ହରିହରନ"
    const val TapVerseToHear = "ଏହି ପଦରୁ ଶୁଣିବା ପାଇଁ ଦବାନ୍ତୁ"
    const val AudioUnavailable = "ଗୀତ ଖୋଲିପାରିଲା ନାହିଁ।"
}
