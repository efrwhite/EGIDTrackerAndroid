package com.elizabethwhitebaker.egidtracker

/** Education: what causes EGIDs and EoE. */
class EoECausesActivity : EducationPageActivity() {
    override val pageTitle = R.string.causesEoE

    override fun buildContent() {
        heading(R.string.edu_egids)
        paragraph(R.string.EoECauses2)
        heading(R.string.edu_eoe)
        paragraph(R.string.EoECauses)
    }
}
