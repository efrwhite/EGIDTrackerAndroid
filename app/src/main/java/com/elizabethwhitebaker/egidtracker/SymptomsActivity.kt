package com.elizabethwhitebaker.egidtracker

/** Education: symptoms of EGIDs and EoE. */
class SymptomsActivity : EducationPageActivity() {
    override val pageTitle = R.string.symptomsEoE

    override fun buildContent() {
        heading(R.string.edu_egids)
        paragraph(R.string.EoESymptoms)
        heading(R.string.edu_eoe)
        paragraph(R.string.EoESymptoms2)
    }
}
