/**
 * Copyright (C) 2024  Antonio Tari
 *
 * This file is a part of Power Ampache 2
 * Ampache Android client application
 * @author Antonio Tari
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 *
 */
package luci.sixsixsix.powerampache2.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import android.util.Log
import luci.sixsixsix.powerampache2.domain.SleepTimerEventBus
import luci.sixsixsix.powerampache2.domain.errors.ErrorHandler
import luci.sixsixsix.powerampache2.domain.usecase.PingUseCase
import javax.inject.Inject

@AndroidEntryPoint
class AlarmReceiver: BroadcastReceiver() {

    @Inject
    lateinit var pingUseCase: PingUseCase

    @Inject
    lateinit var errorHandler: ErrorHandler

    @Inject
    lateinit var applicationCoroutineScope: CoroutineScope

    @Inject
    lateinit var sleepTimerEventBus: SleepTimerEventBus

    private var pingJob: Job? = null

    @OptIn(DelicateCoroutinesApi::class)
    override fun onReceive(context: Context?, intent: Intent?) {
        try {
            //val message = intent?.getStringExtra("MESSAGE")
            //L("AlarmReceiver.onReceive", intent?.action ?: "intent or action NULL")

            when(intent?.action) {
                ACTION_SLEEP_TIMER -> {
                    Log.d("AlarmReceiver", "aaaa SLEEP TIMER TRIGGERED ----***------***-----")
                    // TODO: check if the emitted event is not too old?
                    sleepTimerEventBus.emitSleepTimerExpired()
                }
                ACTION_PING -> performPing()
            }
        } catch (e: Exception) {
            Log.e("AlarmReceiver", (e).toString())
        }
    }

    /**
     * Ping action will refresh the auth token.
     */
    private fun performPing() {
        pingJob?.cancel()
        pingJob = applicationCoroutineScope.launch {
            Log.d("AlarmReceiver", "PING from AlarmReceiver")
            val ping = pingUseCase()
            //errorHandler.logError(Gson().toJson(ping))
            Log.d("AlarmReceiver", (ping).toString())
        }
    }
}
