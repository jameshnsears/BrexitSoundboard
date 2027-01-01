package com.github.jameshnsears.brexitsoundboard.utils

import timber.log.Timber.DebugTree
import java.util.Locale

internal class TimberDebugTree : DebugTree() {
    override fun createStackElementTag(element: StackTraceElement): String =
        String.format(
            Locale.UK,
            "%s.%s, %s",
            super.createStackElementTag(element),
            element.methodName,
            element.lineNumber,
        )
}
