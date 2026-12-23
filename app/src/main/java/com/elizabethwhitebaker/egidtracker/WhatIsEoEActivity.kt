package com.elizabethwhitebaker.egidtracker

/** Education: what EGIDs and EoE are. */
class WhatIsEoEActivity : EducationPageActivity() {
    override val pageTitle = R.string.whatEoE

    override fun buildContent() {
        heading(R.string.edu_egids)
        paragraph(R.string.EoEdefinition2)
        image(R.drawable.egidwhatisgraphic)
        paragraph(R.string.EoEdefinition3)
        bullets(R.string.EoEdefinition4, R.string.EoEdefinition5, R.string.EoEdefinition6)
        heading(R.string.edu_eoe)
        paragraph(R.string.EoEdefinition)
        image(R.drawable.eosinophil, R.string.eosinophil)
        image(R.drawable.eosinophilicesophagitis2, R.string.eoesophagus)
    }
}
