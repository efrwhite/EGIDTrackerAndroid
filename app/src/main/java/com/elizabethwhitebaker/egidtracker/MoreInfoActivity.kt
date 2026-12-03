package com.elizabethwhitebaker.egidtracker

import android.content.Intent

/** Education: organizations with more information, and the user's own saved resources. */
class MoreInfoActivity : EducationPageActivity() {
    override val pageTitle = R.string.moreInfo

    override fun buildContent() {
        paragraph(R.string.edu_more_info_intro)
        val visit = getString(R.string.edu_visit_website)
        listOf(
            Triple(R.string.NASPGHANbutton, R.string.NASPGHANtext, "https://www.naspghan.org/"),
            Triple(R.string.AAAIbutton, R.string.AAAItext, "https://www.aaaai.org/"),
            Triple(R.string.APFEDbutton, R.string.APFEDtext, "https://apfed.org/"),
            Triple(R.string.CHRICHMONDbutton, R.string.CHRICHMONDtext, "https://www.chrichmond.org/"),
            Triple(R.string.CEGIRbutton, R.string.CEGIRtext, "https://www.rarediseasesnetwork.org/cegir"),
        ).forEach { (name, description, url) ->
            resource(getString(name), getString(description), visit) { openWebsite(url) }
        }
        resource(getString(R.string.edu_your_resources), getString(R.string.customText),
            getString(R.string.edu_open_your_resources)) {
            startActivity(Intent(this, CustomResourcesActivity::class.java))
        }
    }
}
