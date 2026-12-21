package com.polka.android.presentation.sessionsSys

import androidx.lifecycle.ViewModel
import com.polka.android.presentation.model.Session
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject

data class SessionState(
    val session: Session?,
)

sealed class SessionScreenEvent{

}

@HiltViewModel
class SessionViewModel @Inject constructor(

) : ViewModel(){

}