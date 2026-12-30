/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.core.ext

/**
 * @see kotlin.collections.buildMap
 */
inline fun <K, V> buildMap(
    vararg pairs: Pair<out K, V>,
    block: MutableMap<K, V>.() -> Unit,
) = buildMap(pairs.size) {
    putAll(pairs)
    block()
}
