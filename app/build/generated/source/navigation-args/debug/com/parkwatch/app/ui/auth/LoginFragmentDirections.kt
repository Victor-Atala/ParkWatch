package com.parkwatch.app.ui.auth

import androidx.navigation.ActionOnlyNavDirections
import androidx.navigation.NavDirections
import com.parkwatch.app.R

public class LoginFragmentDirections private constructor() {
  public companion object {
    public fun actionLoginToMap(): NavDirections = ActionOnlyNavDirections(R.id.action_login_to_map)

    public fun actionLoginToRegister(): NavDirections =
        ActionOnlyNavDirections(R.id.action_login_to_register)
  }
}
