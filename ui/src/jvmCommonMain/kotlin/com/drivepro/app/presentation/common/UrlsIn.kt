package com.drivepro.app.presentation.common

import com.drivepro.app.core.files.Urls

fun urlsIn(text: String): List<String> = Urls.all(text)
