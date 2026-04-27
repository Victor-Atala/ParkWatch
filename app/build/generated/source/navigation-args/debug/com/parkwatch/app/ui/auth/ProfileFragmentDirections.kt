package com.parkwatch.app.ui.auth

import androidx.navigation.ActionOnlyNavDirections
import androidx.navigation.NavDirections
import com.parkwatch.app.R

public class ProfileFragmentDirections private constructor() {
  public companion object {
    public fun actionProfileToWelcome(): NavDirections =
        ActionOnlyNavDirections(R.id.action_profile_to_welcome)
  }
}
