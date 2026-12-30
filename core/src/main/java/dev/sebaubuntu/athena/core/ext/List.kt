/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.core.ext

/**
 * @see kotlin.collections.buildList
 */
inline fun <E> buildList(
    vararg elements: E,
    block: MutableList<E>.() -> Unit,
) = buildList<E>(elements.size) {
    addAll(elements)
    block()
}
