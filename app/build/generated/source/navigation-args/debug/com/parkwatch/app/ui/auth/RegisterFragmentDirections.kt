package com.parkwatch.app.ui.auth

import androidx.navigation.ActionOnlyNavDirections
import androidx.navigation.NavDirections
import com.parkwatch.app.R

public class RegisterFragmentDirections private constructor() {
  public companion object {
    public fun actionRegisterToMap(): NavDirections =
        ActionOnlyNavDirections(R.id.action_register_to_map)
  }
}
