package com.parkwatch.app.ui.report

import androidx.navigation.ActionOnlyNavDirections
import androidx.navigation.NavDirections
import com.parkwatch.app.R

public class CreateEditReportFragmentDirections private constructor() {
  public companion object {
    public fun actionCreateEditToCamera(): NavDirections =
        ActionOnlyNavDirections(R.id.action_create_edit_to_camera)
  }
}
