/*
 * SPDX-FileCopyrightText: Sebastiano Barezzi
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.sebaubuntu.athena.core.ext

/**
 * @see kotlin.collections.buildSet
 */
inline fun <E> buildSet(
    vararg elements: E,
    block: MutableSet<E>.() -> Unit,
) = buildSet<E>(elements.size) {
    addAll(elements)
    block()
}
