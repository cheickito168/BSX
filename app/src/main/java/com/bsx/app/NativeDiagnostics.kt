package com.bsx.app

internal object NativeDiagnostics {
    init {
        System.loadLibrary("bsx_native")
    }

    external fun buildInfo(): String
}
