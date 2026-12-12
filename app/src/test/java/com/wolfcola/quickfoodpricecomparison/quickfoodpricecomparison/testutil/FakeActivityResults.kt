package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil

import android.net.Uri
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.core.app.ActivityOptionsCompat

/**
 * Stands in for the system file pickers behind Export/Import History. Provide it through
 * LocalActivityResultRegistryOwner: every launch is recorded and immediately answered with
 * [nextUri] (null = the user cancelled the picker).
 */
class FakeActivityResults : ActivityResultRegistryOwner {
    /** The inputs passed to launch(), e.g. the suggested export file name. */
    val launches = mutableListOf<Any?>()

    var nextUri: Uri? = null

    override val activityResultRegistry: ActivityResultRegistry = object : ActivityResultRegistry() {
        override fun <I, O> onLaunch(
            requestCode: Int,
            contract: ActivityResultContract<I, O>,
            input: I,
            options: ActivityOptionsCompat?
        ) {
            launches += input
            // Both CreateDocument and GetContent produce a Uri?.
            dispatchResult(requestCode, nextUri)
        }
    }
}
