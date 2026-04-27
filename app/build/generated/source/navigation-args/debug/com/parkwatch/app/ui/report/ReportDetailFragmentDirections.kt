package com.parkwatch.app.ui.report

import android.os.Bundle
import androidx.navigation.NavDirections
import com.parkwatch.app.R
import kotlin.Int
import kotlin.String

public class ReportDetailFragmentDirections private constructor() {
  private data class ActionDetailToCreateEdit(
    public val reportId: String = "",
  ) : NavDirections {
    public override val actionId: Int = R.id.action_detail_to_create_edit

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putString("reportId", this.reportId)
        return result
      }
  }

  public companion object {
    public fun actionDetailToCreateEdit(reportId: String = ""): NavDirections =
        ActionDetailToCreateEdit(reportId)
  }
}
