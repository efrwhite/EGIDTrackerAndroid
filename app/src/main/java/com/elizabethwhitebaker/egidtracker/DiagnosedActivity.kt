package com.elizabethwhitebaker.egidtracker

/** Education: how EGIDs and EoE are diagnosed. */
class DiagnosedActivity : EducationPageActivity() {
    override val pageTitle = R.string.diagnosedEoE

    override fun buildContent() {
        heading(R.string.edu_egids)
        paragraph(R.string.howEoEDiagnosed2)
        heading(R.string.edu_eoe)
        paragraph(R.string.howEoEDiagnosed)
        image(R.drawable.normalesophagus, R.string.normalesophagus)
        image(R.drawable.eoesophagus, R.string.eoesophagus)
    }
}
