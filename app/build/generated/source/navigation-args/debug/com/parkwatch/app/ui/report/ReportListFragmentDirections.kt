package com.parkwatch.app.ui.report

import android.os.Bundle
import androidx.navigation.NavDirections
import com.parkwatch.app.R
import kotlin.Int
import kotlin.String

public class ReportListFragmentDirections private constructor() {
  private data class ActionReportListToDetail(
    public val reportId: String = "",
  ) : NavDirections {
    public override val actionId: Int = R.id.action_report_list_to_detail

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putString("reportId", this.reportId)
        return result
      }
  }

  private data class ActionReportListToCreateEdit(
    public val reportId: String = "",
  ) : NavDirections {
    public override val actionId: Int = R.id.action_report_list_to_create_edit

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putString("reportId", this.reportId)
        return result
      }
  }

  public companion object {
    public fun actionReportListToDetail(reportId: String = ""): NavDirections =
        ActionReportListToDetail(reportId)

    public fun actionReportListToCreateEdit(reportId: String = ""): NavDirections =
        ActionReportListToCreateEdit(reportId)
  }
}
