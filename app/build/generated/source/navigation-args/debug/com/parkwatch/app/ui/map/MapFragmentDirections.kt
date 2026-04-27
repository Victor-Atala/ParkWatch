package com.parkwatch.app.ui.map

import android.os.Bundle
import androidx.navigation.ActionOnlyNavDirections
import androidx.navigation.NavDirections
import com.parkwatch.app.R
import kotlin.Int
import kotlin.String

public class MapFragmentDirections private constructor() {
  private data class ActionMapToCreateEdit(
    public val reportId: String = "",
  ) : NavDirections {
    public override val actionId: Int = R.id.action_map_to_create_edit

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putString("reportId", this.reportId)
        return result
      }
  }

  private data class ActionMapToDetail(
    public val reportId: String = "",
  ) : NavDirections {
    public override val actionId: Int = R.id.action_map_to_detail

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putString("reportId", this.reportId)
        return result
      }
  }

  public companion object {
    public fun actionMapToCreateEdit(reportId: String = ""): NavDirections =
        ActionMapToCreateEdit(reportId)

    public fun actionMapToCamera(): NavDirections =
        ActionOnlyNavDirections(R.id.action_map_to_camera)

    public fun actionMapToProfile(): NavDirections =
        ActionOnlyNavDirections(R.id.action_map_to_profile)

    public fun actionMapToReportList(): NavDirections =
        ActionOnlyNavDirections(R.id.action_map_to_report_list)

    public fun actionMapToDetail(reportId: String = ""): NavDirections = ActionMapToDetail(reportId)
  }
}
