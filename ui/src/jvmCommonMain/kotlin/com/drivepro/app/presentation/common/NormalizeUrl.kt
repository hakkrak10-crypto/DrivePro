package com.drivepro.app.presentation.common

import com.drivepro.app.core.files.Urls

fun normalizeUrl(url: String): String = Urls.normalize(url)
