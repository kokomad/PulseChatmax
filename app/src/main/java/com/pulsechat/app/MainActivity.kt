package com.pulsechat.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pulsechat.app.state.ChatViewModel
import com.pulsechat.app.ui.PulseChatApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: ChatViewModel = viewModel()
            val rooms by viewModel.rooms.collectAsState()
            val selectedRoomId by viewModel.selectedRoomId.collectAsState()

            PulseChatApp(
                rooms = rooms,
                selectedRoomId = selectedRoomId,
                onSelectRoom = viewModel::selectRoom,
                onToggleFocus = viewModel::toggleFocusMode,
                onSendMessage = viewModel::sendMessage
            )
        }
    }
}
