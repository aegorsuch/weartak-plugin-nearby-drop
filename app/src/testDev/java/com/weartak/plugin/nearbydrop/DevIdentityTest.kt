// SPDX-License-Identifier: GPL-3.0-or-later
package com.weartak.plugin.nearbydrop

import android.content.ComponentName
import android.content.pm.PackageManager
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DevIdentityTest {
    @Test fun `dev identity uses host owned permission without declaring it`() {
        val context = RuntimeEnvironment.getApplication()
        val manager = context.packageManager
        assertEquals("com.weartak.plugin.nearbydrop.dev", context.packageName)
        val service = manager.getServiceInfo(ComponentName(context, NearbyDropService::class.java), 0)
        assertEquals("com.weartak.wearos.dev.permission.BIND_PLUGIN", service.permission)
        val permissions = manager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS).permissions.orEmpty()
        assertFalse(permissions.any { it.name == "com.weartak.plugin.permission.BIND_PLUGIN" })
        assertFalse(permissions.any { it.name == "com.weartak.wearos.dev.permission.BIND_PLUGIN" })
        val controller = Robolectric.buildService(NearbyDropService::class.java).create()
        try {
            val info = controller.get().plugin.getPluginInfo()
            assertEquals(context.packageName, info.pluginId)
            assertEquals("Nearby Drop Dev", info.displayName)
        } finally { controller.destroy() }
    }
}
