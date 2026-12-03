package com.elizabethwhitebaker.egidtracker

/** Education: who EGIDs and EoE affect. */
class WhoIsAffectedActivity : EducationPageActivity() {
    override val pageTitle = R.string.affectedEoE

    override fun buildContent() {
        heading(R.string.edu_egids)
        paragraph(R.string.affectedEoE2)
        heading(R.string.edu_eoe)
        paragraph(R.string.affectedByEoE)
    }
}
