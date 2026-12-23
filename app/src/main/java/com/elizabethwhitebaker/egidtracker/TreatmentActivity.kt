package com.elizabethwhitebaker.egidtracker

/** Education: how EGIDs and EoE are treated. */
class TreatmentActivity : EducationPageActivity() {
    override val pageTitle = R.string.treatedEoE

    override fun buildContent() {
        paragraph(R.string.howEoETreated2)
        heading(R.string.edu_treatment_options)
        paragraph(R.string.howEoETreated)
        bullets(R.string.optionA, R.string.optionB, R.string.optionC)
    }
}
