@file:OptIn(ExperimentalForeignApi::class)

package com.neonbites.apple

import kotlinx.cinterop.*
import platform.Foundation.*
import platform.posix.memcpy

/** Where the game's files are inside the app. The tests keep them somewhere else. */
internal var files: String = NSBundle.mainBundle.resourcePath!!

/** the names of everything in a folder of the game */
internal fun list(folder: String): List<String> =
    NSFileManager.defaultManager.contentsOfDirectoryAtPath("$files/$folder", null).orEmpty().map {
        it.toString()
    }

internal fun bytes(path: String): ByteArray? {
    val data = NSData.dataWithContentsOfFile(path) ?: return null
    val n = data.length.toInt()
    val out = ByteArray(n)
    if (n > 0) out.usePinned { memcpy(it.addressOf(0), data.bytes, data.length) }
    return out
}
