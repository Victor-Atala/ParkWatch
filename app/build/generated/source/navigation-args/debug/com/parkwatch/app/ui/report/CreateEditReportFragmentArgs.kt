package com.parkwatch.app.ui.report

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavArgs
import java.lang.IllegalArgumentException
import kotlin.String
import kotlin.jvm.JvmStatic

public data class CreateEditReportFragmentArgs(
  public val reportId: String = "",
) : NavArgs {
  public fun toBundle(): Bundle {
    val result = Bundle()
    result.putString("reportId", this.reportId)
    return result
  }

  public fun toSavedStateHandle(): SavedStateHandle {
    val result = SavedStateHandle()
    result.set("reportId", this.reportId)
    return result
  }

  public companion object {
    @JvmStatic
    public fun fromBundle(bundle: Bundle): CreateEditReportFragmentArgs {
      bundle.setClassLoader(CreateEditReportFragmentArgs::class.java.classLoader)
      val __reportId : String?
      if (bundle.containsKey("reportId")) {
        __reportId = bundle.getString("reportId")
        if (__reportId == null) {
          throw IllegalArgumentException("Argument \"reportId\" is marked as non-null but was passed a null value.")
        }
      } else {
        __reportId = ""
      }
      return CreateEditReportFragmentArgs(__reportId)
    }

    @JvmStatic
    public fun fromSavedStateHandle(savedStateHandle: SavedStateHandle):
        CreateEditReportFragmentArgs {
      val __reportId : String?
      if (savedStateHandle.contains("reportId")) {
        __reportId = savedStateHandle["reportId"]
        if (__reportId == null) {
          throw IllegalArgumentException("Argument \"reportId\" is marked as non-null but was passed a null value")
        }
      } else {
        __reportId = ""
      }
      return CreateEditReportFragmentArgs(__reportId)
    }
  }
}
