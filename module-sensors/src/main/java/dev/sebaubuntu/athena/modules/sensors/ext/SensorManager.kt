/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.modules.sensors.ext

import android.hardware.Sensor
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * @see SensorManager.getDynamicSensorList
 */
fun SensorManager.dynamicSensorsFlow() = callbackFlow {
    val onDynamicSensorUpdated = {
        trySend(getDynamicSensorList(Sensor.TYPE_ALL))
    }

    val callback = object : SensorManager.DynamicSensorCallback() {
        override fun onDynamicSensorConnected(sensor: Sensor?) {
            super.onDynamicSensorConnected(sensor)

            onDynamicSensorUpdated()
        }

        override fun onDynamicSensorDisconnected(sensor: Sensor?) {
            super.onDynamicSensorDisconnected(sensor)

            onDynamicSensorUpdated()
        }
    }

    registerDynamicSensorCallback(callback)

    onDynamicSensorUpdated()

    awaitClose {
        unregisterDynamicSensorCallback(callback)
    }
}

fun SensorManager.sensorsFlow() = channelFlow {
    val onSensorUpdated = {
        val sensors = buildList<Sensor> {
            addAll(getSensorList(Sensor.TYPE_ALL))
            addAll(getDynamicSensorList(Sensor.TYPE_ALL))
        }

        trySend(sensors)
    }

    launch {
        dynamicSensorsFlow().collectLatest {
            onSensorUpdated()
        }
    }

    onSensorUpdated()
}

fun SensorManager.sensorFlow(
    uniqueId: Int,
) = sensorsFlow().map { sensors ->
    sensors.firstOrNull { it.uniqueId == uniqueId }
}
